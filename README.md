# TripPlanner

A native Android application that helps users discover activities suited to the weather forecast in a selected city over the next seven days.

Users can search for a city, view its daily weather forecast, and explore ranked recommendations across four activity categories:

- Skiing
- Surfing
- Outdoor sightseeing
- Indoor sightseeing

The application uses Open-Meteo's Geocoding and Forecast APIs. It does not require a custom backend.

---

## Demo

### Application Walkthrough

The following demo demonstrates the primary user journey through tripPlanner:

1. **City Search:** Search for a city by entering its name. The application retrieves matching locations using the Open-Meteo Geocoding API.

2. **City Selection:** Select a city from the search results. The application uses its geographical coordinates and timezone to retrieve the weather forecast.

3. **Seven-Day Forecast:** View the daily weather information for the selected city, including temperature, precipitation, snowfall, wind speed and sunshine duration where available.

4. **Activity Recommendations:** Explore four activity categories:
   - Skiing
   - Surfing
   - Outdoor sightseeing
   - Indoor sightseeing

5. **Ranked Recommendations:** Activities are ranked according to their weather suitability score. Each recommendation displays its score, confidence level, supporting reasons and relevant limitations.

6. **Day Selection:** Switch between forecast days to explore how activity suitability changes throughout the week.

### Demo Video

https://github.com/user-attachments/assets/2809a33d-13c7-4600-9170-35d0c18c87d6

<img width="216" height="480" alt="NetworkError" src="https://github.com/user-attachments/assets/7456b599-6d38-484d-af45-eeb8cbca2353" />
<img width="216" height="480" alt="Search" src="https://github.com/user-attachments/assets/fa63e95b-852a-4c87-9139-8b7bc566a8fc" />
<img width="216" height="480" alt="Recommendations" src="https://github.com/user-attachments/assets/c14fefbc-17a4-4129-957c-1778eae504b2" />




## 1. Project Overview

### Objective

The objective of tripPlanner is to turn weather forecast information into actionable activity recommendations.

Rather than displaying weather information alone, the application evaluates relevant weather conditions for each activity and ranks the available options for every forecast day.

### Core user flow

1. Search for a city by name.
2. Select a city from the search results.
3. Retrieve its seven-day daily weather forecast.
4. Evaluate weather conditions against activity-specific criteria.
5. Display activities ranked by suitability for each day.
6. Select different forecast days to explore their recommendations.

### Supported activities

| Activity | Weather factors considered |
|---|---|
| Skiing | Temperature and snowfall |
| Surfing | Wind and relevant precipitation/weather conditions |
| Outdoor sightseeing | Temperature, precipitation, wind and sunshine |
| Indoor sightseeing | Weather conditions that may make outdoor activities less suitable |

The recommendations are based on weather suitability heuristics. They are not guarantees of safety, venue availability, snow conditions, wave quality or actual activity availability.

---

## 2. Platform and Tooling Choices

### Platform

- Android
- Kotlin
- Minimum Android SDK: 24
- Target SDK: 37
- Java compatibility: 17

### Main technologies

| Area | Technology | Purpose |
|---|---|---|
| Language | Kotlin | Primary application language |
| UI | Jetpack Compose | Declarative native UI |
| Design system | Material 3 | UI components and theming |
| Architecture | Clean Architecture + MVVM | Separation of responsibilities |
| Asynchronous work | Kotlin Coroutines | Non-blocking API operations |
| Observable state | StateFlow | Lifecycle-aware UI state |
| Networking | Retrofit | HTTP API integration |
| HTTP client | OkHttp | Network configuration |
| Serialization | Kotlinx Serialization | JSON parsing |
| Dependency injection | Hilt | Dependency management |
| Navigation | Navigation Compose | Navigation between features |
| Build system | Gradle Kotlin DSL | Build configuration |
| Testing | JUnit, MockK, Coroutines Test | Unit testing and dependency isolation |

### External APIs

**Open-Meteo Geocoding API**

Used to search for cities and retrieve their geographical information.

`https://geocoding-api.open-meteo.com/v1/search`

**Open-Meteo Forecast API**

Used to retrieve daily weather forecast information.

`https://api.open-meteo.com/v1/forecast`

No API key is required for the standard Open-Meteo endpoints used by this application. Usage must still comply with the provider's terms and service limits.

---

