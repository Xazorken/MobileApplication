package com.tokobangunan.buildcraft.domain.ar;

/**
 * Helper pengukur dimensi ruangan virtual menggunakan 2 titik acuan kamera (AR Virtual Ruler).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J0\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\u00062\b\b\u0002\u0010\n\u001a\u00020\u0004\u00a8\u0006\u000b"}, d2 = {"Lcom/tokobangunan/buildcraft/domain/ar/ARMeasurementHelper;", "", "()V", "estimatePhysicalDistance", "", "pAX", "", "pAY", "pBX", "pBY", "estimatedPlaneDistanceM", "app_debug"})
public final class ARMeasurementHelper {
    @org.jetbrains.annotations.NotNull()
    public static final com.tokobangunan.buildcraft.domain.ar.ARMeasurementHelper INSTANCE = null;
    
    private ARMeasurementHelper() {
        super();
    }
    
    /**
     * Mengestimasi jarak fisik (meter) dari 2 titik persentase layar [0..1]
     * berdasarkan estimasi sudut pandang kamera (FOV) dan jarak rata-rata pengguna ke bidang (2.2 meter).
     */
    public final double estimatePhysicalDistance(float pAX, float pAY, float pBX, float pBY, double estimatedPlaneDistanceM) {
        return 0.0;
    }
}