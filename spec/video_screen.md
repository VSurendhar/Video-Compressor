# Video Compressor: Videos screen

**Status:** approved on 2026-12-22.

References: [design-system.html](design-system.html), [prototype](prototype/video-compressor.html), [roadmap.md](roadmap.md)

## 1. Scope

**In**

- The Videos (home) screen
- Asking for video access, including when Android will no longer show its dialog
- Listing the device's videos with folder, size and duration
- Folder chips, search, sort
- Picking one video, and the selection bar with **Next**
- The bottom navigation bar
- The app theme (colours, type, shapes, icons, mascot) that this screen needs

**Out** (each gets its own spec)

- Splash, Options, Compressing, Result, Saved, Settings
- **Next**, **Saved** and **Settings** open a placeholder screen for now

## 2. Screen layout

Top to bottom:

| Part | Content |
|---|---|
| Header | Mascot (42 dp, green grape, happy), "Videos", "Pick a video", search button, sort button |
| Search field | Only while search is open. Hint: "Search by name" |
| Folder chips | "All", then one chip per folder. Scrolls sideways |
| Grid | Two columns of video tiles |
| Selection bar | Only when a video is picked: "1 video selected", its size, clear button, **Next** |
| Bottom navigation | Videos (current), Saved, Settings |

Each tile shows the thumbnail with **size** (bottom left), **duration** (bottom right) and a check circle (top right), then the file name, then resolution and date ("4K · Today").

## 3. Permission

The header and bottom navigation always show. Until access is given, a card sits where the video tiles would be. Chips are hidden, and search and sort are disabled.

### Permission by Android version

| Android | Permission |
|---|---|
| 7 to 12L (API 24 to 32) | `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`) |
| 13 (API 33) | `READ_MEDIA_VIDEO` |
| 14 and later (API 34+) | `READ_MEDIA_VIDEO` and `READ_MEDIA_VISUAL_USER_SELECTED` |

### States

| State | When | What the user sees | Button |
|---|---|---|---|
| Ask | Not granted, Android can still show its dialog | Happy mascot. **"See your videos"**. "Allow access to the videos on this phone. They never leave your device." | **Allow access**: opens the system dialog |
| Blocked | Not granted, Android will not show the dialog again | Sleepy mascot. **"Video access is off"**. "Turn it on in Settings, under Permissions, to see your videos." | **Open Settings**: opens this app's settings page |
| Limited | Android 14+, user picked only some videos | Those videos, with a note above the grid: "Showing only the videos you picked." | **Manage**: opens the system picker again |
| Granted | Full access | The videos | none |

Rules:

- The dialog is never opened on its own. Only a tap opens it.
- "Android will not show the dialog again" is the used-up quota, normally after two refusals. Android has no direct check for this, so it is read from the rationale flag right after a request. Nothing is saved on the device.
  - A refused request where Android asks for a rationale stays in **Ask**.
  - A refused request where it does not means **Blocked**. This includes closing the very first dialog without choosing.
  - After an app restart the card is back in **Ask**. If access is still blocked, one tap on **Allow access** returns it to **Blocked**.
- Access is checked again every time the app returns to the front, so coming back from Settings updates the screen.
- If access is removed later, the card returns and the selection is cleared.

The design has no mock for this card. It uses the existing card (surface fill, 2 dp border, 20 dp radius, 16 dp padding), mascot (84 dp), Title and Body text, and the primary button (50 dp high, 16 dp radius).

## 4. Video data

Read from `MediaStore.Video`, on a background thread.

| Field | Source | If missing |
|---|---|---|
| Name | `DISPLAY_NAME` | File name from the URI |
| **Folder** | `BUCKET_ID`, `BUCKET_DISPLAY_NAME` | "Internal storage" |
| **Size** | `SIZE` | Read from the file; if still unknown, badge is hidden |
| **Duration** | `DURATION` | Read from the file; if still unknown, badge is hidden |
| Resolution | `WIDTH`, `HEIGHT` | Left out of the tile |
| Date | `DATE_TAKEN`, else `DATE_ADDED` | Left out of the tile |

- Includes internal storage and SD card.
- The list refreshes by itself when videos are added, deleted or renamed.
- A broken video still appears, with a plain placeholder instead of a thumbnail.

### Formats

| Value | Rule | Example |
|---|---|---|
| Size | 1000-based. GB with 2 decimals; MB whole from 100, else 1 decimal | 1.84 GB, 286 MB, 16.4 MB |
| Duration | `m:ss`, or `h:mm:ss` from one hour | 0:48, 52:00, 1:02:09 |
| Resolution | By shorter side: 2000+ "4K", 1400+ "1440p", 1000+ "1080p", 700+ "720p", else the number | 480p |
| Date | "Today", "Yesterday", "Nov 8", and "Nov 8, 2025" for other years | |

The prototype labels everything under 1000 as "720p" and never shows a year. Both rules are extended here because real libraries need it.

## 5. Folder chips, search, sort

**Folder chips**

- Built from the folders found on the phone: "All" first, then folders by number of videos.
- One chip is selected at a time.
- If the selected folder disappears, "All" is selected.

**Search**

