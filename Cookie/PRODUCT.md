# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

People who need to inspect and adjust grouped application modules from a compact floating window while remaining in their current Android context. The user role is inferred from the supplied design brief.

## Product Purpose

Cookie provides a user-controlled floating ClickUI: a movable orb opens a desktop-scale panel where users can switch categories, toggle modules, and adjust their secondary settings.

## Positioning

A system-overlay control surface that brings the calm spatial hierarchy of a professional desktop settings app to Android, instead of presenting modules as a game launcher or a conventional cheat menu.

## Operating Context

The user grants Android's display-over-other-apps permission, then opens the panel above their existing screen. The overlay must remain usable on compact phones and wider landscape or tablet displays.

## Capabilities and Constraints

- Native Java and Android Views implementation in the existing `com.cookie.base` app.
- `TYPE_APPLICATION_OVERLAY` window plus a draggable floating orb.
- Categories: Combat, Movement, Render, Player, World, and Misc.
- Collapsible module rows with toggles, sliders, and a floating dropdown menu.
- Light, dark, and adaptive themes appear inside Misc.
- Existing application constraints: min SDK 28, target SDK 36, Java 11.

## Brand Commitments

- Product name: Cookie.
- The user explicitly requests an iOS 26 Liquid Glass, iPadOS Settings, and macOS professional-app influence.
- No pixel art, gaming chrome, cyberpunk styling, neon accents, or cheat-menu visual language.

## Evidence on Hand

- Existing Android starter application under `app/`.
- No supplied logo, custom font file, product copy, screenshots, or external visual assets.

## Product Principles

1. The control surface stays legible before it becomes expressive.
2. Every module state is visible at a glance and secondary controls appear only on demand.
3. The floating window respects the user's surrounding context rather than replacing it.
4. Motion explains state changes and never competes with the task.
5. Android-native behavior remains reliable beneath the desktop-inspired visual language.
