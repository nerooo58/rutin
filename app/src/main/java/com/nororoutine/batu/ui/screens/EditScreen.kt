package com.nororoutine.batu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nororoutine.batu.model.DAY_INT_TO_STRING
import com.nororoutine.batu.model.Routine
import com.nororoutine.batu.ui.components.RoutineFormBottomSheet
import com.nororoutine.batu.ui.components.TimeRangeWheelPicker
import com.nororoutine.batu.ui.components.springPress
import com.nororoutine.batu.ui.illustrations.RoutineIllustration
import com.nororoutine.batu.ui.theme.AccentPurple
import com.nororoutine.batu.ui.theme.AccentTeal
import com.nororoutine.batu.ui.theme.GlassCardBackground
import com.nororoutine.batu.ui.theme.GlassCardBorderSubtle
import com.nororoutine.batu.ui.theme.MissedRed
import com.nororoutine.batu.ui.theme.MutedWhite
import com.nororoutine.batu.ui.theme.PureWhite
import com.nororoutine.batu.ui.theme.SubtitleWhite
import com.nororoutine.batu.viewmodel.RutinUiState
import com.nororoutine.batu.viewmodel.RutinViewModel
import java.time.LocalTime

private val WEEK_DAYS = listOf(1 to "Pzt", 2 to "Sal", 3 to "Çar", 4 to "Per", 5 to "Cum", 6 to "Cmt", 7 to "Paz")

