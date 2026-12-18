# Device Back

A personal, self-hosted Android app that automatically backs up new photos
and videos from your own device to your own Telegram channel, using your
own bot.

**Scope, by design:** this app only reads photo/video metadata it has
explicit runtime permission for, and only uploads those files. It does
**not** read call logs, SMS, contacts, or location, and it has no remote
command channel — nobody but you (the person who builds and installs it)
can start, stop, or configure it. The persistent notification shown while
it runs cannot be hidden; that's intentional.

## How it works

1. You fork/clone this repo.
2. You create your own Telegram bot (`@BotFather` → `/newbot`) and your own
   private channel, and add that bot as an admin of the channel.
3. You add the secrets below to **your** repo's Settings → Secrets and
   variables → Actions.
4. You run the "Build signed APK" workflow (Actions tab → Build signed APK
   → Run workflow, or just push to `main`).
5. You download the `device-back-release` artifact, install it on **your
   own device**, open it, grant the two permissions it asks for, and tap
   **Start backup**.

Because the bot token and channel ID are baked into the APK at build time
from your secrets, each person who wants to use this needs to build their
own copy — there's no shared server and no shared token.

## Required GitHub secrets

| Secret | What it is |
|---|---|
| `BOT_TOKEN` | Your Telegram bot's API token from @BotFather |
| `CHANNEL_ID` | Your channel's numeric ID (e.g. `-1001234567890`) |
| `KEYSTORE_BASE64` | Your `.jks`/`.keystore` file, base64-encoded (`base64 -w0 your.keystore`) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |

If you don't have a keystore yet:
```bash
keytool -genkeypair -v -keystore release.keystore -alias devicebackkey \
  -keyalg RSA -keysize 2048 -validity 10000
```

## Security notes

- The bot token and channel ID are stored base64-encoded in `BuildConfig`
  rather than as a raw string literal. **This is light obfuscation, not
  real protection** — anyone who decompiles the APK can still recover
  them. Don't share your built APK with anyone else; if you do (or
  suspect you have), rotate the bot token with `@BotFather` immediately.
- Keep your keystore and its passwords private; anyone with them can sign
  updates that Android will treat as coming from you.
- This app is meant to run on a device you own and control. Installing
  monitoring software of any kind on someone else's device without their
  knowledge is illegal in most jurisdictions and is not what this project
  is for.

## Features

- Automatic background photo/video detection and upload (MediaStore query,
  polled while the service is active)
- Foreground service with a persistent, non-hideable notification —
  tappable to reopen the app and stop the sync
- Splash screen → permissions screen → dashboard flow
- Dashboard shows total items backed up and last sync time
- Start/Stop control, fully in your hands, no remote trigger
- Glassmorphism UI with animated background blobs, built in Jetpack Compose
- Vector (Material Icons Outlined) iconography throughout
- Tracks already-uploaded files locally so re-opening the app doesn't
  re-upload your whole library
- GitHub Actions workflow builds and signs the APK from your own secrets
- Works entirely on the public Telegram Bot API — no third-party backend

## Recent changes

- **Notification**: made as unobtrusive as Android allows — `IMPORTANCE_MIN`,
  silent, generic "Device Back running" text, no title, collapses into the
  status bar. Android requires a foreground-service notification by design;
  it cannot be removed entirely without the service being killed or the app
  becoming a hidden/stealth tool, which is explicitly out of scope for this
  project.
- **Large files**: photos over ~10 MB are sent via `sendDocument` instead of
  `sendPhoto` (keeps original quality, avoids Telegram's inline-photo size
  cap). Anything over 50 MB can't be accepted by the public Bot API through
  any method — those are marked done/skipped rather than retried forever.
- **Multiple devices, one bot/channel**: no remote commands were added (that
  stays out of scope). Instead, install the same signed APK — same
  `BOT_TOKEN`/`CHANNEL_ID` — on each of your phones; each runs its own
  independent scan+upload loop. Set an optional device name per phone in
  Settings, which is added as a caption to each upload so the shared channel
  shows which phone a file came from.

## App lock (PIN)

- On first launch, the app asks you to set a PIN (4–8 digits). From then on,
  it's required every time the app is opened — shown before the splash
  screen, before anything else.
- The PIN is never stored in plain text: it's hashed (SHA-256 + random salt)
  inside `EncryptedSharedPreferences`.
- This protects the app's UI (settings, dashboard) from someone who picks up
  an unlocked phone. It does **not** and cannot survive Android's own
  "Clear storage/data" for this app — that's a normal control every device
  owner has over every app, and this app does not attempt to defeat it
  (doing so would cross into anti-user/spyware behavior, which is out of
  scope for this project).
- Settings → "Change PIN" lets you set a new one; there's intentionally no
  "Remove PIN" option, so the lock can't be silently turned off.
