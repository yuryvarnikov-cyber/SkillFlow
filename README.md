# SkillFlow MVP v0.1

Android prototype for a 30-minute morning skill-training program.

## Included

- Rolling schedule: `A -> B -> C -> LIGHT -> A -> B -> REST`.
- Skipped calendar days do not advance the queue.
- Pause states for illness and injury.
- Automatic warm-up: 5-second transition -> timed exercise -> next exercise.
- Warm-up variants A/B/C with no handstands in the warm-up.
- Main workouts for one-arm handstand, planche, press/compression, HSPU and spring blocks.
- For holds, the running timer is only a reference: after the set, actual time is entered manually in 0.5-second steps.
- Reps are entered manually.
- Rest timer runs while the result is being entered.
- Right/left one-arm results are stored separately.
- Room database and basic statistics.
- Android Auto Backup rules for the database/preferences.
- Media3 loop-video component ready for exercise videos.

## Exercise videos

Place short silent loop videos in:

`app/src/main/assets/videos/`

Then set `videoAsset` in `WorkoutCatalog.kt`, for example:

```kotlin
WarmupExercise(
    id = "inchworms",
    name = "Inchworms",
    seconds = 30,
    hint = "...",
    videoAsset = "videos/inchworms.mp4"
)
```

## Automatic APK build

The repository includes `.github/workflows/android.yml`.

After files are pushed to `main`, open **Actions -> Build Android APK**. When the run is green, download the artifact **SkillFlow-debug-apk**. It contains `app-debug.apk`.

Google Drive manual backup/restore is planned for a later iteration because it needs the final Google/OAuth application configuration.
