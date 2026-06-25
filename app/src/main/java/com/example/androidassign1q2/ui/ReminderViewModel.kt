package com.example.androidassign1q2.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidassign1q2.AndroidAlarmScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class ReminderUiState(
    val title: String = "",
    val titleError: String? = null,
    val message: String = "",
    val messageError: String? = null,
    val notes: String = "",
    val dateText: String = "",
    val dateError: String? = null,
    val timeText: String = "",
    val timeError: String? = null
)

sealed interface ReminderUiEvent {
    data class ShowSnackbar(val message: String) : ReminderUiEvent
    object Success : ReminderUiEvent
}

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val alarmScheduler = AndroidAlarmScheduler(application)

    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<ReminderUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var calendar = Calendar.getInstance()
    private var isDateSet = false
    private var isTimeSet = false

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, titleError = null) }
    }

    fun onMessageChange(newMessage: String) {
        _uiState.update { it.copy(message = newMessage, messageError = null) }
    }

    fun onNotesChange(newNotes: String) {
        _uiState.update { it.copy(notes = newNotes) }
    }

    fun onDateSelected(year: Int, month: Int, dayOfMonth: Int, displayString: String) {
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
        isDateSet = true
        _uiState.update { it.copy(dateText = displayString, dateError = null) }
    }

    fun onTimeSelected(hourOfDay: Int, minute: Int, displayString: String) {
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        isTimeSet = true
        _uiState.update { it.copy(timeText = displayString, timeError = null) }
    }

    fun scheduleReminder() {
        val currentState = _uiState.value
        var hasError = false

        val titleErr = if (currentState.title.isBlank()) {
            hasError = true
            "Title is required"
        } else null

        val messageErr = if (currentState.message.isBlank()) {
            hasError = true
            "Message is required"
        } else null

        val dateErr = if (!isDateSet || currentState.dateText.isBlank()) {
            hasError = true
            "Date is required"
        } else null

        val timeErr = if (!isTimeSet || currentState.timeText.isBlank()) {
            hasError = true
            "Time is required"
        } else null

        if (hasError) {
            _uiState.update {
                it.copy(
                    titleError = titleErr,
                    messageError = messageErr,
                    dateError = dateErr,
                    timeError = timeErr
                )
            }
            viewModelScope.launch {
                _uiEvent.emit(ReminderUiEvent.ShowSnackbar("Please complete all required fields."))
            }
            return
        }

        val timeInMillis = calendar.timeInMillis
        val currentTime = System.currentTimeMillis()

        if (timeInMillis <= currentTime) {
            _uiState.update {
                it.copy(
                    timeError = "Time must be in the future",
                    dateError = "Date/Time must be in the future"
                )
            }
            viewModelScope.launch {
                _uiEvent.emit(ReminderUiEvent.ShowSnackbar("Reminder time must be in the future."))
            }
            return
        }

        // Schedule alarm
        alarmScheduler.schedule(
            timeInMillis = timeInMillis,
            title = currentState.title,
            message = currentState.message,
            notes = currentState.notes.ifBlank { null },
            dateText = currentState.dateText,
            timeText = currentState.timeText
        )

        viewModelScope.launch {
            _uiEvent.emit(ReminderUiEvent.ShowSnackbar("Reminder scheduled successfully!"))
            _uiEvent.emit(ReminderUiEvent.Success)
        }

        // Reset UI State after successful scheduling
        resetState()
    }

    private fun resetState() {
        _uiState.value = ReminderUiState()
        calendar = Calendar.getInstance()
        isDateSet = false
        isTimeSet = false
    }
}
