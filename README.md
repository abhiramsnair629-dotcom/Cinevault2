# CineVault — Native Android starter project

CineVault is a Kotlin + Jetpack Compose Android app with a Room database for an offline-persistent personal movie/series library.

## Features included
- Search movies and TV series using The Movie Database (TMDB) multi-search API.
- Save titles to a local Room database.
- Separate Home, Yet to Watch, and Watched views.
- Mark/unmark watched status and remove titles.
- Back arrow at the top-left of the search screen returns to Home.
- Saved titles and their metadata remain available offline. Poster images need an internet connection unless cached by Coil.

## Enable online search
TMDB requires a free API key:
1. Create an account at https://www.themoviedb.org/
2. Request an API key from Account Settings → API.
3. Open the project root `gradle.properties`.
4. Add this line, replacing the value:
   `TMDB_API_KEY=YOUR_TMDB_V3_API_KEY`
5. Sync Gradle and run the app.

Without a key, the app still opens and the local library works; online search shows a setup message.

## Build in Android Studio
1. Install Android Studio (current stable) and Android SDK 35.
2. Open the `CineVault` folder.
3. Let Gradle sync.
4. Add the TMDB key as described above.
5. Connect an Android phone with USB debugging enabled, or start an emulator.
6. Press Run.

To create an APK: Build → Build Bundle(s) / APK(s) → Build APK(s).

## Notes
- The database is stored privately on the device as `cinevault.db`.
- Uninstalling the app or clearing its storage deletes the local library. Back it up before doing either.
- Search requires internet; saved library entries are local and available offline.
- TMDB attribution and API terms apply. This is an independent fan-made tracker and is not endorsed by TMDB.
