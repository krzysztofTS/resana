# Struktura Projektu i Architektura Aplikacji RESANA

Dokument opisuje architekturę, strukturę katalogów oraz najważniejsze komponenty aplikacji treningowej **RESANA**. Jest on przeznaczony dla agentów deweloperskich oraz programistów rozwijających lub utrzymujących projekt.

---

## 1. Opis Architektury

Aplikacja została zbudowana zgodnie z nowoczesnymi wzorcami projektowymi dla systemu Android:

* **MVVM (Model-View-ViewModel)**: Rozdzielenie logiki biznesowej i zarządzania stanem od warstwy prezentacji UI. Stany interfejsu reprezentowane są jako `StateFlow` / `MutableStateFlow` wyemitowane przez odpowiednie `ViewModel`-e.
* **Jetpack Compose (Material Design 3)**: Deklaratywne budowanie interfejsu użytkownika w czystym Kotlinie, wykorzystujące system dynamicznych kolorów (Dynamic Color / M3) oraz responsywne układy.
* **Jetpack Navigation 3**: Nowy, oparty na stanie (State-Driven) model nawigacji (`NavBackStack`, `NavDisplay`) z obsługą tras zdefiniowanych jako serializowalne obiekty/klasy Kotlin (`Route`).
* **Repository Pattern (In-Memory Data Source)**: Warstwa repozytoriów abstrahuje źródła danych. Repozytoria operują na interfejsach (`ExerciseRepository`, `WorkoutPlanRepository`, `WorkoutSessionRepository`), których implementacje in-memory operują na wewnętrznym stanie pamięci podręcznej.
* **AppRepositories Container**: Prosty kontener zależności (Dependency Injection / Service Locator) udostępniający współdzielone instancje repozytoriów w całej aplikacji.
* **Media3 ExoPlayer**: Obsługa wideo instruktażowych przy użyciu biblioteki `androidx.media3:media3-exoplayer` oraz natywnej integracji w Compose poprzez `AndroidView`.

---

## 2. Drzewo Katalogów i Plików (`app/src/main/java/com/example/resana/`)

```text
app/src/main/java/com/example/resana/
├── MainActivity.kt
├── data/
│   └── SampleData.kt
├── model/
│   ├── Difficulty.kt
│   ├── Exercise.kt
│   ├── MediaType.kt
│   ├── MuscleGroup.kt
│   ├── PlanExerciseItem.kt
│   ├── WorkoutPlan.kt
│   └── WorkoutSession.kt
├── navigation/
│   ├── AppNavigation.kt
│   └── Route.kt
├── repository/
│   ├── AppRepositories.kt
│   ├── ExerciseRepository.kt
│   ├── InMemoryExerciseRepository.kt
│   ├── InMemoryWorkoutPlanRepository.kt
│   ├── InMemoryWorkoutSessionRepository.kt
│   ├── WorkoutPlanRepository.kt
│   └── WorkoutSessionRepository.kt
└── ui/
    ├── activeworkout/  (lub ui/workout/)
    │   ├── ActiveWorkoutScreen.kt
    │   └── ActiveWorkoutViewModel.kt
    ├── admin/
    │   ├── AdminPanelScreen.kt
    │   ├── AdminPanelViewModel.kt
    │   ├── EditExerciseScreen.kt
    │   ├── EditExerciseViewModel.kt
    │   ├── EditWorkoutPlanScreen.kt
    │   └── EditWorkoutPlanViewModel.kt
    ├── catalog/
    │   ├── CatalogScreen.kt
    │   └── CatalogViewModel.kt
    ├── components/
    │   ├── BadgesAndTags.kt (w tym DifficultyChip)
    │   ├── ExercisePreviewDialog.kt
    │   └── VideoPlayer.kt
    ├── exercisedetail/
    │   ├── ExerciseDetailScreen.kt
    │   └── ExerciseDetailViewModel.kt
    ├── plandetail/
    │   ├── WorkoutPlanDetailScreen.kt
    │   └── WorkoutPlanDetailViewModel.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

### Szczęście i opis modułów:

#### `model/` – Modele Domenowe
* **`Difficulty.kt`**: Enum określający poziom trudności ćwiczenia lub planu (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`).
* **`MuscleGroup.kt`**: Enum głównych partii mięśniowych (np. `CHEST`, `BACK`, `LEGS`, `SHOULDERS`, `ARMS`, `CORE`, `FULL_BODY`).
* **`MediaType.kt`**: Enum określający typ mediów dla ćwiczenia (`VIDEO`, `IMAGE`, `NONE`).
* **`Exercise.kt`**: Model pojedynczego ćwiczenia zawierający identyfikator, nazwę, opis, grupę mięśniową, poziom trudności, adres URI mediów oraz typ mediów.
* **`PlanExerciseItem.kt`**: Element planu treningowego – powiązanie ćwiczenia z domyślną liczbą serii, powtórzeń oraz czasem przerwy w sekundach.
* **`WorkoutPlan.kt`**: Model planu treningowego posiadający tytuł, opis, poziom trudności oraz listę pozycji `PlanExerciseItem`.
* **`WorkoutSession.kt`**: Model odbytej sesji treningowej zawierający logi wykonanych ćwiczeń (`ExerciseLog`) i poszczególnych serii (`SetLog`: ciężar, powtórzenia, czas).

