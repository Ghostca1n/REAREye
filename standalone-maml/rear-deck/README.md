# REAREye Rear Deck

A rear-display MAML theme built on REAREye's existing native Activity picker and
ActivityHost launch path. It does not add Shizuku or a second app-launch mechanism.

## Current implementation

- Lists installed, enabled applications through `RearActivityAppsBinder`.
- Lists selectable exported Activity entry points through `RearActivitiesBinder`.
- Uses REAREye's existing native card identity, selection persistence, launch permit,
  and ActivityHost backend for explicit app launch.
- Shows live battery percentage and RAM usage through the new
  `RearSystemStatsBinder`.
- Uses the actual rear-display geometry and safe area through `RearDisplayBinder`.

## Load

From the repository root, run `python3 standalone-maml/rear-deck/validate_theme.py --package`.
This validates the theme structure and creates `standalone-maml/rear-deck/rear-deck.zip`
with `manifest.xml` at the ZIP root. Load that ZIP as a rear-display card in the
REAREye/SubScreenCenter environment. The host must have the current REAREye MAML
binder and ActivityHost hooks enabled.

## Not implemented yet

This is the first functional integration slice, not feature parity with Rear Deck.
The separate music-control page, notification page, Liquid Glass clock page,
battery/RAM ring visuals, user-configurable page order, and horizontal page
swiping are still pending. The battery and RAM percentages are live text in this
version; they are not yet rendered as rings.

No claim of device-level validation is made until the theme is loaded and tested
on the Xiaomi 17 Pro Max.
