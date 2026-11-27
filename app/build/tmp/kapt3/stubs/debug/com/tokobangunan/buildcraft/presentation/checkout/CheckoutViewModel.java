package com.tokobangunan.buildcraft.presentation.checkout;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0018\u0010\u0016\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0017\u001a\u00020\u0011H\u0086@\u00a2\u0006\u0002\u0010\u0018J\u000e\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u0011J\u000e\u0010\u001c\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u0011J\u000e\u0010\u001e\u001a\u00020\u001a2\u0006\u0010\u001f\u001a\u00020\u0011J\u000e\u0010 \u001a\u00020\u001a2\u0006\u0010!\u001a\u00020\u0011J\u000e\u0010\"\u001a\u00020\u001a2\u0006\u0010#\u001a\u00020\u0011J?\u0010$\u001a\u00020\u001a2\f\u0010%\u001a\b\u0012\u0004\u0012\u00020&0\f2\u0006\u0010'\u001a\u00020(2!\u0010)\u001a\u001d\u0012\u0013\u0012\u00110\u0011\u00a2\u0006\f\b+\u0012\b\b\u001b\u0012\u0004\b\b(\u0017\u0012\u0004\u0012\u00020\u001a0*R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\r0\f0\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0017\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0017\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\t0\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u000f\u00a8\u0006,"}, d2 = {"Lcom/tokobangunan/buildcraft/presentation/checkout/CheckoutViewModel;", "Landroidx/lifecycle/ViewModel;", "orderRepository", "Lcom/tokobangunan/buildcraft/data/repository/OrderRepository;", "cartRepository", "Lcom/tokobangunan/buildcraft/data/repository/CartRepository;", "(Lcom/tokobangunan/buildcraft/data/repository/OrderRepository;Lcom/tokobangunan/buildcraft/data/repository/CartRepository;)V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/tokobangunan/buildcraft/presentation/checkout/CheckoutUiState;", "orders", "Lkotlinx/coroutines/flow/StateFlow;", "", "Lcom/tokobangunan/buildcraft/data/local/entity/OrderEntity;", "getOrders", "()Lkotlinx/coroutines/flow/StateFlow;", "storeBranches", "", "getStoreBranches", "()Ljava/util/List;", "uiState", "getUiState", "getOrderById", "orderId", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "onNameChanged", "", "name", "onNotesChanged", "notes", "onPhoneChanged", "phone", "onPickupDateChanged", "date", "selectBranch", "branch", "submitPickupOrder", "items", "Lcom/tokobangunan/buildcraft/data/local/entity/CartItemEntity;", "totalAmount", "", "onSuccess", "Lkotlin/Function1;", "Lkotlin/ParameterName;", "app_debug"})
public final class CheckoutViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.OrderRepository orderRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.CartRepository cartRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<java.lang.String> storeBranches = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.tokobangunan.buildcraft.presentation.checkout.CheckoutUiState> _uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.tokobangunan.buildcraft.presentation.checkout.CheckoutUiState> uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.tokobangunan.buildcraft.data.local.entity.OrderEntity>> orders = null;
    
    public CheckoutViewModel(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.OrderRepository orderRepository, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.CartRepository cartRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<java.lang.String> getStoreBranches() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.tokobangunan.buildcraft.presentation.checkout.CheckoutUiState> getUiState() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.tokobangunan.buildcraft.data.local.entity.OrderEntity>> getOrders() {
        return null;
    }
    
    public final void selectBranch(@org.jetbrains.annotations.NotNull()
    java.lang.String branch) {
    }
    
    public final void onNameChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String name) {
    }
    
    public final void onPhoneChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String phone) {
    }
    
    public final void onPickupDateChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String date) {
    }
    
    public final void onNotesChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String notes) {
    }
    
    public final void submitPickupOrder(@org.jetbrains.annotations.NotNull()
    java.util.List<com.tokobangunan.buildcraft.data.local.entity.CartItemEntity> items, double totalAmount, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.lang.String, kotlin.Unit> onSuccess) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getOrderById(@org.jetbrains.annotations.NotNull()
    java.lang.String orderId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.tokobangunan.buildcraft.data.local.entity.OrderEntity> $completion) {
        return null;
    }
}