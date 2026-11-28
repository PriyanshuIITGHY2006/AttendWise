package app.attendwise.studio

import app.attendwise.R
import app.attendwise.data.Derived
import app.attendwise.domain.attendance.AttendanceStats
import app.attendwise.domain.attendance.CourseStatus
import app.attendwise.domain.calendar.DayInfo
import app.attendwise.domain.model.DayType
import app.attendwise.domain.model.SlotKind
import app.attendwise.domain.model.MarkStatus
import app.attendwise.domain.planner.NextClass
import app.attendwise.domain.schedule.ClassOccurrence
import app.attendwise.domain.schedule.OccurrenceSource

/** Illustrations are decorative. The accompanying text always comes from the current schedule. */
internal object CampusScene {
    fun upcoming(occ: ClassOccurrence, minutes: Long): Int = when {
        occ.source == OccurrenceSource.EXTRA && occ.kind == SlotKind.LAB -> R.drawable.campus_extra_lab
        minutes <= 0 -> R.drawable.campus_at_the_door
        minutes <= 10 -> R.drawable.campus_ten_minutes
        else -> R.drawable.campus_first_bell
    }

    fun nextClass(next: NextClass): Int = if (next.inProgress) R.drawable.campus_in_session
        else upcoming(next.occurrence, next.startsIn.toMinutes())

    fun course(stats: AttendanceStats): Int = when {
        stats.strictNoSkip -> R.drawable.campus_strict_lab
        stats.counts.marked == 0 -> R.drawable.campus_mark_due
        stats.belowThreshold && stats.recoveryClasses == 1 -> R.drawable.campus_one_away
        stats.belowThreshold -> R.drawable.campus_needs_recovery
        stats.status != CourseStatus.SAFE -> R.drawable.campus_thin_margin
        else -> R.drawable.campus_on_target
    }

    fun today(d: Derived): Int {
        val day = d.todayInfo
        val next = d.next?.takeIf { it.occurrence.date == d.now.date }
        if (next?.occurrence?.source == OccurrenceSource.EXTRA) return nextClass(next)
        if (day is DayInfo.Swapped) return R.drawable.campus_day_swap
        if (next != null) return nextClass(next)
        if (d.today.any { it.mark == null && it.hasEnded(d.now) }) return R.drawable.campus_mark_due
        if (d.today.any { d.isPlannedSkip(it) }) return R.drawable.campus_planned_skip
        if (d.today.isNotEmpty()) return when {
            d.today.all { it.mark?.status == MarkStatus.CANCELLED } -> R.drawable.campus_cancelled
            d.streak.current >= 5 -> R.drawable.campus_streak_five
            else -> R.drawable.campus_day_done
        }
        if (day is DayInfo.NoClasses) return when (day.type) {
            DayType.EXAM -> R.drawable.campus_exam_week
            DayType.HOLIDAY -> R.drawable.campus_holiday
            else -> R.drawable.campus_calendar_break
        }
        if (d.data.semester?.start?.isAfter(d.now.date) == true) return R.drawable.campus_term_ahead
        return if (d.data.activeCourses.isEmpty()) R.drawable.campus_blank_term else R.drawable.campus_long_gap
    }
}
