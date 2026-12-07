# Publishing AmbiBack Manager on F-Droid

This folder holds the files for the [fdroiddata](https://gitlab.com/fdroid/fdroiddata) repository. Nothing has been submitted yet.

| File | Goes to |
| --- | --- |
| `com.ambiback.manager.yml` | `metadata/com.ambiback.manager.yml` (without the two comment lines at the top) |
| `ambiback-ui.yml` | `srclibs/ambiback-ui.yml` (without the comment line) |
| `MERGE_REQUEST.md` | description of the merge request |

Store texts, changelog and screenshots are read from `fastlane/metadata/android/` in this repository (en-US and de-DE). Each release needs `changelogs/<versionCode>.txt`.

## How F-Droid builds the app

F-Droid builds everything from source, including the Full Control view. The recipe deletes the prebuilt `app/src/main/assets/fullcontrol`, fetches [ambiback-ui](https://github.com/ambiback/ambiback-ui) as a srclib and builds with `-PsyncAmbibackUi`. Two `prebuild` lines adapt `gradle.properties`:

- they remove `org.gradle.java.home`, which points to a local Windows JDK;
- they add `ambibackUiDir=<srclib path>`. F-Droid replaces `$$ambiback-ui$$` in `prebuild`, not in `gradleprops`.

With `ambibackUiDir` Gradle uses that checkout as it is and never clones or fetches it. It still runs `npm install` and `npm run build` in it, with Node.js 20 from Debian trixie. The srclib commit must be the ambiback-ui commit embedded in that release (the last `chore(full-control)` commit names it).

`usb-serial-for-android` 3.5.1 comes from JitPack, which F-Droid accepts for open-source libraries. All other dependencies come from Maven Central and Google's Maven repository; none is proprietary (no Play Services, Firebase or analytics).

## Reproducible build

The F-Droid build of 1.7 is identical to the signed APK of the GitHub release. The recipe therefore names that APK as `binary` and its certificate in `AllowedAPKSigningKeys`. F-Droid builds the app, compares it with the GitHub APK and then ships the APK with our signature. Users can switch between the GitHub and the F-Droid APK without uninstalling.

This only works while every release stays reproducible: build the release on GitHub Actions as before, and do not change the signing key.

## Tested

On 2026-12-07 with the image `registry.gitlab.com/fdroid/fdroidserver:buildserver-trixie` and fdroidserver from git: `fdroid lint` without findings, `fdroid rewritemeta` without changes, `fdroid build -v -l com.ambiback.manager` successful, including the source scanner and the comparison with the GitHub APK.

## Steps

1. Fork fdroiddata on GitLab (the fork must be public), create a branch `com.ambiback.manager` and add the two files.
2. Push the branch and open a merge request titled "New app: AmbiBack Manager" with the text from `MERGE_REQUEST.md`.
3. Answer review questions. Likely topics: the npm build of the web interface, and srclib versus git submodule for ambiback-ui.

For later releases nothing needs to be done: the F-Droid bot finds new `v*` tags and adds them, as long as the release is reproducible and has a changelog.

## From the next release on: submodule instead of srclib

Since the commit after 1.7, ambiback-ui is a git submodule in `ambiback-ui/`, and `gradle.properties` no longer pins a JDK. For the first release with these changes, the build entry becomes simpler, and later releases need no manual work because the submodule commit travels with the tag:

```yaml
  - versionName: '<version>'
    versionCode: <code>
    commit: <full hash of the tag>
    subdir: app
    submodules: true
    sudo:
      - apt-get update
      - apt-get install -y nodejs npm
    gradle:
      - yes
    binary: https://github.com/ambiback/ambiback-manager/releases/download/v%v/ambiback-manager-%v-vc%c.apk
    rm:
      - app/src/main/assets/fullcontrol
    gradleprops:
      - syncAmbibackUi
```

`srclibs/ambiback-ui.yml` is then no longer needed. If the app is submitted before that release, the 1.7 entry above stays as it is; the F-Droid bot would copy its srclib pin to new versions, so the first submodule release needs this entry by hand.
