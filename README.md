# OneRent Android App

Application Android native OneRent (gestion locative).

## Stack

- Kotlin
- Jetpack Compose
- Room
- DataStore
- Navigation Compose
- Google Play Billing

## Build

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleDebug
```

## Release (Play Store)

Voir [`AAB_RELEASE.md`](AAB_RELEASE.md).

```bash
./gradlew bundleRelease
```

## App metadata

- App name: `OneRent`
- Application ID (Play): `com.onerent.android`
- Namespace (code): `com.rentone.app`
- Min SDK: 26
- Target SDK: 36

## Important

Ce dossier est la **source Android officielle** du projet.
