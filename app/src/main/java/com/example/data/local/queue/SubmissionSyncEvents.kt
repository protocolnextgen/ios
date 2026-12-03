package com.example.data.local.queue

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object SubmissionSyncEvents {
    private val _completedAssignments = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val completedAssignments: SharedFlow<String> = _completedAssignments.asSharedFlow()

    fun emitCompleted(assignmentId: String) {
        _completedAssignments.tryEmit(assignmentId)
    }
}
