# ARVAN STORY STUDIO

An offline-first Android story and typography editor.

## Product scope

ARVAN STORY STUDIO is an independent Android application. It is not part of ARVAN HOOK ENGINE.

The first release focuses on creating and exporting still-image designs. Video and animation are deferred to a later milestone.

## Core requirements

- Strict offline operation: no account, cloud sync, analytics, ads, remote APIs, or network dependency.
- No Android `INTERNET` permission.
- Kotlin and Jetpack Compose.
- Persian, Arabic, and English text support, including right-to-left shaping and mixed-direction text.
- Typography controls: font selection, color, gradients, outline, shadow, spacing, alignment, rotation, and opacity.
- Backgrounds: solid colors, gradients, bundled assets, and local gallery images.
- Layer-based editing for text, images, shapes, and stickers.
- Local project persistence, autosave, undo/redo, and image export.
- Initial export targets: PNG and JPEG, including 1080×1920 story, 1080×1080 square, and 1080×1350 portrait formats.

## Architecture

- Kotlin + Jetpack Compose for the application UI.
- Dedicated canvas/rendering layer for composition and export.
- Room for local project data and DataStore for preferences.
- Storage Access Framework and MediaStore for local file access and export.
- Bundled or locally imported fonts, templates, textures, and stickers.

## Milestones

1. App foundation, design system, project model, editor shell, typography, backgrounds, and PNG/JPEG export.
2. Layer management, image and sticker elements, transforms, and undo/redo.
3. Editable template library and reusable brand assets.
4. Advanced effects and performance optimization.
5. Multi-page story projects, device testing, offline verification, and release APK.

## Current status

Repository setup and initial Android application scaffold are in progress. Build verification is pending.
