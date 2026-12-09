package app.tuxguitar.graphics.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import app.tuxguitar.ui.resource.UIColorModel;

public class TestLoopGradient {

	@Test
	public void testGradientEndpointsAndMidpoint() {
		UIColorModel start = TGResources.interpolateLoopGradient(0.0);
		assertEquals(0x80, start.getRed());
		assertEquals(0xCB, start.getGreen());
		assertEquals(0xB4, start.getBlue());

		UIColorModel mid = TGResources.interpolateLoopGradient(0.5);
		assertEquals(0xB4, mid.getRed());
		assertEquals(0x8B, mid.getGreen());
		assertEquals(0xE0, mid.getBlue());

		UIColorModel end = TGResources.interpolateLoopGradient(1.0);
		assertEquals(0xE4, end.getRed());
		assertEquals(0x9A, end.getGreen());
		assertEquals(0xB6, end.getBlue());
	}

	@Test
	public void testMultiMeasureContinuityAcross1_10_100Measures() {
		for (int total : new int[] { 1, 10, 100 }) {
			for (int m = 0; m < total; m++) {
				double tStart = (double) m / (double) total;
				double tEnd = (double) (m + 1) / (double) total;
				assertTrue(tStart >= 0.0 && tStart < tEnd && tEnd <= 1.0);
				if (m > 0) {
					double prevEnd = (double) m / (double) total;
					UIColorModel prev = TGResources.interpolateLoopGradient(prevEnd);
					UIColorModel curr = TGResources.interpolateLoopGradient(tStart);
					assertEquals(prev.getRed(), curr.getRed());
					assertEquals(prev.getGreen(), curr.getGreen());
					assertEquals(prev.getBlue(), curr.getBlue());
				}
			}
		}
	}
}
