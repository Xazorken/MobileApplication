package com.tokobangunan.buildcraft.domain.model;

/**
 * State visualizer preview AR real-time di atas feed kamera.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b*\b\u0087\b\u0018\u00002\u00020\u0001B\u00a7\u0001\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\b\b\u0002\u0010\n\u001a\u00020\t\u0012\b\b\u0002\u0010\u000b\u001a\u00020\f\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u000f\u001a\u00020\f\u0012\b\b\u0002\u0010\u0010\u001a\u00020\u0007\u0012\b\b\u0002\u0010\u0011\u001a\u00020\f\u0012\u0016\b\u0002\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u0013\u0012\u0016\b\u0002\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u0013\u0012\n\b\u0002\u0010\u0015\u001a\u0004\u0018\u00010\u0016\u00a2\u0006\u0002\u0010\u0017J\u000b\u0010-\u001a\u0004\u0018\u00010\u0003H\u00c6\u0003J\t\u0010.\u001a\u00020\fH\u00c6\u0003J\u0017\u0010/\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u0013H\u00c6\u0003J\u0017\u00100\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u0013H\u00c6\u0003J\u0010\u00101\u001a\u0004\u0018\u00010\u0016H\u00c6\u0003\u00a2\u0006\u0002\u0010\u001fJ\t\u00102\u001a\u00020\u0005H\u00c6\u0003J\t\u00103\u001a\u00020\u0007H\u00c6\u0003J\t\u00104\u001a\u00020\tH\u00c6\u0003J\t\u00105\u001a\u00020\tH\u00c6\u0003J\t\u00106\u001a\u00020\fH\u00c6\u0003J\t\u00107\u001a\u00020\u000eH\u00c6\u0003J\t\u00108\u001a\u00020\fH\u00c6\u0003J\t\u00109\u001a\u00020\u0007H\u00c6\u0003J\u00b0\u0001\u0010:\u001a\u00020\u00002\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\t2\b\b\u0002\u0010\u000b\u001a\u00020\f2\b\b\u0002\u0010\r\u001a\u00020\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\f2\b\b\u0002\u0010\u0010\u001a\u00020\u00072\b\b\u0002\u0010\u0011\u001a\u00020\f2\u0016\b\u0002\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u00132\u0016\b\u0002\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u00132\n\b\u0002\u0010\u0015\u001a\u0004\u0018\u00010\u0016H\u00c6\u0001\u00a2\u0006\u0002\u0010;J\u0013\u0010<\u001a\u00020\u000e2\b\u0010=\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010>\u001a\u00020\tH\u00d6\u0001J\t\u0010?\u001a\u00020\u0007H\u00d6\u0001R\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\u0011\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\u000b\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001bR\u0011\u0010\r\u001a\u00020\u000e\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u001dR\u0015\u0010\u0015\u001a\u0004\u0018\u00010\u0016\u00a2\u0006\n\n\u0002\u0010 \u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u000f\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001bR\u001f\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u0013\u00a2\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u001f\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u0013\u00a2\u0006\b\n\u0000\u001a\u0004\b$\u0010#R\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b%\u0010&R\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b'\u0010(R\u0011\u0010\u0010\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b)\u0010\u0019R\u0011\u0010\n\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b*\u0010+R\u0011\u0010\b\u001a\u00020\t\u00a2\u0006\b\n\u0000\u001a\u0004\b,\u0010+\u00a8\u0006@"}, d2 = {"Lcom/tokobangunan/buildcraft/domain/model/ARPreviewState;", "", "selectedProduct", "Lcom/tokobangunan/buildcraft/data/model/Product;", "surfaceType", "Lcom/tokobangunan/buildcraft/data/model/SurfaceType;", "colorHex", "", "tileWidthCm", "", "tileLengthCm", "groutWidthMm", "", "isSimulationActive", "", "opacity", "texturePattern", "detectedPlaneConfidence", "rulerPointA", "Lkotlin/Pair;", "rulerPointB", "measuredDistanceM", "", "(Lcom/tokobangunan/buildcraft/data/model/Product;Lcom/tokobangunan/buildcraft/data/model/SurfaceType;Ljava/lang/String;IIFZFLjava/lang/String;FLkotlin/Pair;Lkotlin/Pair;Ljava/lang/Double;)V", "getColorHex", "()Ljava/lang/String;", "getDetectedPlaneConfidence", "()F", "getGroutWidthMm", "()Z", "getMeasuredDistanceM", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getOpacity", "getRulerPointA", "()Lkotlin/Pair;", "getRulerPointB", "getSelectedProduct", "()Lcom/tokobangunan/buildcraft/data/model/Product;", "getSurfaceType", "()Lcom/tokobangunan/buildcraft/data/model/SurfaceType;", "getTexturePattern", "getTileLengthCm", "()I", "getTileWidthCm", "component1", "component10", "component11", "component12", "component13", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "(Lcom/tokobangunan/buildcraft/data/model/Product;Lcom/tokobangunan/buildcraft/data/model/SurfaceType;Ljava/lang/String;IIFZFLjava/lang/String;FLkotlin/Pair;Lkotlin/Pair;Ljava/lang/Double;)Lcom/tokobangunan/buildcraft/domain/model/ARPreviewState;", "equals", "other", "hashCode", "toString", "app_debug"})
public final class ARPreviewState {
    @org.jetbrains.annotations.Nullable()
    private final com.tokobangunan.buildcraft.data.model.Product selectedProduct = null;
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.model.SurfaceType surfaceType = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String colorHex = null;
    private final int tileWidthCm = 0;
    private final int tileLengthCm = 0;
    private final float groutWidthMm = 0.0F;
    private final boolean isSimulationActive = false;
    private final float opacity = 0.0F;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String texturePattern = null;
    private final float detectedPlaneConfidence = 0.0F;
    @org.jetbrains.annotations.Nullable()
    private final kotlin.Pair<java.lang.Float, java.lang.Float> rulerPointA = null;
    @org.jetbrains.annotations.Nullable()
    private final kotlin.Pair<java.lang.Float, java.lang.Float> rulerPointB = null;
    @org.jetbrains.annotations.Nullable()
    private final java.lang.Double measuredDistanceM = null;
    
    @org.jetbrains.annotations.Nullable()
    public final com.tokobangunan.buildcraft.data.model.Product component1() {
        return null;
    }
    
    public final float component10() {
        return 0.0F;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final kotlin.Pair<java.lang.Float, java.lang.Float> component11() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final kotlin.Pair<java.lang.Float, java.lang.Float> component12() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Double component13() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.model.SurfaceType component2() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component3() {
        return null;
    }
    
    public final int component4() {
        return 0;
    }
    
    public final int component5() {
        return 0;
    }
    
    public final float component6() {
        return 0.0F;
    }
    
    public final boolean component7() {
        return false;
    }
    
    public final float component8() {
        return 0.0F;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component9() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.domain.model.ARPreviewState copy(@org.jetbrains.annotations.Nullable()
    com.tokobangunan.buildcraft.data.model.Product selectedProduct, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.SurfaceType surfaceType, @org.jetbrains.annotations.NotNull()
    java.lang.String colorHex, int tileWidthCm, int tileLengthCm, float groutWidthMm, boolean isSimulationActive, float opacity, @org.jetbrains.annotations.NotNull()
    java.lang.String texturePattern, float detectedPlaneConfidence, @org.jetbrains.annotations.Nullable()
    kotlin.Pair<java.lang.Float, java.lang.Float> rulerPointA, @org.jetbrains.annotations.Nullable()
    kotlin.Pair<java.lang.Float, java.lang.Float> rulerPointB, @org.jetbrains.annotations.Nullable()
    java.lang.Double measuredDistanceM) {
        return null;
    }
    
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
    
    public ARPreviewState(@org.jetbrains.annotations.Nullable()
    com.tokobangunan.buildcraft.data.model.Product selectedProduct, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.SurfaceType surfaceType, @org.jetbrains.annotations.NotNull()
    java.lang.String colorHex, int tileWidthCm, int tileLengthCm, float groutWidthMm, boolean isSimulationActive, float opacity, @org.jetbrains.annotations.NotNull()
    java.lang.String texturePattern, float detectedPlaneConfidence, @org.jetbrains.annotations.Nullable()
    kotlin.Pair<java.lang.Float, java.lang.Float> rulerPointA, @org.jetbrains.annotations.Nullable()
    kotlin.Pair<java.lang.Float, java.lang.Float> rulerPointB, @org.jetbrains.annotations.Nullable()
    java.lang.Double measuredDistanceM) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.tokobangunan.buildcraft.data.model.Product getSelectedProduct() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.model.SurfaceType getSurfaceType() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getColorHex() {
        return null;
    }
    
    public final int getTileWidthCm() {
        return 0;
    }
    
    public final int getTileLengthCm() {
        return 0;
    }
    
    public final float getGroutWidthMm() {
        return 0.0F;
    }
    
    public final boolean isSimulationActive() {
        return false;
    }
    
    public final float getOpacity() {
        return 0.0F;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getTexturePattern() {
        return null;
    }
    
    public final float getDetectedPlaneConfidence() {
        return 0.0F;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final kotlin.Pair<java.lang.Float, java.lang.Float> getRulerPointA() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final kotlin.Pair<java.lang.Float, java.lang.Float> getRulerPointB() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Double getMeasuredDistanceM() {
        return null;
    }
    
    public ARPreviewState() {
        super();
    }
}