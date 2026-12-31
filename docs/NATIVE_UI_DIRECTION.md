# Native UI direction — approved direction, implementation deferred

Owner approved the modern automotive minimalist direction on 2026-12-31. Implement it only after the owner tests .09 on the phone and authorizes the next step. Phase 2.4 stays paused. The functional parity checkpoint .09 does not implement this redesign. Use the existing Android Views, system SQLite and minimum Android API 24; no Compose, Flutter, WebView or Material Components dependency is proposed.

## Recommended: modern automotive, not a tablet-sized phone UI

- A restrained dark charcoal / light neutral surface theme with one teal accent; semantic overdue/due soon colors always paired with text. Follow existing System/Light/Dark preference. Palette, typography and shapes are provisional until the owner approves.
- System sans-serif, large mileage numerals, clear visual hierarchy, generous spacing, flat surfaces with modest rounded corners, consistent primary and secondary actions. Avoid shadows, gradients, background images and motion that add cost without helping the driver.
- Keep four destinations: Home, Garage, Maintenance, Settings. Compact icon + label bar in portrait; labeled rail in sufficiently wide landscape. Use native vector drawables for small icons, not a font pack or large bitmap assets.
- Layout for usable available width (dp), not device model or physical pixels. Keep controls at least 48 dp; aim for 56–64 dp on head unit when space permits. Use scroll rather than clipping, support large system font sizes and long vehicle/task names. No fixed landscape orientation for phones.
- Forms: visible labels and error messages, numeric keyboards, mode selector, sparse advanced fields, one clear Save action, guarded cancel. Long forms can scroll. No unnecessary prompts for unchanged forms.

| Screen | Portrait phone | Wider landscape/head unit |
|---|---|---|
| Home | Active vehicle, odometer, primary Add reading, maintenance summary/shortcut | Vehicle and mileage on left, maintenance and quick actions on right |
| Garage | Compact car cards; clear active car and Options | List or two-column cards if width permits, no duplicate details |
| Maintenance | Status summary, filter, urgency-sorted tasks | Status strip above a task list; detail can occupy its own pane if needed |
| Settings | Plain sections: appearance, diagnostics | Same sections with constrained reading width |

No new Home maintenance summary or split-pane implementation in .09; these are design proposals, not completed features. Preserve all existing workflows and labels necessary for operation. Avoid distracting visuals; interact with forms when parked.

## Keep the implementation small

- Centralize colors/text styles/dimensions in resource values and a small shared style helper, using standard Views. Use runtime density and width qualifiers when needed; no layout framework migration.
- Simple native ripple and shape drawables; reuse bounded thumbnails, no remote images; no always-running animation or background UI task. Prefer existing scroll layouts for short lists; consider a recycling list only when measurement shows it matters at realistic history sizes.
- The current repository performs synchronous reads on the UI thread. Measure slow navigation with larger synthetic data, then move the offending reads to a small worker with lifecycle-safe result delivery if justified. Do not add layers or claim smoothness without measuring.
- Do not add or increase a RAM budget based on a prototype measurement. Compare K3 and the styled build with the existing diagnostics on the same phone/head unit, same light/dark setting, data and screen: repeat cold starts, settled PSS and navigation; note diagnostic startup units (first-draw estimate), report median/range and APK size/delta. PSS is process memory, not peak heap. Head-unit verification deferred until the owner is ready.

## UI review gate

Owner approved the general look; detailed styling awaits implementation after .09 phone acceptance. Compare phone portrait and head-unit landscape; verify light/dark contrast, large text, tap targets, navigation and long forms. Keep schema, package ID, signing and current feature acceptance intact. Revisit outstanding lifecycle and performance risks listed in the parity audit. No Phase 2.4 implementation until separate owner approval.
