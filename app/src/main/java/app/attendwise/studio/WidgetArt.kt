package app.attendwise.studio

import android.content.Context
import android.content.res.Configuration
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

/**
 * Illustrations for widgets and notifications, from the same Open Doodles set used
 * on sign-in. Light and dark drawings, picked by [resolve]. Illustrations are
 * decorative; the accompanying text always comes from the current schedule.
 */
internal object WidgetArt {
    data class Art(val light: Int, val dark: Int)

    fun isNight(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    fun Art.resolve(context: Context): Int = if (isNight(context)) dark else light

    private val AT_THE_DOOR = Art(R.drawable.wn_at_the_door_light, R.drawable.wn_at_the_door_dark)
    private val TEN_MINUTES = Art(R.drawable.wn_ten_minutes_light, R.drawable.wn_ten_minutes_dark)
    private val FIRST_BELL = Art(R.drawable.wn_first_bell_light, R.drawable.wn_first_bell_dark)
    private val EXTRA_LAB = Art(R.drawable.wn_extra_lab_light, R.drawable.wn_extra_lab_dark)
    private val IN_SESSION = Art(R.drawable.wn_in_session_light, R.drawable.wn_in_session_dark)
    private val DAY_SWAP = Art(R.drawable.wn_day_swap_light, R.drawable.wn_day_swap_dark)
    private val MARK_DUE = Art(R.drawable.wn_mark_due_light, R.drawable.wn_mark_due_dark)
    private val PLANNED_SKIP = Art(R.drawable.wn_planned_skip_light, R.drawable.wn_planned_skip_dark)
    private val CANCELLED = Art(R.drawable.wn_cancelled_light, R.drawable.wn_cancelled_dark)
    private val STREAK_FIVE = Art(R.drawable.wn_streak_five_light, R.drawable.wn_streak_five_dark)
    private val DAY_DONE = Art(R.drawable.wn_day_done_light, R.drawable.wn_day_done_dark)
    private val EXAM_WEEK = Art(R.drawable.wn_exam_week_light, R.drawable.wn_exam_week_dark)
    private val HOLIDAY = Art(R.drawable.wn_holiday_light, R.drawable.wn_holiday_dark)
    private val CALENDAR_BREAK = Art(R.drawable.wn_calendar_break_light, R.drawable.wn_calendar_break_dark)
    private val TERM_AHEAD = Art(R.drawable.wn_term_ahead_light, R.drawable.wn_term_ahead_dark)
    private val BLANK_TERM = Art(R.drawable.wn_blank_term_light, R.drawable.wn_blank_term_dark)
    private val LONG_GAP = Art(R.drawable.wn_long_gap_light, R.drawable.wn_long_gap_dark)
    private val STRICT_LAB = Art(R.drawable.wn_strict_lab_light, R.drawable.wn_strict_lab_dark)
    private val ONE_AWAY = Art(R.drawable.wn_one_away_light, R.drawable.wn_one_away_dark)
    private val NEEDS_RECOVERY = Art(R.drawable.wn_needs_recovery_light, R.drawable.wn_needs_recovery_dark)
    private val THIN_MARGIN = Art(R.drawable.wn_thin_margin_light, R.drawable.wn_thin_margin_dark)
    private val ON_TARGET = Art(R.drawable.wn_on_target_light, R.drawable.wn_on_target_dark)
    private val SIGNED_OUT = Art(R.drawable.wn_signed_out_light, R.drawable.wn_signed_out_dark)
    private val BACKLOG = Art(R.drawable.wn_backlog_light, R.drawable.wn_backlog_dark)

    fun upcoming(occ: ClassOccurrence, minutes: Long): Art = when {
        occ.source == OccurrenceSource.EXTRA && occ.kind == SlotKind.LAB -> EXTRA_LAB
        minutes <= 0 -> AT_THE_DOOR
        minutes <= 10 -> TEN_MINUTES
        else -> FIRST_BELL
    }

    fun nextClass(next: NextClass): Art = if (next.inProgress) IN_SESSION
        else upcoming(next.occurrence, next.startsIn.toMinutes())

    fun course(stats: AttendanceStats): Art = when {
        stats.strictNoSkip -> STRICT_LAB
        stats.counts.marked == 0 -> MARK_DUE
        stats.belowThreshold && stats.recoveryClasses == 1 -> ONE_AWAY
        stats.belowThreshold -> NEEDS_RECOVERY
        stats.status != CourseStatus.SAFE -> THIN_MARGIN
        else -> ON_TARGET
    }

    fun signedOut(): Art = SIGNED_OUT

    fun backlog(): Art = BACKLOG

    fun blankTerm(): Art = BLANK_TERM

    fun allSafe(): Art = ON_TARGET

    fun markDue(): Art = MARK_DUE

    fun nextClassInSession(): Art = IN_SESSION

    fun plannedSkip(): Art = PLANNED_SKIP

    fun today(d: Derived): Art {
        val day = d.todayInfo
        val next = d.next?.takeIf { it.occurrence.date == d.now.date }
        if (next?.occurrence?.source == OccurrenceSource.EXTRA) return nextClass(next)
        if (day is DayInfo.Swapped) return DAY_SWAP
        if (next != null) return nextClass(next)
        if (d.today.any { it.mark == null && it.hasEnded(d.now) }) return MARK_DUE
        if (d.today.any { d.isPlannedSkip(it) }) return PLANNED_SKIP
        if (d.today.isNotEmpty()) return when {
            d.today.all { it.mark?.status == MarkStatus.CANCELLED } -> CANCELLED
            d.streak.current >= 5 -> STREAK_FIVE
            else -> DAY_DONE
        }
        if (day is DayInfo.NoClasses) return when (day.type) {
            DayType.EXAM -> EXAM_WEEK
            DayType.HOLIDAY -> HOLIDAY
            else -> CALENDAR_BREAK
        }
        if (d.data.semester?.start?.isAfter(d.now.date) == true) return TERM_AHEAD
        return if (d.data.activeCourses.isEmpty()) BLANK_TERM else LONG_GAP
    }
}
