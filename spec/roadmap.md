# Video Compressor: Roadmap

Design references:

- [design-system.html](design-system.html): colours, typography, components, icons, mascot and screen mocks
- [prototype](<prototype/Raisin Video Compressor (max 2 videos) (1).html>): clickable walkthrough of Version 1 and Version 2

The app name is **Video Compressor**, including in screen text and the save folder (`Movies/Video Compressor`). "Raisin" is only the mascot's name.

## Version 1: Compress videos

### Flow

1. **Permission.** Ask for access to the videos on the device.
2. **Home (Videos tab).** Show the videos on the device with their details, such as size, length, resolution and date.
3. **Options.** Version 1 works on one video at a time. Tapping a video leads to its compression options. The compression choices open inline on this screen, one section at a time (not in a bottom sheet).
4. **Compressing.** Show the progress visualisation. The user waits on this screen until compression finishes: no back, no Cancel and no "Keep going in the background" button. If the user presses Home or locks the phone, compression continues with a progress notification, and reopening the app returns to this screen.
5. **Result.** Show previews of the original and the compressed video. With "Don't compress" (only the format or sound changes), there are no previews.

### Replacing the original

- Applies only if "Replace the original" was selected on the Options screen.
- The original is **permanently deleted**, not moved to the trash. Android may ask the user to confirm.
- There is no trash, Undo or restore.
- The original is deleted only when the user takes an action on the Result screen: going back or Share (including "Send to" an app).
- Leaving the app without taking an action does not delete it. If the app is closed first, the original is kept.

### Also part of Version 1 (from the design)

- Videos: search, sort, filter chips, Saved and Settings tabs
- Options: trim, estimated size, compression presets, format, remove sound, more settings (codec, date and location)
- Result: share
- Splash screen when the app opens
- Settings: default codec, keep date and location, "Pause when the phone gets hot" and "Notify me when a job finishes"
- Settings: a tip button ("Buy Raisin a snack")
- Failure states: target size missed, not enough space, failed job

## Version 2: Combine two clips

- Everything in Version 1
- Select up to two videos: each is compressed one after the other, or both are combined
- Combine exactly two clips into one video
- Trim each clip, swap their order, hard cuts only
- Output follows the first clip's size and settings (marked unconfirmed in the design)

## Screens without mocks

Splash, Saved, Settings and the failure states are shown only in the prototype. The progress notification has no mock in either file. The permission screen has no mock in either file and will be designed from the colours, typography and components in the design system.