## 3. Architecture and Technical Decisions

The project follows Clean Architecture principles with feature-based modularization.

The primary goals are:

- Keep business logic independent of Android and networking frameworks.
- Make individual features independently maintainable.
- Keep API and serialization details out of the domain layer.
- Make business logic straightforward to unit test.
- Avoid unnecessary dependencies between features.

### Module structure

```text
tripPlanner/
│
├── app/
│   ├── MainActivity.kt
│   ├── TripPlannerApplication.kt
│   └── ui/
│       ├── navigation/
│       └── theme/
│
├── core/
│   ├── common/
│   │   ├── result/
│   │   └── dispatcher/
│   │
│   └── network/
│       ├── config/
│       ├── di/
│       └── factory/
│
└── feature/
    │
    ├── search/
    │   ├── data/
    │   ├── domain/
    │   └── ui/
    │
    └── recommendations/
        ├── data/
        ├── domain/
        └── ui/
```

### Layer responsibilities

#### App module

The app module is the composition root.

Responsibilities:

- Application initialization.
- Hilt application configuration.
- Main Activity.
- Navigation between features.
- Application-level theme.
- Connecting feature modules.

Features do not own application-level navigation.

#### Core modules

**core:common**

Contains shared, framework-independent application types, such as:

- `AppResult`
- `AppError`
- Shared dispatcher abstractions

The result abstraction provides a consistent way to represent successful operations and failures.

**core:network**

Contains reusable network infrastructure:

- OkHttp configuration.
- Retrofit factory.
- Kotlinx Serialization JSON configuration.
- Network timeouts.
- Shared network dependency injection.

Feature-specific APIs are created using this infrastructure.

#### Search feature

**Search Domain**

Contains:

- City domain model.
- City repository contract.
- Search cities use case.
- Search input validation.

**Search Data**

Contains:

- Geocoding API interface.
- Geocoding response DTOs.
- DTO-to-domain mapping.
- City repository implementation.
- Repository dependency injection bindings.

**Search UI**

Contains:

- Search screen.
- Search input.
- City result components.
- Search ViewModel.
- Search UI state.

Search requests use a debounce mechanism to reduce unnecessary API calls while the user types.

#### Recommendations feature

**Recommendations Domain**

Contains:

- Daily weather model.
- Activity types.
- Activity score and confidence models.
- Activity scorer abstractions.
- Recommendation engine.
- Forecast repository contract.
- Recommendation use case.

This is where activity suitability is evaluated.

**Recommendations Data**

Contains:

- Forecast API interface.
- Forecast response DTOs.
- Weather mapping logic.
- Weather repository implementation.
- Network error handling.

**Recommendations UI**

Contains:

- Recommendations screen.
- Daily forecast selector.
- Weather summary.
- Ranked activity cards.
- Recommendations ViewModel.
- Loading, success, empty and error states.

### Dependency direction

The intended dependency direction is:

```text
UI ───────────────> Domain
                         ^
                         |
Data ────────────────────┘

App ───────────────> Feature UI and Data modules
```

The domain layer does not depend on Retrofit, Compose, Hilt or Android framework classes.

The data layer implements domain repository contracts. The UI layer invokes domain use cases rather than calling APIs directly.

The Search and Recommendations features do not depend on each other's internal implementation. The app module passes the selected city's required information across the navigation boundary.

### Dependency injection

Hilt is used for dependency injection.

- Network infrastructure is provided in `core:network`.
- Feature repositories are bound in their respective data modules.
- Feature use cases and recommendation engine dependencies are provided through feature-level DI modules.
- The app module initializes Hilt using `@HiltAndroidApp`.

This keeps object construction separate from business logic.

### UI state management

The UI follows an unidirectional state flow:

```text
User interaction
       |
       v
ViewModel
       |
       v
Use case
       |
       v
Repository
       |
       v
      API
       |
       v
Domain result
       |
       v
StateFlow
       |
       v
Compose UI
```

`StateFlow` exposes observable UI state, while ViewModels manage screen-level operations and lifecycle-aware coroutine execution.

---

## 4. How to Build and Run the App

### Requirements

- Android Studio with support for the configured Android Gradle Plugin.
- JDK 17.
- Android SDK 37.
- Gradle wrapper included in the project.
- Android emulator or physical device running Android 8.0 or later.

### Clone the repository

