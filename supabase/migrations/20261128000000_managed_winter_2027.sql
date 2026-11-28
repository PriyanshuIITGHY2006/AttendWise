-- Semester rows retain their existing IDs so course and attendance history stay together.
-- Lock signups and semester writes until the existing-account rollout and signup trigger agree.
lock table auth.users in share row exclusive mode;
lock table v2.semesters in share row exclusive mode;

create or replace function v2.assign_current_semester(account_id uuid)
returns void language plpgsql set search_path = '' as $$
declare
  winter_id uuid;
begin
  select id into winter_id from v2.semesters
    where user_id = account_id and deleted_at is null
      and start_date = date '2027-01-05' and end_date = date '2027-04-30'
    order by is_active desc, updated_at desc, id limit 1;

  update v2.semesters set is_active = false
    where user_id = account_id and is_active and deleted_at is null and id is distinct from winter_id;

  insert into v2.semesters as s (id, user_id, name, start_date, end_date, mid_sem_start, mid_sem_end, is_active)
    values (coalesce(winter_id, gen_random_uuid()), account_id, 'Winter 2027', date '2027-01-05',
      date '2027-04-30', date '2027-02-27', date '2027-03-06', true)
    on conflict (id) do update set name = excluded.name, mid_sem_start = excluded.mid_sem_start,
      mid_sem_end = excluded.mid_sem_end, is_active = true
    where (s.name, s.mid_sem_start, s.mid_sem_end, s.is_active) is distinct from
      (excluded.name, excluded.mid_sem_start, excluded.mid_sem_end, true);
end;
$$;
revoke all on function v2.assign_current_semester(uuid) from public, anon, authenticated;

create or replace function v2.assign_signup_semester()
returns trigger language plpgsql security definer set search_path = '' as $$
begin
  perform v2.assign_current_semester(new.id);
  return new;
end;
$$;
revoke all on function v2.assign_signup_semester() from public, anon, authenticated;
drop trigger if exists assign_attendwise_semester on auth.users;
create trigger assign_attendwise_semester after insert on auth.users
  for each row execute function v2.assign_signup_semester();

select v2.assign_current_semester(id) from auth.users;

drop policy if exists "own semesters" on v2.semesters;
drop policy if exists "read own semesters" on v2.semesters;
create policy "read own semesters" on v2.semesters for select to authenticated
  using (user_id = (select auth.uid()));
revoke insert, update, delete on v2.semesters from public, anon, authenticated;

-- IIT Guwahati Academic Calendar 2027, pp. 1–3 and 9–10. ISO weekdays.
insert into v2.institute_calendar (date, day_type, description, follows_day_of_week, audience)
select day, kind, label, weekday, 'all'
from (values
  (date '2027-01-14','holiday','Institute holiday',null::smallint),
  (date '2027-01-26','holiday','Institute holiday',null),
  (date '2027-02-03','reschedule','Friday timetable',5),
  (date '2027-02-05','holiday','Alcheringa – no classes',null),
  (date '2027-02-26','holiday','No class day',null),
  (date '2027-03-03','mid_sem_break','Mid-semester examination break',null),
  (date '2027-03-10','holiday','Institute holiday',null),
  (date '2027-03-13','reschedule','Wednesday timetable',3),
  (date '2027-03-23','holiday','Institute holiday',null),
  (date '2027-03-26','holiday','Institute holiday',null),
  (date '2027-04-14','holiday','Institute holiday',null),
  (date '2027-04-15','holiday','Institute holiday',null),
  (date '2027-04-19','holiday','Institute holiday',null),
  (date '2027-05-06','end_sem_break','End-semester examination break',null)
) as listed(day, kind, label, weekday)
union all
select date '2027-02-27' + i, 'exam', 'Mid-semester examinations', null, 'all'
  from generate_series(0,7) i where date '2027-02-27' + i <> date '2027-03-03'
union all
select date '2027-05-02' + i, 'exam', 'End-semester examinations', null, 'all'
  from generate_series(0,7) i where date '2027-05-02' + i <> date '2027-05-06'
on conflict (date, audience, day_type) do nothing;
