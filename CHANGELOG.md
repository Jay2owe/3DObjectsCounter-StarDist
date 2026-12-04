# Changelog

All notable changes to 3D Objects Counter - StarDist are recorded here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and
versioning follows `VERSIONING.md`.

## [2.0.2] - 2026-12-04

### Fixed

- On a Mac with an Apple chip, 2D detection failed with "Could not load TensorFlow" and the plugin advised reinstalling the runtime, which could never help: the pinned TensorFlow 1.15 has native code only for Intel Macs, and Fiji was running on Apple-chip Java. The plugin now checks for this before loading TensorFlow. If the Fiji folder has Intel Java (Fiji's macOS x86-64 download), it offers to restart Fiji in Intel mode under Rosetta; otherwise it explains how to get that download. Detection results are unchanged.

Tested against the pinned runtime: StarDist 0.3.0, TrackMate-StarDist 1.2.1, CSBDeep 0.6.0, TensorFlow 1.15.0.

## [2.0.1] - 2026-12-04

### Fixed

- On macOS the leftover TensorFlow crash flag was never cleared automatically, so 2D detection failed on every run with "Could not load TensorFlow". The plugin looked for the flag in `lib/macosx`, but TensorFlow writes it to `lib/macos64` (Intel Java) or `lib/macos-arm64` (Apple-chip Java). The folder name now comes from Fiji's updater, as TensorFlow's own loader does. Detection results are unchanged.
- When TensorFlow crashes again after the automatic clear, the log no longer points to `Edit > Options > TensorFlow`, which fails on Fiji's Java 21. It now names the flag file to delete for one more try and notes that the pinned TensorFlow is built for Intel processors.

Tested against the pinned runtime: StarDist 0.3.0, TrackMate-StarDist 1.2.1, CSBDeep 0.6.0, TensorFlow 1.15.0.

## [2.0.0] - 2026-10-03

### Added

- A Tune parameters button beside OK, with selectable numeric parameters, ranges or individual values, a bounded Cartesian sweep, and FLASH's original comparison grid.
- Original-image comparison, linked Z scrolling, object overlays and selection that returns the chosen values to the main counter dialog before running the full image.
- Preview snapshots use the chosen channel and current timepoint, optionally limited to a rectangular selection; the original image is preserved and closing the grid keeps previous settings.

- Named 2D model dropdowns for single-image and batch counting, with the existing fluorescence model as default, the original DSB 2018 model, and a validated import action that remembers model files.
- Optional whole-volume StarDist3D, using an automatically installed and reused Python environment.
- A separate StarDist Options command for 3D mode selection, a switch warning, and model training/configuration/import.
- Training on annotated 3D stacks, checkpoint resume, compatible fine-tuning, validation review and held-out evaluation.
- Explicit 3D macro/API options and per-image batch provenance, using the existing measurement and map cores.

### Fixed

- Detect incompatible protobuf libraries before StarDist2D detection and offer the existing pinned-runtime repair.
- Background Windows Java and Python workers use windowless launchers; progress and errors stay in Fiji.
- ImageJ's escaped micrometre calibration is accepted by the Python TIFF bridge.
- Fresh source builds include the shared worker launcher and Python worker modules.

The existing slice-by-slice StarDist plus Z linking remains the default. Main and batch counting layouts remain familiar. There are no morphological filtering controls.

## [0.1.0] — 2026-08-06

First implementation. Carved out of FLASH's `flash.pipeline.stardist` package
and dressed in 3D Objects Counter+'s dialog and output surface.

### Added

- **Detection and linking.** StarDist runs on every Z-slice through TrackMate's
  StarDist detector; the per-slice detections are linked through Z by the
  SparseLAP tracker, and each linked chain becomes one 3D object.
- **3D measurement from the label image** — volume, surface area, sphericity,
  compactness, elongation, maximum Feret diameter, intensity statistics,
  centroid, centre of mass and bounding box, using 3D Objects Counter+'s feature
  definitions so the columns mean the same thing in both plugins.
- **Filters** — minimum and maximum object size and exclusion of objects
  touching the image edges, plus detector-level area, quality and intensity
  filters that run before the measurement pass. **Shape is measured, not
  filtered on** — see below.
- **Maps** — object, surface, centroid and centre-of-mass maps, and the 3D label
  image itself as a first-class output.
- **Batch over a folder, on both discovery axes at once.** A recursive scan
  decides which files are analysed; a filename regular expression with a capture
  group decides which results are aggregated together. Results are written per
  image, per source folder and per group, with a manifest recording every
  parameter and the calibration in force.
- **Group preview before a batch run**, because each image costs minutes of
  detection time.
- **One-click dependency installer** — the first interactive run can install
  the exact StarDist, TrackMate and TensorFlow JARs tested by FLASH and this
  plugin, directly into Fiji. Downloads are staged, size- and checksum-verified;
  conflicting versions are preserved under dated `.disabled-*` names. The
  plugin then tells the user to restart Fiji but never restarts it automatically.
  Headless runs remain non-interactive and report what is missing. Custom model
  `.zip` validation and stale TensorFlow crash-marker recovery remain in place.
- **Macro recording** for both commands, with `hide_display` for headless use,
  and a public Java API (`OC3DSD` / `OC3DSDParameters` / `OC3DSDResult`) that
  opens no dialogs, shows no windows and writes no files.

### Changed

- **Shared internals now come from `oc3d-core`** rather than from this
  repository's own copies. No number a user sees changes: the adoption is gated
  on an equivalence harness that compares the statistics table, the summary, the
  label partition, all four maps and their number overlays, and the macro
  round-trip against goldens captured from the pre-migration build, with zero
  tolerance on every integer and intensity column. The module is bundled into
  the jar, so nothing extra needs installing.
- **The statistics table gains a `Median` column and matches 3D Objects
  Counter+'s column order.** This is a **schema change** and the one place where
  the "nothing a user sees moves" rule was deliberately set aside.

  The table now carries 27 columns instead of 26: `Median` sits between `StdDev`
  and `Min`, and the `Morph_*` block moves from before `BX` to after `Label`.
  That is the order 3D Objects Counter+ has always shipped, verified against
  that plugin's own goldens rather than assumed, and adopting it means the family
  has one column order instead of two.

  **No value changed.** Every column that existed before still exists, and every
  value under it is bit-identical — 163,678 of them across 557 runs, checked
  column-by-column by name against the pre-migration goldens, which are kept in
  the repository for exactly that purpose. The only column added is `Median`.

  What this affects: a script that reads these tables **by column position**
  needs updating. One that reads **by column name** keeps working, and will
  simply see one extra column. `Median` is `NaN` unless an intensity image is
  measured, as the other intensity columns already are.
- **The "unknown macro filter feature" message lists the valid feature names
  alphabetically**, where it previously listed them in an internal declaration
  order. Only the ordering of that one list changed — the same names are
  accepted, a valid macro parses to exactly the same parameters, and the same
  exception is thrown for an invalid one.
- **No filtering on shape.** Sphericity, compactness, elongation and maximum
  Feret diameter are measured and reported; nothing drops an object on their
  basis. The `feature >= value` filter mechanism 3D Objects Counter+ carries is
  deliberately absent here, in the dialog, in the macro grammar and in the Java
  API.

  The reasoning is that the object count is this plugin's headline number, and a
  shape threshold sitting in a dialog is an easy way to move it without noticing
  — particularly for sphericity and compactness, which this plugin computes
  itself rather than taking from the native counter. Sorting, plotting or
  filtering the exported table gives the same result with the arithmetic visible.

  What this means in practice: `MorphPredicate`, `OC3DSD.Builder.addFilter` and
  `OC3DSDParameters.morphPredicates` no longer exist, and the per-feature min/max
  boxes are gone from the dialog. A macro carrying a 3D Objects Counter+ shape
  predicate still parses and is ignored rather than failing, because someone will
  paste one.

  The count of objects dropped after measurement is now
  `getDroppedByObjectFilters()`, and the batch column is `dropped_object_filters`
  — the number only ever covered the size bounds and the edge rule, and calling it
  "morphology" was already imprecise.
- **The five tuning properties are renamed into `oc3d-core`'s namespace.** They
  come with the shared module rather than being declared here, so they now read
  `sc.fiji.oc3d.core.maxDenseLabel`, `.maxOverlayLabels`, `.overlaySkipped`,
  `.overlaySkippedReason` and `.optionalMapMemoryReserveBytes` — previously
  `sc.fiji.oc3dsd.maxDenseLabelMeasurementsLabel` and `sc.fiji.oc3dsd.*` for the
  rest. The first four are internal escape hatches; the last is a system
  property overriding how much free heap an optional map must leave behind, and
  `overlaySkipped` is set on a map image where a macro can read it.

  None of them was ever documented outside the source, so this is noted for
  completeness rather than as a break anyone is likely to feel. The names are
  now the same in every plugin in the family, which is the point of sharing the
  module, and they survive being bundled into the jar unchanged — verified
  against the built artifact, because relocating a bundled module silently
  rewrites exactly this kind of string.
- **Renumbering clears a pixel that is not a valid label**, rather than leaving
  it in place. A pixel that is non-zero but negative, non-finite or fractional
  was never counted as an object; it is now also cleared from the renumbered
  label image, so a saved label image contains nothing but `0` and `1..N`.
  **No image this plugin produces can contain such a pixel** — detection builds
  the label image as unsigned 16-bit — so this is reachable only by calling the
  engine classes directly on a float label image of your own.

### Fixed

- **Object maps now show complete shapes across every occupied Z slice.** The
  full 3D labels were present, but scaling grayscale to the highest object ID
  could render low-numbered objects black, leaving only their centroid-slice
  number obvious. Every positive label now displays as a solid mask with a
  contrasting red number; raw numeric label pixels are unchanged and no
  per-voxel display pass or stack copy was added.

- **Intensity statistics are measured by default, instead of coming back
  `NaN`.** With no redirect image chosen — the default, and what almost every
  run uses — the plugin passed no intensity source to the measurement pass, so
  `IntDen`, `Mean`, `StdDev`, `Median`, `Min` and `Max` were `NaN` in every row
  of every table. "None" now means what it means in 3D Objects Counter and in
  ImageJ's own `Set Measurements`: measure the image being analysed, on the
  channel the detector ran on. Choosing another image still redirects to it.

  The failure was quiet in both directions. Nothing in the table, the summary or
  the log said the columns were empty rather than zero, and `Detector_*` columns
  sat alongside them fully populated, which made the run look like it had read
  the pixels. `XM`/`YM`/`ZM` made it worse: the centre of mass falls back to the
  geometric centroid when there are no weights, so those columns held plausible
  coordinates that silently duplicated `X`/`Y`/`Z`.

  **Tables produced before this fix have no intensity data and their centres of
  mass are centroids.** Re-run to obtain them; object counts, volumes, surfaces,
  shape descriptors and bounding boxes are unaffected and need no re-run.

  The substituted source is laid out to match the label image exactly — one
  channel, frames outermost, Z innermost — so objects in a time series are
  measured against their own timepoint. `OC3DSDRunner.measureFilterAndMap`, the
  seam the equivalence harness drives, deliberately keeps the old meaning: it is
  handed a bare label image that `params.input` did not produce, so there is no
  analysed image for it to fall back to.

- **A batch re-run no longer consumes its own previous output.** Leaving the
  output folder blank puts the results inside the input folder — the obvious
  thing to do, and what the dialog offers. Discovery is recursive by default and
  label images are saved by default, so the first run wrote `_labels.tif` files
  into the tree it had just scanned. Running the same folder a second time then
  measured those label images as though they were new inputs: the object count
  grew, every aggregate and summary gained rows, and nothing indicated it,
  because a label image is a valid input that produces entirely plausible
  numbers. It compounded on each further run. The plugin's own output folder is
  now excluded from discovery, in the run and in the group preview alike.

  Found by reconciling this plugin's discovery against `oc3d-core`'s, which
  carries the exclusion. If you have re-run a batch into its own input folder,
  the results from the second and later runs are wrong and should be regenerated.

### Fixed — carried over from FLASH, where the pipeline's usage pattern hid them

These are corrections to the extracted source, not to a previous release of this
plugin. FLASH runs one image at a time under a human's eye; a batch counter does
not, and each of these produced a plausible-looking wrong number.

- **Single-slice objects are no longer silently deleted.** FLASH removed every
  detection the tracker could not link and exported tracks only, so any object
  present on exactly one Z-slice vanished without warning — systematically
  dropping thin objects, objects clipped by the ends of the stack, and most
  objects in a coarsely sampled stack. Single-slice objects are now recovered as
  real objects, controlled by `Min. slices per object` (default 1), and counted
  and reported either way.
- **Z and T are no longer collapsed into one axis.** FLASH set the frame count to
  `z * t`, which let the tracker link the last Z-slice of one timepoint to the
  first Z-slice of the next and merge them into a single object. Each timepoint
  is now detected and linked independently and the frames are reassembled with
  Z and T intact.
- **Object measurements come from the label image, not from the detector.**
  FLASH reported the mean of the detector's per-slice spot features, where
  "area" was the mean of `pi*r^2` over an object's slices — not a volume, not a
  cross-section, and not comparable between objects of different heights. Those
  values are retained as clearly named diagnostics
  (`Detector_Area_Mean`, `Detector_Quality_Mean`, `Detector_Intensity_Mean`)
  alongside real measured morphometry.
- **Objects are numbered 1..N.** FLASH used TrackMate's track ID plus one, which
  is sparse, holed after filtering, and not stable between runs of the same
  image. Numbering is now contiguous and deterministic — first slice of
  appearance, then centroid Y, then centroid X — with the detector's own label
  preserved in `Detector_Track_ID`.
- **The linking distance states its units.** It is read by TrackMate in
  calibrated units, so the same number meant five pixels on an uncalibrated
  stack and fifty at 0.1 µm/pixel — and over-linking merges neighbouring
  objects, the exact failure this plugin exists to prevent. The dialog now shows
  the pixel equivalent, says so when an image is uncalibrated, and the log and
  batch manifest record both readings.

### Build

- **`pom-scijava` 31.1.0 → 43.0.0**, matching the rest of the family. This moves
  dozens of managed versions at once, including **ImageJ 1.x from 1.53f to
  1.54p** — the library every measurement and every batch CSV is written
  through. The full equivalence and batch golden sets were run against it and
  every value and every byte matched, so the upgrade changes nothing a user
  sees. **TrackMate stays pinned at 7.14.0**, checked explicitly after the bump
  rather than left to the parent, and the plugin still compiles for Java 8.

- **`oc3d-core` is pinned to fixed `0.1.1`** rather than tracking a
  snapshot. The module's code is bundled inside this plugin's jar, so what it
  contained at build time is part of what gets released, not a build detail. On
  a snapshot it changed three times during this migration and two builds twenty
  minutes apart carried different code — every result still matched, but only
  because the comparison was re-run each time. A fixed version cannot change
  underneath a build, and the jar now records which one it carries. Version
  0.1.1 supplies the shared full-shape map rendering fix directly, so this
  plugin no longer needs a post-build display compatibility wrapper.

### Changed relative to the build plan

- **`mcib3d-core` is not a dependency after all.** The measurement layer turned
  out to be implementable with `ij` alone — 3D Objects Counter+'s accumulator
  already computes the Lindblad (2005) corrected surface itself rather than
  calling mcib3d. Measurement is therefore `ij`-only, and `3D_Objects_Counter`
  is not a dependency either: this plugin never thresholds and never runs
  connected components, so the native counter has nothing to contribute.
- **Sphericity and compactness are computed here.** 3D Objects Counter+ leaves
  those two columns to the native counter and writes NaN from its own
  accumulator. With no native counter in this path they are computed from the
  corrected surface that was already being accumulated, to mcib3d's definition.

  **Verified against mcib3d itself.** Two plugins in the same family filling the
  same two columns by two different code paths — 3D Objects Counter+ through
  mcib3d's `MeasureCompactness`, this plugin through its own Lindblad (2005)
  weighted-configuration surface in `ij` — is exactly the arrangement in which
  they can quietly drift apart and report different shapes for the same object.
  The two now agree to within 1e-9 relative across seven shapes chosen to hit
  every branch of the weight table (ball, cube, one-voxel slab, one-voxel rod,
  hollow shell with an interior cavity, L-shape), and both decline to report a
  shape for an isolated voxel. mcib3d is a test-scoped dependency for this check
  only; it is not linked into the plugin and the measurement path is still
  `ij`-only.

### Known limitations

- Detection is 2D per slice. This is not a 3D StarDist model, and no such model
  exists for Fiji. Objects that are strongly concave in Z, or sampled with a
  large Z-step, will link poorly. The `Slices` column and the single-slice count
  in the summary exist so those cases are visible.
- The learned detector requires roughly 159 MB of StarDist, TrackMate and native
  TensorFlow runtime JARs. The first-run installer retrieves and verifies the
  tested versions, but the download size itself cannot be removed: the learned
  detector is the plugin.
- Accuracy against manual 3D ground truth has not been measured. That benchmark
  is planned before any preprint.
