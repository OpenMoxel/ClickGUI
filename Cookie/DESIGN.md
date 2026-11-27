---
name: Cookie Liquid Glass
description: A restrained desktop-style Android floating control surface in layered glass.
colors:
  canvas-light-top: "#F4F7FC"
  canvas-light-bottom: "#D3DDEE"
  canvas-dark-top: "#161921"
  canvas-dark-bottom: "#2B3241"
  glass-light-top: "rgba(255,255,255,0.91)"
  glass-light-bottom: "rgba(239,244,253,0.74)"
  glass-dark-top: "rgba(43,49,62,0.88)"
  glass-dark-bottom: "rgba(30,35,47,0.72)"
  text-light: "#1F2734"
  text-dark: "#F5F8FF"
  text-light-secondary: "#606B7D"
  text-dark-secondary: "#BBC6D9"
  accent-light: "#1E77D2"
  accent-dark: "#70B4FF"
  system-green-light: "#34C759"
  system-green-dark: "#30D158"
  system-blue: "#0A84FF"
  system-control-off-light: "#C7C7CC"
  system-control-off-dark: "#3A3A3C"
  system-track-light: "#D1D1D6"
  system-track-dark: "#48484A"
  divider-light: "rgba(97,113,137,0.29)"
  divider-dark: "rgba(206,217,240,0.29)"
typography:
  display:
    fontFamily: "CookieSans, sans-serif"
    fontSize: "32sp"
    fontWeight: 600
    lineHeight: 1.1
  title:
    fontFamily: "CookieSans, sans-serif"
    fontSize: "24sp"
    fontWeight: 600
    lineHeight: 1.25
  body:
    fontFamily: "CookieSans, sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: 1.4
  label:
    fontFamily: "CookieSans, sans-serif-medium"
    fontSize: "12sp"
    fontWeight: 500
    lineHeight: 1.3
rounded:
  control: "14dp"
  selection: "15dp"
  card: "16dp"
  sidebar: "22dp"
  window: "22dp"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  xl: "24dp"
components:
  overlay-window:
    backgroundColor: "{colors.glass-light-top}"
    rounded: "{rounded.window}"
  panel-header:
    height: "52dp"
    searchHeight: "38dp"
  sidebar-selection:
    backgroundColor: "{colors.accent-light}"
    textColor: "{colors.text-light}"
    rounded: "{rounded.selection}"
    height: "48dp"
  module-list-row:
    backgroundColor: "transparent"
    dividerColor: "{colors.divider-light}"
    padding: "0dp 12dp 8dp 16dp"
  module-switch:
    backgroundColor: "{colors.system-green-light}"
    rounded: "{rounded.control}"
    width: "62dp"
    height: "32dp"
  slider:
    backgroundColor: "{colors.system-track-light}"
    rounded: "{rounded.control}"
    height: "48dp"
---

# Design System: Cookie Liquid Glass

## Overview

**Creative North Star: "The Suspended Settings Desk"**

Cookie is a quiet desktop settings surface that floats over the user's current Android context. Its visual language borrows the clarity of iPadOS Settings and the material depth of Apple-style glass without reproducing a game launcher: broad rounded panes, thin pale strokes, diffuse shadows, and one restrained blue accent carry the hierarchy.

The system is intentionally compact but not cramped. A draggable orb opens a bounded wide panel whose only structural groups are a utility header and a two-column settings split: text-only categories at left, modules at right. Each category immediately exposes one real setting group; users do not land on a wall of status labels. Light, Dark, and System themes are the same system under different luminance, not separate skins.

**Key Characteristics:**

- Layered, translucent surfaces over a calm cool-gray canvas.
- Text-first navigation and module rows; imagery and icons are not required for comprehension.
- Soft spring-like feedback that yields to Android's animation-removal setting.
- A compact utility header—traffic lights, functional search, and Home—above one clean two-column settings split.

## Colors

Cool neutrals establish the glass. The panel's measured blue communicates navigation and selection; control semantics use the Apple system colors measured from the supplied Settings video.

### Primary

