package com.tokobangunan.buildcraft.domain.model

import com.tokobangunan.buildcraft.domain.ar.SurfaceSummary

/** Mesin yang menggambar layar AR. */
enum class ArEngine {
    /** Sedang mengecek dukungan ARCore (ArCoreApk.checkAvailabilityAsync). */
    CHECKING,

    /** ARSceneView (SceneView + ARCore): plane nyata, Depth API, anchor. */
    ARCORE,

    /** Mode klasik: CameraX + overlay Canvas lama, tanpa ARCore. */
    KLASIK,
}

/** Kenapa mode klasik dipakai; menentukan pesan dan tombol yang ditampilkan. */
enum class ArFallbackReason {
    /** ARCore aktif. */
    NONE,

    /** Pengguna sendiri memilih mode klasik. */
    USER_CHOICE,

    /** Perangkat tidak didukung ARCore. */
    UNSUPPORTED,

    /** Google Play Services for AR belum terpasang. */
    NOT_INSTALLED,

    /** Google Play Services for AR terlalu lama. */
    NEEDS_UPDATE,

    /** Pengguna membatalkan pemasangan Google Play Services for AR. */
    INSTALL_DECLINED,

    /** Pengecekan gagal (jaringan, Play Store, atau batas waktu). */
    CHECK_FAILED,
}

/** Langkah mode "Tentukan dinding manual". */
enum class ManualWallStep { OFF, PICK_FIRST, PICK_SECOND, DONE }

/** Ketukan dinding manual yang ditolak, beserta alasannya. */
enum class ManualWallIssue { NO_FLOOR_AT_TAP, TOO_SHORT, TOO_WIDE, TRACKING_LOST }

/**
 * Status sesi AR untuk UI. Objek ARCore (Session, Anchor, Plane) tidak disimpan di sini;
 * objek itu hanya hidup di composable ARSceneView selama sesinya berjalan.
 */
data class ArSessionState(
    val engine: ArEngine = ArEngine.CHECKING,
    val fallbackReason: ArFallbackReason = ArFallbackReason.NONE,
    /** ARCore didukung & terpasang, jadi tombol "Mode AR" boleh ditampilkan di mode klasik. */
    val isArCoreReady: Boolean = false,
    /** `null` = belum diketahui (sesi belum dibuat). */
    val isDepthSupported: Boolean? = null,
    val isTracking: Boolean = false,
    val surfaces: SurfaceSummary = SurfaceSummary(),
    /** Sudah pernah terdeteksi di sesi ini (tidak hilang saat pelacakan sempat putus). */
    val wallFound: Boolean = false,
    val floorFound: Boolean = false,
    /**
     * Pemindaian dinding sudah berlarut tanpa hasil (penanda `scanLingering` SceneView, ±8 detik).
     * Biasanya dinding polos tanpa tekstur; layar lalu menawarkan dinding manual.
     */
    val wallScanStalled: Boolean = false,
    val manualWallStep: ManualWallStep = ManualWallStep.OFF,
    val manualWallWidthM: Float? = null,
    /** true = lebar diukur dari dua ketukan; false = perkiraan dinding satu ketukan. */
    val manualWallMeasured: Boolean = false,
    val manualWallIssue: ManualWallIssue? = null,
)
