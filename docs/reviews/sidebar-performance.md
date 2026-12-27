# Sidebar performance checkpoint

Desktop feedback confirmed the sidebar interactions work and reported lag primarily
while Details is open. The local paint probe reproduced a higher cost when the
modal shades the entire canvas. The subsequent desktop timings identify terrain conversion as the dominant cost.
Keep the legacy layout as the default until the remaining parity checks pass.

## Desktop findings

The follow-up showed that the backdrop optimization alone did not resolve
the visible lag. The provided four five-second samples cover 570 rendered
frames. Frame-weighted means are shown in milliseconds.

| Phase | Mean |
| --- | ---: |
| World | 28.61 |
| Legacy UI | 3.48 |
| Retained UI | 0.14 |
| Present | 2.58 |
| Frame gap | 35.28 |

The update rate remained around 60 UPS, with around 28 FPS and no estimated
dropped updates. World takes roughly 81% of the frame interval in these
samples. The terrain optimization below addresses this result.

## Terrain optimization

Level.render calls Tile.render for visible tiles, which previously invoked
Screen.drawSpriteWithOffset. That path converts the source image to ARGB one
pixel at a time for every repeated tile. Screen now offers a terrain-specific
blit. It decodes each distinct visible image at most once per frame, copies
rows of tiles without the magenta color key, and skips keyed pixels otherwise.
The cache is cleared in Screen.clear, so tile mutations between frames are
visible on the next frame. Entity sprites retain their existing drawing path.
The terrain contract is that tile images remain unchanged within a frame.

A repeatable headless probe uses two synthetic TYPE_4BYTE_ABGR spritesheet
subimages, 16 × 16 tiles, a 900 × 500 target, camera offset (5, 7), 100
warm-up frames and 150 measured frames per path. It checks pixel equality
between both paths and includes frame clear in both measurements.

| Path | Median | p95 | Maximum |
| --- | ---: | ---: | ---: |
| Original per-pixel conversion | 12.602 ms | 20.616 ms | 70.869 ms |
| Frame-local terrain cache | 0.396 ms | 0.507 ms | 1.274 ms |

These timings are local to the synthetic terrain fixture. They do not predict
desktop frame rate. Run `./gradlew :engine:terrainBlitProbe` to repeat them.
Three additional engine tests compare formats, clipping, camera offsets,
color-key behavior, transparency and changing image contents between frames.

The next `--perf` output breaks WORLD into TERRAIN, ENTITIES, WORLD_DEBUG
and WORLD_COPY. All four are included in WORLD. Screen clear is also included
in WORLD. Collect new desktop samples to identify any remaining expensive path.

## Desktop retest after terrain optimization

The player reported a noticeable improvement. The warm five-second sample
at 15:35:48.598 contains 300 updates and 300 rendered frames. The supplied
logs show sustained 60 FPS and 60 UPS after the initial warm-up.

| Phase | Before (570 frames) | After (300 frames) |
| --- | ---: | ---: |
| World | 28.61 ms | 2.09 ms |
| Terrain | Not instrumented | 0.81 ms |
| Entities | Not instrumented | 0.55 ms |
| World debug | Not instrumented | 0.09 ms |
| World copy | Not instrumented | 0.38 ms |
| Legacy UI | 3.48 ms | 3.93 ms |
| Retained UI | 0.14 ms | 0.20 ms |
| Present | 2.58 ms | 5.85 ms |
| Frame gap | 35.28 ms | 16.67 ms |
| Frame gaps above 20 ms | 570 / 570 | 7 / 300 |
| Estimated dropped updates | 0 | 0 |

World rendering is about 93% faster in the supplied warm desktop samples.
The first five-second window included a 1,072.82 ms maximum in ENTITIES
and 64 estimated dropped updates during startup, so it is excluded from
the warm comparison. Investigate startup separately if it remains disruptive.
The exact expensive startup operation has not been identified.