- **Measured Blue:** `{colors.accent-light}` in Light mode and `{colors.accent-dark}` in Dark mode. Use it for the selected category and the orb's concentrated glow.
- **Apple Control Blue:** `{colors.system-blue}` is reserved for an actively adjusted slider.
- **Apple Switch Green:** `{colors.system-green-light}` / `{colors.system-green-dark}` exclusively encode an enabled module switch; the disabled track uses the corresponding `system-control-off` token.

### Neutral

- **Cloud Canvas:** `{colors.canvas-light-top}` to `{colors.canvas-light-bottom}` is the Light-mode backdrop behind glass layers.
- **Night Canvas:** `{colors.canvas-dark-top}` to `{colors.canvas-dark-bottom}` is the Dark-mode backdrop.
- **Frosted Pane:** `{colors.glass-light-top}` / `{colors.glass-light-bottom}` and their Dark equivalents form the overlay, module cards, and popup layers; the left rail remains part of the shared panel surface.
- **Quiet Type:** `{colors.text-light}` or `{colors.text-dark}` is reserved for primary content; use the corresponding secondary token for supporting copy.

**The Accent Scarcity Rule.** Blue signals active control and selection; it is not a decorative wash, neon outline, or full-screen background.

## Typography

**Display Font:** CookieSans when licensed assets are supplied; Android `sans-serif` fallback.

**Body Font:** CookieSans when supplied; Android `sans-serif` and `sans-serif-medium` fallbacks.

**Character:** Neutral, compact, and highly legible. The code uses semibold for panel/category/module titles, medium for controls and navigation, and regular for explanatory copy.

### Hierarchy

- **Display** (`{typography.display.fontWeight}`, `{typography.display.fontSize}`): the launch-gate product name only.
- **Title** (`{typography.title.fontWeight}`, `{typography.title.fontSize}`): Home label and concise high-priority settings text.
- **Body** (`{typography.body.fontWeight}`, `{typography.body.fontSize}`): launch copy, module labels, and explanatory text.
- **Label** (`{typography.label.fontWeight}`, `{typography.label.fontSize}`): sliders, dropdowns, status, and secondary details.

**The No-Display-in-the-Panel Rule.** The header leads with a compact Home label and search field; a duplicate category heading must not compete with the module list.

## Layout

The preferred overlay is a 780×450dp-like 1.73:1 desktop window scaled to available space. Its green traffic-light action enlarges it to 860×520dp when room permits. One 52dp utility header places individually actionable macOS-style traffic lights at the left, a real 38dp search field through the center, and a clickable `Home` return control at the right. A 1dp horizontal rule separates it from exactly two body columns. The left navigation is a bare 232dp category rail on desktop (104dp compact, 84dp narrow), roughly one-third of the surface; a single 1dp vertical rule separates it from the right, vertically scrollable module plane.

Rows keep a 48dp navigation target, a 60dp module header, and a 48dp switch container. A module header carries its name, a concise summary of its real controls, and the switch; it expands on tap rather than requiring a hidden long-press. The first module in each category is initially expanded so the first viewport immediately shows working sliders and choices. The default dropdown is 158dp wide, reduces to 122dp in compact mode and 98dp in narrow mode, and its popup is bounded by the current panel width. The compact panel reserves an 88dp top strip so the 66dp orb can remain visibly separate.

No standalone sidebar card or category heading is introduced: proximity and the shared window surface establish the groups. The module plane is one continuous settings list with quiet one-pixel separators; individual rows do not receive their own glass fill, corner radius, shadow, or hover lift. Expanded settings unfold inline beneath their 60dp header. Use `{spacing.xs}` through `{spacing.xl}` as the base rhythm. Wider panels gain whitespace through the module plane rather than by increasing type or adding ornament.

## Elevation & Depth

Depth is a hybrid of native overlay elevation, translucent gradients, a one-pixel light stroke, and low-opacity shadows. The main panel is elevated at 22dp and popup menus use 12dp. Module rows have no individual elevation; their only boundary is a quiet one-pixel separator. Android 12+ additionally enables blur-behind where supported; earlier supported devices retain the same restrained translucent hierarchy through the single panel surface.

**The Context-Through-Glass Rule.** Background context may be sensed through the panel, but it must never make labels, controls, or the category rail ambiguous.

