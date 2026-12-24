# Telegram Research Sender

A small Android Studio Kotlin project for manually sending text entered in its own test screen to a Telegram bot.

## Safety boundary
This app does **not** implement a system-wide keylogger, Accessibility-service capture, notification scraping, clipboard surveillance, or background collection from other apps. It sends only the text the user enters on this screen after tapping the Send button.

## Build locally
1. Open this folder in Android Studio.
2. Let Gradle sync.
3. Select **Build > Build APK(s)**.
4. Install the debug APK from `app/build/outputs/apk/debug/`.

## Automatic APK build
GitHub Actions builds the debug APK on pushes and pull requests to `main`, and can also be started manually:
1. Open the repository's **Actions** tab.
2. Select **Build Android APK**.
3. Tap **Run workflow**.
4. Open the completed run and download the `TelegramResearchSender-debug` artifact.

## Telegram setup
1. Create a bot with `@BotFather` and copy its token.
2. Open the bot chat and send it `/start`.
3. Obtain your own chat ID using a trusted Telegram bot/API method.
4. Enter the token, chat ID, and a test message in this app.
5. Tap **Send test text to Telegram**.

The token is entered at runtime and is not hard-coded in the source. Do not share the APK containing your bot token or publish your token. If a token is exposed, revoke it with BotFather.