- The search button opens the field and focuses it. Tapping it again closes it and clears the text.
- Matches the file name, ignoring case and spaces at either end. Results update while typing.
- Works together with the selected folder chip.

**Sort** (bottom sheet titled "Sort by")

| Option | Order |
|---|---|
| Newest first (default) | Date, newest at the top |
| Largest first | Size, biggest at the top |
| Longest first | Duration, longest at the top (not in the design) |
| Name | A to Z, ignoring case |

Picking an option closes the sheet.

**Selection:** tapping a tile picks it, tapping another moves the pick, tapping the same one removes it. It stays picked if search or a chip hides it.

Search text, folder, sort and selection survive rotation and the system closing the app in the background. They reset on a fresh start.

## 6. Other states

| State | What shows |
|---|---|
| Loading | Grey tile placeholders (not in the design) |
| Phone has no videos | Sleepy raisin mascot, "No videos on this phone yet." (text not in the design) |
| Search or chip has no results | Sleepy raisin mascot, "No videos match. Try another album or clear the search." |
| Reading videos failed | Sleepy mascot, "Couldn't load your videos." and **Try again** (not in the design) |

## 7. Design system

Values come from the prototype's app styles. CSS px become dp, and text uses sp.

**Theme:** dark only. Dynamic colour is turned off, and the template's purple colours are removed.

| Colour | Value | Use |
|---|---|---|
| Background | `#0A0A0B` | Screen and navigation bar |
| Surface | `#141415` | Cards, search, chips, icon buttons, sheet |
| Surface elevated | `#1D1D1F` | Sort rows, selection bar, thumbnail background |
| Surface bright | `#2A2A2D` | Pressed state |
| Border / strong | `#262628` / `#3A3A3E` | Dividers and cards / search field, selection bar |
| Primary / on primary | `#B4E763` / `#0F1A03` | Selection and main button / text on lime |
| Text primary / secondary / tertiary | `#F3F3F1` / `#A2A2A8` / `#7E7E85` | Titles / meta / hints |

**Type:** Bricolage Grotesque for the screen and sheet titles, Figtree for everything else. Both are bundled in the app so it works offline.

| Element | Size |
|---|---|
| Screen padding | 8 top, 20 sides, 32 bottom |
| Header | 56 min height; title 24/26 bold; subtitle 14/20 |
| Icon button | 44 square, 14 radius, 2 border |
| Search field | 46 high, 14 radius |
| Chip | 36 high, pill, 16 side padding, 14/20, 8 gap |
| Grid | 2 columns, 14 across, 26 down, 22 from chips |
| Thumbnail | 102 high, 14 radius; 2 lime ring when picked |
| Badge | 12/16 semibold, 8 radius, 72% black |
| Check circle | 22, 8 from the corner |
| Tile name / meta | 14/20 medium, one line / 12/16 |
| Selection bar | 22 radius, 2 border |
| Sort sheet | 28 top radius, 40 × 4 handle, 20/28 title, 18 radius rows |
| Bottom navigation | 22 icons, 12/16 labels, 2 top border |

**Icons:** drawn from the design's own paths (search, sort, check, close, grid, jar, gear), 24 grid, 2 round stroke. No Material icons.

**Mascot:** drawn in Compose from the design's SVG paths. It bobs gently (4 dp, 3.4 s) and squishes when tapped. Motion stops when system animations are off.

**Screen sizes:** real system bars replace the drawn status bar. On wide screens and in landscape the grid adds columns.

**Accessibility:** every button has a spoken label; a tile reads "name, size, duration, folder, selected"; touch targets are at least 44 dp.

## 8. Technical plan

- **Pattern:** MVI, per `.agents/skills`: `VideosState`, `VideosAction`, `VideosViewModel`, `VideosRoot`, `VideosScreen`.
- **Structure:** one `:app` module, with packages that can later become modules:
  - `core/designsystem`
  - `feature/videos/domain` (model, `VideoDataSource` interface)
  - `feature/videos/data` (MediaStore reader)
  - `feature/videos/presentation` (screen, ViewModel, UI model)
- **New libraries:** Koin (injection), Coil with `coil-video` (thumbnails), Lifecycle ViewModel Compose. Test: coroutines-test, Turbine.
- Permission requests live in the composable; the resulting state goes to the ViewModel.

### Build order

1. Theme, fonts, icons, mascot
2. MediaStore reader and model
3. Permission states
4. Grid, chips, selection, bottom navigation
5. Search and sort
6. Tests, then check on an emulator against the prototype

## 9. Done when

- [ ] First launch shows the card, and no system dialog until tapped
- [ ] Allow shows the videos without a restart
- [ ] After two refusals the card offers **Open Settings**, and turning access on there shows the videos on return
- [ ] Partial access on Android 14+ shows the picked videos and **Manage**
- [ ] Every tile shows the right size and duration, and every folder has a chip
- [ ] Search, all four sorts and the chips work together
- [ ] The screen matches the prototype side by side
- [ ] Unit tests cover formats, filtering, sorting and permission states
- [ ] Permission flow checked on API 24, 33 and 34+

## 10. Decisions

- The folder name shows in the folder chips only, not on each tile.
- Search matches the file name only.
- Sort has a fourth option, "Longest first".
- The app stays one Gradle module, split by packages.
