# Publishing AmbiBack Manager on F-Droid

This folder holds the files for the [fdroiddata](https://gitlab.com/fdroid/fdroiddata) repository. Nothing has been submitted yet.

| File | Goes to |
| --- | --- |
| `com.ambiback.manager.yml` | `metadata/com.ambiback.manager.yml` (without the two comment lines at the top) |
| `MERGE_REQUEST.md` | description of the merge request |

Store texts, changelog and screenshots are read from `fastlane/metadata/android/` in this repository (en-US and de-DE). Each release needs `changelogs/<versionCode>.txt`.

## How F-Droid builds the app

F-Droid builds everything from source, including the Full Control view. Since 1.8 the web interface comes from the git submodule `ambiback-ui/`, so each tag records which UI commit it contains. The recipe checks out the submodule (`submodules: true`), deletes the prebuilt `app/src/main/assets/fullcontrol` and builds with `-PsyncAmbibackUi`. Gradle then runs `npm install` and `npm run build` in the submodule, with Node.js 20 from Debian trixie.

`usb-serial-for-android` 3.5.1 comes from JitPack, which F-Droid accepts for open-source libraries. All other dependencies come from Maven Central and Google's Maven repository; none is proprietary (no Play Services, Firebase or analytics).

1.7 was tested with an older recipe that took ambiback-ui from a srclib and had to patch `gradle.properties`; 1.8 needs neither.

## Reproducible build

The F-Droid build is identical to the signed APK of the GitHub release: `fdroid build` on 2026-12-07 confirmed it for 1.7 and 1.8.1. 1.8 was not, because two UI files had CRLF line endings. The recipe therefore names that APK as `binary` and its certificate in `AllowedAPKSigningKeys`. F-Droid builds the app, compares it with the GitHub APK and then ships the APK with our signature. Users can switch between the GitHub and the F-Droid APK without uninstalling.

This only works while every release stays reproducible: build the release on GitHub Actions as before, keep the committed assets in step with the submodule (Gradle refuses a CRLF checkout of it), and do not change the signing key.

## Steps

1. For a new first submission: release, and put the full commit hash of the tag into `commit` (done for 1.8.1).
2. Test with the image `registry.gitlab.com/fdroid/fdroidserver:buildserver-trixie`: `fdroid lint com.ambiback.manager`, `fdroid rewritemeta com.ambiback.manager` and `fdroid build -v -l com.ambiback.manager`. The build must end with "compared built binary to supplied reference binary successfully".
3. Fork fdroiddata on GitLab (the fork must be public), create a branch `com.ambiback.manager` and add the recipe.
4. Push the branch and open a merge request titled "New app: AmbiBack Manager" with the text from `MERGE_REQUEST.md`.

Later releases need no manual work: the F-Droid bot finds new `v*` tags and adds them, as long as the release is reproducible and has a changelog.
