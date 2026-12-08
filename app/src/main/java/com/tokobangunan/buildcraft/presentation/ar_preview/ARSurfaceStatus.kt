package com.tokobangunan.buildcraft.presentation.ar_preview

import com.tokobangunan.buildcraft.data.model.SurfaceType
import com.tokobangunan.buildcraft.domain.model.ArEngine
import com.tokobangunan.buildcraft.domain.model.ArSessionState
import com.tokobangunan.buildcraft.domain.model.ManualWallStep
import java.util.Locale

/*
 * Teks status & saran mode untuk mode AR (ARCore). Fungsi murni agar bisa diuji unit.
 */

private val IndonesianLocale: Locale = Locale.forLanguageTag("id-ID")

/** Sedang memilih titik dinding manual. */
internal val ManualWallStep.isPicking: Boolean
    get() = this == ManualWallStep.PICK_FIRST || this == ManualWallStep.PICK_SECOND

/**
 * Saran mode dari permukaan di tengah layar: dinding → Cat; lantai → Keramik atau Perabotan.
 * Kosong bila mode aktif sudah cocok dengan permukaan yang sedang dilihat.
 */
internal fun suggestedModes(current: ARMode, inView: SurfaceType?): List<ARMode> = when (inView) {
    SurfaceType.DINDING -> if (current == ARMode.CAT) emptyList() else listOf(ARMode.CAT)
    SurfaceType.LANTAI -> if (current == ARMode.CAT) listOf(ARMode.KERAMIK, ARMode.PERABOTAN) else emptyList()
    null -> emptyList()
}

/** Label permukaan untuk baris saran mode. */
internal fun surfaceLabel(surface: SurfaceType): String = when (surface) {
    SurfaceType.DINDING -> "Dinding terdeteksi"
    SurfaceType.LANTAI -> "Lantai terdeteksi"
}

/**
 * Teks pill deteksi di mode AR, mis. "Dinding terdeteksi • Depth aktif".
 * @param roomName nama ruangan (mode Perabotan) — menggantikan keterangan Depth agar pill tetap pendek.
 */
internal fun arDetectionText(session: ArSessionState, mode: ARMode, roomName: String? = null): String {
    val surfaces = session.surfaces
    val status = when {
        !session.isTracking -> "Menyiapkan pelacakan AR…"
        mode == ARMode.CAT && session.manualWallStep == ManualWallStep.DONE -> {
            val width = formatMeters(session.manualWallWidthM ?: 0f)
            if (session.manualWallMeasured) "Dinding manual • lebar $width" else "Dinding manual • perkiraan $width"
        }
        surfaces.inView != null -> surfaceLabel(surfaces.inView)
        surfaces.hasWall && surfaces.hasFloor -> "Dinding & lantai terdeteksi"
        surfaces.hasWall -> surfaceLabel(SurfaceType.DINDING)
        surfaces.hasFloor -> surfaceLabel(SurfaceType.LANTAI)
        mode == ARMode.CAT -> "Mencari dinding…"
        else -> "Mencari lantai…"
    }
    val extra = roomName ?: "Depth aktif".takeIf { session.isDepthSupported == true }
    return if (extra != null) "$status • $extra" else status
}

/** Titik hijau pada pill: pelacakan aktif dan ada permukaan (atau dinding manual) yang dipakai. */
internal fun arDetectionLive(session: ArSessionState): Boolean =
    session.isTracking && (session.surfaces.hasWall || session.surfaces.hasFloor ||
        session.manualWallStep == ManualWallStep.DONE)

/**
 * Tawarkan dinding manual: mode AR + Cat, pencarian dinding sudah berlarut, belum ada dinding
 * (otomatis maupun manual), dan pengguna sedang tidak memilih titik.
 */
internal fun shouldOfferManualWall(session: ArSessionState, mode: ARMode): Boolean =
    session.engine == ArEngine.ARCORE &&
        mode == ARMode.CAT &&
        session.wallScanStalled &&
        !session.wallFound &&
        session.manualWallStep == ManualWallStep.OFF

internal fun formatMeters(value: Float): String = String.format(IndonesianLocale, "%.2f m", value)
