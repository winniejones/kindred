package com.kindred;

import java.util.Locale;
import java.util.StringJoiner;

final class FrameTimings {
    enum Phase { UPDATE, INPUT, WORLD, TERRAIN, ENTITIES, WORLD_DEBUG, WORLD_COPY, LEGACY_UI, RETAINED_UI, PRESENT, FRAME_GAP }

    private final long[] totals = new long[Phase.values().length];
    private final long[] maxima = new long[totals.length];
    private final long[] counts = new long[totals.length];
    private long droppedUpdates;
    private long slowFrames;
    private long lastFrameStarted;

    void record(Phase phase, long nanos) {
        int i = phase.ordinal();
        totals[i] += nanos;
        maxima[i] = Math.max(maxima[i], nanos);
        counts[i]++;
        if (phase == Phase.FRAME_GAP && nanos > 20_000_000L) slowFrames++;
    }

    void frameStarted(long now) {
        if (lastFrameStarted != 0) record(Phase.FRAME_GAP, now - lastFrameStarted);
        lastFrameStarted = now;
    }

    void dropped(long count) { droppedUpdates += count; }

    String reportAndReset() {
        var report = new StringJoiner(" | ", "PERF | ", "");
        for (var phase : Phase.values()) {
            int i = phase.ordinal();
            if (counts[i] != 0) {
                report.add(String.format(Locale.ROOT, "%s avg=%.2f max=%.2f ms n=%d",
                        phase, totals[i] / (counts[i] * 1_000_000.0), maxima[i] / 1_000_000.0, counts[i]));
            } else {
                report.add(phase + " n=0");
            }
            totals[i] = maxima[i] = counts[i] = 0;
        }
        report.add("frameGaps>20ms=" + slowFrames);
        report.add("estimatedDroppedUpdates=" + droppedUpdates);
        droppedUpdates = slowFrames = 0;
        return report.toString();
    }
}
