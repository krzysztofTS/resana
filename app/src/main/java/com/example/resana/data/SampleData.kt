package com.example.resana.data

import com.example.resana.model.Difficulty
import com.example.resana.model.Exercise
import com.example.resana.model.MediaType
import com.example.resana.model.MuscleGroup
import com.example.resana.model.PlanExerciseItem
import com.example.resana.model.WorkoutPlan

object SampleData {

    val exercisePushUps = Exercise(
        id = "ex_pushups",
        title = "Pompki Klasyczne",
        description = "Klasyczne ćwiczenie na mięśnie klatki piersiowej, tricepsy oraz mięśnie głębokie tułowia.",
        muscleGroup = MuscleGroup.CHEST,
        difficulty = Difficulty.EASY,
        mediaType = MediaType.IMAGE,
        mediaUrl = "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=800",
        durationSeconds = 0,
        defaultReps = 12,
        defaultSets = 3
    )

    val exerciseSquats = Exercise(
        id = "ex_squats",
        title = "Przysiady ze Sztangą",
        description = "Podstawowe ćwiczenie rozwijające mięśnie czwórogłowe ud, pośladki oraz prostowniki grzbietu.",
        muscleGroup = MuscleGroup.LEGS,
        difficulty = Difficulty.MEDIUM,
        mediaType = MediaType.VIDEO,
        mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        durationSeconds = 0,
        defaultReps = 10,
        defaultSets = 4
    )

    val exercisePlank = Exercise(
        id = "ex_plank",
        title = "Deska (Plank)",
        description = "Ćwiczenie izometryczne wzmacniające mięśnie brzucha, pleców oraz cały korpus.",
        muscleGroup = MuscleGroup.ABS,
        difficulty = Difficulty.EASY,
        mediaType = MediaType.IMAGE,
        mediaUrl = "https://images.unsplash.com/photo-1566241142559-40e1dab266c6?w=800",
        durationSeconds = 60,
        defaultReps = 1,
        defaultSets = 3
    )

    val exerciseBenchPress = Exercise(
        id = "ex_bench_press",
        title = "Wyciskanie Sztangi na Ławce Prostej",
        description = "Wielostawowe ćwiczenie ukierunkowane na budowę masy i siły klatki piersiowej oraz tricepsów.",
        muscleGroup = MuscleGroup.CHEST,
        difficulty = Difficulty.MEDIUM,
        mediaType = MediaType.VIDEO,
        mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        durationSeconds = 0,
        defaultReps = 8,
        defaultSets = 4
    )

    val exercisePullUps = Exercise(
        id = "ex_pullups",
        title = "Podciąganie na Drążku",
        description = "Znakomite ćwiczenie na najszerszy grzbietu oraz dwugłowy ramienia (biceps).",
        muscleGroup = MuscleGroup.BACK,
        difficulty = Difficulty.ADVANCED,
        mediaType = MediaType.VIDEO,
        mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        durationSeconds = 0,
        defaultReps = 8,
        defaultSets = 3
    )

    val exerciseLateralRaises = Exercise(
        id = "ex_lateral_raises",
        title = "Wznosy Ramion z Hantlami Bokiem",
        description = "Izolowane ćwiczenie na boczny akton mięśni naramiennych.",
        muscleGroup = MuscleGroup.SHOULDERS,
        difficulty = Difficulty.EASY,
        mediaType = MediaType.IMAGE,
        mediaUrl = "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e?w=800",
        durationSeconds = 0,
        defaultReps = 15,
        defaultSets = 3
    )

    val exerciseBicepCurls = Exercise(
        id = "ex_bicep_curls",
        title = "Uginanie Ramion z Hantlami",
        description = "Klasyczne ćwiczenie budujące dwugłowy mięsień ramienia.",
        muscleGroup = MuscleGroup.ARMS,
        difficulty = Difficulty.EASY,
        mediaType = MediaType.VIDEO,
        mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        durationSeconds = 0,
        defaultReps = 12,
        defaultSets = 3
    )

    val exerciseDeadlift = Exercise(
        id = "ex_deadlift",
        title = "Martwy Ciąg",
        description = "Królewskie ćwiczenie rozwijające całe ciało – plecy, pośladki, udo i siłę chwytu.",
        muscleGroup = MuscleGroup.FULL_BODY,
        difficulty = Difficulty.ADVANCED,
        mediaType = MediaType.VIDEO,
        mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        durationSeconds = 0,
        defaultReps = 5,
        defaultSets = 4
    )

    val sampleExercises = listOf(
        exercisePushUps,
        exerciseSquats,
        exercisePlank,
        exerciseBenchPress,
        exercisePullUps,
        exerciseLateralRaises,
        exerciseBicepCurls,
        exerciseDeadlift
    )

    val samplePlans = listOf(
        WorkoutPlan(
            id = "plan_fbw_beginner",
            title = "FBW - Full Body Workout Początkujący",
            description = "Ogólnorozwojowy trening całego ciała idealny dla osób rozpoczynających przygodę z treningiem.",
            category = "Ogólnorozwojowe",
            level = Difficulty.EASY,
            exercises = listOf(
                PlanExerciseItem(exercisePushUps, customSets = 3, customReps = 12, order = 1),
                PlanExerciseItem(exerciseSquats, customSets = 3, customReps = 10, order = 2),
                PlanExerciseItem(exercisePlank, customSets = 3, customDurationSeconds = 45, order = 3),
                PlanExerciseItem(exerciseBicepCurls, customSets = 3, customReps = 12, order = 4)
            ),
            coverImageUrl = "https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=800"
        ),
        WorkoutPlan(
            id = "plan_upper_body",
            title = "Góra Ciała (Upper Body)",
            description = "Intensywny trening górnych partii mięśniowych dla średniozaawansowanych.",
            category = "Siłowy",
            level = Difficulty.MEDIUM,
            exercises = listOf(
                PlanExerciseItem(exerciseBenchPress, customSets = 4, customReps = 8, order = 1),
                PlanExerciseItem(exercisePullUps, customSets = 3, customReps = 8, order = 2),
                PlanExerciseItem(exerciseLateralRaises, customSets = 3, customReps = 15, order = 3),
                PlanExerciseItem(exercisePushUps, customSets = 3, customReps = 15, order = 4),
                PlanExerciseItem(exerciseBicepCurls, customSets = 3, customReps = 10, order = 5)
            ),
            coverImageUrl = "https://images.unsplash.com/photo-1581009146145-b5ef050c2e1e?w=800"
        ),
        WorkoutPlan(
            id = "plan_power_strength",
            title = "Siła Ekstremalna (Powerlift)",
            description = "Trening ukierunkowany na maksymalny przyrost siły w bojach siłowych.",
            category = "Siłowy",
            level = Difficulty.ADVANCED,
            exercises = listOf(
                PlanExerciseItem(exerciseDeadlift, customSets = 4, customReps = 5, order = 1),
                PlanExerciseItem(exerciseSquats, customSets = 4, customReps = 5, order = 2),
                PlanExerciseItem(exerciseBenchPress, customSets = 4, customReps = 6, order = 3),
                PlanExerciseItem(exercisePullUps, customSets = 3, customReps = 6, order = 4)
            ),
            coverImageUrl = "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=800"
        )
    )
}
