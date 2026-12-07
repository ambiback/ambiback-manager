## Abstract for new app inclusion

AmbiBack Manager finds, sets up and controls AmbiBack controllers on the local network: open-source ambient-light controllers for TVs and monitors (ESP32 firmware, camera or HDMI based). The app searches the network for devices, sets up Wi-Fi via the device's access point, pairs with a device key, switches modes and scenes, flashes firmware over USB, and embeds the device's web interface for advanced settings.

Screenshots are in the upstream Fastlane folder: https://github.com/ambiback/ambiback-manager/tree/main/fastlane/metadata/android/en-US/images/phoneScreenshots

## Why

AmbiBack devices so far needed a browser and a known IP address. The app is the official, open-source companion for the hardware; there is no similar app on F-Droid.

## Notes for reviewers

- The "Full Control" tab embeds the web interface from https://github.com/ambiback/ambiback-ui. The recipe deletes the prebuilt copy in `app/src/main/assets/fullcontrol` and builds it from the `ambiback-ui` srclib with npm (Vite).
- `prebuild` removes `org.gradle.java.home` from `gradle.properties` (a local developer path) and points the build to the srclib.
- `usb-serial-for-android` comes from JitPack; all other dependencies are from Maven Central and Google.
- Reproducible build: the F-Droid build is identical to the APK of the GitHub release, so the recipe uses `binary` and `AllowedAPKSigningKeys`.
- Tested locally with `buildserver-trixie`: `fdroid lint`, `fdroid rewritemeta` and `fdroid build` pass, including the comparison with the reference binary.

## Checklist

### Policy

* [x] The app complies with the [inclusion policy](https://f-droid.org/docs/Inclusion_Policy).
* [x] The original app author has been notified (I am the author).
* [x] The upstream repo contains Fastlane metadata with summary, description, icon, screenshots and changelog, including `en-US`.

### Metadata

* [x] Metadata is in `metadata/com.ambiback.manager.yml`, valid YAML with LF line endings.
* [x] No store texts or images in fdroiddata.
* [x] Releases are tagged and auto update is enabled.
* [x] Issue tracker and AuthorName are set.
* [ ] External repos as git submodules: ambiback-ui is a srclib, because the app repo does not include it as a submodule. Happy to switch if preferred.
* [x] Reproducible builds are enabled.
* [x] `commit` is the full hash.

/label ~"New App"
