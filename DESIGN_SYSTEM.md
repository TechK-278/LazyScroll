# LazyScroll — Design System (`DESIGN_SYSTEM.md`)

LazyScroll follows a calm, native Android utility aesthetic inspired by **Google Pixel Settings**, **Material Design 3**, **Google Clock**, **Digital Wellbeing**, and **Nothing OS**.

## 1. Principles

- **Typography & spacing over decoration:** Clear hierarchy, restrained borders, zero neon gradients, zero continuous glowing animations.
- **Native Android feel:** Grouped settings surfaces, hairlines, pill buttons, bottom-sheet pickers, and consistent rounded Material vector icons.
- **Accessible by default:** 48dp minimum touch targets, non-color-only status indicators (icon + label), WCAG AA+ contrast verified via `ThemePreferencesTest`.
- **Zero network / locally bundled:** Uses system `SansSerif` (Roboto on Android) — no runtime font downloads.

## 2. Theme Modes

| Mode | Behaviour |
|---|---|
| **Follow System** *(default)* | Automatically tracks Android light/dark mode |
| **Light** | Soft neutral off-white background (`#F6F7F5`), clean white surface (`#FFFFFF`), dark neutral text (`#191C1B`) |
| **Dark** | Deep charcoal background (`#111315`), subtle elevated surfaces (`#181A1E` / `#1E2126`), soft off-white text (`#EDEEF0`) |
| **OLED Black** *(optional toggle)* | Pure black `#000000` background with near-black surfaces (`#0D0D0F` / `#131316`) when dark mode is active |

Native splash screen themes (`values/themes.xml` and `values-night/themes.xml`) match Light and Dark backgrounds to prevent startup flashing.

## 3. Colour System

- **Material You Dynamic Colours** *(default on Android 12+ / API 31+)*: adapts automatically to the user's wallpaper using `dynamicLightColorScheme` / `dynamicDarkColorScheme`.
- **Curated Fallback / Selectable Presets:**
  - `Monochrome` (`#E6E6E6` dark / `#1E1F22` light)
  - `Sage Green` (`#9AC7A5` dark / `#3E6B4C` light) *(default fallback on API 24–30)*
  - `Ocean Blue` (`#8AB9D9` dark / `#2B6284` light)
  - `Terracotta` (`#E0A48C` dark / `#9C5138` light)
  - `Graphite` (`#B0B7C3` dark / `#47505E` light)
  - `Custom` (user-picked hue `0°–360°` mapped to accessible tonal light/dark values)
- **Legacy migration:** Stored v1 names (`VIOLET`, `CYAN`, `MINT`, `AMBER`) map safely via `AccentPreset.fromStoredName()`.

### Semantic Colour Roles (`LazyScrollColors`)
`primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`, `background`, `surface`, `surfaceContainer`, `surfaceVariant`, `textPrimary`, `textSecondary`, `outline`, `success`, `warning`, `error`, `disabled`.

## 4. Typography Scale (`LazyScrollTypography`)

| Token | Size / Line Height | Weight | Usage |
|---|---|---|---|
| `displaySmall` | 30sp / 36sp | Medium | Onboarding & playground hero numbers |
| `headlineSmall` | 26sp / 32sp | Medium | Screen titles & Home status title |
| `titleLarge` | 20sp / 26sp | Medium | App header wordmark |
| `titleMedium` | 18sp / 24sp | Medium | Dialogs & bottom sheet headers |
| `titleSmall` | 16sp / 22sp | Medium | Quick tiles & card headings |
| `bodyLarge` | 15sp / 22sp | Normal | Settings rows & primary copy |
| `bodyMedium` | 13.5sp / 19sp | Normal | Supporting descriptions |
| `labelLarge` | 14sp / 20sp | Medium | Section headers & buttons |
| `labelMedium` | 12sp / 16sp | Medium | Captions, badges & compact stats |

## 5. Spacing & Shape Tokens (`LazyScrollSpacing`)

- Horizontal screen padding: `20.dp`
- Section gap: `24.dp`
- Item gap: `12.dp`
- Card internal padding: `16.dp`
- Corner radii: `12.dp` (small), `16.dp` (medium), `20.dp` (large), `999.dp` (pills/buttons)
- Minimum touch target: `48.dp`

## 6. Motion Guidelines

- Power toggle transition: `220ms` color & ring-width tween (no continuous pulsing glow).
- Navigation transition: `180ms` fade in/out.
- Respects **Reduced animations** (`0ms` instant transitions when enabled).

## 7. Compose Previews

See [LazyScrollPreviews.kt](app/src/main/java/com/lazyscroll/app/ui/previews/LazyScrollPreviews.kt) for synthetic Light, Dark, OLED Black, and Appearance previews (no screenshots of personal devices are ever used).
