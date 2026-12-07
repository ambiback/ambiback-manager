# Publishing AmbiBack Manager on F-Droid

This folder holds drafts for the [fdroiddata](https://gitlab.com/fdroid/fdroiddata) repository. Nothing has been submitted yet.

| File | Goes to |
| --- | --- |
| `com.ambiback.manager.yml` | `metadata/com.ambiback.manager.yml` |
| `ambiback-ui.yml` | `srclibs/ambiback-ui.yml` |

Store texts, changelog and screenshots are read from `fastlane/metadata/android/` in this repository (en-US and de-DE). Each release needs `changelogs/<versionCode>.txt`.

## How F-Droid builds the app

F-Droid builds everything from source, including the Full Control view. The recipe deletes the prebuilt `app/src/main/assets/fullcontrol`, fetches [ambiback-ui](https://github.com/ambiback/ambiback-ui) as a srclib and builds it with:

```sh
./gradlew :app:assembleRelease -PsyncAmbibackUi -PambibackUiDir=<ambiback-ui checkout>
```

With `-PambibackUiDir` Gradle uses that checkout as it is and never clones or fetches it. It still runs `npm install` and `npm run build` in it. The srclib commit must be the ambiback-ui commit embedded in that release (the last `chore(full-control)` commit names it).

`usb-serial-for-android` 3.5.1 comes from JitPack, which F-Droid accepts for open-source libraries. All other dependencies come from Maven Central and Google's Maven repository; none is proprietary (no Play Services, Firebase or analytics).

F-Droid signs the APK with its own key. Users cannot update between the GitHub APK and the F-Droid APK without uninstalling. Reproducible builds would allow the same signature, but are not set up.

## Steps

1. Release a version that contains `-PambibackUiDir` (1.6 does not), for example 1.7 with versionCode 8, and add `fastlane/metadata/android/*/changelogs/8.txt`.
2. Update `versionName`, `versionCode`, `commit` and the `ambiback-ui@` commit in `com.ambiback.manager.yml`.
3. Fork fdroiddata on GitLab, copy both files, and check locally with `fdroid lint com.ambiback.manager` and `fdroid build -v -l com.ambiback.manager` (needs fdroidserver).
4. Open a merge request against fdroiddata. Expect review questions about the npm build of the web interface.
