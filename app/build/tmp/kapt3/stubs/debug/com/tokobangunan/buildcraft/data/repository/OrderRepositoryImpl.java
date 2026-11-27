package com.tokobangunan.buildcraft.data.repository;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0096@\u00a2\u0006\u0002\u0010\tJ\u0014\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\f0\u000bH\u0016J\u0018\u0010\r\u001a\u0004\u0018\u00010\b2\u0006\u0010\u000e\u001a\u00020\u000fH\u0096@\u00a2\u0006\u0002\u0010\u0010R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/tokobangunan/buildcraft/data/repository/OrderRepositoryImpl;", "Lcom/tokobangunan/buildcraft/data/repository/OrderRepository;", "orderDao", "Lcom/tokobangunan/buildcraft/data/local/dao/OrderDao;", "(Lcom/tokobangunan/buildcraft/data/local/dao/OrderDao;)V", "createOrder", "", "order", "Lcom/tokobangunan/buildcraft/data/local/entity/OrderEntity;", "(Lcom/tokobangunan/buildcraft/data/local/entity/OrderEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllOrders", "Lkotlinx/coroutines/flow/Flow;", "", "getOrderById", "orderId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class OrderRepositoryImpl implements com.tokobangunan.buildcraft.data.repository.OrderRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.local.dao.OrderDao orderDao = null;
    
    public OrderRepositoryImpl(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.dao.OrderDao orderDao) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.Flow<java.util.List<com.tokobangunan.buildcraft.data.local.entity.OrderEntity>> getAllOrders() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getOrderById(@org.jetbrains.annotations.NotNull()
    java.lang.String orderId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.tokobangunan.buildcraft.data.local.entity.OrderEntity> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object createOrder(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.entity.OrderEntity order, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}