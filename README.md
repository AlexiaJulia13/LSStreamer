# iTunesSearchLS

An Android music discovery and trivia app built with Java. Search the iTunes catalog for songs and albums, listen to previews, save favorite songs, and play a “Guess the Song” quiz using your favorites.

**Authors:** Alexia Julià, Elia Yubero, Pere Grau, and Elena Balfagón | **Course:** Programming Projects II

## Features

- **Search songs and albums:** Search the iTunes catalog, browse horizontal previews, and open paginated full lists.
- **Song and album details:** View metadata, browse an album’s tracklist, and play song previews.
- **Favorites:** Add and remove songs from a locally stored favorites library.
- **Guess the Song:** Play a 10-round audio quiz based on favorite songs. The app asks whether to continue if there are fewer than 10 favorites; tracks may repeat in that case. Correct answers trigger confetti, and a results screen shows the final score.
- **Animations:** Song and album lists use slide-in transitions. Adding a favorite from the song details screen animates the star.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/search.png" width="200" alt="Searching songs and albums"><br>Search</td>
    <td align="center"><img src="screenshots/song-details.png" width="200" alt="Song details and preview controls"><br>Song details</td>
    <td align="center"><img src="screenshots/guess-song.png" width="200" alt="Guess the Song quiz"><br>Guess the Song</td>
  </tr>
</table>

## Technology

- **Language:** Java (source and target compatibility 11)
- **Android:** Compile/target SDK 35 (Android 15); minimum SDK 27 (Android 8.1)
- **Build:** Gradle 9.4.1 via the Gradle Wrapper; Android Gradle Plugin 9.2.1
- **Networking:** Volley with the iTunes Search and Lookup APIs
- **UI and media:** Material Components, ConstraintLayout, RecyclerView, Picasso, AndroidX Palette, and `MediaPlayer`
- **Quiz effects:** Konfetti
- **Persistence:** SQLite through `SQLiteOpenHelper`

Favorites are stored in the `favMusic` table in the local `userDatabase` database. `DBConnector` creates the database schema, and `FavSongsManager` handles favorite-song queries and updates.

## Requirements

- Android Studio
- JDK 17 or newer
- Android SDK Platform 35
- An emulator or device running Android 8.1 (API 27) or newer

The project has been tested on a Pixel 7 running API 35.

## Build and run

1. Clone the repository and open it in Android Studio.
2. Allow Gradle Sync to complete.
3. Select an emulator or connected device running API 27 or newer.
4. Run the `app` configuration.

To run the local unit tests from the project root:

```bash
./gradlew test
```