#### `data/` – Dane Startowe
* **`SampleData.kt`**: Wstępnie zdefiniowany zestaw domyślnych ćwiczeń oraz planów treningowych używany do inicjalizacji repozytoriów in-memory.

#### `repository/` – Warstwa Repozytoriów
* **`ExerciseRepository.kt` / `InMemoryExerciseRepository.kt`**: Interfejs oraz implementacja zarządzająca zasobami ćwiczeń (odczyt, wyszukiwanie, filtrowanie, operacje CRUD).
* **`WorkoutPlanRepository.kt` / `InMemoryWorkoutPlanRepository.kt`**: Interfejs oraz implementacja zarządzająca planami treningowymi (odczyt, pobieranie po ID, operacje CRUD).
* **`WorkoutSessionRepository.kt` / `InMemoryWorkoutSessionRepository.kt`**: Interfejs oraz implementacja logowania i przechowywania historii zakończonych treningów.
* **`AppRepositories.kt`**: Singleton / Kontener ułatwiający dostęp do instancji repozytoriów w aplikacji.

#### `ui/` – Warstwa Prezentacji
* **`catalog/`**:
  * `CatalogScreen.kt`: Główny widok katalogu z podziałem na zakładki ("Plany treningowe" oraz "Wszystkie ćwiczenia"). Posiada wyszukiwarkę oraz filtry kategorii i poziomu trudności.
  * `CatalogViewModel.kt`: Zarządza stanem filtrowania, wyszukiwania i listami obiektów.
* **`plandetail/`**:
  * `WorkoutPlanDetailScreen.kt`: Widok szczegółowy wybranego planu treningowego, zawierający podgląd listy ćwiczeń, estymację czasu i przycisk rozpoczęcia treningu.
  * `WorkoutPlanDetailViewModel.kt`: Dostarcza dane planu na podstawie identyfikatora.
* **`exercisedetail/`**:
  * `ExerciseDetailScreen.kt`: Ekran ze szczegółowym instruktażem ćwiczenia, odtwarzaczem wideo / miniaturką oraz opisem wykonania.
  * `ExerciseDetailViewModel.kt`: Pobiera szczegóły danego ćwiczenia.
* **`activeworkout/` (lub `ui/workout/`)**:
  * `ActiveWorkoutScreen.kt`: Ekran aktywnego treningu z licznikiem całkowitego czasu, odtwarzaczem podglądu ćwiczenia, stoperem odliczającym czas przerwy między seriami oraz interaktywną tabelą serii.
  * `ActiveWorkoutViewModel.kt`: Obsługuje logikę stoperów, przełączania serii/ćwiczeń i zapisu sesji treningowej.
* **`admin/`**:
  * `AdminPanelScreen.kt` & `AdminPanelViewModel.kt`: Dashboard administratora pozwalający na przeglądanie oraz usuwanie planów i ćwiczeń.
  * `EditExerciseScreen.kt` & `EditExerciseViewModel.kt`: Formularz dodawania nowego lub edycji istniejącego ćwiczenia.
  * `EditWorkoutPlanScreen.kt` & `EditWorkoutPlanViewModel.kt`: Formularz tworzenia/edycji planu wraz z modalnym okienkiem wyboru ćwiczeń (`ExercisePickerModalDialog`).
* **`components/`**:
  * `BadgesAndTags.kt` (zawiera `DifficultyChip` i tagi grup mięśniowych): Etykiety wizualne Material 3.
  * `VideoPlayer.kt`: Komponent odtwarzacza Media3 ExoPlayer dla plików wideo (z auto-repeat i sterowaniem pauzy/startu).
  * `ExercisePreviewDialog.kt`: Modalny dialog podglądu ćwiczenia i nagrania wideo.
* **`theme/`**:
  * `Color.kt`, `Theme.kt`, `Type.kt`: Konfiguracja kolorystyki (w tym obsługa Android 12+ Dynamic Colors), motywu ciemnego/jasnego oraz typografii M3.

#### `navigation/` – Nawigacja
* **`Route.kt`**: Definicje obiektów i klas tras nawigacyjnych (np. `Catalog`, `WorkoutPlanDetail`, `ExerciseDetail`, `ActiveWorkout`, `AdminPanel`, `EditExercise`, `EditWorkoutPlan`).
* **`AppNavigation.kt`**: Główny komponowalny graf nawigacyjny aplikacji z wykorzystaniem `NavDisplay` i `NavBackStack`.

#### `MainActivity.kt`
* Punkt wejścia aplikacji. Konfiguruje `enableEdgeToEdge()`, nakłada motyw `ResanaTheme` i uruchamia `AppNavigation`.

---

## 3. Krótki Opis Zależności Zewnętrznych

1. **Media3 ExoPlayer (`androidx.media3:media3-exoplayer`, `media3-ui`)**:
   Oficjalna biblioteka Google do odtwarzania multimediów w systemie Android. Służy do wydajnego odtwarzania wideo instruktażowych i zapętlania ich w komponentach Compose.
2. **Coil (`io.coil-kt:coil-compose`)**:
   Lekka biblioteka do asynchronicznego pobierania i buforowania obrazów oraz miniaturek.
3. **Jetpack Navigation 3 (`androidx.navigation3`)**:
   Nowoczesna architektura nawigacji oparta bezpośrednio na stanie Compose (State Driven Navigation). Umożliwia łatwe zarządzanie stosem wywołań bez tradycyjnych ciągów znaków (String Routes), zapobiegając błędom w czasie wykonywania.
