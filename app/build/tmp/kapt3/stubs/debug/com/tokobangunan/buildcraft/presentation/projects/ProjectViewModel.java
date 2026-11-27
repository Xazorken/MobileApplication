package com.tokobangunan.buildcraft.presentation.projects;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\nJ\u0018\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0086@\u00a2\u0006\u0002\u0010\u0014R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\u0007\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\n0\t0\b\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\f\u00a8\u0006\u0015"}, d2 = {"Lcom/tokobangunan/buildcraft/presentation/projects/ProjectViewModel;", "Landroidx/lifecycle/ViewModel;", "projectRepository", "Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;", "productRepository", "Lcom/tokobangunan/buildcraft/data/repository/ProductRepository;", "(Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;Lcom/tokobangunan/buildcraft/data/repository/ProductRepository;)V", "projects", "Lkotlinx/coroutines/flow/StateFlow;", "", "Lcom/tokobangunan/buildcraft/data/local/entity/ProjectEntity;", "getProjects", "()Lkotlinx/coroutines/flow/StateFlow;", "deleteProject", "", "project", "getProductForProject", "Lcom/tokobangunan/buildcraft/data/model/Product;", "productId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class ProjectViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.ProjectRepository projectRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.repository.ProductRepository productRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.tokobangunan.buildcraft.data.local.entity.ProjectEntity>> projects = null;
    
    public ProjectViewModel(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.ProjectRepository projectRepository, @org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.repository.ProductRepository productRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.tokobangunan.buildcraft.data.local.entity.ProjectEntity>> getProjects() {
        return null;
    }
    
    public final void deleteProject(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.entity.ProjectEntity project) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getProductForProject(@org.jetbrains.annotations.NotNull()
    java.lang.String productId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.tokobangunan.buildcraft.data.model.Product> $completion) {
        return null;
    }
}