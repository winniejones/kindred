package com.kindred.engine.render;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

class TerrainBlitTest {
    @Test void matchesSpriteDrawAcrossFormatsCameraOffsetsAndClippedEdges() {
        var random = new Random(42);
        for (int format : new int[]{BufferedImage.TYPE_INT_ARGB, BufferedImage.TYPE_INT_RGB,
                BufferedImage.TYPE_4BYTE_ABGR, BufferedImage.TYPE_BYTE_INDEXED}) {
            var sheet = new BufferedImage(32, 32, format);
            sheet.setRGB(0, 0, 32, 32, random.ints(1024).toArray(), 0, 32);
            sheet.setRGB(8, 8, 0xffff00ff);
            sheet.setRGB(9, 8, 0x0000ff00);
            var tile = sheet.getSubimage(8, 8, 16, 16);
            var expected = new Screen(31, 25);
            var actual = new Screen(31, 25);
            for (int offset : new int[]{-7, 0, 9}) {
                expected.clear();
                actual.clear();
                expected.setOffset(offset, offset);
                actual.setOffset(offset, offset);
                Arrays.fill(expected.pixels, 0xff123456);
                Arrays.fill(actual.pixels, 0xff123456);
                for (int y : new int[]{-40, -8, 0, 12, 24, 50}) {
                    for (int x : new int[]{-40, -8, 0, 12, 30, 50}) {
                        expected.drawSpriteWithOffset(x, y, tile);
                        actual.drawTileWithOffset(x, y, tile);
                        assert Arrays.equals(expected.pixels, actual.pixels) : format + " " + x + " " + y;
                    }
                }
            }
        }
    }

    @Test void decodesChangedTileContentsInNextFrame() {
        var image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        var screen = new Screen(4, 4);
        image.setRGB(0, 0, 0xff010203);
        screen.drawTileWithOffset(0, 0, image);
        assert screen.pixels[0] == 0xff010203;
        image.setRGB(0, 0, 0xffff00ff);
        image.setRGB(1, 0, 0xffaabbcc);
        screen.clear();
        screen.drawTileWithOffset(0, 0, image);
        assert screen.pixels[0] == 0;
        assert screen.pixels[1] == 0xffaabbcc;
    }

    @Test void opaqueAndKeyedTilesPreserveExactPixelOrder() {
        var tile = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        tile.setRGB(0, 0, 0xff123456);
        tile.setRGB(1, 0, 0x00000000);
        tile.setRGB(0, 1, 0xffff00ff);
        tile.setRGB(1, 1, 0x80aabbcc);
        var screen = new Screen(4, 4);
        Arrays.fill(screen.pixels, 0xff987654);
        screen.drawTileWithOffset(1, 1, tile);
        assert screen.pixels[5] == 0xff123456;
        assert screen.pixels[6] == 0;
        assert screen.pixels[9] == 0xff987654;
        assert screen.pixels[10] == 0x80aabbcc;
    }
}
