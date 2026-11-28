# AttendWise · The campus register
Android-first design handoff, 28 November 2026. Explore the collection by opening index.html after extracting the ZIP. All course codes, rooms, counts and marks in the mockups are examples. Only the identified academic-calendar dates illustrate the actual Winter 2027 schedule.

## What changed in the design
The student can read a class, time, room or pending action before the mascot's line. Ting handles the timetable, Folio handles the register, and Tilli handles the space between classes and the little wins. A student who mutes notifications can still use the home-screen designs. The speaking character changes because the task has changed.

## Lessons from Duolingo, applied on campus

| Observation from the reference | AttendWise translation | Example |
|---|---|---|
| Duolingo’s widget couples a streak count to whether today’s lesson has happened. Its illustrations respond as the day progresses. | Give each card one immediate question and an honest answer. | Before EE 203, show minutes and room. At the end, switch to the missing mark. |
| Duolingo treats completion as its own illustrated state. It expanded its range of situations and poses over time. | Let the pose visibly resolve. A completed action needs no second interruption. | Folio leans in holding a pencil, then lifts a stamp. Tilli can rest once the register is clear. |
| Duolingo’s character guidelines preserve identifying shapes while allowing changes to pose and perspective. | Keep a short recognition test. Tilli needs the tail and lanyard, Ting the bell lip, Folio the spiral and glasses. | A stopwatch, lab goggles or exam cap can change the scene without changing who's speaking. |
| Duolingo reports experimenting with additional character voices and animated widgets. | Give characters different jobs and keep voice separately selectable. Static scenes carry every state in this pack. | A streak celebration can be exuberant. A low attendance alert gives the fraction and recovery arithmetic first. |