@Composable
fun EditScreen(viewModel: RutinViewModel, uiState: RutinUiState, modifier: Modifier = Modifier) {
    var mode by remember { mutableIntStateOf(0) }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Routine?>(null) }
    var deleting by remember { mutableStateOf<Routine?>(null) }
    var selectedDay by remember { mutableIntStateOf(1) }
    var scheduling by remember { mutableStateOf<Routine?>(null) }
    var scheduleStart by remember { mutableStateOf("08:00") }
    var scheduleEnd by remember { mutableStateOf<String?>(null) }
    val scheduleInvalid = scheduleEnd?.let { end ->
        runCatching { !LocalTime.parse(end).isAfter(LocalTime.parse(scheduleStart)) }.getOrDefault(true)
    } ?: false

    fun openSchedule(routine: Routine) {
        val parts = routine.scheduleValue(selectedDay)?.split("|", limit = 2)
        scheduling = routine
        scheduleStart = parts?.getOrNull(0)?.ifBlank { "08:00" } ?: "08:00"
        scheduleEnd = parts?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Düzenle", color = PureWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Rutinlerini oluştur, haftalık düzenini ayrı yönet", color = MutedWhite, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x2213112A)).padding(4.dp)) {
                ModeTab("Rutin Ekle", Icons.Rounded.Add, mode == 0, Modifier.weight(1f)) { mode = 0 }
                ModeTab("Düzen", Icons.Rounded.CalendarMonth, mode == 1, Modifier.weight(1f)) { mode = 1 }
            }
            Spacer(Modifier.height(14.dp))

            if (mode == 0) {
                Button(
                    onClick = { editing = null; showForm = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).springPress(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
                ) {
                    Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Yeni rutin oluştur", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))
                Text("Rutinler", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyColumn(contentPadding = PaddingValues(bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.routines, key = { it.id }) { routine ->
                        TemplateCard(routine, { editing = routine; showForm = true }, { deleting = routine })
                    }
                }
            } else {
                Text("Haftanın günü", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    WEEK_DAYS.forEach { (day, label) ->
                        Box(Modifier.size(39.dp).clip(CircleShape).background(if (selectedDay == day) AccentTeal else Color(0x221FFFFFF)).clickable { selectedDay = day }, contentAlignment = Alignment.Center) {
                            Text(label, color = if (selectedDay == day) Color(0xFF0D0B1E) else SubtitleWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("${DAY_INT_TO_STRING[selectedDay]} programı", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyColumn(contentPadding = PaddingValues(bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.routines, key = { it.id }) { routine ->
                        ScheduleCard(routine, routine.scheduleValue(selectedDay), { openSchedule(routine) }, { viewModel.removeRoutineSchedule(routine.id, selectedDay) })
                    }
                }
            }
        }

        if (showForm) {
            RoutineFormBottomSheet(
                routineToEdit = editing,
                configureSchedule = false,
                availableCategories = uiState.categories,
                onAddNewCategory = viewModel::addCategory,
                onDismiss = { showForm = false; editing = null },
                onSave = { name, _, _, _, _, _, category, illustrationId ->
                    if (editing == null) viewModel.addRoutineTemplate(name, category, illustrationId)
                    else viewModel.updateRoutineTemplate(editing!!.id, name, category, illustrationId)
                    showForm = false; editing = null
                }
            )
        }

        scheduling?.let { routine ->
            AlertDialog(
                onDismissRequest = { scheduling = null },
                containerColor = Color(0xFF16132C), titleContentColor = PureWhite, textContentColor = SubtitleWhite,
                title = { Text("${routine.name} • ${DAY_INT_TO_STRING[selectedDay]}", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Bu güne özel saat belirle", color = SubtitleWhite, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        TimeRangeWheelPicker(
                            initialIsRange = scheduleEnd != null,
                            initialStartTime = scheduleStart,
                            initialEndTime = scheduleEnd ?: "09:00",
                            onTimeConfigChange = { range, start, end, _ -> scheduleStart = start; scheduleEnd = if (range) end else null }
                        )
                        if (scheduleInvalid) {
                            Spacer(Modifier.height(6.dp))
                            Text("Bitiş saati başlangıçtan sonra olmalı.", color = Color(0xFFFF8A80), fontSize = 11.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(enabled = !scheduleInvalid, onClick = { viewModel.setRoutineSchedule(routine.id, selectedDay, scheduleStart, scheduleEnd); scheduling = null }) { Text("Kaydet", color = AccentTeal, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { scheduling = null }) { Text("Vazgeç", color = PureWhite) } }
            )
        }

        deleting?.let { routine ->
            AlertDialog(
                onDismissRequest = { deleting = null }, containerColor = Color(0xFF16132C), titleContentColor = PureWhite, textContentColor = SubtitleWhite,
                title = { Text("Rutini tamamen sil", fontWeight = FontWeight.Bold) },
                text = { Text("'${routine.name}' ve haftalık programı silinsin mi? Geçmiş kayıtların korunur.") },
                confirmButton = { TextButton(onClick = { viewModel.deleteRoutine(routine.id); deleting = null }) { Text("Sil", color = MissedRed, fontWeight = FontWeight.Bold) } },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text("Vazgeç") } }
            )
        }
    }
}

@Composable
private fun ModeTab(title: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(modifier.clip(RoundedCornerShape(11.dp)).background(if (selected) AccentPurple else Color.Transparent).clickable(onClick = onClick).padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PureWhite, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text(title, color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TemplateCard(routine: Routine, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GlassCardBackground).border(1.dp, GlassCardBorderSubtle, RoundedCornerShape(16.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        RoutineIllustration(illustrationId = routine.illustrationId, size = 46.dp); Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(routine.name, color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${routine.category} • ${routine.daysIntSet.size} gün planlandı", color = SubtitleWhite, fontSize = 11.sp)
        }
        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, "Rutini düzenle", tint = AccentTeal) }
        IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, "Rutini sil", tint = MissedRed) }
    }
}

@Composable
private fun ScheduleCard(routine: Routine, value: String?, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GlassCardBackground).border(1.dp, GlassCardBorderSubtle, RoundedCornerShape(16.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        RoutineIllustration(illustrationId = routine.illustrationId, size = 42.dp); Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(routine.name, color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(value?.replace("|", " – ") ?: "Bu güne eklenmedi", color = if (value == null) MutedWhite else AccentTeal, fontSize = 12.sp, fontWeight = if (value == null) FontWeight.Normal else FontWeight.Bold)
        }
        IconButton(onClick = onEdit) { Icon(if (value == null) Icons.Rounded.Add else Icons.Rounded.Schedule, "Gün saatini ayarla", tint = AccentTeal) }
        if (value != null) IconButton(onClick = onDelete) { Icon(Icons.Rounded.Close, "Bu günden kaldır", tint = MissedRed) }
    }
}
