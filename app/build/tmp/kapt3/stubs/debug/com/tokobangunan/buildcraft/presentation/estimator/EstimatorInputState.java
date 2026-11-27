package com.tokobangunan.buildcraft.presentation.estimator;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\"\b\u0087\b\u0018\u00002\u00020\u0001Bk\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\n\u0012\b\b\u0002\u0010\u000b\u001a\u00020\f\u0012\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u000e\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0010\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0010\u00a2\u0006\u0002\u0010\u0012J\t\u0010#\u001a\u00020\u0003H\u00c6\u0003J\t\u0010$\u001a\u00020\u0010H\u00c6\u0003J\t\u0010%\u001a\u00020\u0003H\u00c6\u0003J\t\u0010&\u001a\u00020\u0003H\u00c6\u0003J\t\u0010'\u001a\u00020\u0003H\u00c6\u0003J\t\u0010(\u001a\u00020\bH\u00c6\u0003J\t\u0010)\u001a\u00020\nH\u00c6\u0003J\t\u0010*\u001a\u00020\fH\u00c6\u0003J\u000b\u0010+\u001a\u0004\u0018\u00010\u000eH\u00c6\u0003J\t\u0010,\u001a\u00020\u0010H\u00c6\u0003Jo\u0010-\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\f2\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\u0010H\u00c6\u0001J\u0013\u0010.\u001a\u00020\u00102\b\u0010/\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u00100\u001a\u00020\nH\u00d6\u0001J\t\u00101\u001a\u00020\u0003H\u00d6\u0001R\u0011\u0010\u0011\u001a\u00020\u0010\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\t\u001a\u00020\n\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\u0006\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0013\u0010\r\u001a\u0004\u0018\u00010\u000e\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0005\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0018R\u0011\u0010\u000f\u001a\u00020\u0010\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0014R\u0011\u0010\u000b\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u0007\u001a\u00020\b\u00a2\u0006\b\n\u0000\u001a\u0004\b \u0010!R\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u0018\u00a8\u00062"}, d2 = {"Lcom/tokobangunan/buildcraft/presentation/estimator/EstimatorInputState;", "", "lengthMText", "", "widthMText", "heightMText", "doorWindowAreaM2Text", "wastePercentage", "", "coats", "", "selectedProduct", "Lcom/tokobangunan/buildcraft/data/model/Product;", "estimationResult", "Lcom/tokobangunan/buildcraft/domain/model/EstimationResult;", "saveProjectSuccess", "", "addToCartSuccess", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;DILcom/tokobangunan/buildcraft/data/model/Product;Lcom/tokobangunan/buildcraft/domain/model/EstimationResult;ZZ)V", "getAddToCartSuccess", "()Z", "getCoats", "()I", "getDoorWindowAreaM2Text", "()Ljava/lang/String;", "getEstimationResult", "()Lcom/tokobangunan/buildcraft/domain/model/EstimationResult;", "getHeightMText", "getLengthMText", "getSaveProjectSuccess", "getSelectedProduct", "()Lcom/tokobangunan/buildcraft/data/model/Product;", "getWastePercentage", "()D", "getWidthMText", "component1", "component10", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "toString", "app_debug"})
public final class EstimatorInputState {
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String lengthMText = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String widthMText = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String heightMText = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String doorWindowAreaM2Text = null;
    private final double wastePercentage = 0.0;
    private final int coats = 0;
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.model.Product selectedProduct = null;
    @org.jetbrains.annotations.Nullable()
    private final com.tokobangunan.buildcraft.domain.model.EstimationResult estimationResult = null;
    private final boolean saveProjectSuccess = false;
    private final boolean addToCartSuccess = false;
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component1() {
        return null;
    }
    
    public final boolean component10() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component2() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component3() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component4() {
        return null;
    }
    
    public final double component5() {
        return 0.0;
    }
    
    public final int component6() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.model.Product component7() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.tokobangunan.buildcraft.domain.model.EstimationResult component8() {
        return null;
    }
    
    public final boolean component9() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.presentation.estimator.EstimatorInputState copy(@org.jetbrains.annotations.NotNull()
    java.lang.String lengthMText, @org.jetbrains.annotations.NotNull()
    java.lang.String widthMText, @org.jetbrains.annotations.NotNull()
    java.lang.String heightMText, @org.jetbrains.annotations.NotNull()
    java.lang.String doorWindowAreaM2Text, double wastePercentage, int coats, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product selectedProduct, @org.jetbrains.annotations.Nullable()
    com.tokobangunan.buildcraft.domain.model.EstimationResult estimationResult, boolean saveProjectSuccess, boolean addToCartSuccess) {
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
    
    public EstimatorInputState(@org.jetbrains.annotations.NotNull()
    java.lang.String lengthMText, @org.jetbrains.annotations.NotNull()
    java.lang.String widthMText, @org.jetbrains.annotations.NotNull()
    java.lang.String heightMText, @org.jetbrains.annotations.NotNull()
    java.lang.String doorWindowAreaM2Text, double wastePercentage, int coats, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product selectedProduct, @org.jetbrains.annotations.Nullable()
    com.tokobangunan.buildcraft.domain.model.EstimationResult estimationResult, boolean saveProjectSuccess, boolean addToCartSuccess) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getLengthMText() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getWidthMText() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getHeightMText() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getDoorWindowAreaM2Text() {
        return null;
    }
    
    public final double getWastePercentage() {
        return 0.0;
    }
    
    public final int getCoats() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.model.Product getSelectedProduct() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.tokobangunan.buildcraft.domain.model.EstimationResult getEstimationResult() {
        return null;
    }
    
    public final boolean getSaveProjectSuccess() {
        return false;
    }
    
    public final boolean getAddToCartSuccess() {
        return false;
    }
    
    public EstimatorInputState() {
        super();
    }
}