```bash
git clone <repository-url>
cd tripPlanner
```

### Build the application

On macOS/Linux:

```bash
./gradlew clean
./gradlew :app:assembleDebug
```

On Windows:

```powershell
.\gradlew.bat clean
.\gradlew.bat :app:assembleDebug
```

### Install on a connected device

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Alternatively, open the project in Android Studio, select the `app` run configuration, and run it on an emulator or physical device.

### Network access

The application requires internet connectivity to search for cities and retrieve forecasts.

The Android manifest must include:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

No user authentication or API key configuration is required for the standard endpoints used here.

---

## 5. How to Run Tests and Testing Strategy

Testing is organized around the architecture boundaries.

The objective is to validate business behavior independently of Android UI and external network services.

### Run all unit tests

```bash
./gradlew test
```

### Run individual module tests

```bash
./gradlew :feature:search:domain:test
./gradlew :feature:search:data:test
./gradlew :feature:search:ui:test

./gradlew :feature:recommendation:domain:test
./gradlew :feature:recommendation:data:test
./gradlew :feature:recommendation:ui:test
```

### Testing strategy

#### Domain tests

Test business rules without Android dependencies or real API calls.

Search tests should cover:

- Trimming search input.
- Minimum query length validation.
- Successful search results.
- Empty search results.
- Repository failure propagation.

Recommendation tests should cover:

- Individual activity scoring.
- Ranking and deterministic ordering.
- Missing weather data.
- Score normalization.
- Confidence calculation.
- Invalid coordinates.
- Empty forecast results.

#### Data tests

Test API-to-domain mapping and repository behavior.

Examples:

- Valid geocoding response mapping.
- Missing optional city fields.
- Invalid coordinates.
- Forecast date parsing.
- Forecast arrays with missing or incomplete values.
- HTTP error handling.
- Network failure handling.
- Serialization failure handling.
- Coroutine cancellation propagation.

MockK can isolate repository dependencies. MockWebServer can be used to test actual HTTP request construction and response parsing without relying on the live service.

#### ViewModel tests

Use `kotlinx-coroutines-test` and a controlled dispatcher.

Test:

- Loading state.
- Successful state.
- Empty state.
- Error state.
- Search debounce behavior.
- Retry behavior.
- Day selection.
- Avoiding unnecessary requests for invalid search input.

#### UI tests

Compose UI tests should verify:

- Search input and city result rendering.
- Loading, empty and error states.
- Retry interaction.
- Day selection.
- Activity ranking display.
- Weather summary rendering.

### Verification policy

A successful compilation and passing tests should be verified against the actual project before submission.

The presence of test source files alone should not be treated as evidence that the application builds or that the tests pass.

---

## 6. API Usage Notes

### Geocoding API

Endpoint:

```http
GET https://geocoding-api.open-meteo.com/v1/search
```

Parameters:

| Parameter | Description |
|---|---|
| `name` | City name entered by the user |
| `count` | Maximum number of results |
| `language` | Response language |
| `format` | Response format |

The response provides information such as:

- City name.
- Geographical coordinates.
- Country.
- Country code.
- Administrative region.
- Timezone.

The application maps the API response into its own `City` domain model.

Optional fields are handled as nullable values.

### Forecast API

Endpoint:

```http
GET https://api.open-meteo.com/v1/forecast
```

The request uses:

- `latitude`
- `longitude`
- `daily`
- `forecast_days=7`
- `timezone`
- Temperature, wind and precipitation units

Daily variables requested:

```text
weather_code
temperature_2m_max
temperature_2m_min
precipitation_sum
precipitation_probability_max
snowfall_sum
wind_speed_10m_max
wind_gusts_10m_max
sunshine_duration
```

The expected units are:

| Variable | Unit |
|---|---|
| Temperature | °C |
| Precipitation | mm |
| Precipitation probability | % |
| Snowfall | cm |
| Wind speed | km/h |
| Wind gusts | km/h |
| Sunshine duration | seconds |

The response contains daily values represented as parallel arrays. The data mapper associates values using their corresponding date index.

Missing optional measurements are represented as `null` rather than being interpreted as zero.

### Timezone handling

The selected city's timezone is passed to the forecast API.

The API's daily date values are parsed as `LocalDate`. These represent calendar dates for the requested location and should not be converted to UTC dates for display.

