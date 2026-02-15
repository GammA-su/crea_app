# crea app (Android)

Android app for energy-audit workers to capture house details, store each visit locally, and send it to your PC server.

## What it does
- Form with all requested audit fields.
- `Sauvegarder` button:
  - Saves the entry locally on the phone.
  - Sends the same entry as JSON via HTTP POST to `88.165.24.84:<port><path>`.
- Local saved entries are visible in the app.
- Server port/path are configurable in the app UI.

## Default server config
- IP: `88.165.24.84` (fixed)
- Port: `8080` (editable)
- Path: `/audit` (editable)

## Data location on device
- Local entries are persisted in app internal storage file:
  - `audit_entries.json`

## Build
1. Install Android SDK and set one of:
   - `ANDROID_HOME`
   - `ANDROID_SDK_ROOT`
   - or `local.properties` with `sdk.dir=...`
2. Build:
```bash
./gradlew assembleDebug
```

## Expected server endpoint
- Method: `POST`
- Content-Type: `application/json`
- Body: one audit entry object (all fields from the form)

Example URL:
- `http://88.165.24.84:8080/audit`