## Shapes

The window is the broadest silhouette at `{rounded.window}`. Controls and selected navigation descend through `{rounded.control}` and `{rounded.selection}`. The bare sidebar and module list are intentionally not separate rounded panes. Strokes are pale and low-contrast; use a visible stroke only to separate the header and the two columns, not to draw boxes around every item.

The orb is a 66dp circular exception to the rounded-rectangle system. It uses a radial face gradient, narrow rim, highlight, and three quiet center dots instead of an icon-heavy launcher treatment.

## Components

### Buttons

- **Launch action:** 54dp-high blue glass action with white semibold text and a 16dp corner radius.
- **Theme choice:** 38dp Apple Settings-style segmented choices inside a neutral gray tray; the selected item becomes a raised white (or dark-gray) capsule rather than a blue tab.

### Cards / Containers

- **Overlay window:** `{rounded.window}` clipped glass surface with a 52dp macOS-inspired utility header and a subtle border.
- **Panel header:** three independently actionable traffic-light controls on the left (close, minimize to orb, resize), a centered 38dp functional search field, and a compact `Home` return control at the right. Empty header space remains draggable.
- **Module list:** one continuous transparent plane with 16dp leading inset and quiet 1dp separators. Each 60dp header shows the module name, a real-control summary, and its switch; tapping the header unfolds details inline rather than opening another card.
- **Dropdown popup:** elevated, softly opaque Apple-style menu with 17dp corners, 5dp internal edge padding, 46dp option rows, and a quiet gray selected row.

### Inputs / Fields

- **Switch:** a 64×28dp Apple system track inside a 72×48dp hit area. At rest it uses a 37×22dp white capsule over system green or `#C7C7CC`; under touch the capsule expands to the 46×38dp refractive liquid lens sampled from the recording, including its warm/cool rim and white top/bottom reflections. Holding and moving horizontally makes the lens follow the finger; release across the midpoint commits the adjacent on/off state and otherwise settles back.
- **Slider:** 48dp-high control region with an 8dp `#0A84FF` rail, `#E5E5EA` inactive range, 38×24dp white capsule thumb, live numeric value, and accessibility range actions. During drag the capsule expands to a 60×40dp liquid lens which refracts both the blue active and gray inactive rail. The painted position is a continuous float path; value callbacks and numeric text are coalesced to the next display frame, so digit width and value range do not gate dragging.
- **Search:** a 38dp glass text field whose query filters the modules in the selected category. The first Back action clears text focus and hides the keyboard; the next Back closes the panel.
- **Dropdown:** a borderless Settings row with right-aligned quiet value text and a right-pointing chevron; it opens the elevated Apple-style option menu rather than exposing Android spinner chrome.

### Navigation

- **Sidebar:** a bare left column of text-only category rows, 48dp tall with 4dp separation. The selected category has a low-alpha accent glass fill; the category page slides horizontally when animations are enabled.
- **Floating orb:** 66×66dp draggable entry control. It opens or hides the panel and is re-anchored outside the panel after normal show, movement, resize, and material updates.

### Signature Component

**Glass control panel:** One header and one two-column body must read as a single settings surface rather than tiled regions. The traffic-light chrome is desktop-inspired and individually actionable; search remains keyboard-accessible, Home resets the root category and query, and Back dismisses the panel after an active text field yields focus.

## Do's and Don'ts

### Do:

- **Do** use the translucent pane hierarchy, pale stroke, and restrained blue accent together.
- **Do** keep categories text-only and module rows scan-friendly before expansion.
- **Do** preserve 48dp-or-larger primary targets and allow cramped vertical navigation to scroll.
- **Do** use the existing 170–420ms soft motion range only when Android animations are enabled; the Apple controls specifically use 120ms press-in, 240ms release, and 280ms switch travel.

### Don't:

- **Don't** add pixel art, game-launcher chrome, cyberpunk effects, or neon edge lighting.
- **Don't** turn every card into a heavily bordered opaque rectangle.
- **Don't** use a generic icon grid as the primary navigation model.
- **Don't** add custom font assets without a licensed CookieSans replacement and a working fallback.