### Error handling

The repository layer translates technical failures into application-level errors.

Examples:

| Failure | Application error |
|---|---|
| No network connection | Network unavailable |
| Server failure | Service unavailable |
| Invalid response | Invalid response |
| Other unexpected failures | Unknown error |

Coroutine cancellation is propagated instead of being converted into an ordinary application error.

---

## 7. Activity Recommendation Logic

The recommendation engine evaluates every forecast day independently.

For each day, it calculates a suitability score for each supported activity and ranks the activities from highest to lowest score.

### Scoring approach

Each activity has its own scorer implementing a common activity scoring contract.

The scoring logic uses activity-specific weather factors rather than applying one generic weather score to every activity.

A score is normalized to a range of 0–100.

A higher score means the available forecast conditions are more suitable according to the application's heuristics.

### Example evaluation factors

| Activity | Relevant conditions | General suitability considerations |
|---|---|---|
| Skiing | Temperature, snowfall | Prefer suitable temperatures and snowfall |
| Surfing | Wind and precipitation/weather conditions | Evaluate relevant wind and weather conditions |
| Outdoor sightseeing | Temperature, rain, wind, sunshine | Prefer comfortable conditions with lower weather disruption |
| Indoor sightseeing | Rain, temperature and other outdoor conditions | More suitable when outdoor conditions are less favorable |

The exact thresholds and weights are application heuristics. They should be treated as configurable product decisions, not universal scientific or safety standards.

### Missing data handling

Missing measurements should not automatically be treated as zero.

The scoring implementation uses the available measurements and normalizes the result against the weights of the measurements that are present.

Conceptually:

```text
Normalized score =
    (Weighted score from available measurements
     / Total weight of available measurements)
    * 100
```

This prevents missing values from being silently interpreted as favorable or unfavorable weather.

### Confidence

Each score also has a confidence classification.

Confidence represents the coverage of relevant weather inputs used by the scorer:

- High: sufficient relevant input coverage.
- Medium: partial input coverage.
- Low: limited input coverage.

Confidence is separate from the suitability score.

A high suitability score with low confidence should not be interpreted as equally reliable as a high score supported by more complete data.

### Ranking

The recommendation engine:

1. Evaluates all supported activities for a forecast day.
2. Produces a score, confidence level and explanation for each activity.
3. Sorts activities by descending score.
4. Applies deterministic tie-breaking for equal scores.
5. Preserves the forecast's chronological order across days.

The UI displays the ranking along with explanations and relevant limitations.

### Important limitations

Weather alone cannot determine:

- Actual snow depth or slope conditions.
- Wave height, swell direction or local surf conditions.
- Trail closures or outdoor access restrictions.
- Venue opening hours or availability.
- Local warnings and safety advisories.

The application should therefore present recommendations as weather-based suggestions, not safety assessments.

---

## 8. Assumptions Made

The implementation is based on the following assumptions:

1. A city name is sufficient to initiate a geocoding search.
2. The user selects a city from the returned results rather than relying on an ambiguous free-text location.
3. The selected city's coordinates are used for forecast retrieval.
4. The application requests a seven-day daily forecast.
5. The standard Open-Meteo endpoints are sufficient; no custom backend is required.
6. The application uses Celsius, kilometres per hour and millimetres as its weather units.
7. Missing optional forecast fields are valid and should not cause the entire forecast to fail.
8. Daily forecast dates should be interpreted in the selected city's timezone.
9. All four activity categories are evaluated independently for every available forecast day.
10. Recommendation scores are heuristic values intended to help compare activities.
11. A weather forecast cannot establish the real-world safety or availability of an activity.
12. Internet access is required for live city searches and forecast retrieval.

---

## 9. Trade-offs and Omissions

### Modularization versus initial complexity

The application uses separate modules for feature UI, domain and data layers.

This increases the initial Gradle configuration and dependency management effort compared with a single-module application.

The benefit is clearer ownership, testability and separation of concerns as the application grows.

### No custom backend

Using Open-Meteo directly keeps the implementation simple and avoids maintaining server infrastructure.

The trade-off is that API availability, response behavior and service limits are outside the application's control.

### Heuristic recommendation model

A transparent weighted scoring approach is easier to understand, test and maintain than a machine-learning-based recommendation system.

However, it cannot account for every regional or activity-specific condition.

### No user accounts

