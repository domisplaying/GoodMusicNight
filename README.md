# GoodMusicNight

An Android music player application built to help users play soothing songs while falling asleep, featuring a built-in sleep countdown timer, repeat/shuffle controls, volume & seek controls, and a favourites playlist.

> **Runnability Status (❌ Not Runnable in Browser):** `GoodMusicNight` is a native **Android Java** app (Android SDK 30, `AppCompatActivity`, `android.media.MediaPlayer`, `android.media.AudioManager`, and Android XML layouts). It cannot run directly in a web browser and requires **Android Studio** (or an Android device/emulator) to build and run. *(Note: the hardcoded 2022 Spotify 30-second preview URLs in `SongCollection.java` may also expire over time unless replaced with local/hosted MP3 files.)*

## Context

My very first software project and introduction to programming during Year 1 at Temasek Polytechnic (**COMT — Computational Thinking**), focused on core Java programming concepts, object-oriented design, and Android UI fundamentals.

## Technologies Used

| Layer | Technologies |
| --- | --- |
| **Language & Platform** | Java 8, Android SDK (Compile/Target SDK 30, Min SDK 16) |
| **UI & Layout** | AndroidX (`AppCompatActivity`, `ConstraintLayout`, `RecyclerView`), Material Components, XML layouts |
| **Audio & Timers** | `android.media.MediaPlayer`, `android.media.AudioManager`, `android.os.CountDownTimer`, `SeekBar` |
| **Build System** | Gradle (`com.android.application`) |

## How It Works

### 1. Song Library & Selection (`MainActivity.java`, `SongCollection.java`, `Song.java`)
- `SongCollection` initializes an array of `Song` models (`id`, `title`, `artist`, `fileLink`, `songLength`, `drawable` cover art).
- `MainActivity` displays the track list and launches `PlaySongActivity` with the selected song's index via an Android `Intent` bundle, or adds tracks to `MainActivity.favList` and opens `FavouriteActivity`.

### 2. Playback, Sleep Timer & Audio Controls (`PlaySongActivity.java`)
- Uses `MediaPlayer` to stream track audio, syncs a `SeekBar` every second via a `Handler` runnable, and binds a hardware-synced volume slider via `AudioManager`.
- Supports **Play/Pause**, **Next/Previous**, **Repeat**, and **Shuffle** (`Collections.shuffle` on `shuffleList`).
- Includes a **Sleep Countdown Timer** (`CountDownTimer`) where users enter minutes, start/pause, or reset a timer designed to stop music playback while sleeping.

### 3. Favourites Playlist (`FavouriteActivity.java`, `SongAdapter.java`, `MyView.java`)
- Uses a `RecyclerView` with `LinearLayoutManager` and `SongAdapter` to render saved tracks and clear all favourites on demand.

## Project Structure

```text
GoodMusicNight/
├── app/
│   ├── build.gradle                         # Android SDK 30 & AndroidX dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/musicstream/
│       │   ├── MainActivity.java            # Home song picker & favourites entry
│       │   ├── PlaySongActivity.java        # MediaPlayer, SeekBar, Shuffle/Repeat & Sleep Timer
│       │   ├── FavouriteActivity.java       # RecyclerView favourites screen
│       │   ├── Song.java                    # Song model
│       │   ├── SongCollection.java          # Track catalog & next/prev helpers
│       │   ├── SongAdapter.java             # RecyclerView adapter
│       │   └── MyView.java                  # ViewHolder
│       └── res/                             # XML layouts & album artwork drawables
└── README.md
```

## Running Locally (Android Studio)

1. Clone the repository:
   ```bash
   git clone https://github.com/domisplaying/GoodMusicNight.git
   ```
2. Open the folder in **Android Studio**.
3. Let Gradle sync (install Android SDK 30 if prompted).
4. Run the `app` configuration on an Android emulator or physical Android device.
