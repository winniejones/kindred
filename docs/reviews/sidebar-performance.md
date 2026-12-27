# Sidebar performance checkpoint

Desktop feedback confirmed the sidebar interactions work and reported lag primarily
while Details is open. The local paint probe reproduced a higher cost when the
modal shades the entire canvas. Actual desktop frame timings are still needed. Keep the legacy layout as the default until
the performance comparison is complete.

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

68 isolated Java 21 test methods completed using an assertion runner, and all
34 Playground visual baselines matched. The timing aggregation test checks
window reset, missing phases, slow gaps and dropped-update reporting. The
desktop instrumentation wiring and full Gradle build remain unverified in
the headless environment. The user confirmed the lag is most noticeable with Details open.
