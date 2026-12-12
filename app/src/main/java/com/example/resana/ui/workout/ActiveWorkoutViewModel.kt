package com.example.resana.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.resana.model.SetLog
import com.example.resana.model.WorkoutPlan
import com.example.resana.model.WorkoutSession
import com.example.resana.repository.AppRepositories
import com.example.resana.repository.WorkoutPlanRepository
import com.example.resana.repository.WorkoutSessionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActiveWorkoutViewModel(
    private val workoutPlanRepository: WorkoutPlanRepository = AppRepositories.workoutPlanRepository,
    private val workoutSessionRepository: WorkoutSessionRepository = AppRepositories.workoutSessionRepository
) : ViewModel() {

    private val _workoutPlan = MutableStateFlow<WorkoutPlan?>(null)
    val workoutPlan: StateFlow<WorkoutPlan?> = _workoutPlan.asStateFlow()

    private val _workoutSession = MutableStateFlow<WorkoutSession?>(null)
    val workoutSession: StateFlow<WorkoutSession?> = _workoutSession.asStateFlow()

    private val _currentExerciseIndex = MutableStateFlow(0)
    val currentExerciseIndex: StateFlow<Int> = _currentExerciseIndex.asStateFlow()

    private val _currentSetIndex = MutableStateFlow(0)
    val currentSetIndex: StateFlow<Int> = _currentSetIndex.asStateFlow()

    private val _isResting = MutableStateFlow(false)
    val isResting: StateFlow<Boolean> = _isResting.asStateFlow()

    private val _restTimeRemaining = MutableStateFlow(0)
    val restTimeRemaining: StateFlow<Int> = _restTimeRemaining.asStateFlow()

    private val _totalRestDuration = MutableStateFlow(60)
    val totalRestDuration: StateFlow<Int> = _totalRestDuration.asStateFlow()

    private val _isRestTimerPaused = MutableStateFlow(false)
    val isRestTimerPaused: StateFlow<Boolean> = _isRestTimerPaused.asStateFlow()

    private val _workoutElapsedTimeSeconds = MutableStateFlow(0)
    val workoutElapsedTimeSeconds: StateFlow<Int> = _workoutElapsedTimeSeconds.asStateFlow()

    private val _activeSetElapsedTimeSeconds = MutableStateFlow(0)
    val activeSetElapsedTimeSeconds: StateFlow<Int> = _activeSetElapsedTimeSeconds.asStateFlow()

    private val _isWorkoutFinished = MutableStateFlow(false)
    val isWorkoutFinished: StateFlow<Boolean> = _isWorkoutFinished.asStateFlow()

    private val _finishedSession = MutableStateFlow<WorkoutSession?>(null)
    val finishedSession: StateFlow<WorkoutSession?> = _finishedSession.asStateFlow()

    private var workoutTimerJob: Job? = null
    private var restTimerJob: Job? = null

    fun loadAndStartWorkout(planId: String) {
        val plan = workoutPlanRepository.getPlanById(planId)
        if (plan != null) {
            _workoutPlan.value = plan
            val session = workoutSessionRepository.startSession(plan)
            _workoutSession.value = session
            _currentExerciseIndex.value = 0
            _currentSetIndex.value = 0
            _isWorkoutFinished.value = false
            _finishedSession.value = null
            _workoutElapsedTimeSeconds.value = 0
            _activeSetElapsedTimeSeconds.value = 0
            _isResting.value = false

            startWorkoutTimer()
        }
    }

    private fun startWorkoutTimer() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (!_isWorkoutFinished.value) {
                delay(1000)
                _workoutElapsedTimeSeconds.value += 1
                if (!_isResting.value) {
                    _activeSetElapsedTimeSeconds.value += 1
                }
            }
        }
    }

    fun completeCurrentSet(repsDone: Int? = null, weightKg: Double? = null) {
        val session = _workoutSession.value ?: return
        val plan = _workoutPlan.value ?: return
        val exerciseIndex = _currentExerciseIndex.value
        val setIndex = _currentSetIndex.value

        if (exerciseIndex >= plan.exercises.size) return
        val currentPlanItem = plan.exercises[exerciseIndex]

        val updatedExerciseLogs = session.exerciseLogs.toMutableList()
        val currentLog = updatedExerciseLogs.getOrNull(exerciseIndex) ?: return

        val updatedSets = currentLog.sets.toMutableList()
        val setLog = updatedSets.getOrNull(setIndex) ?: return

        val finalReps = repsDone ?: currentPlanItem.customReps
        val finalWeight = weightKg ?: setLog.weightKg
        val duration = _activeSetElapsedTimeSeconds.value

        updatedSets[setIndex] = setLog.copy(
            repsDone = finalReps,
            weightKg = finalWeight,
            durationSeconds = duration,
            isCompleted = true
        )

        val exerciseCompleted = updatedSets.all { it.isCompleted }
        updatedExerciseLogs[exerciseIndex] = currentLog.copy(
            sets = updatedSets,
            isCompleted = exerciseCompleted
        )

        val updatedSession = session.copy(exerciseLogs = updatedExerciseLogs)
        _workoutSession.value = updatedSession
        workoutSessionRepository.updateSession(updatedSession)

        // Start Rest or Move Next
        val isLastSetOfExercise = setIndex >= currentPlanItem.customSets - 1
        val isLastExerciseOfWorkout = exerciseIndex >= plan.exercises.size - 1

        if (isLastSetOfExercise && isLastExerciseOfWorkout) {
            finishWorkout()
        } else {
            val restDuration = currentPlanItem.restBetweenSetsSeconds.coerceAtLeast(10)
            startRestTimer(restDuration)
        }
    }

    fun toggleSetCompletion(exerciseIdx: Int, setIdx: Int) {
        val session = _workoutSession.value ?: return
        val updatedExerciseLogs = session.exerciseLogs.toMutableList()
        val currentLog = updatedExerciseLogs.getOrNull(exerciseIdx) ?: return
        val updatedSets = currentLog.sets.toMutableList()
        val setLog = updatedSets.getOrNull(setIdx) ?: return

        val newCompletedState = !setLog.isCompleted
        updatedSets[setIdx] = setLog.copy(isCompleted = newCompletedState)
        val exerciseCompleted = updatedSets.all { it.isCompleted }

        updatedExerciseLogs[exerciseIdx] = currentLog.copy(
            sets = updatedSets,
            isCompleted = exerciseCompleted
        )

        val updatedSession = session.copy(exerciseLogs = updatedExerciseLogs)
        _workoutSession.value = updatedSession
        workoutSessionRepository.updateSession(updatedSession)
    }

    fun updateSetLog(exerciseIdx: Int, setIdx: Int, reps: Int, weight: Double) {
        val session = _workoutSession.value ?: return
        val updatedExerciseLogs = session.exerciseLogs.toMutableList()
        val currentLog = updatedExerciseLogs.getOrNull(exerciseIdx) ?: return
        val updatedSets = currentLog.sets.toMutableList()
        val setLog = updatedSets.getOrNull(setIdx) ?: return

        updatedSets[setIdx] = setLog.copy(repsDone = reps, weightKg = weight)
        updatedExerciseLogs[exerciseIdx] = currentLog.copy(sets = updatedSets)

        val updatedSession = session.copy(exerciseLogs = updatedExerciseLogs)
        _workoutSession.value = updatedSession
        workoutSessionRepository.updateSession(updatedSession)
    }

    fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _totalRestDuration.value = seconds
        _restTimeRemaining.value = seconds
        _isResting.value = true
        _isRestTimerPaused.value = false

        restTimerJob = viewModelScope.launch {
            while (_restTimeRemaining.value > 0 && _isResting.value) {
                delay(1000)
                if (!_isRestTimerPaused.value) {
                    _restTimeRemaining.value -= 1
                }
            }
            if (_isResting.value) {
                onRestTimerFinished()
            }
        }
    }

    fun skipRest() {
        restTimerJob?.cancel()
        onRestTimerFinished()
    }

    fun addRestTime(seconds: Int = 10) {
        _restTimeRemaining.value += seconds
        _totalRestDuration.value += seconds
    }

    fun togglePauseRestTimer() {
        _isRestTimerPaused.value = !_isRestTimerPaused.value
    }

    private fun onRestTimerFinished() {
        _isResting.value = false
        _activeSetElapsedTimeSeconds.value = 0
        val plan = _workoutPlan.value ?: return
        val exerciseIndex = _currentExerciseIndex.value
        val setIndex = _currentSetIndex.value
        val currentPlanItem = plan.exercises.getOrNull(exerciseIndex) ?: return

        if (setIndex < currentPlanItem.customSets - 1) {
            _currentSetIndex.value += 1
        } else if (exerciseIndex < plan.exercises.size - 1) {
            _currentExerciseIndex.value += 1
            _currentSetIndex.value = 0
        } else {
            finishWorkout()
        }
    }

    fun goToNextExercise() {
        val plan = _workoutPlan.value ?: return
        if (_currentExerciseIndex.value < plan.exercises.size - 1) {
            _isResting.value = false
            restTimerJob?.cancel()
            _currentExerciseIndex.value += 1
            _currentSetIndex.value = 0
            _activeSetElapsedTimeSeconds.value = 0
        }
    }

    fun goToPreviousExercise() {
        if (_currentExerciseIndex.value > 0) {
            _isResting.value = false
            restTimerJob?.cancel()
            _currentExerciseIndex.value -= 1
            _currentSetIndex.value = 0
            _activeSetElapsedTimeSeconds.value = 0
        }
    }

    fun finishWorkout() {
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()
        _isResting.value = false
        val currentSession = _workoutSession.value
        if (currentSession != null) {
            val finished = workoutSessionRepository.finishSession(currentSession.id)
            _finishedSession.value = finished ?: currentSession.copy(
                isFinished = true,
                totalDurationSeconds = _workoutElapsedTimeSeconds.value
            )
        }
        _isWorkoutFinished.value = true
    }

    fun cancelWorkout() {
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()
        val session = _workoutSession.value
        if (session != null) {
            workoutSessionRepository.cancelSession(session.id)
        }
    }
}
