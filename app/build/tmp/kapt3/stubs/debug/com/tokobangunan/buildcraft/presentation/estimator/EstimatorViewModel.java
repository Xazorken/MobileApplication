package com.tokobangunan.buildcraft.presentation.estimator;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b\f\b\u0007\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ\u0006\u0010\u0014\u001a\u00020\u0015J\u000e\u0010\u0016\u001a\u00020\u00152\u0006\u0010\u0017\u001a\u00020\u0018J\u000e\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010\u001c\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010\u001d\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010\u001e\u001a\u00020\u00152\u0006\u0010\u001f\u001a\u00020 J\u000e\u0010!\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u001bJ\b\u0010\"\u001a\u00020\u0015H\u0002J\u0016\u0010#\u001a\u00020\u00152\u0006\u0010$\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\u001bJ\u000e\u0010&\u001a\u00020\u00152\u0006\u0010'\u001a\u00020\u000fJ \u0010(\u001a\u00020\u00152\u0006\u0010)\u001a\u00020 2\u0006\u0010*\u001a\u00020 2\b\b\u0002\u0010+\u001a\u00020 R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\f\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u000e0\r\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u000b0\r\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011\u00a8\u0006,"}, d2 = {"Lcom/tokobangunan/buildcraft/presentation/estimator/EstimatorViewModel;", "Landroidx/lifecycle/ViewModel;", "productRepository", "Lcom/tokobangunan/buildcraft/data/repository/ProductRepository;", "projectRepository", "Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;", "cartRepository", "Lcom/tokobangunan/buildcraft/data/repository/CartRepository;", "(Lcom/tokobangunan/buildcraft/data/repository/ProductRepository;Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;Lcom/tokobangunan/buildcraft/data/repository/CartRepository;)V", "_state", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/tokobangunan/buildcraft/presentation/estimator/EstimatorInputState;", "availableProducts", "Lkotlinx/coroutines/flow/StateFlow;", "", "Lcom/tokobangunan/buildcraft/data/model/Product;", "getAvailableProducts", "()Lkotlinx/coroutines/flow/StateFlow;", "state", "getState", "addEstimationToCart", "", "onCoatsChanged", "coats", "", "onDoorWindowChanged", "text", "", "onHeightChanged", "onLengthChanged", "onWastePercentageChanged", "percentage", "", "onWidthChanged", "recalculate", "saveAsProject", "projectName", "roomName", "selectProduct", "product", "setDimensions", "length", "width", "height", "app_debug"})
public final class EstimatorViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.ProductRepository productRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.ProjectRepository projectRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.CartRepository cartRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.tokobangunan.buildcraft.presentation.estimator.EstimatorInputState> _state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.tokobangunan.buildcraft.presentation.estimator.EstimatorInputState> state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.tokobangunan.buildcraft.data.model.Product>> availableProducts = null;
    
    public EstimatorViewModel(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.ProductRepository productRepository, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.ProjectRepository projectRepository, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.CartRepository cartRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.tokobangunan.buildcraft.presentation.estimator.EstimatorInputState> getState() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.tokobangunan.buildcraft.data.model.Product>> getAvailableProducts() {
        return null;
    }
    
    public final void selectProduct(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product product) {
    }
    
    public final void setDimensions(double length, double width, double height) {
    }
    
    public final void onLengthChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
    }
    
    public final void onWidthChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
    }
    
    public final void onHeightChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
    }
    
    public final void onDoorWindowChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
    }
    
    public final void onWastePercentageChanged(double percentage) {
    }
    
    public final void onCoatsChanged(int coats) {
    }
    
    private final void recalculate() {
    }
    
    public final void saveAsProject(@org.jetbrains.annotations.NotNull()
    java.lang.String projectName, @org.jetbrains.annotations.NotNull()
    java.lang.String roomName) {
    }
    
    public final void addEstimationToCart() {
    }
}