The application does not require login or user profiles. Personal preferences and saved trips are outside the current scope.

### Offline support

Offline caching is a potential enhancement, but it should not be considered implemented unless a persistent cache, cache freshness policy and offline UI behavior have actually been added and tested.

### No live activity or venue data

The application does not retrieve venue opening hours, ticket availability, ski resort status or surf reports.

### No background refresh

Forecast retrieval is initiated through the application flow. Scheduled background refresh is not required for the current scope.

---

## 10. Production-Readiness Notes

The project establishes several foundations for production-quality development, but further work is required before treating it as production-ready.

### Areas already addressed in the design

- Separation of UI, domain and data layers.
- Feature-based modularization.
- Repository abstractions.
- Dependency injection.
- Structured result and error handling.
- Coroutine cancellation propagation.
- Input validation.
- Explicit loading, success, empty and error states.
- Handling of missing weather measurements.
- Unit-testable recommendation logic.

### Further work recommended

**Networking**
- Add appropriate retry and backoff policies for transient failures.
- Review timeout values and request cancellation.
- Add request-level observability without logging sensitive data.
- Test rate-limit and server-error behavior.
- Validate API response changes.

**Data and reliability**
- Add persistent forecast caching.
- Define cache expiration and stale-data behavior.
- Support offline access to the most recently retrieved forecast.
- Add explicit refresh behavior.
- Review malformed and partial API responses.

**Recommendation quality**
- Validate thresholds against real-world domain knowledge.
- Add region-specific rules where appropriate.
- Include local safety alerts and activity-specific external conditions before making stronger recommendations.
- Document scoring weights and confidence thresholds.

**Performance**
- Avoid unnecessary recompositions.
- Keep network operations outside the main thread.
- Review list keys and state ownership.
- Monitor memory use and application startup.
- Measure actual performance rather than relying only on code-level assumptions.

**Observability**
- Add crash reporting and structured error monitoring.
- Monitor API failure rates and response latency.
- Record recommendation-engine diagnostics in a privacy-conscious way.

**Security and release**
- Review dependency versions and vulnerability reports.
- Configure release signing.
- Enable appropriate release build optimizations.
- Validate manifest configuration and backup behavior.
- Test on multiple Android API levels and device configurations.

Production readiness should be established through verified builds, automated tests, device testing and operational validation, not architecture diagrams alone.

---

## 11. Cross-Platform Delivery Notes

The current implementation is a native Android application built with Kotlin and Jetpack Compose.

The business logic has been separated from Android-specific UI and networking implementation to make future cross-platform delivery easier.

### Potential Kotlin Multiplatform direction

A future Kotlin Multiplatform implementation could share:

- City and weather domain models.
- Repository contracts.
- Activity recommendation engine.
- Scoring algorithms.
- Input validation.
- Platform-independent unit tests.

Platform-specific implementations would provide:

- Networking.
- Persistent storage.
- UI.
- Lifecycle integration.
- Dependency injection where platform-specific behavior is required.

### iOS implementation

An iOS application could use SwiftUI for the interface while consuming shared Kotlin domain logic through Kotlin Multiplatform.

The iOS UI would be responsible for:

- City search presentation.
- Navigation.
- Forecast presentation.
- Loading and error states.
- Accessibility and native interaction patterns.

The recommendation engine could be shared to maintain consistent scoring behavior between Android and iOS.

This is a proposed extension path, not an implemented iOS application.

---

## 12. AI Usage Disclosure

AI tools were used as development assistance during the project for:

- Exploring architecture and modularization decisions.
- Reviewing implementation approaches.
- Drafting parts of the application code.
- Identifying potential edge cases.
- Preparing technical documentation.

AI-generated suggestions and code are not treated as verified implementation.

The developer remains responsible for:

- Reviewing generated code.
- Checking API contracts against official documentation.
- Building and running the application.
- Executing automated tests.
- Validating recommendation behavior.
- Correcting compilation, runtime and logical issues.

No claim of successful compilation, test execution or production readiness should be made unless it has been independently verified.

---

## Final Note

tripPlanner is designed to demonstrate practical Android engineering skills through modular architecture, clear domain boundaries, maintainable networking, testable recommendation logic and a native Compose interface.

The primary focus is correctness, separation of concerns, explainable recommendations and maintainability rather than visual complexity.
