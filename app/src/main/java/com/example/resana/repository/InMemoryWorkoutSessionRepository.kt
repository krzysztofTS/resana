package com.example.resana.repository

import com.example.resana.model.ExerciseLog
import com.example.resana.model.SetLog
import com.example.resana.model.WorkoutPlan
import com.example.resana.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class InMemoryWorkoutSessionRepository(
    initialSessions: List<WorkoutSession> = emptyList()
) : WorkoutSessionRepository {

    private val _sessions = MutableStateFlow<List<WorkoutSession>>(initialSessions)
    override val sessions: StateFlow<List<WorkoutSession>> = _sessions.asStateFlow()

    private val _activeSession = MutableStateFlow<WorkoutSession?>(null)
    override val activeSession: StateFlow<WorkoutSession?> = _activeSession.asStateFlow()

    override fun startSession(plan: WorkoutPlan): WorkoutSession {
        val exerciseLogs = plan.exercises.map { planItem ->
            val setLogs = (1..planItem.customSets).map { setIndex ->
                SetLog(
                    setNumber = setIndex,
                    repsDone = planItem.customReps,
                    durationSeconds = planItem.customDurationSeconds,
                    isCompleted = false
                )
            }
            ExerciseLog(
                exerciseId = planItem.exercise.id,
                exerciseTitle = planItem.exercise.title,
                sets = setLogs,
                isCompleted = false
            )
        }

        val session = WorkoutSession(
            planId = plan.id,
            planTitle = plan.title,
            startTimeMillis = System.currentTimeMillis(),
            exerciseLogs = exerciseLogs,
            isFinished = false
        )

        _activeSession.value = session
        return session
    }

    override fun updateSession(session: WorkoutSession) {
        if (_activeSession.value?.id == session.id) {
            _activeSession.value = session
        }
        val currentList = _sessions.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == session.id }
        if (index != -1) {
            currentList[index] = session
            _sessions.value = currentList.toList()
        }
    }

    override fun finishSession(sessionId: String): WorkoutSession? {
        val currentActive = _activeSession.value
        val sessionToFinish = if (currentActive?.id == sessionId) {
            currentActive
        } else {
            _sessions.value.find { it.id == sessionId }
        } ?: return null

        val endTime = System.currentTimeMillis()
        val duration = ((endTime - sessionToFinish.startTimeMillis) / 1000).toInt()

        val finishedSession = sessionToFinish.copy(
            endTimeMillis = endTime,
            totalDurationSeconds = duration,
            isFinished = true
        )

        if (_activeSession.value?.id == sessionId) {
            _activeSession.value = null
        }

        val currentList = _sessions.value.toMutableList()
        currentList.removeAll { it.id == sessionId }
        currentList.add(0, finishedSession)
        _sessions.value = currentList.toList()

        return finishedSession
    }

    override fun cancelSession(sessionId: String) {
        if (_activeSession.value?.id == sessionId) {
            _activeSession.value = null
        }
        deleteSession(sessionId)
    }

    override fun getSessionById(id: String): WorkoutSession? {
        if (_activeSession.value?.id == id) return _activeSession.value
        return _sessions.value.find { it.id == id }
    }

    override fun observeSessionById(id: String): Flow<WorkoutSession?> {
        return _sessions.map { list ->
            if (_activeSession.value?.id == id) _activeSession.value
            else list.find { it.id == id }
        }
    }

    override fun deleteSession(id: String) {
        val currentList = _sessions.value.toMutableList()
        val removed = currentList.removeAll { it.id == id }
        if (removed) {
            _sessions.value = currentList.toList()
        }
    }
}
