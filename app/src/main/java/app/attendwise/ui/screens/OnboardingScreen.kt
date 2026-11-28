package app.attendwise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.attendwise.data.db.SemesterEntity
import app.attendwise.ui.AppViewModel
import app.attendwise.ui.components.CourseDot
import java.time.LocalDate

@Composable
fun OnboardingScreen(vm: AppViewModel) {
    val derived by vm.derived.collectAsState()
    val data = derived?.data ?: return
    var step by rememberSaveable { mutableStateOf(0) }
    var addingCourse by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { i ->
                Box(
                    Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                        .background(if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                )
            }
        }
        when (step) {
            0 -> {
                var name by rememberSaveable { mutableStateOf(data.profile?.fullName ?: "") }
                var firstYear by rememberSaveable { mutableStateOf(data.isFirstYearUg) }
                StepTitle("Step 1 of 3", "About you")
                OutlinedTextField(name, { name = it.take(120) }, label = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ToggleRow("First-year UG", "Follow the day swaps that apply only to first-year students.", firstYear) { firstYear = it }
                Button(onClick = { vm.saveProfile(name, firstYear, data.humor); step = 1 }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                    Text("Next", fontWeight = FontWeight.SemiBold)
                }
            }
            1 -> {
                StepTitle("Step 2 of 3", "Your semester")
                SemesterDetails(data.semesterEntity)
                if (data.semesterEntity == null) {
                    OutlinedButton(onClick = { vm.syncNow() }) { Text("Refresh") }
                } else {
                    Button(onClick = { step = 2 }) { Text("Next") }
                }
            }
            else -> {
                val semester = data.semesterEntity
                StepTitle("Step 3 of 3", if (addingCourse) "Add a course" else "Your courses")
                if (semester == null) {
                    step = 1
                } else if (addingCourse) {
                    CourseEditor(vm, semester, data.courses.size, null, onDone = { addingCourse = false }, onCancel = { addingCourse = false })
                } else {
                    CourseChips(data.courses.map { it.code to data.color(it.id) })
                    Text(
                        if (data.courses.isEmpty()) "Add each course with its weekly class times. You can change everything later."
                        else "Add every course you attend. You can edit timetables any time.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = { addingCourse = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                        Text("Add a course")
                    }
                    Button(
                        onClick = { vm.finishOnboarding() }, enabled = data.courses.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp),
                    ) { Text("Finish setup", fontWeight = FontWeight.SemiBold) }
                    OutlinedButton(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) { Text("View semester dates") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CourseChips(items: List<Pair<String, String>>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (code, color) -> AssistChip(onClick = {}, label = { Text(code) }, leadingIcon = { CourseDot(color) }) }
    }
}

@Composable
fun StepTitle(caption: String, title: String) {
    Column(Modifier.padding(horizontal = 4.dp)) {
        Text(caption, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SemesterDetails(semester: SemesterEntity?) {
    if (semester == null) {
        Text("Connect and refresh to load the institute semester.")
        return
    }
    Text(semester.name, style = MaterialTheme.typography.titleMedium)
    Text("Classes: ${LocalDate.ofEpochDay(semester.startDay)} – ${LocalDate.ofEpochDay(semester.endDay)}")
    val start = semester.midStartDay
    val end = semester.midEndDay
    if (start != null && end != null) Text("Mid-semester exams: ${LocalDate.ofEpochDay(start)} – ${LocalDate.ofEpochDay(end)}")
    Text("Semester dates are set by the institute.")
}