Primary references: [Duolingo widget design and real widget grids](https://blog.duolingo.com/widget-feature/), [Duo illustration guidelines](https://design.duolingo.com/illustration/duo), [Duolingo product highlights](https://blog.duolingo.com/product-highlights/). No Duolingo illustrations are included.

## The four beats of one class

| Local time | Widget | Notification | Stop condition |
|---|---|---|---|
| 08:50 | Ting checks the clock. EE 203 in 10 min, room EEE 201. | One reminder if the student enabled it and the class is eligible. | A cancellation, planned absence, mute or quiet window suppresses the reminder. |
| 09:00 | With no mark required yet, Ting puts on headphones. | A countdown crossing zero does not generate another alarm. | If lead time is set to zero, the scheduled reminder itself fires at the start. |
| 10:00 | Folio opens the register for EE 203. | Ask for one clear mark. Support Present, Absent and Cancelled; the notification body opens Today. | A mark from Android, web or the widget suppresses an outstanding prompt once refreshed. |
| 10:01 | Show explicit feedback for the chosen mark. | No follow-up push confirming the write. | If this was the last eligible class, return to All logged. Otherwise surface the next relevant class. |

A student with quiet hours covering 08:50 through 10:00 still gets the widget transitions. The pre-class alert expires. The deferred mark prompt must look up the class again when quiet hours end. The gallery simulates this sequence locally and supports correcting a mark.

## Widget shelf
states.json is the complete 28-row inventory with character, prop, predicate, example copy and tap action. One state has three separate SVG layouts.

| Family | Compact question | Wide treatment | Implementation entry point |
|---|---|---|---|
| Next class | Where do I go and when? | Absolute time and room beside the character. Use a relative countdown when fresh. | NextClassWidget and TodayWidget |
| Campus day | Does the normal timetable run? | Explicit followed weekday or no-class reason; a subsequent extra takes priority. | Add calendar-state treatment to TodayWidget |
| Mark desk | Which class still needs my mark? | Include class code and occurrence end. Multiple marks open a review list. | TodayWidget, MarkFromWidget, MarkPrompt |
| Course pulse | What would one more class change? | Show numerator, denominator and course target, or the configured strict rule. | CourseRingWidget, DangerWidget, BunkWidget |
| Wins | What did I finish? | One verified class-streak milestone or a completed weekly summary. | Proposed widget surface using derived attendance and streak |
| Account | Can I trust what I’m seeing? | Explain missing setup, local save or account sign-in. | Account state, semester and pending-sync data |

Use wide for an explicit action and optional room, square for one number or verdict, and strip for a glance and one tap. Export dimensions are design canvases. In Glance, lay out real text and controls at the host’s actual size. Keep each native interactive target at least 48dp. On compact launchers, make the entire card the target. Preserve the main fact with large fonts, hide garnish before text, and expose a spoken summary such as “EE 203, starts at nine, room EEE 201, open today.” A stale widget should prefer the absolute class time over a frozen countdown. Android reference: [flexible layouts](https://developer.android.com/develop/ui/views/appwidgets/layouts), [quality guidance](https://developer.android.com/docs/quality-guidelines/widget-quality).

## Notification delivery contract

| Event | Current AttendWise behavior | Proposed presentation and delivery detail |
|---|---|---|
| ClassReminder | Lead time is configurable from 0 to 180 minutes. Neutral marks and planned skips are ineligible. Quiet hours drop the reminder. A direct Mark present action exists. | Route to Today. Preserve the existing mark action in native Android. Bind room only when present. Replace “in 10” with the real delta at delivery. Expire the reminder by the end of its useful window. |
| MarkPrompt | An ended, unmarked class qualifies. Quiet hours defer. The receiver already resolves the class again. | Keep the native Present, Absent and Cancelled actions. Bind actions to course ID, real date and start, including on a swapped day. Cancel a visible prompt after a successful mark or after detecting a mark from another device. |
| DailyDigest | The planner uses the chosen digest time. The sender posts when at least one class that day has ended unmarked. | Keep one review invitation. If the same class is already visible as a prompt, group or replace the prompt instead of sending two sounds. Default All logged to widget-only. The positive digest mock is an optional concept requiring a new preference. |
| PlannedSkipReminder | Evening before a future planned skip. Quiet hours defer it; the candidate must still precede the first skipped class. | Show the date/time in the text when it is no longer the evening before. A change to the plan invalidates its alert. Route to Plan. |
| Threshold transition | A worsening course status with marked classes can trigger an alert. Existing code remembers the previous status and checks mute. | Use the computed fraction and course target. Send once per worsening transition. If quiet, defer and recompute. Suppress if the new status recovered. Never issue “one to go” if there are no eligible classes left. |
| Streak or week complete | The domain has a class streak and milestone logic. | Default to a widget or in-app celebration. A future push requires a separate opt-in. Avoid firing when the user merely corrects an old record that was already celebrated. |

### When signals collide
1. Check the active account and semester first. A sign-out clears private text, pending actions and cached character state associated with the previous account.
2. Calculate from resolved occurrences. A Saturday can run Wednesday slots. A no-class day can still have an explicitly added lab. A planned skip cannot become a class reminder.
3. Preserve widget intent. A pinned course widget stays on that course even if a different class starts. The broad Today surface prefers an imminent live class, then a pending mark, then the next actual class or campus-day summary. A tap after a mark gets short-lived confirmation first.
4. Separate urgency from personality. The bright bell is appropriate for the student’s chosen pre-class reminder. A quiet-hours deferral, sync delay or a streak has no need for a louder channel. Honour OS permission, channel preferences, app mute and quiet settings at delivery.
5. Use the existing stable event IDs for rescheduling. Keep Android channels classes, marks and alerts to preserve user preferences. When aggregating delayed prompts, key the summary by account and local date. Keep a course-specific alert independent of the digest to support dismissing or replacing it separately.
6. Resolve unknown data explicitly. No marks means the percentage is unavailable. No outstanding marks means zero pending. Missing room means omit the room phrase. A missing semester or session requires setup. Never infer “absent” from an unanswered notification.

## Voice, personalization and motion
Plain gives the time, place and task. Dry permits one aside. Warm puts reassurance after the fact. In production keep existing saved voice keys plain, roast and kuchupuchu. Warm is an English concept in this kit. Localize it into the app’s established Hinglish voice without silently renaming the user preference. Use the same seed for one class occurrence so the copy stays steady across refreshes. The included 30 example messages cover ten situations. Bind counts and plurals from data. When copying for a course-risk alert, keep the numerals in every version through either the title or body.

Suggested animation for an in-app card: one 220ms stamp after the user marks attendance, or a short bell tilt when an imminent class enters view. Ship static fallback artwork first. The status-bar icon stays monochrome. Optional mascot artwork belongs in the notification large-icon space; title, body and actions remain native. Never bake buttons into artwork for a live notification. [Android notification templates](https://developer.android.com/design/ui/mobile/guides/home-screen/notifications)

## Edge cases to test before a production rollout
- Real Wednesday 3 February follows Friday’s slots. Saturday 13 March follows Wednesday. Keys keep the real date. Do not create a second class on the followed weekday.
- On a holiday with an extra lab, show that lab. On an empty holiday, send no class notification. A student missing a room should still receive the correct course and time.
- A 00:05 class can have a previous-day reminder. Quiet hours can cross midnight. Suppress an obsolete reminder after timetable edits, account switching or app-wide mute.
- Mark Present on web while an Android prompt is deferred. Once the mark is synced the prompt disappears. Test two taps, undo, and offline marking, with the same course/date/start key.
- Test 11/15 followed by one present and 10/14 followed by two. Both recover to 12/16, exactly 75%. A strict lab always displays its stricter rule. A configured 80% threshold uses its own arithmetic.
- A class streak counts consecutive attended classes. Absence resets it. Neutral and unmarked classes neither advance nor break it under current rules. Keep attendance streaks distinct from days of app usage.
- On a large-font or narrow launcher, read the whole course code and the main fact. Test dark wallpaper, offline refresh, missing notification permission and a muted notification channel.
- Replace sample attendance, time, room and action labels with native state bindings. Provide matching deep links or use Today until a dedicated destination exists. Test them with the app process stopped.

## Android integration map
Reuse the semester schedule as resolved by the domain layer; do not create an independent calendar in the artwork.
- [NotificationPlanner.kt](https://github.com/PriyanshuIITGHY2006/AttendWise/blob/07610bab3d084f9dc4baa98014f9e5eb2fbc7935/domain/src/main/kotlin/app/attendwise/domain/notify/NotificationPlanner.kt) owns stable event IDs, schedule windows, reminder lead time and quiet deferral. Digest quiet handling, grouped deferred prompts and milestone notification opt-in are proposed changes.
- [AlarmScheduler.kt](https://github.com/PriyanshuIITGHY2006/AttendWise/blob/07610bab3d084f9dc4baa98014f9e5eb2fbc7935/app/src/main/java/app/attendwise/notify/AlarmScheduler.kt) checks fresh state before sending and tracks worsening thresholds. Extend this check to all proposed suppression rules.
- [Notifier.kt](https://github.com/PriyanshuIITGHY2006/AttendWise/blob/07610bab3d084f9dc4baa98014f9e5eb2fbc7935/app/src/main/java/app/attendwise/notify/Notifier.kt) owns Android channels, category, small icon, permission checks and mark actions. Keep these native; use a rasterized mascot where the OS template permits.
- [Widgets.kt](https://github.com/PriyanshuIITGHY2006/AttendWise/blob/07610bab3d084f9dc4baa98014f9e5eb2fbc7935/app/src/main/java/app/attendwise/widget/Widgets.kt) owns the five current Glance widgets and the mark callback. Single-source the state decision before rendering the three size families.
- [Copy.kt](https://github.com/PriyanshuIITGHY2006/AttendWise/blob/07610bab3d084f9dc4baa98014f9e5eb2fbc7935/app/src/main/java/app/attendwise/notify/Copy.kt) selects stable voice variants. Keep translated strings and dynamic time arithmetic separate from the scene.
