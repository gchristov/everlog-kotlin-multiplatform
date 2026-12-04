# Android modules

The app is split into Gradle modules, with [Metro](https://zacsweers.github.io/metro/) for dependency injection (see [Dependency injection](#dependency-injection)). Every feature's screens and data live in its modules. What's left in `:android:app` is the app shell and the old screens still waiting to be removed, see [What stays in the app](#what-stays-in-the-app).

## Layout

```
android/
  app/                       the app shell and the old screens, see "What stays in the app"
  datasync/                  DataSync, how data modules keep Firestore's cache in step with the server
  common/<name>/             setup and code shared by other modules
  <feature>/data/            a feature's repositories, use cases and stores
  <feature>/feature/         a feature's screens and view-models
  <feature>/ui/              UI a feature offers for other features' screens to show
  <feature>/test-fixtures/   a feature's fakes and test robots, for other modules' tests
```

A feature has only the modules it has code for: a `data` module once it has data of its own, `test-fixtures` once other modules' tests need its fakes, and a `ui` module once another feature shows its UI (see [Feature ui modules](#feature-ui-modules)). No empty modules wait for code.

| Feature | `feature` holds | `ui` holds | `data` holds |
| --- | --- | --- | --- |
| `auth` | Login, reset password |  | The signed-in user (`UserSession`, `RealUserSession`), the user and device stores and models |
| `onboarding` | The onboarding: welcome, questions, building and the reveal |  | The starter routines, and whether a new account still has onboarding to do (`OnboardingState`) |
| `exercise` | The exercise picker, detail and create screens |  | `ExerciseRepository`, the exercise library and guide use cases, `ExerciseLookup`, `ExerciseImageStorage` |
| `workout` | The workout screen, Set suggestions, workout details and the old exercise groups editor it opens to edit a past workout (with its XML dialogs), `WorkoutService` and its notification |  | `WorkoutManager`, the ongoing workout and its rules, prefill, the workout stores, `WorkoutBroadcasts`, and what's worked out from work done (a workout's and an exercise's totals, best set, 1RM, what a set shows) |
| `workout-builder` | No `feature` module | The exercise table and edit list the workout screen and the template editor show (`exercisetable`), the old routine and workout details screens' exercise summary (`summary`), and the text for sets, set types and workout, exercise and template summaries (`format`), which every screen showing them uses | The workout being built (blocks, rounds, sets), its mapping to and from `WorkoutDto` and the rules that edit it, and the shape templates and workouts share: the set checks and changes, an exercise group's rounds, resolving and updating exercises |
| `home` | Home (`screen`: `HomeActivity`, `HomeViewModel`) and its tabs as routes it hosts: the Week tab with its banner (`weektab`), the Workouts tab (`workoutstab`), and the Activity tab, which shows the statistics and history pages | | The banner's Remote Config model and whether the user dismissed it (`HomeNotifications`), the Week tab's numbers (`weekStats`), the Workouts tab's lists and the card on top (`workouts`: the templates and plans, the templates of recent workouts, the next-template suggestion) |
| `template` | The template editor, template details, the start-a-workout screen, the template and set type pickers |  | `RoutineRepository`, the template load and save use cases, the routine stores, `OngoingPlanRepository` |
| `plan` | Plan create, details and week days, the cover picker, the congratulations screen | The plan day row (`PlanDayAdapter`) that plan details and the Week tab show and the Pro gate and lock it uses | `PlanRepository` (the user's plans, through DataSync), `PlanProgress` (the ongoing plan) and its rules (`OngoingPlanRules`: the current week, the next step, skipping and completing days), the plan stores and models, the cover images API, `PlanBroadcasts` |
| `history` | No `feature` module | The Activity tab's history page: the workouts calendar and list (`page`, paging back through `WorkoutRepository.history`) | The view the history page opens on (`HistoryPreferences`); the workouts themselves come from `workout:data` |
| `statistics` | No `feature` module | The Activity tab's statistics page (`page`) with its charts (`chart`), and the week's workout count workout details shows (`UserStatsController`) | A period's numbers and chart points (`userStats`) for the Compose statistics page, and the period it opens on (`StatisticsPreferences`) |
| `pro` | The Pro screen, `BillingManager` |  | The Pro models |
| `settings` | No `feature` module | Home's Settings tab (`tab`, `SettingsTabRoute`) and what it reads from the graph (`SettingsGraph`) | The user's settings (`UserSettings`, `RealUserSettings`) |
| `showcase` | The design system showcase (debug builds only) |  | No `data` module |
| `rating` | `RatePromptController`, Play's review dialog for a `RatePrompt` (`common:navigation`), which any screen can ask for through the `Navigator`; the caller decides whether its action qualifies |  | The prompt's pacing (`RatePromptManager`, `RatePromptPacing`) and its progress (`RatePromptState`) |
| `reminder` | The alarm's receiver, which keeps its class name (`com.everlog.receivers.AppUsageReceiver`) as alarms installed versions set point at it, and the reminder's notification (`RealReminderNotifier`) |  | The usage reminder: `UsageReminders` (set as the app goes to the back, cancelled as it comes to the front), its rules and schedule from Remote Config (`model/AppUsageNotification`), its progress (`ReminderState`) and alarm (`RealReminderAlarm`). How the app is used (`AppLaunches`: first and last launch, launch count, days in a row), whose last-active date the reminder goes by |

Each `data` module gives its stores one injected entry point, e.g. `WorkoutStores` or `PlanStores` (`@SingleIn`), which the presenters still using them get from their feature's graph and which the module's sign-out hook tears down.

Common modules:

| Module | Holds |
| --- | --- |
| `common:analytics` | `Analytics`, which code logs its analytics events through, where they happen: `analytics.log("set_completed", "source" to "screen", "timed" to timed)`, with literal names and text, number or Boolean values. `RealAnalytics` sends them to Firebase, and binds itself as the app's `Analytics`; the app only turns it on for release builds and identifies the user. Tests record events with `FakeAnalytics` (`common:test`) |
| `common:logging` | Error reports: `RealErrorReports` sends the app's Timber logs to Crashlytics and keeps a day of them on the device with Hyperlog, credited to the signed-in user (`ErrorReports`, which `RealUserSession` tells who signs in and out). The app sets it up at startup |
| `common:kotlin` | Coroutines, Arrow, `Load`, the date, string, number and unit helpers, logging, the local broadcasts screens listen to (`AppBroadcasts`), `AppContext` (the application context, for code without one of its own), and in `format` the shared display formatters with their strings. Formatters take plain values (counts, weights, durations, a `WeightUnit`), never models, so any module can use them |
| `common:test` | JUnit, Truth, kotlin-test, threetenbp, shared test helpers |
| `common:design` | Shared resources only: colours, fonts, dimens, drawables, strings. No code unless something strictly needs it |
| `common:compose` | The design system (theme and elements), `CommonComposeActivity`, `SignedInComposeActivity` for screens with the user's data, and shared components |
| `common:compose-test` | Compose UI test dependencies, test manifest and finders, and `FeatureTest` with Robolectric for feature tests on the JVM (every Compose module's unit tests get it from the Compose convention plugin) |
| `common:mvvm` | `CommonViewModel`, `ViewModelFactory` |
| `common:mvp` | The XML/MVP bases: presenters and base activities, the generic prompts, EventBus, the views more than one feature uses, the image picker, the web view (`web`, which the `Navigator` opens for Terms and Privacy), the vendored adapter |
| `common:firebase` | Firebase, the field names and `FirestorePaths` (each user's collections take the user id) |
| `common:navigation` | The `Navigator` every feature opens other features' and the app's screens through, and `Destination`: one per screen opened from outside its feature, with what it's opened with and, for screens that hand something back, how to read their result. The destinations live in the opened feature's `data` module (package `navigation`), next to the models they carry, each module's as a sealed family (`TemplateDestination` and so on); those carrying only common things are here, as `CommonDestination`. The app's `RealNavigator` implements it |
| `common:remoteconfig` | `RemoteConfig`, the values set in the Firebase console, which each feature reads and parses its own keys of (`json<T>(key)`, `long(key)`) from Firebase's own cache, there offline and in a process an alarm starts. Code that may run before startup, like an alarm, waits for it with `ready`. `RealRemoteConfig` fetches at startup and as the app comes to the front; the app binds `RemoteConfigSettings` (its defaults, debug builds) |
| `common:persistence` | `PreferencesManager`, the app's key-value storage. The user's settings (`UserSettings`) go to `settings:data` |
| `common:data` | `FirestoreDto`, the base of every Firestore-mapped model, and the store base classes with their EventBus events. The models live in the features' `data` modules, each with its own R8 keep rule, along a one-way chain: `exercise:data` (`ExerciseDto`) ← `workout-builder:data` (sets and exercise groups) ← `template:data` (`RoutineDto`) ← `workout:data` (`WorkoutDto`) |

`datasync` is a module of its own: `DataSync`, the cache-first sync layer, and how the data modules that read Firestore through it (`exercise:data`, `template:data`, `workout:data`) keep the cache in step with the server. The graph's one instance comes from `DataSyncBindings`, in the module. Its `README.md` explains how it works.

## Dependency rules

The convention plugins enforce these: a module that declares a dependency breaking one fails the build, with the rule it breaks (`gradle-plugins/conventions/…/modules`, unit tested in `ModuleRulesTest`).

- **app → feature → data → common.** The app depends on every `feature` module. A feature depends on its own `data` module and on any other feature's `data` module it uses, e.g. `auth:data` for the user or `settings:data` for the settings.
- **Only data modules and the app depend on `datasync`**, each declaring it where it reads through it. Screens read through their feature's data module, and `datasync` itself uses only common modules without UI.
- **A feature never depends on another feature's screens.** Screens open each other through the app's `Navigator`, so a `feature` module never depends on another feature's `feature` module. What one feature shows inside another's screen comes from a `ui` module, which any `feature` module may depend on.
- **A `ui` module depends on other features' `ui` and `data` modules and on common modules, UI ones too**, never on a `feature` module (its own included) or on `datasync`.
- **Data may depend on other features' data**, and on their `test-fixtures` in tests.
- **Each module declares the modules it uses**, as `implementation`. A module exposes another as `api` only when that module's types are part of its own public API (e.g. `auth:data` exposes `pro:data`, as `UserDto` holds the Pro subscription), never to hand another feature's data on to the modules using it. The plugins can't check this one, so check it in review.
- **Data never depends on UI**: no `feature` or `ui` modules, `common:compose`, `common:compose-test`, `common:mvp` or `common:design`.
- **Nothing depends on the app**, and **common modules never depend on a feature's modules.**
- **Code moves with its tests**, never ahead of them. A feature's tests go to its `feature`, `ui` or `data` module when the code they test does, and common modules hold only common code and its tests.
- **Test support goes through `test-fixtures` modules and the `common:*-test` modules** (`common:test`, `common:compose-test`), which only test configurations (`testImplementation`, `androidTestImplementation`) and other test support may depend on. Their code lives in `main`, with their dependencies as `api`, because a module's `test` sources can't be shared. A feature's `feature` and `data` modules use its `test-fixtures` for their tests, and other features' `test-fixtures` for the data they use.

## Feature ui modules

A feature's `ui` module holds the UI it offers for other features' screens to show inside them: a tab, a section, a row, with their UI models, view-models and the rules behind them. The feature's own `feature` module uses it too. Two features showing the same domain UI, e.g. the exercise table that the workout screen and the template editor both edit (`workout-builder:ui`), share it through one `ui` module rather than through the app or a common module.

- **A whole screen stays in `feature`** and opens through the `Navigator`. A `ui` module holds what's embedded in someone else's screen.
- **Stateless, domain-free pieces go to the design system** (`common:compose`): a button, a list row, a progress ring. Pieces that know the domain or hold state (sets, workouts, a history list with its view-model) go to the `ui` module of the feature they belong to.
- **XML/MVP code may live in a `ui` module** while it moves, so code can be untangled before it's rebuilt in Compose.

## What a feature gets from the app

A feature module can't see the app, but some of what it needs lives there: services built on the app's managers and other features' screens. Screens open through the shared `Navigator` (`common:navigation`), and analytics events go through `Analytics` (`common:analytics`), which sends them to Firebase. For the rest each feature declares small interfaces by role, e.g. `HomeConfig` (Remote Config) and `ProPurchases` (billing), which app classes implement and bind into the dependency graph (see below). The feature's activities read them from the graph and hand them to their presenters and view-models, so tests still pass fakes.

Services the app shares, like the user's settings, are an interface with a `Real…` implementation and a `Fake…` in the feature's `test-fixtures` (`UserSettings`, `RealUserSettings`, `FakeUserSettings`; `UserSession` for the signed-in user). The graph creates one instance of each. Code that only needs a value, like an adapter showing weights, takes the value; one that lives on while the setting changes, like a Home tab, takes the interface and reads it when it draws.

The common modules don't read the graph for what a screen or store can be handed: `TestLab` (Test Lab and pre-launch runs) and `SignedIn` (`common:kotlin`, both bound by auth:data) are passed in by whoever builds the store or screen. A screen that needs a user hands its feature graph's `SignedIn` to its base class (`SignedInComposeActivity.signedIn`, `BaseActivity.signedIn()`). Only `BaseActivity`'s screen views read `CommonMvpGraph` through `appGraph()`.

## Dependency injection

[Metro](https://zacsweers.github.io/metro/) builds the app's dependencies at compile time, so a missing one fails the build rather than the app. The base convention plugin applies it to every module.

- **The graph** is `AppGraph` in the app (`AppScope`), created first thing in `EverlogApplication.onCreate`. Code that can't have its dependencies passed in yet reads it through `EverlogApplication.graph`.
- **Modules contribute their implementations**: a data module marks its `Real…` class `@Inject @SingleIn(AppScope::class) @ContributesBinding(AppScope::class, binding = binding<…>())`, and the graph binds the interface to it without any wiring in the app. `binding` names the interface when the class has other supertypes, like `PreferencesManager`.
- **Metro only reads Kotlin**: a Java class gets into the graph through a Kotlin `@Provides` function, or by moving it to Kotlin.
- **Activities and presenters** can't take constructor parameters (constructor injection for activities needs API 28, and the app supports 24), so they get what they need from the graph.

- **Every feature** works like this:
  - Its data classes are `@Inject` in their `data` module and contribute their bindings, e.g. `RealExerciseRepository` and the library and guide use cases. They take dispatchers by qualifier (`@IoDispatcher`, `@DefaultDispatcher`, from `common:kotlin`'s `di` package).
  - What only the app can do is a small interface in the feature, bound by an app class: `AuthConfig` (Google's client id), `RemoteConfigSettings` (its defaults), `AppBuild` (`common:kotlin`: version and whether it's a debug build). Remote Config values a feature reads itself, through `RemoteConfig` (`common:remoteconfig`). Analytics events go through `Analytics`. Other features' screens open through the `Navigator`.
  - The feature declares what its screens use in one `@ContributesTo(AppScope::class)` interface, `ExerciseGraph`, which the app's graph takes on. Activities and fragments read it with `appGraph<ExerciseGraph>()` (from Java, `appGraph(context, ExerciseGraph.class)`), through the application (`GraphOwner`), and hand presenters their parts in the constructor.
  - What it keeps of the signed-in user (stores, preferences, ongoing state) it clears in a `SignOutHook` contributed with `@ContributesIntoSet(AppScope::class)`, e.g. `PlanSignOutHook`. Signing out runs them all through auth:data's `SignOut`, in no set order, so each clears only its own.
  - What isn't an `@Inject` class comes from a `@BindingContainer` in the module that owns it: `DataSyncBindings` (datasync), `WorkoutSyncBindings` (`@WorkoutSyncMonths`, workout:data) and `TemplateStoreBindings` (the routine store for Test Lab runs). The graph takes the application `Context` in its factory.

## What stays in the app

`:android:app` keeps what ties the features together or belongs to no single one, and what's due to be deleted rather than moved:

- **The shell**: `EverlogApplication` with each feature's dependencies (`application/features`), `SplashActivity` (the launcher, which keeps its class name), the `Navigator`, `AppConfig`, the data migrations, `AppDataSync` and FCM.
- **Managers on the app's services**: `FirestorePathManager` (the migrations) and `AppDatastore`, which only hands the push code its device store.

## Convention plugins

Each module applies one plugin for its type, from `gradle-plugins/conventions`, through the version catalog:

| Module type | Plugin | Adds |
| --- | --- | --- |
| `common` | `everlog.android.module` (plus `everlog.android.compose` for Compose code) | An Android library on the shared SDK, Java and desugaring setup, with `common:test` for unit tests |
| `<feature>/data` | `everlog.android.data` | The module setup, with `common:kotlin`, `common:firebase` and `common:data` as `api` |
| `datasync` | `everlog.android.module` | The module setup |
| `<feature>/feature`, `<feature>/ui` | `everlog.android.feature` | The module setup and Compose, with `common:analytics`, `common:compose`, `common:design`, `common:mvvm` and `common:navigation`, and `common:compose-test` for instrumented tests |
| `<feature>/test-fixtures` | `everlog.android.module` | The module setup |
| `common:test` | `everlog.android.base` | The shared setup only, as `everlog.android.module` adds `common:test` itself |
| `app` | `everlog.android.applicationBinary` and `everlog.android.firebase` | The application, version code and name, and google-services, Crashlytics and Performance |

## Adding a module

1. Create `android/<path>/build.gradle.kts` with the plugin for its type and a `namespace` matching its path: `com.everlog.android.<feature>` for a feature's `feature` module, `com.everlog.android.<feature>.<type>` for its `data`, `ui` and `test-fixtures` modules, or `com.everlog.android.common.<name>`, without dashes (`test-fixtures` becomes `testfixtures`).
2. Include it in `settings.gradle.kts`, and depend on it through the type-safe accessors (`projects.android.exercise.data`).
3. Resources move with the code that uses them, and resources several modules use go to `common:design`. Each module has its own `R` class, so code reads another module's resources through that module's `R`: in Kotlin `import com.everlog.android.common.design.R as DesignR` and then `DesignR.color.main_accent`, in Java the full name. XML refers to them as before (`@color/main_accent`). A library module can't see the app's resources, so anything a moved resource refers to moves with it.
4. Code moved into the module takes the namespace as its package, except what the system keeps by its full class name outside a running process: the launcher activity (home screen shortcuts), receivers behind scheduled alarms, and anything a notification posted from an alarm points at. These keep their package and name, so an app update can't break them. A foreground service, its notification and the screens they open can be renamed: they all go when the process dies, and an update always kills it. Move the R8 keep rules for anything Firestore or Gson maps by reflection into the module's `consumerProguardFiles`, and check them with `./gradlew :android:app:minifyReleaseWithR8` and the mapping.
