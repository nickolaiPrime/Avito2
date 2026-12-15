# Avito2 — Ads Feed

## About

Avito2 is an Android application with a feed of ads, developed as a learning project for the P3 “Ads Feed” assignment.

The app loads 1,200 ads from a local JSON file and displays them as cards. The feed supports search, category filtering, and paginated loading.

## Tech stack

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose with type-safe routes
- Paging 3
- Kotlin Coroutines and Flow
- Kotlinx Serialization
- Koin
- Coil 3
- JUnit 4
- GitHub Actions

## Implemented features

- Loading ads from a local JSON file.
- In-memory caching of the parsed ads list.
- Paginated feed using Paging 3.
- Search by title, description, and location.
- Debounced search input (300 ms).
- Immediate category filtering without waiting for the search debounce.
- Two-column grid of ad cards.
- Image loading with Coil 3.
- Loading, error, and empty states in the feed.
- Retry after loading errors.

## Architecture

The project is separated into three layers:

- `data` — data sources, DTOs, mappers, Repository implementation, and PagingSource.
- `domain` — domain models and Repository interfaces.
- `presentation` — Compose screens, UI components, and ViewModels.

The `AdsDataSource` interface separates the source of ads from the paging and repository logic. The current implementation reads the ads from a JSON file in the app assets and caches the parsed list in memory.

Koin is used for dependency injection.

## Pagination

The feed uses Paging 3 with the following configuration:

- `pageSize = 20`
- `initialLoadSize = 60`
- `prefetchDistance = 5`

The PagingSource handles page loading, previous and next keys, search, and category filtering.

## Testing

The project currently contains 9 JVM unit tests:

**AdsPagingSource — 7 tests**
- First page and next page loading.
- Previous page loading.
- Search by title.
- Filtering by category.
- Empty result.
- Error from the data source.

**FeedViewModel — 2 tests**
- Rapid search input is debounced.
- Category changes are applied immediately, without waiting for the search debounce.

GitHub Actions is configured to run `testDebugUnitTest` on pushes to `master` and on pull requests targeting `master`.

Repository and AdDetailsViewModel tests have not been added yet.

## Run locally

Requirements:
- Android Studio.
- JDK 17.
- Android SDK 37.

Clone the repository:

```bash
git clone https://github.com/nickolaiPrime/Avito2.git
cd Avito2
```

With an Android device connected or an emulator running:

```bash
./gradlew installDebug
```

On Windows:

```bash
gradlew.bat installDebug
```

## Release

[Avito2 v0.1.0 — download APK](https://github.com/nickolaiPrime/Avito2/releases/tag/v0.1.0)

## In progress

The `feature/ad-details` branch contains the initial implementation for the ad details feature:

- Type-safe navigation routes between the feed and ad details.
- Loading an ad by ID through the Repository.
- Ad details UI state and ViewModel, including loading, success, not-found, and error states.

The dedicated ad details Compose screen, its navigation integration, and unit tests are not finished yet.

## Planned

- Complete the ad details screen.
- Add pull-to-refresh.
- Add locally stored favorites.
- Add Repository and AdDetailsViewModel unit tests.
- Profile feed scrolling performance.
