package com.example.resana.repository

import com.example.resana.model.WorkoutPlan
import com.example.resana.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WorkoutSessionRepository {
    val sessions: StateFlow<List<WorkoutSession>>
    val activeSession: StateFlow<WorkoutSession?>

    fun startSession(plan: WorkoutPlan): WorkoutSession
    fun updateSession(session: WorkoutSession)
    fun finishSession(sessionId: String): WorkoutSession?
    fun cancelSession(sessionId: String)
    fun getSessionById(id: String): WorkoutSession?
    fun observeSessionById(id: String): Flow<WorkoutSession?>
    fun deleteSession(id: String)
}
