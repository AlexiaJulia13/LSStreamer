# iTunesSearchLS

A native Android music discovery and trivia application developed in Java as part of the *Programming Projects II* course. The app integrates with the **iTunes Search API** to browse songs and albums, play audio previews, persist favorite tracks locally in **SQLite**, and challenge users with a **Guess the Song** quiz game.

**Authors:** Alexia Julià, Elia Yubero, Pere Grau, and Elena Balfagón

---

## Features

- **Song & Album Search:** Query tracks and albums in real time through the iTunes Search API with pagination and dedicated full-list views (`SearchFragment`, `ListSongsVertical`, `ListAlbumsVertical`).
- **Song & Album Details:** Inspect track and album metadata, browse album tracklists, play audio previews with `MediaPlayer`, and adapt UI accents dynamically using AndroidX `Palette` (`SongDetailFragment`, `AlbumDetailFragment`).
- **Favorites Library:** Bookmark favorite songs and manage them locally with instant visual feedback (`FavouriteSongsFragment`).
- **Guess the Song Game (`GuessSongFragment`):**
  - A 10-round audio quiz powered by the user's saved favorite songs.
  - If the user starts a game with fewer than 10 favorite songs, a warning is displayed; the user can still play, and remaining rounds repeat available tracks.
  - After 10 rounds, a final results screen summarizes the user's score (with confetti feedback via Konfetti).
- **Custom Animations (`app/src/main/res/anim`):**
  - **Animated Scrolling:** Subtle slide-in transitions (`slide_in_right.xml`, `slide_in_bottom.xml`, `slide_in_button.xml`) applied to new items as they enter the screen while scrolling vertically or horizontally through song and album lists.
  - **Favorites Toggle:** A scale-up and bounce-back animation (`zoom.xml`) on the star icon when adding an item to favorites.

## Local Database Architecture

The project specification required storing user data locally without external files (such as `SharedPreferences`). Prior to that recommendation, we designed a local **SQLite** database using Android's `SQLiteOpenHelper`, an approach approved by the course instructors:

- **`DBConnector`:** Manages database connectivity and schema creation for the `userDatabase` table.
- **`FavSongsManager`:** Encapsulates all queries, insertions, and operations on favorite songs.

## Tech Stack

- **Language:** Java (`sourceCompatibility` / `targetCompatibility` Java 11)
- **Android SDK:** Compile & Target SDK 35 (Android 15.0) · Min SDK 27 (Android 8.1)
- **Build System:** Gradle 9.4.1 · Android Gradle Plugin 9.2.1 (Kotlin DSL + Version Catalog)
- **Networking & JSON:** [Volley](https://developer.android.com/training/volley) · `org.json` · iTunes Search API
- **UI & Media:** Material Components · ConstraintLayout · RecyclerView · [Picasso](https://square.github.io/picasso/) · AndroidX Palette · `MediaPlayer` · [Konfetti](https://github.com/DanielMartinus/Konfetti)
- **Local Storage:** SQLite (`SQLiteOpenHelper`)

## Requirements & Setup

- **IDE:** Android Studio
- **JDK:** Java 25 (or JDK 17+)
- **Gradle:** 9.4.1 (managed via the Gradle Wrapper)
- **SDK:** Android 15.0 SDK (API 35)
- **Tested Device:** Pixel 7 (API 35)

### Running the Project

1. Clone the repository and open the project folder in **Android Studio**.
2. Wait for **Gradle Sync** to finish downloading dependencies.
3. Select an Android emulator or physical device running **API 27+** (recommended: Pixel 7, API 35) and click **Run**.
