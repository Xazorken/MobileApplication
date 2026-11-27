package com.tokobangunan.buildcraft.data.repository;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0096@\u00a2\u0006\u0002\u0010\tJ\u0014\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\f0\u000bH\u0016J\u0018\u0010\r\u001a\u0004\u0018\u00010\b2\u0006\u0010\u000e\u001a\u00020\u000fH\u0096@\u00a2\u0006\u0002\u0010\u0010J\u0016\u0010\u0011\u001a\u00020\u000f2\u0006\u0010\u0007\u001a\u00020\bH\u0096@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0096@\u00a2\u0006\u0002\u0010\tR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/tokobangunan/buildcraft/data/repository/ProjectRepositoryImpl;", "Lcom/tokobangunan/buildcraft/data/repository/ProjectRepository;", "projectDao", "Lcom/tokobangunan/buildcraft/data/local/dao/ProjectDao;", "(Lcom/tokobangunan/buildcraft/data/local/dao/ProjectDao;)V", "deleteProject", "", "project", "Lcom/tokobangunan/buildcraft/data/local/entity/ProjectEntity;", "(Lcom/tokobangunan/buildcraft/data/local/entity/ProjectEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllProjects", "Lkotlinx/coroutines/flow/Flow;", "", "getProjectById", "id", "", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "saveProject", "updateProject", "app_debug"})
public final class ProjectRepositoryImpl implements com.tokobangunan.buildcraft.data.repository.ProjectRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.tokobangunan.buildcraft.data.local.dao.ProjectDao projectDao = null;
    
    public ProjectRepositoryImpl(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.dao.ProjectDao projectDao) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.Flow<java.util.List<com.tokobangunan.buildcraft.data.local.entity.ProjectEntity>> getAllProjects() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getProjectById(long id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.tokobangunan.buildcraft.data.local.entity.ProjectEntity> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object saveProject(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.entity.ProjectEntity project, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object updateProject(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.entity.ProjectEntity project, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object deleteProject(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.local.entity.ProjectEntity project, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}