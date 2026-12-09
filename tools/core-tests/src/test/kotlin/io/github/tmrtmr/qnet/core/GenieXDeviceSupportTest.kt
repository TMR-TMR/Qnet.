package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GenieXDeviceSupportTest {
    private val arm64 = listOf("arm64-v8a")
    private val modernFeatures = setOf("asimdhp", "asimddp", "i8mm")

    @Test
    fun `rejects non Qualcomm arm64 devices with an actionable message`() {
        assertEquals(
            GenieXDeviceSupport.NON_SNAPDRAGON_MESSAGE,
            GenieXDeviceSupport.unsupportedReason(arm64, "Google", "tensor", modernFeatures, cpuOnly = false),
        )
    }

    @Test
    fun `CPU-only variant still rejects non Snapdragon devices`() {
        assertEquals(
            GenieXDeviceSupport.NON_SNAPDRAGON_MESSAGE,
            GenieXDeviceSupport.unsupportedReason(arm64, "Google", "tensor", emptySet(), cpuOnly = true),
        )
    }

    @Test
    fun `CPU-only variant accepts Snapdragon without optimized ISA features`() {
        assertNull(GenieXDeviceSupport.unsupportedReason(arm64, "Qualcomm", "qcom", emptySet(), cpuOnly = true))
    }

    @Test
    fun `optimized variant directs older Snapdragon devices to CPU-only build`() {
        assertEquals(
            GenieXDeviceSupport.CPU_FALLBACK_MESSAGE,
            GenieXDeviceSupport.unsupportedReason(arm64, "Qualcomm", "qcom", setOf("asimddp"), cpuOnly = false),
        )
    }

    @Test
    fun `optimized variant accepts required CPU extensions`() {
        assertNull(GenieXDeviceSupport.unsupportedReason(arm64, "Qualcomm", "qcom", modernFeatures, cpuOnly = false))
    }
}
