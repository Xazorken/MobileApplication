package com.tokobangunan.buildcraft.domain.model;

/**
 * Hasil kalkulasi Smart Material Estimator secara komprehensif dan transparan.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0006\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u000e\n\u0002\b'\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0087\b\u0018\u00002\u00020\u0001B\u008b\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\u0006\u0010\n\u001a\u00020\u0005\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u0005\u0012\u0006\u0010\u000e\u001a\u00020\u0005\u0012\u0006\u0010\u000f\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0010\u001a\u00020\f\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0005\u0012\u0006\u0010\u0012\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0013\u001a\u00020\f\u0012\u0006\u0010\u0014\u001a\u00020\u0015\u00a2\u0006\u0002\u0010\u0016J\t\u0010+\u001a\u00020\u0003H\u00c6\u0003J\t\u0010,\u001a\u00020\u0005H\u00c6\u0003J\t\u0010-\u001a\u00020\u0005H\u00c6\u0003J\t\u0010.\u001a\u00020\fH\u00c6\u0003J\t\u0010/\u001a\u00020\u0005H\u00c6\u0003J\t\u00100\u001a\u00020\u0005H\u00c6\u0003J\t\u00101\u001a\u00020\fH\u00c6\u0003J\t\u00102\u001a\u00020\u0015H\u00c6\u0003J\t\u00103\u001a\u00020\u0005H\u00c6\u0003J\t\u00104\u001a\u00020\u0005H\u00c6\u0003J\t\u00105\u001a\u00020\u0005H\u00c6\u0003J\t\u00106\u001a\u00020\u0005H\u00c6\u0003J\t\u00107\u001a\u00020\u0005H\u00c6\u0003J\t\u00108\u001a\u00020\u0005H\u00c6\u0003J\t\u00109\u001a\u00020\fH\u00c6\u0003J\t\u0010:\u001a\u00020\u0005H\u00c6\u0003J\u00a9\u0001\u0010;\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u00052\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u00052\b\b\u0002\u0010\u000b\u001a\u00020\f2\b\b\u0002\u0010\r\u001a\u00020\u00052\b\b\u0002\u0010\u000e\u001a\u00020\u00052\b\b\u0002\u0010\u000f\u001a\u00020\u00052\b\b\u0002\u0010\u0010\u001a\u00020\f2\b\b\u0002\u0010\u0011\u001a\u00020\u00052\b\b\u0002\u0010\u0012\u001a\u00020\u00052\b\b\u0002\u0010\u0013\u001a\u00020\f2\b\b\u0002\u0010\u0014\u001a\u00020\u0015H\u00c6\u0001J\u0013\u0010<\u001a\u00020=2\b\u0010>\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010?\u001a\u00020\fH\u00d6\u0001J\t\u0010@\u001a\u00020\u0015H\u00d6\u0001R\u0011\u0010\u0014\u001a\u00020\u0015\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0013\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0012\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0011\u0010\n\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001cR\u0011\u0010\u0011\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001cR\u0011\u0010\u0010\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u001aR\u0011\u0010\b\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b \u0010\u001cR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\u0011\u0010\u0007\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b#\u0010\u001cR\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b$\u0010\u001cR\u0011\u0010\u0006\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b%\u0010\u001cR\u0011\u0010\u000f\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b&\u0010\u001cR\u0011\u0010\r\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b'\u0010\u001cR\u0011\u0010\u000e\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b(\u0010\u001cR\u0011\u0010\u000b\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b)\u0010\u001aR\u0011\u0010\t\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b*\u0010\u001c\u00a8\u0006A"}, d2 = {"Lcom/tokobangunan/buildcraft/domain/model/EstimationResult;", "", "product", "Lcom/tokobangunan/buildcraft/data/model/Product;", "roomLengthM", "", "roomWidthM", "roomHeightM", "netAreaM2", "wastePercentage", "grossAreaM2", "unitsRequired", "", "totalPiecesOrLiters", "unitPrice", "totalMaterialCost", "groutOrPrimerUnits", "groutOrPrimerCost", "estimatedTotalCost", "coats", "breakdownNote", "", "(Lcom/tokobangunan/buildcraft/data/model/Product;DDDDDDIDDDIDDILjava/lang/String;)V", "getBreakdownNote", "()Ljava/lang/String;", "getCoats", "()I", "getEstimatedTotalCost", "()D", "getGrossAreaM2", "getGroutOrPrimerCost", "getGroutOrPrimerUnits", "getNetAreaM2", "getProduct", "()Lcom/tokobangunan/buildcraft/data/model/Product;", "getRoomHeightM", "getRoomLengthM", "getRoomWidthM", "getTotalMaterialCost", "getTotalPiecesOrLiters", "getUnitPrice", "getUnitsRequired", "getWastePercentage", "component1", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "", "other", "hashCode", "toString", "app_debug"})
public final class EstimationResult {
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.model.Product product = null;
    private final double roomLengthM = 0.0;
    private final double roomWidthM = 0.0;
    private final double roomHeightM = 0.0;
    private final double netAreaM2 = 0.0;
    private final double wastePercentage = 0.0;
    private final double grossAreaM2 = 0.0;
    private final int unitsRequired = 0;
    private final double totalPiecesOrLiters = 0.0;
    private final double unitPrice = 0.0;
    private final double totalMaterialCost = 0.0;
    private final int groutOrPrimerUnits = 0;
    private final double groutOrPrimerCost = 0.0;
    private final double estimatedTotalCost = 0.0;
    private final int coats = 0;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String breakdownNote = null;
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.model.Product component1() {
        return null;
    }
    
    public final double component10() {
        return 0.0;
    }
    
    public final double component11() {
        return 0.0;
    }
    
    public final int component12() {
        return 0;
    }
    
    public final double component13() {
        return 0.0;
    }
    
    public final double component14() {
        return 0.0;
    }
    
    public final int component15() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component16() {
        return null;
    }
    
    public final double component2() {
        return 0.0;
    }
    
    public final double component3() {
        return 0.0;
    }
    
    public final double component4() {
        return 0.0;
    }
    
    public final double component5() {
        return 0.0;
    }
    
    public final double component6() {
        return 0.0;
    }
    
    public final double component7() {
        return 0.0;
    }
    
    public final int component8() {
        return 0;
    }
    
    public final double component9() {
        return 0.0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.domain.model.EstimationResult copy(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product product, double roomLengthM, double roomWidthM, double roomHeightM, double netAreaM2, double wastePercentage, double grossAreaM2, int unitsRequired, double totalPiecesOrLiters, double unitPrice, double totalMaterialCost, int groutOrPrimerUnits, double groutOrPrimerCost, double estimatedTotalCost, int coats, @org.jetbrains.annotations.NotNull()
    java.lang.String breakdownNote) {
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
    
    public EstimationResult(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product product, double roomLengthM, double roomWidthM, double roomHeightM, double netAreaM2, double wastePercentage, double grossAreaM2, int unitsRequired, double totalPiecesOrLiters, double unitPrice, double totalMaterialCost, int groutOrPrimerUnits, double groutOrPrimerCost, double estimatedTotalCost, int coats, @org.jetbrains.annotations.NotNull()
    java.lang.String breakdownNote) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.model.Product getProduct() {
        return null;
    }
    
    public final double getRoomLengthM() {
        return 0.0;
    }
    
    public final double getRoomWidthM() {
        return 0.0;
    }
    
    public final double getRoomHeightM() {
        return 0.0;
    }
    
    public final double getNetAreaM2() {
        return 0.0;
    }
    
    public final double getWastePercentage() {
        return 0.0;
    }
    
    public final double getGrossAreaM2() {
        return 0.0;
    }
    
    public final int getUnitsRequired() {
        return 0;
    }
    
    public final double getTotalPiecesOrLiters() {
        return 0.0;
    }
    
    public final double getUnitPrice() {
        return 0.0;
    }
    
    public final double getTotalMaterialCost() {
        return 0.0;
    }
    
    public final int getGroutOrPrimerUnits() {
        return 0;
    }
    
    public final double getGroutOrPrimerCost() {
        return 0.0;
    }
    
    public final double getEstimatedTotalCost() {
        return 0.0;
    }
    
    public final int getCoats() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getBreakdownNote() {
        return null;
    }
}