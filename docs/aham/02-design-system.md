# AHAM - Design System

AHAM is a quieter way to watch. The visual language borrows the *structure* of
Indian architecture - a courtyard opening, a stepped arch, a jali screen's
rhythm - and translates it into flat geometry, generous space and two inks.

## 1. Principles

1. **Structure, not ornament.** Arches, plinths and grids, never motifs or icons of worship.
2. **Two inks, one accent.** Warm ink on ivory (or ivory on charcoal) plus terracotta.
3. **Space instead of chrome.** No card shadows, no gradients; separation comes from
   hairlines and 18-20dp rhythm.
4. **Editorial hierarchy.** A poster-scale headline, a 15sp title, a 12sp caption - nothing between.
5. **Quiet motion.** Standard Android transitions; one 2dp progress hairline; no decorative animation.

## 2. Colour

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| `aham_ivory` | `#F4F0E8` | - | App background, app bar |
| `aham_paper` | `#FBF8F2` | - | Dialogs, sheets, raised surfaces |
| `aham_sand` | `#EDE7DA` | - | Selection, chips, inline contrast |
| `aham_sandstone` | `#D9C5A5` | - | Image placeholder base |
| `aham_ink` | `#1E1B18` | - | Primary text and icons |
| `aham_ink_muted` | `#6B635A` | - | Secondary text |
| `aham_charcoal` | - | `#171715` | App background, app bar |
| `aham_charcoal_surface` | - | `#1E1E1B` | Dialogs, sheets |
| `aham_charcoal_alt` | - | `#26261F` | Selection, chips |
| `aham_stone` | - | `#B9AD9A` | Secondary text on dark |
| `aham_black` | - | `#10100F` | Player surface |
| `aham_terracotta` | `#A65F43` | `#C9805F` | The only accent: progress, selection, active tab |
| `aham_olive` | `#777B5B` | `#9AA07C` | Reserved secondary accent |
| `aham_brass` | `#A68B5B` | `#C0A579` | Reserved detail accent (icon plinth, overlines on dark) |
| `aham_outline_light/dark` | `#29A68B5B` | `#33B9AD9A` | Hairlines |

Rules: no gradients, no saturated fills, no shadow-based elevation. The app bar
is the background colour; icons on it are ink (light) or ivory (dark).

## 3. Typography

| Role | Family | Size | Notes |
| --- | --- | --- | --- |
| Wordmark अहम् | Tiro Devanagari Hindi Regular | 21-22sp | Brand only, never body text |
| Wordmark AHAM | Inter SemiBold | 11-16sp | Letter-spacing 0.22, uppercase |
| Display | Inter SemiBold | 28sp | Screen titles ("Library") |
| Title | Inter SemiBold | 20sp | Section titles |
| Heading | Inter SemiBold | 17sp | List headers |
| Body | Inter Regular | 15sp | Line spacing 1.35 |
| Subtitle | Inter Medium | 14sp | Rows, buttons |
| Caption | Inter Regular | 12sp | Metadata, secondary text |
| Overline | Inter Medium | 11sp | Uppercase, letter-spacing 0.16, terracotta |

Video titles are 15sp SemiBold with 2dp line spacing; channel 13sp; metadata 12sp.
Fonts bundled in `res/font/` (Inter 4.1 static instances, Tiro Devanagari Hindi),
all SIL OFL.

## 4. Space, shape, depth

- Spacing ramp: 2 / 4 / 8 / 12 / 16 / 18 / 20 / 24 / 32 / 48 dp.
- Screen gutter: 20dp (feed, library); 24dp for text blocks.
- Feed item: 18dp vertical padding around a 16:9 frame.
- Corner radius: 2dp only (duration badge, indicators). Dialogs keep platform shape.
- Elevation: 0 everywhere in the shell; separation by hairline (`?attr/separator_color`).
- Touch targets: >= 48dp; library rows are 72dp tall.

## 5. Components

**Feed item (`list_stream_item.xml`)** - full-width 16:9 thumbnail (`centerCrop`),
2dp duration badge inset 8dp, title 15sp/2 lines, channel 13sp, metadata 12sp,
2dp progress hairline pinned to the thumbnail's bottom edge.

**Bottom navigation** - four labelled destinations on the app-bar colour, 22dp
stroke icons, no elevation, hairline divider above, active item terracotta.

**Library** - overline + 28sp title, hairline, then 72dp rows (22dp accent icon,
title + caption, chevron) separated by hairlines inset to the text column.

**Kiosk tab strip** - 52dp, icon-only, ink/stone tint, terracotta 2dp indicator
that does not span the full tab width.

**Player** - `#10100F` surface, restrained `#5C10100F` control scrim, 16sp Inter
title, terracotta progress. Controls stay translucent only where they overlay video.

## 6. Iconography

A single family of 24dp geometric line icons, 1.6dp stroke, round caps:
home = arch, explore = compass, subscriptions = stacked rules with a play mark,
library = books on a shelf, chevron, clock, bookmark, download tray.
The app mark is the same arch: a flat ivory gateway on terracotta, with a brass
plinth, delivered as adaptive icon (foreground + background + monochrome).

## 7. Accessibility

- Body text 15sp, captions never below 11sp.
- Ink on ivory ≈ 13.9:1; terracotta on ivory ≈ 4.9:1 (AA for text >= 18.66px bold / icons).
- All interactive rows are >= 48dp; the bottom navigation labels stay visible.
- Light and dark themes both define every token; night values are separate resources,
  not alpha tricks on light values.
