package com.nororoutine.batu.ui.screens.phone

import android.content.ContentUris
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nororoutine.batu.audio.DeviceMusicManager
import com.nororoutine.batu.audio.DeviceTrack
import com.nororoutine.batu.data.PersistentFocusManager
import com.nororoutine.batu.model.Routine
import com.nororoutine.batu.notification.FocusTimerNotificationService
import com.nororoutine.batu.ui.illustrations.RoutineIllustration
import com.nororoutine.batu.ui.screens.tablet.RoutineCardTheme
import com.nororoutine.batu.ui.screens.tablet.getRoutineCardTheme
import com.nororoutine.batu.ui.theme.AccentPurple
import com.nororoutine.batu.ui.theme.AccentTeal
import com.nororoutine.batu.ui.theme.DoneGreen
import com.nororoutine.batu.ui.theme.GlassCardBorderSubtle
import com.nororoutine.batu.ui.theme.MutedWhite
import com.nororoutine.batu.ui.theme.PureWhite
import com.nororoutine.batu.ui.theme.SubtitleWhite
import com.nororoutine.batu.viewmodel.RutinUiState
import com.nororoutine.batu.viewmodel.RutinViewModel
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * TELEFON İÇİN SIFIRDAN YENİDEN YAZILAN "BUGÜN" EKRANI
 *
 * GENEL TASARIM:
 * - Karanlık cam efekti (dark glassmorphism)
 * - Arka plan derin gece tonları (#0D0B1E, #13112A)
 * - Kartlar hafif şeffaf, köşeleri yuvarlatılmış (16-20dp)
 *
 * ÜST KISIM:
 * - Tek satırda saat, tarih ve hava durumu bilgisi — sade ve temiz
 * - "Önceki rutin" chip'i kaldırılmıştır
 * - Üstteki hızlı erişim buton çubuğu (Günün Rutinleri, ekran, müzik, Ders, Paylaş) tamamen kaldırılmıştır
 *
 * ORTA KISIM - Rutin Kartları:
 * - Aktif rutin kartı ekranın %65'ini kaplar
 * - Kartın altından bir sonraki rutinin üst kısmı hafifçe görünür ("kaydırabilirsin" hissi verir)
 * - Kartlar hem sola/sağa ok butonlarıyla hem de parmakla yukarı/aşağı/yana kaydırarak geçilebilir
 * - Her rutin kartı kendi renginde gradient arka plana sahip:
 *   * Sabah: turuncu/sarı tonlar
 *   * Gece: mor/lacivert tonlar
 *   * Diğer: kategori / özel renge göre
 * - Kart içeriği:
 *   * Sol kenarda kalın renk şeridi
 *   * Büyük rutin ikonu
 *   * Bold rutin adı
 *   * Küçük saat yazısı
 *   * Süre sayacı (başlat/durdur/sıfırla)
 *   * Alt rutinlerin özet listesi (işaretlenebilir)
 *   * O rutine özel not alanı
 *
 * ALT KISIM:
 * - Tamamla butonu büyük ve tam genişlikte, yeşil
 * - Boş Geç ve Düzenle küçük ikon butonları Tamamla'nın yanında
 * - Müzik şeridi: küçük albüm kapağı + şarkı adı + sanatçı adı + oynat/durdur + ileri/geri butonları
 *   (Ses kontrolü KESİNLİKLE OLMAYACAK)
 */
@Composable
fun PhoneTodayLayout(
    viewModel: RutinViewModel,
    uiState: RutinUiState,
    today: LocalDate,
    nowTime: LocalTime,
    locationText: String,
    focusedIndex: Int,
    onFocusChange: (Int) -> Unit,
    onNavigateToEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val turkishLocale = remember { Locale("tr", "TR") }
    val formattedTime = remember(nowTime) { nowTime.format(DateTimeFormatter.ofPattern("HH:mm")) }
    val formattedDate = remember(today) {
        today.format(DateTimeFormatter.ofPattern("d MMMM EEEE", turkishLocale))
    }
    val routines = remember(uiState.routines, today) {
        uiState.routines
            .filter { it.daysIntSet.contains(today.dayOfWeek.value) }
            .sortedWith(compareBy({ it.timeToMinutes }, { it.orderIndex }))
    }
    val safeIndex = focusedIndex.coerceIn(0, (routines.size - 1).coerceAtLeast(0))
    val currentRoutine = routines.getOrNull(safeIndex)
    val dateKey = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val completedCount = routines.count { uiState.logs["${dateKey}_${it.id}"]?.isDone == true }
    var dragAccumulatorY by remember { mutableFloatStateOf(0f) }
    var dragAccumulatorX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0D0B1E), Color(0xFF13112A), Color(0xFF0A0818))))
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PhoneTopBar(
                formattedTime = formattedTime,
                formattedDate = formattedDate,
                temperature = uiState.weatherInfo.temperature.toInt(),
                weatherCondition = uiState.weatherInfo.condition.label,
                locationText = locationText
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Bugünün ilerlemesi", color = SubtitleWhite, fontSize = 12.sp)
                    Text("$completedCount / ${routines.size} rutin tamamlandı", color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    if (routines.isEmpty()) "Plan yok" else "%${completedCount * 100 / routines.size}",
                    color = AccentTeal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(safeIndex, routines.size) {
                        detectDragGestures(
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumulatorY += dragAmount.y
                                dragAccumulatorX += dragAmount.x
                            },
                            onDragEnd = {
                                val threshold = 55f
                                when {
                                    dragAccumulatorY < -threshold || dragAccumulatorX < -threshold ->
                                        if (safeIndex < routines.lastIndex) onFocusChange(safeIndex + 1)
                                    dragAccumulatorY > threshold || dragAccumulatorX > threshold ->
                                        if (safeIndex > 0) onFocusChange(safeIndex - 1)
                                }
                                dragAccumulatorY = 0f
                                dragAccumulatorX = 0f
                            },
                            onDragCancel = { dragAccumulatorY = 0f; dragAccumulatorX = 0f }
                        )
                    }
            ) {
                if (currentRoutine == null) {
                    PhoneEmptyRoutinesView(onNavigateToEdit = onNavigateToEdit, modifier = Modifier.fillMaxSize())
                } else {
                    val nextRoutine = routines.getOrNull(safeIndex + 1)
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnimatedContent(
                            targetState = safeIndex,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (slideInHorizontally { width -> width * direction } + fadeIn()) togetherWith
                                    (slideOutHorizontally { width -> -width * direction } + fadeOut())
                            },
                            label = "routineSwipeTransition",
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) { animatedIndex ->
                            val animatedRoutine = routines.getOrNull(animatedIndex)
                            if (animatedRoutine != null) {
                                PhoneCompactRoutineCard(
                                    routine = animatedRoutine,
                                    currentIndex = animatedIndex,
                                    totalCount = routines.size,
                                    today = today,
                                    nowTime = nowTime,
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onPreviousClick = { if (animatedIndex > 0) onFocusChange(animatedIndex - 1) },
                                    onNextClick = { if (animatedIndex < routines.lastIndex) onFocusChange(animatedIndex + 1) },
                                    onNavigateToEdit = onNavigateToEdit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        if (nextRoutine != null) {
                            PhonePeekingNextCard(
                                nextRoutine = nextRoutine,
                                nowTime = nowTime,
                                onClick = { onFocusChange(safeIndex + 1) },
                                modifier = Modifier.fillMaxWidth().height(68.dp)
                            )
                        }
                    }
                }
            }

            PhoneMusicStrip(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PhoneCompactRoutineCard(
    routine: Routine,
    currentIndex: Int,
    totalCount: Int,
    today: LocalDate,
    nowTime: LocalTime,
    uiState: RutinUiState,
    viewModel: RutinViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onNavigateToEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val theme = remember(routine) { getRoutineCardTheme(routine) }
    val logKey = "${today.format(DateTimeFormatter.ISO_LOCAL_DATE)}_${routine.id}"
    val currentLog = uiState.logs[logKey]
    val isDone = currentLog?.isDone == true
    val recordedFocusSeconds = currentLog?.focusDurationSeconds ?: 0
    val focusSessionNotes = currentLog?.focusSessionNotes.orEmpty()
    var noteText by remember(routine.id) { mutableStateOf(currentLog?.note.orEmpty()) }
    var isEditingNote by remember(routine.id) { mutableStateOf(false) }
    var isNoteSavedRecently by remember(routine.id) { mutableStateOf(false) }
    LaunchedEffect(routine.id, currentLog?.note) {
        if (!isEditingNote) noteText = currentLog?.note.orEmpty()
    }
    LaunchedEffect(isNoteSavedRecently) {
        if (isNoteSavedRecently) {
            delay(2200L)
            isNoteSavedRecently = false
        }
    }
    var isTimerRunning by remember(routine.id) { mutableStateOf(PersistentFocusManager.isRunning(context, routine.id)) }
    var timerSeconds by remember(routine.id) { mutableIntStateOf(PersistentFocusManager.getElapsedSeconds(context, routine.id)) }
    var showFocusHistory by remember(routine.id) { mutableStateOf(false) }
    var showManualDurationDialog by remember(routine.id) { mutableStateOf(false) }
    var focusSessionToDelete by remember(routine.id) { mutableStateOf<Int?>(null) }
    var manualMinutesText by remember(routine.id) { mutableStateOf("") }
    var manualSessionNote by remember(routine.id) { mutableStateOf("") }

    fun saveDetailedNote() {
        val trimmedNote = noteText.trim()
        viewModel.updateRoutineNote(routine.id, today, trimmedNote)
        noteText = trimmedNote
        isEditingNote = false
        isNoteSavedRecently = true
    }

    LaunchedEffect(routine.id, isTimerRunning) {
        if (isTimerRunning) {
            FocusTimerNotificationService.start(context, routine.id, routine.name)
        }
        if (isTimerRunning) {
            while (PersistentFocusManager.isRunning(context, routine.id)) {
                timerSeconds = PersistentFocusManager.getElapsedSeconds(context, routine.id)
                delay(1000L)
            }
            isTimerRunning = false
        } else {
            timerSeconds = PersistentFocusManager.getElapsedSeconds(context, routine.id)
        }
    }

    val start = runCatching { LocalTime.parse(routine.startTime) }.getOrDefault(LocalTime.of(8, 0))
    val end = if (routine.isRange && !routine.endTime.isNullOrBlank()) {
        runCatching { LocalTime.parse(routine.endTime) }.getOrDefault(start.plusHours(1))
    } else start.plusHours(1)
    val active = !isDone && !nowTime.isBefore(start) && !nowTime.isAfter(end)
    val status = when {
        isDone -> "TAMAMLANDI"
        active -> "ŞU ANDA DEVAM EDİYOR"
        nowTime.isBefore(start) -> "SIRADAKİ RUTİN"
        else -> "BEKLEYEN RUTİN"
    }
    val statusColor = if (isDone) DoneGreen else if (active) theme.accentColor else SubtitleWhite
    val hours = timerSeconds / 3600
    val minutes = (timerSeconds % 3600) / 60
    val seconds = timerSeconds % 60

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(theme.gradientBrush)
            .border(1.5.dp, theme.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                RoutineIllustration(illustrationId = routine.illustrationId, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(routine.name, color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(routine.time, color = theme.accentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPreviousClick, enabled = currentIndex > 0, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Önceki rutin", tint = if (currentIndex > 0) PureWhite else Color(0x44FFFFFF))
                }
                Text("${currentIndex + 1}/$totalCount", color = SubtitleWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onNextClick, enabled = currentIndex < totalCount - 1, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Sonraki rutin", tint = if (currentIndex < totalCount - 1) PureWhite else Color(0x44FFFFFF))
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x660D0B1E)).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Odak süresi", color = SubtitleWhite, fontSize = 11.sp)
            Text("%02d:%02d:%02d".format(hours, minutes, seconds), color = theme.accentColor, fontSize = 30.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        if (isTimerRunning) {
                            PersistentFocusManager.pause(context, routine.id)
                            FocusTimerNotificationService.pause(context)
                            val elapsed = PersistentFocusManager.getElapsedSeconds(context, routine.id)
                            if (elapsed > 0) viewModel.saveFocusSession(routine.id, elapsed, false, "", today)
                            isTimerRunning = false
                        } else {
                            PersistentFocusManager.startOrResume(context, routine.id, false, 1500)
                            FocusTimerNotificationService.start(context, routine.id, routine.name)
                            isTimerRunning = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isTimerRunning) Color(0xFFB91C1C) else theme.primaryColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(42.dp)
                ) {
                    Icon(if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isTimerRunning) "Durdur ve kaydet" else "Başlat", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                IconButton(
                    onClick = {
                        PersistentFocusManager.reset(context, routine.id)
                        FocusTimerNotificationService.stop(context)
                        isTimerRunning = false
                        timerSeconds = 0
                    },
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x22FFFFFF))
                ) {
                    Icon(Icons.Rounded.Refresh, "Aktif süreyi sıfırla", tint = SubtitleWhite)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (!isDone) {
                        val elapsed = if (isTimerRunning) {
                            PersistentFocusManager.pause(context, routine.id)
                            FocusTimerNotificationService.pause(context)
                            isTimerRunning = false
                            PersistentFocusManager.getElapsedSeconds(context, routine.id)
                        } else {
                            PersistentFocusManager.getElapsedSeconds(context, routine.id)
                        }
                        viewModel.saveFocusSession(routine.id, elapsed.coerceAtLeast(1), true, "", today)
                    }
                },
                enabled = !isDone,
                colors = ButtonDefaults.buttonColors(containerColor = DoneGreen, disabledContainerColor = Color(0x6634D399)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp)
            ) {
                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(if (isDone) "Tamamlandı" else "Tamamla", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Button(
                onClick = { viewModel.markRoutineEmpty(routine.id, today); onNextClick() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x553F2940)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Icon(Icons.Rounded.Close, "Atla", tint = Color(0xFFF87171))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Atla", color = Color(0xFFFCA5A5), fontSize = 13.sp)
            }
            IconButton(onClick = onNavigateToEdit, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x22FFFFFF))) {
                Icon(Icons.Rounded.Edit, "Düzenle", tint = PureWhite)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { showFocusHistory = !showFocusHistory }.padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Odak özeti", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formatFocusDuration(recordedFocusSeconds), color = theme.accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(if (showFocusHistory) "  Gizle" else "  Ayrıntılar", color = SubtitleWhite, fontSize = 10.sp)
                }
            }
            if (showFocusHistory) {
                if (focusSessionNotes.isEmpty()) {
                    Text("Henüz kaydedilmiş bir odak oturumu yok.", color = MutedWhite, fontSize = 11.sp)
                } else {
                    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(Color(0x220D0B1E)).padding(9.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val firstVisibleIndex = (focusSessionNotes.size - 6).coerceAtLeast(0)
                        focusSessionNotes.takeLast(6).forEachIndexed { visibleIndex, session ->
                            val actualIndex = firstVisibleIndex + visibleIndex
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    session.replace("|", "  •  "),
                                    color = SubtitleWhite,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { focusSessionToDelete = actualIndex },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, "Bu odak kaydını sil", tint = Color(0xFFF87171), modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
                TextButton(onClick = { showManualDurationDialog = true }) {
                    Text("+ Elle süre ekle", color = theme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = theme.accentColor, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ayrıntılı not", color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (isNoteSavedRecently) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kaydedildi", color = DoneGreen, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (routine.subtasks.isNotEmpty()) {
                    Text("${routine.subtasks.size} alt rutin", color = SubtitleWhite, fontSize = 11.sp)
                }
            }

            if (isEditingNote) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { saveDetailedNote() }),
                    placeholder = { Text("Bu rutinle ilgili ayrıntıları yazın...", color = SubtitleWhite, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().height(92.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = theme.accentColor,
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = theme.accentColor
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Vazgeç",
                        color = SubtitleWhite,
                        fontSize = 11.sp,
                        modifier = Modifier.clip(RoundedCornerShape(7.dp)).clickable {
                            noteText = currentLog?.note.orEmpty()
                            isEditingNote = false
                        }.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                    Button(
                        onClick = {
                            saveDetailedNote()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DoneGreen),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kaydet", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x330D0B1E))
                        .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                        .clickable { isEditingNote = true }
                        .padding(horizontal = 11.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = if (noteText.isBlank()) "Bu rutin için ayrıntılı not eklemek üzere dokunun..." else noteText,
                        color = if (noteText.isBlank()) MutedWhite else PureWhite,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showManualDurationDialog) {
        AlertDialog(
            onDismissRequest = { showManualDurationDialog = false },
            title = { Text("Elle odak süresi ekle", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = manualMinutesText,
                        onValueChange = { manualMinutesText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Süre (dakika)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = manualSessionNote,
                        onValueChange = { manualSessionNote = it },
                        label = { Text("Açıklama (isteğe bağlı)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minutes = manualMinutesText.toIntOrNull() ?: 0
                    if (minutes > 0) {
                        viewModel.saveFocusSession(routine.id, minutes * 60, false, manualSessionNote.trim(), today)
                        manualMinutesText = ""
                        manualSessionNote = ""
                        showManualDurationDialog = false
                        showFocusHistory = true
                    }
                }) { Text("Kaydet", color = theme.accentColor, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showManualDurationDialog = false }) { Text("Vazgeç") }
            }
        )
    }

    focusSessionToDelete?.let { sessionIndex ->
        AlertDialog(
            onDismissRequest = { focusSessionToDelete = null },
            title = { Text("Odak kaydını sil", fontWeight = FontWeight.Bold) },
            text = { Text("Bu süre toplam odak süresinden çıkarılacak. Devam edilsin mi?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeFocusSession(routine.id, sessionIndex, today)
                    focusSessionToDelete = null
                }) {
                    Text("Sil", color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { focusSessionToDelete = null }) { Text("Vazgeç") }
            }
        )
    }

}


private fun formatFocusDuration(totalSeconds: Int): String {
    if (totalSeconds <= 0) return "0 dk"
    val totalMinutes = totalSeconds / 60
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}s ${minutes}dk"
        hours > 0 -> "${hours}s"
        else -> "${minutes}dk"
    }
}

/**
 * ÜST KISIM: Tek satırda saat, tarih ve hava durumu bilgisi — sade ve temiz.
 */
@Composable
private fun PhoneTopBar(
    formattedTime: String,
    formattedDate: String,
    temperature: Int,
    weatherCondition: String,
    locationText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xD913112A))
            .border(1.dp, Color(0x2AFFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Saat ve Tarih
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = AccentTeal,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formattedTime,
                    color = PureWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "•",
                    color = MutedWhite,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formattedDate,
                    color = SubtitleWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Hava Durumu (Sade & Temiz)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Thermostat,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$temperature°C",
                    color = PureWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = weatherCondition,
                    color = SubtitleWhite,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * ORTA KISIM: Aktif Rutin Kartı
 * - Sol kenarda kalın renk şeridi
 * - Büyük rutin ikonu
 * - Bold rutin adı
 * - Küçük saat yazısı
 * - Süre sayacı
 * - Alt rutinlerin özet listesi (işaretlenebilir)
 * - O rutine özel not alanı
 * - Sağ/sol ok butonlarıyla geçiş kontrolü
 */
@Composable
private fun PhoneActiveRoutineCard(
    routine: Routine,
    currentIndex: Int,
    totalCount: Int,
    today: LocalDate,
    uiState: RutinUiState,
    viewModel: RutinViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val theme = remember(routine) { getRoutineCardTheme(routine) }
    val todayDateKey = "${today.format(DateTimeFormatter.ISO_LOCAL_DATE)}_${routine.id}"
    val currentLog = uiState.logs[todayDateKey]
    val isDone = currentLog?.isDone == true

    // Persistent Focus Manager Timer State (Başlatılınca arka planda ve geçişlerde durmaz)
    var isTimerRunning by remember(routine.id) {
        mutableStateOf(PersistentFocusManager.isRunning(context, routine.id))
    }
    var timerSeconds by remember(routine.id) {
        mutableIntStateOf(PersistentFocusManager.getElapsedSeconds(context, routine.id))
    }

    LaunchedEffect(routine.id) {
        isTimerRunning = PersistentFocusManager.isRunning(context, routine.id)
        timerSeconds = PersistentFocusManager.getElapsedSeconds(context, routine.id)
    }

    LaunchedEffect(routine.id, isTimerRunning) {
        if (isTimerRunning) {
            FocusTimerNotificationService.start(context, routine.id, routine.name)
            while (true) {
                delay(1000L)
                timerSeconds = PersistentFocusManager.getElapsedSeconds(context, routine.id)
                if (!PersistentFocusManager.isRunning(context, routine.id)) {
                    isTimerRunning = false
                    break
                }
            }
        } else {
            timerSeconds = PersistentFocusManager.getElapsedSeconds(context, routine.id)
        }
    }

    // Rutine Özel Not Alanı (Tuş basımlarında donma/karışma yapmaz, kalıcı olarak saklanır)
    val savedDbNote = currentLog?.note.orEmpty()
    var noteText by remember(routine.id) { mutableStateOf(savedDbNote) }
    var isEditingNote by remember(routine.id) { mutableStateOf(false) }
    var isSavedRecently by remember(routine.id) { mutableStateOf(false) }

    LaunchedEffect(routine.id, savedDbNote) {
        if (!isEditingNote) {
            noteText = savedDbNote
        }
    }

    LaunchedEffect(isSavedRecently) {
        if (isSavedRecently) {
            delay(2500L)
            isSavedRecently = false
        }
    }

    // Rutin değiştiğinde veya ekrandan çıkıldığında otomatik arka plan güvenli kaydı
    DisposableEffect(routine.id) {
        onDispose {
            if (noteText != savedDbNote) {
                viewModel.updateRoutineNote(routine.id, today, noteText)
            }
        }
    }

    // Alt Rutin Ekleme
    var newSubtaskText by remember(routine.id) { mutableStateOf("") }
    var showAddSubtaskInput by remember(routine.id) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xE613112A))
            .background(theme.gradientBrush)
            .border(
                1.5.dp,
                theme.primaryColor.copy(alpha = 0.5f),
                RoundedCornerShape(20.dp)
            )
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Sol kenarda kalın renk şeridi
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(theme.stripeColor, shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
            )

            // Kart İçeriği (İç kaydırma ile tüm detaylar kompakt ve net)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. ÜST SATIR: İKON + BOLD AD + SAAT + OK BUTONLARI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Büyük Rutin İkonu
                        RoutineIllustration(
                            illustrationId = routine.illustrationId,
                            size = 46.dp
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = routine.name,
                                color = PureWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = routine.startTime.ifEmpty { routine.time },
                                    color = theme.accentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (routine.durationMinutes > 0) {
                                    Text(
                                        text = " • ${routine.durationMinutes} dk",
                                        color = SubtitleWhite,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Sola/Sağa Ok Butonları ve Sayaç Göstergesi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = onPreviousClick,
                            enabled = currentIndex > 0,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Önceki Rutin",
                                tint = if (currentIndex > 0) PureWhite else Color(0x33FFFFFF),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = "${currentIndex + 1}/$totalCount",
                            color = SubtitleWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = onNextClick,
                            enabled = currentIndex < totalCount - 1,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Sonraki Rutin",
                                tint = if (currentIndex < totalCount - 1) PureWhite else Color(0x33FFFFFF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 2. DİJİTAL SÜRE SAYACI
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x660D0B1E))
                        .border(1.dp, theme.accentColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = theme.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))

                            val hours = timerSeconds / 3600
                            val mins = (timerSeconds % 3600) / 60
                            val secs = timerSeconds % 60
                            Text(
                                text = "%02d:%02d:%02d".format(hours, mins, secs),
                                color = theme.accentColor,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Başlat / Durdur
                            Button(
                                onClick = {
                                    if (isTimerRunning) {
                                        PersistentFocusManager.pause(context, routine.id)
                                        FocusTimerNotificationService.pause(context)
                                        val elapsed = PersistentFocusManager.getElapsedSeconds(context, routine.id)
                                        if (elapsed > 0) {
                                            viewModel.saveFocusSession(routine.id, elapsed, false, "", today)
                                        }
                                        isTimerRunning = false
                                    } else {
                                        PersistentFocusManager.startOrResume(
                                            context = context,
                                            routineId = routine.id,
                                            isCountdown = false,
                                            targetSeconds = 1500
                                        )
                                        FocusTimerNotificationService.start(context, routine.id, routine.name)
                                        isTimerRunning = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTimerRunning) Color(0xFFEF4444) else theme.primaryColor
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(
                                    imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isTimerRunning) "Durdur" else "Başlat",
                                    color = PureWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Sıfırla
                            IconButton(
                                onClick = {
                                 PersistentFocusManager.reset(context, routine.id)
                                 FocusTimerNotificationService.stop(context)
                                 isTimerRunning = false
                                 timerSeconds = 0
                            },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x22FFFFFF))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Sıfırla",
                                    tint = SubtitleWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // 3. ALT RUTİNLERİN ÖZET LİSTESİ (İŞARETLENEBİLİR & SİLİNEBİLİR)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Alt Rutinler (${routine.subtasks.size})",
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (showAddSubtaskInput) "Gizle" else "+ Ekle",
                            color = theme.accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showAddSubtaskInput = !showAddSubtaskInput }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Alt Rutin Ekleme Satırı (Yarım görünme sorunu tamamen giderilmiş ve ferah)
                    if (showAddSubtaskInput) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x550D0B1E))
                                .border(1.dp, theme.accentColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            androidx.compose.foundation.text.BasicTextField(
                                value = newSubtaskText,
                                onValueChange = { newSubtaskText = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = PureWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (newSubtaskText.isNotBlank()) {
                                            viewModel.addSubtask(routine.id, newSubtaskText)
                                            newSubtaskText = ""
                                            showAddSubtaskInput = false
                                        }
                                    }
                                ),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(theme.accentColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp),
                                decorationBox = { innerTextField ->
                                    if (newSubtaskText.isEmpty()) {
                                        Text(
                                            text = "Yeni alt rutin yazın...",
                                            color = SubtitleWhite,
                                            fontSize = 12.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )

                            IconButton(
                                onClick = {
                                    if (newSubtaskText.isNotBlank()) {
                                        viewModel.addSubtask(routine.id, newSubtaskText)
                                        newSubtaskText = ""
                                        showAddSubtaskInput = false
                                    }
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.primaryColor)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Kaydet",
                                    tint = PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (routine.subtasks.isEmpty()) {
                        Text(
                            text = "Henüz alt rutin eklenmedi. '+ Ekle' ile ekleyebilirsiniz.",
                            color = MutedWhite,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    } else {
                        routine.subtasks.forEachIndexed { index, subtask ->
                            val isSubtaskDone = currentLog?.completedSubtasks?.contains(subtask) == true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSubtaskDone) Color(0x1A10B981) else Color(0x1AFFFFFF))
                                    .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.toggleSubtaskDone(routine.id, subtask, today)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSubtaskDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isSubtaskDone) DoneGreen else SubtitleWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = subtask,
                                        color = if (isSubtaskDone) MutedWhite else PureWhite,
                                        fontSize = 12.sp,
                                        textDecoration = if (isSubtaskDone) TextDecoration.LineThrough else null,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Alt Rutini Silme Butonu
                                IconButton(
                                    onClick = {
                                        viewModel.removeSubtask(routine.id, index)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Alt Rutini Sil",
                                        tint = Color(0xFFF87171).copy(alpha = 0.85f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. O RUTİNE ÖZEL NOT ALANI (KAYDET & DÜZENLE BUTONLARIYLA KALICI VE KESİNTİSİZ)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = theme.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Rutin Notu",
                                color = PureWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isSavedRecently) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "✓ Kaydedildi",
                                    color = DoneGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Düzenle veya Kaydet / Vazgeç Butonları
                        if (isEditingNote) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Vazgeç",
                                    color = SubtitleWhite,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            noteText = savedDbNote
                                            isEditingNote = false
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                                Button(
                                    onClick = {
                                        viewModel.updateRoutineNote(routine.id, today, noteText)
                                        isEditingNote = false
                                        isSavedRecently = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DoneGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Kaydet",
                                        tint = PureWhite,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Kaydet",
                                        color = PureWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x22FFFFFF))
                                    .clickable { isEditingNote = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Düzenle",
                                    tint = theme.accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (noteText.isBlank()) "+ Not Ekle" else "Düzenle",
                                    color = theme.accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (isEditingNote) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        viewModel.updateRoutineNote(routine.id, today, noteText.trim())
                                        noteText = noteText.trim()
                                        isEditingNote = false
                                        isSavedRecently = true
                                    }
                                ),
                                placeholder = {
                                    Text(
                                        text = "Bu rutine dair notunuzu buraya yazın...",
                                        color = SubtitleWhite,
                                        fontSize = 11.sp
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = theme.accentColor,
                                    unfocusedBorderColor = Color(0x44FFFFFF),
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                    cursorColor = theme.accentColor
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )

                            Button(
                                onClick = {
                                    viewModel.updateRoutineNote(routine.id, today, noteText)
                                    isEditingNote = false
                                    isSavedRecently = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DoneGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Notu Kaydet",
                                    color = PureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x330D0B1E))
                                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { isEditingNote = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            if (noteText.isNotBlank()) {
                                Text(
                                    text = noteText,
                                    color = PureWhite,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            } else {
                                Text(
                                    text = "Henüz bir not yazılmadı. Not eklemek veya düzenlemek için dokunun.",
                                    color = MutedWhite,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * PEEKING NEXT CARD:
 * Kartın altından bir sonraki rutinin üst kısmı hafifçe görünür,
 * kullanıcıya "kaydırabilirsin" hissi verir.
 */
@Composable
private fun PhonePeekingNextCard(
    nextRoutine: Routine,
    nowTime: LocalTime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = remember(nextRoutine) { getRoutineCardTheme(nextRoutine) }
    val timeRemaining = remember(nextRoutine.startTime, nowTime) {
        val nextStart = runCatching { LocalTime.parse(nextRoutine.startTime) }.getOrNull()
        if (nextStart == null) "--:--:--" else {
            val seconds = Duration.between(nowTime, nextStart).seconds.coerceAtLeast(0)
            val hours = seconds / 3600
            val minutes = (seconds % 3600) / 60
            val remainingSeconds = seconds % 60
            "%02d:%02d:%02d".format(hours, minutes, remainingSeconds)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xD915122F))
            .background(theme.gradientBrush)
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sol renk şeridi
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(theme.stripeColor, shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoutineIllustration(
                        illustrationId = nextRoutine.illustrationId,
                        size = 30.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Sonraki: ${nextRoutine.name}",
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${nextRoutine.startTime.ifEmpty { nextRoutine.time }} • $timeRemaining kaldı",
                            color = SubtitleWhite,
                            fontSize = 10.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Sonraki",
                    tint = theme.accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * MÜZİK ŞERİDİ:
 * Küçük albüm kapağı + şarkı adı + sanatçı adı + oynat/durdur + ileri/geri butonları
 * Ses kontrolü KESİNLİKLE OLMAYACAK.
 */
@Composable
private fun PhoneMusicStrip(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tracks by DeviceMusicManager.tracks.collectAsState()
    val trackIndex by DeviceMusicManager.currentTrackIndex.collectAsState()
    val isPlaying by DeviceMusicManager.isPlaying.collectAsState()
    val currentPositionMs by DeviceMusicManager.currentPositionMs.collectAsState()
    var isExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        DeviceMusicManager.refreshDeviceTracks(context)
    }

    val liveSpotifyTrack by DeviceMusicManager.liveSpotifyTrack.collectAsState()

    val currentTrack: DeviceTrack? = liveSpotifyTrack ?: remember(tracks, trackIndex) {
        DeviceMusicManager.getCurrentTrack()
    }

    val coverModel: Any? = remember(currentTrack) {
        if (!currentTrack?.coverUrl.isNullOrEmpty()) {
            currentTrack?.coverUrl
        } else if (currentTrack != null && currentTrack.albumId > 0) {
            ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), currentTrack.albumId)
        } else {
            null
        }
    }

    val durationMs = currentTrack?.durationMs ?: 0L
    val timeFormatted = remember(currentPositionMs, durationMs) {
        if (durationMs > 0) {
            "${DeviceMusicManager.formatTime(currentPositionMs)} / ${DeviceMusicManager.formatTime(durationMs)}"
        } else {
            DeviceMusicManager.formatTime(currentPositionMs)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xD913112A))
            .border(1.dp, GlassCardBorderSubtle, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Küçük Albüm Kapağı + Şarkı Adı + Sanatçı + Dakika (Asla dış uygulama açmaz, saf arka plan kontrolü)
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Küçük Albüm Kapağı (Spotify veya Cihaz Medyası)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x331DB954)),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverModel != null) {
                        AsyncImage(
                            model = coverModel,
                            contentDescription = "Albüm Kapağı",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color(0xFF1DB954),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f).clickable { isExpanded = !isExpanded }) {
                    Text(
                        text = currentTrack?.title ?: if (isPlaying) "Arka Plan Medyası" else "Müzik / Odak Sesi",
                        color = PureWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) Color(0xFF1DB954) else SubtitleWhite)
                        )
                        Text(
                            text = currentTrack?.artist ?: "Cihaz Medyası",
                            color = SubtitleWhite,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "• $timeFormatted",
                            color = Color(0xFF1DB954),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Oynatma Kontrolleri (Geri, Oynat/Durdur, İleri) — Arka planda donanım medya tuşları ile kontrol eder
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { DeviceMusicManager.prevTrack(context) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Önceki Şarkı",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { DeviceMusicManager.togglePlayPause(context) },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AccentPurple)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Durdur" else "Oynat",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { DeviceMusicManager.nextTrack(context) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Sonraki Şarkı",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = { isExpanded = !isExpanded }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Müzik panelini küçült" else "Müzik panelini genişlet",
                        tint = AccentTeal,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0x221DB954)).padding(9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(currentTrack?.title ?: "Aktif cihaz müziği yok", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(currentTrack?.artist ?: "Cihaz müzik uygulaması", color = SubtitleWhite, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(timeFormatted, color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (tracks.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0x220D0B1E)).padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("Cihazdaki parçalar", color = SubtitleWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            tracks.take(6).forEachIndexed { index, track ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(7.dp)).clickable { DeviceMusicManager.playTrack(context, index) }.padding(horizontal = 7.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.title, color = if (index == trackIndex) PureWhite else SubtitleWhite, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(track.artist, color = MutedWhite, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(DeviceMusicManager.formatTime(track.durationMs), color = MutedWhite, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                    TextButton(onClick = { DeviceMusicManager.openMusicApp(context) }) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cihaz müzik uygulamasını aç", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

}

/**
 * Boş Rutin Ekranı
 */
@Composable
private fun PhoneEmptyRoutinesView(
    onNavigateToEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xD913112A))
            .border(1.dp, GlassCardBorderSubtle, RoundedCornerShape(20.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Bugün için kayıtlı rutin bulunmuyor",
                color = PureWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Gününüzü planlamak için yeni bir rutin oluşturun.",
                color = SubtitleWhite,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNavigateToEdit,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Rutin Ekle",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
