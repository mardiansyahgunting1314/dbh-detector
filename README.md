# DBH Meter

An Android app that estimates a tree's **DBH** (trunk diameter at breast height, 1.3 m above the ground) from a
single photo. It works offline, needs no account and no reference card. The app is available in English and Indonesian.

<p>
<img src="docs/screenshots/phone-intro.png" width="180" alt="Introduction">
<img src="docs/screenshots/phone-camera.png" width="180" alt="Camera with guide lines">
<img src="docs/screenshots/phone-result.png" width="180" alt="DBH result with both trunk edges marked">
<img src="docs/screenshots/phone-list.png" width="180" alt="List of measured trees">
</p>
<img src="docs/screenshots/tablet-result.png" width="560" alt="DBH result on a tablet">

The trunk in these screenshots is a drawn test image, not a real tree.

## How to measure

1. Stand **1 metre** from the trunk, counted from the camera to the front of the trunk.
2. Hold the phone upright at chest height, 1.3 m.
3. Put the line on the middle of the trunk and take the photo.
4. Check the two lines on the trunk's edges, drag them if needed, and save.

**The result is an estimate.** Standing 10 cm too close or too far changes it by about 10%. The formula is tested
against known sizes, but the accuracy on real trees has not yet been checked with a measuring tape.

## Features

- Finds the trunk's edges automatically; both can be dragged.
- Never guesses: when no trunk is found, no DBH is shown until you have placed both lines yourself.
- Keeps a list of trees with photo, name or species, and note.
- Exports all trees and photos as one ZIP, saved to the phone or shared.
- Resets the data only after an export was saved and checked.
- Works on phones and tablets, in portrait and landscape.
- Stores data and photos on the phone only. The app has no internet permission.

## How it is calculated

The visible edges of a trunk are where the line of sight just touches the bark. With `d` = 100 cm and `a` = half the
angle between the two edges:

```
DBH = 2 · d · sin(a) / (1 − sin(a))
```

The angle comes from the camera's focal length and sensor size at 1x zoom. If a phone does not report them, the app
says so and shows no number. See [`Dbh.kt`](app/src/main/java/com/treemonitoring/measure/Dbh.kt) and
[`TrunkEdges.kt`](app/src/main/java/com/treemonitoring/measure/TrunkEdges.kt).

## Export and reset

An export is a file named `DBH-Meter_<date-time>.zip` with `data-pohon.csv` ("tree data") and a `foto/` ("photos")
folder. The CSV is UTF-8 with commas and decimal points, and has these columns:

| Column | Meaning |
|---|---|
| `no` | Row number |
| `nama` | Name or species |
| `dbh_cm` | DBH in centimetres |
| `jarak_ukur_m` | Measuring distance in metres |
| `tanggal_jam` | Date and time |
| `catatan` | Note |
| `foto` | Path of the photo inside the ZIP |
| `tepi_kiri`, `tepi_kanan` | Left and right trunk edge, from 0 to 1 of the photo's width |

**Reset data** opens only after **Save to phone** has finished and the file was read back complete. Adding or deleting
a tree locks it again until the next export. The ZIP itself is never deleted by a reset. Sharing alone does not open
the reset, because the app cannot know whether the file arrived.

## Install

Copy the APK to the phone, open it, and allow installing from that source. Android 7.0 (API 24) or newer is required.

## Build

You need JDK 17 and Android SDK 35.

```bash
git clone https://github.com/mardiansyahgunting1314/dbh-detector.git
cd dbh-detector
./gradlew testDebugUnitTest assembleRelease
```

The APK is written to `app/build/outputs/apk/release/`. It is signed with `~/.android/debug.keystore` when that file
exists, and is unsigned otherwise.

## License

[MIT](LICENSE). Made by Mardiansyah Gunting, <https://github.com/mardiansyahgunting1314>.

Uses AndroidX, Jetpack Compose, CameraX, Kotlin and Coil (Apache License 2.0).
