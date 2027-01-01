# FitClock Design System

## Direction
Minimal, soft and premium. Use warm-grey canvas, white-grey cards, ink typography and the orange accent only for active/progress/primary states. Avoid hard borders, gradients and emoji. The same visual tokens apply to the Android mobile UI and the referenced responsive web layouts.

## Color tokens
| Token | Light | Dark | Usage |
|---|---|---|---|
| Background | #ECEBE7 | #121211 | App canvas |
| Surface | #F7F6F3 | #1C1C1B | Cards and sheets |
| Ink | #151515 | #F3F2EE | Primary text/buttons |
| Muted | #8A8880 | #7D7C77 | Secondary text |
| Accent | #F2601F | #F2601F | Progress, active controls, primary action |
| Accent soft | #FCE4D7 | #3B2418 | Icon wells and subtle selected states |
| Track | #DCDBD6 | #34342F | Slider/ring background |

## Type scale
- Time: 64 px, weight 300, tabular numerals.
- Page title: 26–28 px, weight 700.
- Section title: 17–18 px, weight 700.
- Body: 14 px, weight 400.
- Label: 13 px, weight 500.
- Caption: 10–11 px, weight 500.
- Preferred font: Manrope. Native project falls back to Android SansSerif because no local Manrope font file is present.

## Layout and shape
- Reference mobile viewport: 390 × 844 px/dp, 20 px horizontal safe margin.
- Web breakpoints in the supplied brief: 390, 768 and 1440 px; max content width 1200 px.
- Cards: 22–24 px radius. Buttons: 18 px. Chips: pill. Sheets: 32 px top radius.
- Shared spacing scale: 4, 8, 10, 12, 14, 16, 18, 20, 24 and 32 px.
- Shadows remain soft and layered; no high-contrast outlines except focus state.
- Android bottom navigation must respect system navigation insets.

## Shared components
Floating tab bar, raised active pill, sidebar reference, card, list row, primary/ghost/accent buttons, 54×32 switch, 6 px slider track with 24 px thumb, stepper, segmented control, chip, swatch, text field, dropdown, tooltip, toast and bottom sheet/modal.

## Component states
- Default: neutral surface, muted secondary text.
- Hover: subtle surface/track change (web).
- Pressed: slight scale/track feedback without layout shift.
- Focus: 2 px accent outline with 2 px offset (web/keyboard).
- Selected: raised surface pill or accent ring.
- Disabled: reduced opacity and no shadow.

## Platform scope
The current code target is Android mobile only. The desktop/tablet sidebar and web hover/zoom acceptance are retained as design-reference tokens, not represented as a completed web application.
