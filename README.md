# FocusGuard 2.0 — Tablet-first functional MVP

FocusGuard is an offline-first Android productivity and learning companion, designed for the Lenovo Idea Tab Pro TB373FU.

## Included in this build

- Existing Kotlin + Jetpack Compose + Material 3 application preserved.
- Dark charcoal / neon-mint visual system.
- 210 distinct learning missions across 12 categories.
- Mission IDs, objective, practical outcome, duration, difficulty, resource URL, checklist, tags and next-mission references.
- Search and category filtering.
- Bookmarks and completed missions persisted locally with SharedPreferences.
- Random next-mission picker.
- Basic local XP/level display derived from completed missions.
- Existing accessibility-service prototype retained.
- GitHub Actions cloud build workflow.

## Important: MVP scope and limitations

This is an improved MVP, not the complete product vision.

- Progress persistence currently stores mission titles in SharedPreferences; it is not yet a Room database.
- XP is a simple local count (10 XP per completed mission). Skill-specific XP, achievement rules and anti-repeat XP protection are not implemented.
- The accessibility blocker is best-effort. Instagram package detection is more dependable than Shorts detection. YouTube Shorts detection relies on visible accessibility labels and can miss routes or change with YouTube updates.
- YouTube recommendations and browsing feeds are not filtered. Long-form YouTube remains available; there is no YouTube usage timer.
- No trusted-person PIN, settings cooldown, device-owner enforcement, UsageStats dashboard, WorkManager jobs, calendar, journal, PDF export or backup/restore in this MVP.
- Android does not allow an ordinary app to make itself uninstall-proof or silently override system controls.
- Accessibility access is powerful. This service only checks the foreground package and visible accessibility text for the described blocking behaviour; it does not read messages, passwords or keystrokes.
- No data is transmitted by this app.

## Build from an Android tablet (no PC)

The project includes a GitHub Actions workflow. You can keep the repository private.

1. Extract this ZIP using a file manager that supports ZIP extraction.
2. In your tablet browser, create a **private** GitHub repository.
3. Upload the contents of the `FocusGuard2` folder to the repository root (not the parent folder).
4. In the repository, open **Actions** and enable workflows if asked.
5. Run **Build FocusGuard APK** from the Actions tab.
6. Open the workflow run and wait for the build job to finish.
7. Download the `FocusGuard-debug-apk` artifact, extract it and install the APK.
8. Android may ask you to allow installation from the browser or file manager you used.

A successful GitHub Actions run is required before an APK can be claimed as built. No APK is included in this source ZIP.

## Enable the optional guard

After installing, open Android Settings → Accessibility → Installed/Downloaded apps → FocusGuard protection. Review the permission explanation before enabling it.

## Build requirements

- JDK 17
- Android Gradle Plugin 8.10.1
- Kotlin 2.1.21
- Gradle 8.11.1
- Compile SDK 36
- Min SDK 26

The original project did not include a Gradle wrapper. GitHub Actions installs Gradle 8.11.1 in the cloud.

## Dependency-resolution note

The project does not directly declare Guava. The earlier `guava-33.3.1-jre.jar` failure should be diagnosed from the full Gradle stack trace and dependency origin. This update does not arbitrarily change Guava versions.

## Test status

Source-level checks performed while preparing this archive:
- ZIP extracted and project files inspected.
- Task JSON parsed successfully.
- 210 mission records generated with unique IDs and non-empty objectives/URLs/checklists/tags.
- Existing Compose screen and accessibility service preserved.
- Local bookmark/completion persistence added in source.

Not executed here:
- Android compilation / APK installation.
- Runtime UI, tablet portrait/landscape, service permission and blocker behaviour.
- Persistence across actual app process death.
- Link validation against live websites.

Do not treat unexecuted tests as passed.
