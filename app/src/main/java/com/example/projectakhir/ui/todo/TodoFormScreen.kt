/*
 * File    : TodoFormScreen.kt
 * Package : com.example.projectakhir.ui.todo
 * Fungsi  : Form tambah tugas (todoId = null) atau update tugas (todoId ada).
 * Isi     : Judul (wajib, maks. 100, tanpa simbol; peringatan langsung saat
 *           mengetik), deskripsi (opsional), mata kuliah (opsional, REQ-TODO-1),
 *           pilihan tenggat (kalender lalu jam; tanggal lewat tidak bisa dipilih, waktu lewat ditolak), pesan error,
 *           tombol "Tambah" (form baru) atau "Update" (ubah tugas).
 */
package com.example.projectakhir.ui.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projectakhir.util.TimeFormat
import com.example.projectakhir.util.Validators
import java.util.Calendar
import java.util.TimeZone

// Tanggal hari ini (lokal) dalam bentuk tengah malam UTC, sesuai format DatePicker
private fun todayUtcMidnight(): Long {
    val local = Calendar.getInstance()
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

// Gabungkan tanggal dari DatePicker (UTC) dengan jam pilihan (lokal)
private fun combine(dateUtc: Long, hour: Int, minute: Int): Long {
    val d = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = dateUtc }
    return Calendar.getInstance().apply {
        clear()
        set(d.get(Calendar.YEAR), d.get(Calendar.MONTH), d.get(Calendar.DAY_OF_MONTH), hour, minute)
    }.timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoFormScreen(
    todoId: Int? = null,
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: TodoViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val isEdit = todoId != null
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dueMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var channelId by rememberSaveable { mutableStateOf<Int?>(null) }
    var courseMenu by remember { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(!isEdit) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var pickedDate by remember { mutableStateOf<Long?>(null) }

    // Mode update: ambil data lama
    LaunchedEffect(todoId) {
        vm.resetForm()
        vm.loadChannels()
        if (todoId != null) vm.loadForEdit(todoId)
    }
    LaunchedEffect(state.editing) {
        val e = state.editing
        if (!loaded && e != null && e.id == todoId) {
            title = e.title
            description = e.description
            dueMillis = e.dueMillis
            channelId = e.channelId
            loaded = true
        }
    }
    // Setelah tersimpan, kembali
    LaunchedEffect(state.saved) {
        if (state.saved) {
            vm.resetForm()
            onDone()
        }
    }

    // Peringatan langsung jika tenggat yang dipilih sudah lewat (kecuali tenggat lama tidak diubah)
    val dueWarning = dueMillis?.let { d ->
        if (isEdit && d == state.editing?.dueMillis) null else Validators.dueError(d)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Update Tugas" else "Tambah Tugas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Judul: peringatan langsung jika berisi simbol
            val titleError = if (title.isEmpty()) null else Validators.todoTitleError(title)
            OutlinedTextField(
                value = title,
                onValueChange = {
                    if (it.length <= Validators.MAX_TODO_TITLE) title = it
                    if (state.formError != null) vm.resetForm()
                },
                enabled = loaded,
                label = { Text("Judul tugas *") },
                isError = titleError != null,
                supportingText = {
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            titleError ?: "Huruf, angka, spasi, dan . , - ( )",
                            modifier = Modifier.weight(1f)
                        )
                        Text("${title.length}/${Validators.MAX_TODO_TITLE}")
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                enabled = loaded,
                label = { Text("Deskripsi (opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Mata kuliah (opsional): channel yang diikuti
            val course = state.channels.find { it.id == channelId }?.let { "${it.courseCode} • ${it.name}" }
                ?: state.editing?.course?.takeIf { channelId != null }
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { courseMenu = true },
                    enabled = loaded,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.School, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(course ?: "Pilih mata kuliah (opsional)")
                }
                DropdownMenu(expanded = courseMenu, onDismissRequest = { courseMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Tanpa mata kuliah") },
                        onClick = { channelId = null; courseMenu = false }
                    )
                    state.channels.forEach { ch ->
                        DropdownMenuItem(
                            text = { Text("${ch.courseCode} • ${ch.name}") },
                            onClick = { channelId = ch.id; courseMenu = false }
                        )
                    }
                }
            }

            // Pilih tenggat: kalender lalu jam
            OutlinedButton(
                onClick = { showDate = true },
                enabled = loaded,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Event, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(dueMillis?.let { "Tenggat: ${TimeFormat.due(it)}" } ?: "Pilih tanggal dan jam tenggat *")
            }
            dueWarning?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { vm.save(todoId, title, description, dueMillis, channelId) },
                enabled = loaded && !state.saving && titleError == null,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (isEdit) "Update" else "Tambah")
            }
        }
    }

    // ----- Dialog kalender: tanggal yang sudah lewat tidak bisa dipilih -----
    if (showDate) {
        val today = remember { todayUtcMidnight() }
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = today,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= today
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickedDate = dateState.selectedDateMillis
                    showDate = false
                    if (pickedDate != null) showTime = true
                }) { Text("Lanjut") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Batal") } }
        ) {
            DatePicker(state = dateState)
        }
    }

    // ----- Dialog jam -----
    if (showTime) {
        val timeState = rememberTimePickerState(initialHour = 23, initialMinute = 59, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text("Pilih jam tenggat") },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timeState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pickedDate?.let { dueMillis = combine(it, timeState.hour, timeState.minute) }
                    showTime = false
                    if (state.formError != null) vm.resetForm()
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Batal") } }
        )
    }
}
// ===== AKHIR FILE =====