# ARVAN STORY STUDIO

An offline Android typography studio focused on Persian and Arabic story text.

## Current typography-focused MVP

- Kotlin + Jetpack Compose Android application.
- Dark navy / purple visual design.
- Persian, Arabic, and English text entry with RTL-aware rendering.
- Live text preview on story, portrait-post, and square canvases.
- A bundled catalog of 30 Persian/Arabic typeface families, searchable by name.
- Font favorites stored locally on the device.
- Decorative text frames: soft card, rounded, capsule, double-line, underline, dashed, corner brackets, cut-corner, ribbon, tag, and neon.
- Text size, alignment, color, shadow, and outline controls.
- Two-color gradient backgrounds.
- PNG and JPEG export through Android's document picker.
- Local autosave of editing settings.
- No account, server, cloud, ads, analytics, or Internet permission.

## Product scope

This application is intentionally a typography and text-design tool. Photo importing, gallery image backgrounds, and photo editing are excluded from the product scope. The canvas is built from local background colors/gradients and text styling.

## Fonts and licensing

The build workflow downloads 30 font families from the official Google Fonts repository at a pinned commit. Their SIL Open Font License texts are copied into `licenses/fonts/` in the build workspace. The font binaries are packaged into the APK, so users can use the installed application without an Internet connection. The app does not download fonts at runtime.

The font families currently included are: Vazirmatn, Sahel, Samim, Shabnam, Gandom, Tanha, Estedad, Parastoo, Lalezar, Jomhuria, Amiri, Harmattan, Lateef, Aref Ruqaa, Markazi Text, Mirza, Reem Kufi, Rakkas, Scheherazade New, Cairo, El Messiri, Changa, Baloo Bhaijaan 2, Readex Pro, Alexandria, Noto Sans Arabic, Noto Naskh Arabic, Noto Kufi Arabic, IBM Plex Sans Arabic, and Tajawal.

## Privacy and offline behavior

The Android manifest intentionally does not declare `android.permission.INTERNET`. Editing, preview, rendering, autosave, and export run locally. The build workflow needs network access only to fetch the open-source font files before compiling the APK.

## Build

GitHub Actions builds a debug APK on pushes to `main`. The build workflow fetches the pinned font binaries and their license files, then uploads the APK as an Actions artifact if the build succeeds.

## Current release boundary

This is an expanded typography MVP, not yet the complete professional editor. Remaining work includes richer frame designs, text transforms (rotation/curving), word-level styling, line/letter spacing, custom font import, multi-text layers, template packs, undo/redo, project-file management, device testing, and a signed release APK. These items are not represented as implemented features.
