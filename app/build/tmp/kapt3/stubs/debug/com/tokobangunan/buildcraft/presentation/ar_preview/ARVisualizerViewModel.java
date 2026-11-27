package com.tokobangunan.buildcraft.presentation.ar_preview;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000T\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\rJ\u0006\u0010\u000f\u001a\u00020\u000bJ\u000e\u0010\u0010\u001a\u00020\u000b2\u0006\u0010\u0011\u001a\u00020\u0012J\u000e\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\rJ\u000e\u0010\u0015\u001a\u00020\u000b2\u0006\u0010\u0016\u001a\u00020\u0017J\u000e\u0010\u0018\u001a\u00020\u000b2\u0006\u0010\u0019\u001a\u00020\u001aJ\u000e\u0010\u001b\u001a\u00020\u000b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u0016\u0010\u001e\u001a\u00020\u000b2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020 R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\t\u00a8\u0006\""}, d2 = {"Lcom/tokobangunan/buildcraft/presentation/ar_preview/ARVisualizerViewModel;", "Landroidx/lifecycle/ViewModel;", "()V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/tokobangunan/buildcraft/domain/model/ARPreviewState;", "uiState", "Lkotlinx/coroutines/flow/StateFlow;", "getUiState", "()Lkotlinx/coroutines/flow/StateFlow;", "onScreenTappedForRuler", "", "normalizedX", "", "normalizedY", "resetRuler", "selectProduct", "product", "Lcom/tokobangunan/buildcraft/data/model/Product;", "setOpacity", "alpha", "setSimulationActive", "active", "", "toggleSurfaceType", "surfaceType", "Lcom/tokobangunan/buildcraft/data/model/SurfaceType;", "updateColor", "hex", "", "updateTileDimensions", "widthCm", "", "lengthCm", "app_debug"})
public final class ARVisualizerViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.tokobangunan.buildcraft.domain.model.ARPreviewState> _uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.tokobangunan.buildcraft.domain.model.ARPreviewState> uiState = null;
    
    public ARVisualizerViewModel() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.tokobangunan.buildcraft.domain.model.ARPreviewState> getUiState() {
        return null;
    }
    
    public final void selectProduct(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product product) {
    }
    
    public final void toggleSurfaceType(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.SurfaceType surfaceType) {
    }
    
    public final void updateColor(@org.jetbrains.annotations.NotNull()
    java.lang.String hex) {
    }
    
    public final void updateTileDimensions(int widthCm, int lengthCm) {
    }
    
    public final void setSimulationActive(boolean active) {
    }
    
    public final void setOpacity(float alpha) {
    }
    
    public final void onScreenTappedForRuler(float normalizedX, float normalizedY) {
    }
    
    public final void resetRuler() {
    }
}