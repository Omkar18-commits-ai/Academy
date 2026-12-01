package com.academy.manager.ui.screens.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academy.manager.data.entity.AttendanceMark
import com.academy.manager.data.entity.Student
import com.academy.manager.di.AppContainer
import com.academy.manager.session.Session
import com.academy.manager.util.DateUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Tapping a student's attendance chip cycles Present -> Late -> Absent -> Present. A
 *  student who has never been tapped for the selected day stays "unmarked" (shown as a grey
 *  "--"), which is intentionally a distinct state from an explicit Absent mark. */
private val CYCLE: List<AttendanceMark> = listOf(AttendanceMark.PRESENT, AttendanceMark.LATE, AttendanceMark.ABSENT)

class AttendanceViewModel(private val container: AppContainer) : ViewModel() {

    private val _selectedDate = MutableStateFlow(DateUtil.today())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    private val _selectedBatch = MutableStateFlow<String?>(null)
    val selectedBatch: StateFlow<String?> = _selectedBatch.asStateFlow()

    val batches: StateFlow<List<String>> = container.studentRepository.observeBatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentsInBatch: StateFlow<List<Student>> = combine(container.studentRepository.observeAll(), _selectedBatch) { all, batch ->
        if (batch == null) emptyList() else all.filter { it.batch == batch }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marksForDate: StateFlow<Map<Long, AttendanceMark>> = combine(_selectedBatch, _selectedDate) { batch, date -> batch to date }
        .flatMapLatest { (batch, date) ->
            if (batch == null) {
                flowOf(emptyMap())
            } else {
                container.attendanceRepository.observeForBatchAndDate(batch, date)
                    .map { records -> records.associate { it.studentId to it.mark } }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun selectBatch(batch: String) { _selectedBatch.value = batch }
    fun selectDate(epochDay: Long) { _selectedDate.value = epochDay }

    fun cycleMark(studentId: Long, currentMark: AttendanceMark?, session: Session?) {
        val batch = _selectedBatch.value ?: return
        if (session == null) return
        val next = if (currentMark == null) {
            CYCLE.first()
        } else {
            CYCLE[(CYCLE.indexOf(currentMark) + 1) % CYCLE.size]
        }
        viewModelScope.launch {
            container.attendanceRepository.setMark(
                studentId, batch, _selectedDate.value, next,
                isEdit = currentMark != null, userId = session.userId, role = session.role
            )
        }
    }
}
