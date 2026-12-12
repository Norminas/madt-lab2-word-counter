# Lab 3 — Testing Word Counter

The tests exercise the [Lab 2 application](https://github.com/Norminas/madt-lab2-word-counter/tree/64a05c7e97a56a849d78854d3ad80075f86b2202). Run the commands below from the project root in PowerShell after completing the [Android Studio setup](README.md#run-in-android-studio). Allow internet access for the first run so Gradle and Robolectric can download their dependencies.

## Local tests and coverage

Run this command on the computer. It does not need a connected Android device.

```powershell
.\gradlew.bat :app:verifyWordCounterCoverage
```

| Test class | What it checks |
| --- | --- |
| [TextMetricsTest](app/src/test/java/com/example/wordcounter/TextMetricsTest.java) | Both assignment examples, blank and invisible input, decimals, Unicode letters, punctuation and sentence boundaries |
| [CounterViewModelTest](app/src/test/java/com/example/wordcounter/CounterViewModelTest.java) | The initial session, preservation of the original text and the order of earlier results |
| [MainActivityTest](app/src/test/java/com/example/wordcounter/MainActivityTest.java) | Activity behavior on a simulated Android system, including draft protection, accessible history actions, screen recreation and keyboard spacing |

JUnit runs the tests. Robolectric supplies the Android environment for the Activity tests. JaCoCo records which parts of the app the local tests execute. The verification task fails if an application class or method is missed.

The report uses the debug Java compiler output from the app. It includes the Activity, its text watcher, the view model, its history entry and the counter. Android libraries, test classes and the generated resource class are outside that output. The emulator results are measured separately.

Class and method coverage answer whether the tests reached each class and method. The assertions check behavior. For example, `12.50` counts as one word and one number, and the decimal point is punctuation without ending a sentence.

### Reading the report

Open `app/build/reports/tests/testDebugUnitTest/index.html` to see the individual tests. Open `app/build/reports/jacoco/wordCounterCoverage/html/index.html` to explore the coverage numbers and the source lines behind them.

The local run passed all 17 tests. Its coverage report matched the five classes compiled from the application sources.

| Class in the report | Methods covered |
| --- | ---: |
| `TextMetrics` | 5 of 5 |
| `CounterViewModel` | 2 of 2 |
| `CounterViewModel$Entry` (one history entry) | 1 of 1 |
| `MainActivity` | 20 of 20 |
| `MainActivity$1` (the text change listener) | 4 of 4 |
| **Total** | **32 of 32** |

JaCoCo counts constructors and some callbacks as methods. These totals describe the current code. Rerun the verification task after making changes.

## Emulator scenarios

Start an emulator in Android Studio's Device Manager. Find its serial with `adb devices`, or run `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices` for the default Windows SDK location. Replace `emulator-5554` below with that serial. The command selects only that emulator and restores the previous setting afterwards.

Use a test emulator. Gradle installs the app and its test package for the run and may remove them afterwards.

```powershell
$previousSerial = $env:ANDROID_SERIAL
try {
    $env:ANDROID_SERIAL = "emulator-5554"
    .\gradlew.bat :app:connectedDebugAndroidTest
} finally {
    $env:ANDROID_SERIAL = $previousSerial
}
```

[WordCounterUiTest](app/src/androidTest/java/com/example/wordcounter/WordCounterUiTest.java) uses Espresso to interact with the app and check the visible results.

| Scenario | Expected behavior |
| --- | --- |
| Count `Good morning` | All five results and the saved summary agree. |
| Count blank text after a valid count | The error appears and the earlier history stays intact. Editing clears the error. |
| Edit and count again | Editing clears the old results. Recounting puts the newest entry first. |
| Generate samples | Generating changes the input. Only **Count** saves a result. |
| Clear an uncounted draft | **Cancel** preserves the draft. **Discard** clears it. |
| Restore an older entry | The text and counts return without adding a duplicate. |
| Recreate the Activity | The input, results and history survive recreation. |

All seven scenarios passed on the Small Phone emulator running Android 15 (API 35), with no failures or skipped tests. Open `app/build/reports/androidTests/connected/debug/index.html` after the run to see each result. The history checks scroll the target row into view between the system bars before checking it or tapping it.
