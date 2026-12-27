package com.kindred;

import org.junit.jupiter.api.Test;

class FrameTimingsTest {
    @Test void measuresAndClearsEachWindow() {
        var timings = new FrameTimings();
        timings.record(FrameTimings.Phase.UPDATE, 2_000_000);
        timings.record(FrameTimings.Phase.UPDATE, 4_000_000);
        timings.frameStarted(1_000_000);
        timings.frameStarted(17_000_000);
        timings.frameStarted(42_000_000);
        timings.dropped(3);
        String report = timings.reportAndReset();
        assert report.contains("UPDATE avg=3.00 max=4.00 ms n=2");
        assert report.contains("FRAME_GAP avg=20.50 max=25.00 ms n=2");
        assert report.contains("frameGaps>20ms=1");
        assert report.contains("RETAINED_UI n=0");
        assert report.contains("estimatedDroppedUpdates=3");
        timings.frameStarted(58_000_000);
        report = timings.reportAndReset();
        assert report.contains("UPDATE n=0");
        assert report.contains("FRAME_GAP avg=16.00 max=16.00 ms n=1");
        assert report.contains("frameGaps>20ms=0");
        assert report.contains("estimatedDroppedUpdates=0");
    }
}
