package com.tokobangunan.buildcraft.domain.ar

import org.junit.Assert.assertTrue
import org.junit.Test

class ARMeasurementHelperTest {

    @Test
    fun `floor measurement respects 3D perspective foreshortening`() {
        val horizonY = 0.44f
        // Lebar layar yang sama (0.3 -> 0.7) pada lantai jauh (dekat horizon) harus lebih besar meternya daripada dekat kaki (bawah)
        val farDistM = ARMeasurementHelper.estimatePhysicalDistance(
            pAX = 0.3f, pAY = 0.52f,
            pBX = 0.7f, pBY = 0.52f,
            horizonYNorm = horizonY
        )
        val nearDistM = ARMeasurementHelper.estimatePhysicalDistance(
            pAX = 0.3f, pAY = 0.85f,
            pBX = 0.7f, pBY = 0.85f,
            horizonYNorm = horizonY
        )

        assertTrue("Expected far floor span ($farDistM m) > near floor span ($nearDistM m)", farDistM > nearDistM)
        assertTrue("Expected realistic near floor span > 0.5m", nearDistM > 0.5)
    }

    @Test
    fun `wall measurement returns positive realistic meters`() {
        val wallDistM = ARMeasurementHelper.estimatePhysicalDistance(
            pAX = 0.25f, pAY = 0.20f,
            pBX = 0.75f, pBY = 0.20f,
            horizonYNorm = 0.50f
        )

        assertTrue("Expected realistic wall width between 0.8m and 4.0m, got $wallDistM", wallDistM in 0.8..4.0)
    }
}
