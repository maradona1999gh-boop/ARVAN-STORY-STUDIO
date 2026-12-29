# ARVAN STORY STUDIO

An offline-first Android story typography and image editor.

## Implemented in the current MVP

- Kotlin + Jetpack Compose Android application.
- Dark navy / purple visual design.
- Persian and English text entry with RTL-aware text rendering.
- Live story preview.
- Story (1080×1920), portrait post (1080×1350), and square (1080×1080) canvases.
- Font presets: bold sans, serif, and monospace.
- Text size, alignment, color, shadow, and outline controls.
- Two-color gradient backgrounds and local gallery image backgrounds.
- PNG and JPEG export through Android's document picker.
- Local autosave of editing settings.
- No account, server, cloud, ads, analytics, or Internet permission.

## Privacy and offline behavior

The Android manifest intentionally does not declare `android.permission.INTERNET`. Editing, preview, and rendering are local. Gallery selection and file export use Android's system document interfaces.

## Build

GitHub Actions builds a debug APK on pushes to `main` and uploads it as an Actions artifact when the build succeeds.

## Current release boundary

This repository currently contains a functional first MVP, not the full planned professional editor. The following items remain future work: arbitrary multi-layer editing, drag/resize/rotate handles, editable template packs, sticker library, user-imported font management, project-file export/import, undo/redo history, and animation/video export. These are not represented as implemented features.

## Planned next milestones

1. Layer-based canvas with selectable text/image/shape elements and transforms.
2. Project files, named drafts, undo/redo, and reusable brand kits.
3. Editable template and sticker libraries.
4. Expanded typography, effects, and local font packs.
5. Device testing, accessibility, performance tuning, and signed release APK.
