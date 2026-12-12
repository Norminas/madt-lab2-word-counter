# Word Counter

Word Counter is an Android app for MADT Lab 2. It counts words, sentences, punctuation marks, numbers and letters. The interface and samples use English by default and switch to Lithuanian when the device language is Lithuanian.

[Lab 3 testing guide](TESTING.md) covers the automated checks, how to run them and how to read the coverage report.

## Run in Android Studio

1. In Android Studio with support for Android Gradle Plugin 9.5.3, choose **Open** and select the folder containing `settings.gradle.kts`.
2. Install **Android SDK Platform 37** through **SDK Manager** if needed. Let Gradle sync finish. The first sync may need internet access to download dependencies and JDK 25 for Gradle.
3. Select the **app** configuration and an emulator or connected device running Android 7.0 (API 24) or later. Click **Run** to build, install and open the app.

### Optional Windows build

After setup, open PowerShell in the project folder with Java available through `JAVA_HOME` or `PATH`. Build the debug APK with the included Gradle wrapper.

```powershell
.\gradlew.bat :app:assembleDebug
```

This creates `app/build/outputs/apk/debug/app-debug.apk` without launching the app.

## Count text

1. Type or paste text, or tap **Generate** to fill the field with a sample.
2. Tap **Count** to see all five results and add the text to **History**.
3. Edit the text or tap **Generate** for the next sample. The results reset to dashes until you tap **Count** again.

If the field is empty or contains only whitespace, control characters or invisible formatting such as zero-width spaces, **Count** shows a message and adds nothing to history.

## Examples from the lab brief

In a new session with the interface in English, tap **Generate** followed by **Count** for the first row. Repeat both steps for the second row.

| Text | Sentences | Words | Punctuation marks | Numbers | Letters |
| --- | ---: | ---: | ---: | ---: | ---: |
| Good morning | 1 | 2 | 0 | 0 | 11 |
| The war started on September 1. Sad. | 2 | 7 | 2 | 1 | 27 |

The brief’s third column lists 11 and 38, which do not match the punctuation counts. The app shows punctuation marks and letters separately.

## History and drafts

History lists the newest count first. Tap an entry to restore its full text and results without adding a copy. The **×** button clears the field and leaves history intact. History stays in memory across screen rotations and is lost when the session ends or Android stops the app process.

If you have an uncounted draft, tapping **×**, **Generate** or a history entry opens **Discard this draft?** Choose **Cancel**, then **Count** to keep the draft in history, or **Discard** to continue. You can replace a generated sample without a prompt until you edit it.

## How counting works

- **Words and numbers.** `123` counts as one number and one word. A single decimal point or comma between digits stays inside the number. `abc123` counts as two words and one number.
- **Sentences.** A word or number starts a sentence. A period, question mark, exclamation mark or ellipsis ends it. An unfinished sentence counts. A line break alone does not end a sentence, and periods in abbreviations can split one. `Ready?!` counts as one sentence with two punctuation marks.
- **Letters and punctuation.** Unicode letters include Lithuanian letters such as `ą` and `ė`. Each punctuation mark counts separately, including the decimal point in `12.5`, the apostrophe in `it's` and the hyphen in `second-hand`. Each of these examples counts as one word.