The reported steady-state lag has been addressed for this sampled session.
The legacy UI and presentation remain the largest measured phases in the
warm frame, but the frame rate now reaches the current 60 Hz target. Keep the
timing flag for future migration checks. These samples do not establish parity
across every scene and input state or the unflagged layout.

## Isolated paint measurements

OpenJDK 21.0.13.1 on a headless AMD EPYC 9V74 environment. The probe creates
the actual SkillsSidebar and a 900 × 500 TYPE_INT_RGB image, resets the pixels
between samples, warms up for 1,500 frames and measures 3,000 frames per state.
Only the retained painting and graphics context creation/disposal are timed.

| State | Median | p95 | Maximum |
| --- | ---: | ---: | ---: |
| Two visible slots (Java2D) | 0.020 ms | 0.059 ms | 2.385 ms |
| Details modal (Java2D) | 1.949 ms | 4.275 ms | 55.725 ms |
| Details modal (RGB backdrop) | 0.686 ms | 1.742 ms | 17.602 ms |

The modal includes a translucent fill across the entire logical canvas. The
game host now handles this specific full-canvas backdrop with three cached
channel lookup tables over the existing RGB pixel buffer. Other fills, partial
backdrops and non-RGB images keep Java2D's existing behavior. The modal backdrop
call defaults to the existing renderer fill, so Playground remains unchanged.
The new median is about 65% lower in this isolated comparison. The pixel
equivalence test compares random backgrounds, nested modal layers and both
full and partial bounds.
These timings exclude world simulation, legacy UI, canvas scaling, BufferStrategy
presentation, input handling and other work. They cannot establish desktop FPS.
The ordinary sidebar paint cost does not justify a caching layer by itself.

Repeat the probe with `./gradlew :game:sidebarPaintProbe` using JDK 21. It reports
timings rather than enforcing a machine-dependent threshold.

## Desktop comparison

Run each command in a separate process. On Windows PowerShell use the wrapper
from the repository root.

```powershell
.\gradlew.bat :game:run --args="--perf"
.\gradlew.bat :game:run --args="--sidebar-preview --perf"
```

Allow startup to settle for 10 seconds. Compare the same scene and window size.
For the preview include idle, moving the player, both slots open, pointer motion
over the slots, and Details open. Capture two `PERF` lines per state when possible.
The logs report once per five-second window only in perf mode.

| Metric | What it measures |
| --- | --- |
| UPDATE | Full simulation update including input and legacy UI update |
| INPUT | Draining queued input events (included in UPDATE) |
| WORLD | World drawing, debug drawing and logical-buffer copy |
| LEGACY_UI | Painting legacy panels |
| RETAINED_UI | Painting the new stage, including modal shading |
| PRESENT | Drawing the scaled buffer and showing it through BufferStrategy |
| FRAME_GAP | Time between render starts, including update and scheduling |
| frameGaps>20ms | Number of gaps exceeding 20 ms |
| estimatedDroppedUpdates | Whole updates discarded by the existing catch-up limits |

At 60 Hz a frame has about 16.67 ms available. Read the averages and maxima
together with existing FPS/UPS counters. Do not sum INPUT and UPDATE, and
allow for samples with different counts when updates catch up. Maxima may be
affected by scheduling or garbage collection. Use the same settings for each run.

If the regular sidebar increases RETAINED_UI significantly, profile that
path first. If UPDATE, WORLD or PRESENT dominate in both runs, seek the cause
there before adding more UI abstractions. If only Details is affected, measure
the full-screen alpha fill separately. Record the comparison here before
choosing a fix.

## Verification

68 isolated UI/game Java 21 test methods completed using an assertion runner, and all
34 Playground visual baselines matched. The timing aggregation test checks
window reset, missing phases, slow gaps and dropped-update reporting. The
desktop instrumentation wiring and full Gradle build remain unverified in
the headless environment. The three isolated terrain tests also passed with a temporary no-op logger in the extracted Screen source. The full Gradle test-suite result has not been supplied. Desktop execution and the warm steady-state retest are confirmed above.
