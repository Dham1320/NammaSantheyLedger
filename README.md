# Namma Santhe

Namma Santhe is now a native Android app written in Kotlin. It is a simple digital khata ledger for village market vendors to track credit, payments, customers, and reminders.

## What is included

- Native Android/Kotlin project
- Screenshot-inspired native UI with orange, purple, pink, and green dashboard screens
- Animated native UI cards, action tiles, and AI assistant banner
- On-device AI-style assistant for smart summaries, collection priority, reminders, and tips
- Rural-friendly voice guide that reads the next steps aloud
- Simple Mode for larger text, inputs, and touch targets
- AI daily collection plan with plain step-by-step actions
- OTP demo login for vendors and customers
- Kannada, Hindi, and English language switching
- Customer add, delete, search-by-list, and balance view
- Quick credit and payment entry
- Manual interest percentage entry for udhari balances
- Per-customer transaction history
- Daily summary with credit, payment, and outstanding totals
- Voice input using Android speech recognition
- Voice output using Android TextToSpeech
- WhatsApp and SMS payment reminders
- One-day, weekly, and monthly WhatsApp reminder scheduling
- Reminder notifications open WhatsApp with the payment message pre-filled
- SharedPreferences persistence with JSON, so the app works offline

## Project structure

```text
.
+-- app/
|   +-- build.gradle.kts
|   +-- src/main/
|       +-- AndroidManifest.xml
|       +-- java/com/nammasanthe/ledger/
|       |   +-- MainActivity.kt
|       |   +-- ReminderReceiver.kt
|       +-- res/
|           +-- drawable/
|           +-- values/
+-- build.gradle.kts
+-- gradlew.bat
+-- gradle/wrapper/
+-- settings.gradle.kts
+-- gradle.properties
+-- README.md
```

## Open in Android Studio

1. Open Android Studio.
2. Choose **Open** and select this folder: `C:\Users\dhamm\Downloads\NammaSanthey`.
3. Let Gradle sync finish.
4. Connect a phone or start an emulator.
5. Press **Run**.

The app package is:

```text
com.nammasanthe.ledger
```

## Build from terminal

This workspace includes a Gradle wrapper. Java was not available on PATH in the terminal used by Codex, but Android Studio includes a bundled JDK and can run the project directly.

From Android Studio's terminal, or any terminal where Java/JDK is configured, build with:

```powershell
.\gradlew.bat assembleDebug
```

If Java is not on PATH but Android Studio is installed in the default location, use:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug
```

## Notes

- Demo OTP is shown as a toast and spoken aloud.
- Data is stored locally on the device.
- WhatsApp reminders require WhatsApp to be installed. Android/WhatsApp do not allow fully silent message sending, so scheduled reminders open WhatsApp with the message pre-filled for one-tap sending.
- Voice input quality depends on the Android speech services installed on the device.
