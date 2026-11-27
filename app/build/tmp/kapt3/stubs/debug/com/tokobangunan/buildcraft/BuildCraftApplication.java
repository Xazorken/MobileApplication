package com.tokobangunan.buildcraft;

/**
 * Application class untuk inisialisasi dependency container lokal dan seeding Room Database.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u001f\u001a\u00020 H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0005\u001a\u00020\u00068FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\bR\u001b\u0010\u000b\u001a\u00020\f8FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u000f\u0010\n\u001a\u0004\b\r\u0010\u000eR\u001b\u0010\u0010\u001a\u00020\u00118FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0014\u0010\n\u001a\u0004\b\u0012\u0010\u0013R\u001b\u0010\u0015\u001a\u00020\u00168FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0019\u0010\n\u001a\u0004\b\u0017\u0010\u0018R\u001b\u0010\u001a\u001a\u00020\u001b8FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u001e\u0010\n\u001a\u0004\b\u001c\u0010\u001d\u00a8\u0006!"}, d2 = {"Lcom/tokobangunan/buildcraft/BuildCraftApplication;", "Landroid/app/Application;", "()V", "applicationScope", "Lkotlinx/coroutines/CoroutineScope;", "cartRepository", "Lcom/tokobangunan/buildcraft/data/repository/CartRepository;", "getCartRepository", "()Lcom/tokobangunan/buildcraft/data/repository/CartRepository;", "cartRepository$delegate", "Lkotlin/Lazy;", "database", "Lcom/tokobangunan/buildcraft/data/local/AppDatabase;", "getDatabase", "()Lcom/tokobangunan/buildcraft/data/local/AppDatabase;", "database$delegate", "orderRepository", "Lcom/tokobangunan/buildcraft/data/repository/OrderRepository;", "getOrderRepository", "()Lcom/tokobangunan/buildcraft/data/repository/OrderRepository;", "orderRepository$delegate", "productRepository", "Lcom/tokobangunan/buildcraft/data/repository/ProductRepository;", "getProductRepository", "()Lcom/tokobangunan/buildcraft/data/repository/ProductRepository;", "productRepository$delegate", "projectRepository", "Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;", "getProjectRepository", "()Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;", "projectRepository$delegate", "onCreate", "", "app_debug"})
public final class BuildCraftApplication extends android.app.Application {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope applicationScope = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy database$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy productRepository$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy projectRepository$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy cartRepository$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy orderRepository$delegate = null;
    
    public BuildCraftApplication() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.local.AppDatabase getDatabase() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.repository.ProductRepository getProductRepository() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.repository.ProjectRepository getProjectRepository() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.repository.CartRepository getCartRepository() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.tokobangunan.buildcraft.data.repository.OrderRepository getOrderRepository() {
        return null;
    }
    
    @java.lang.Override()
    public void onCreate() {
    }
}