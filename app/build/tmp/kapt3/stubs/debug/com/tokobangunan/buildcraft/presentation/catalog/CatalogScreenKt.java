package com.tokobangunan.buildcraft.presentation.catalog;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000$\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\u001a8\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00010\u00052\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00010\u0005H\u0007\u001a4\u0010\b\u001a\u00020\u00012\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u000b2\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00010\f2\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00010\fH\u0007\u00a8\u0006\r"}, d2 = {"CatalogScreen", "", "viewModel", "Lcom/tokobangunan/buildcraft/presentation/catalog/CatalogViewModel;", "onOpenAR", "Lkotlin/Function1;", "Lcom/tokobangunan/buildcraft/data/model/Product;", "onOpenEstimator", "ProductItemCard", "product", "formattedPrice", "", "Lkotlin/Function0;", "app_debug"})
public final class CatalogScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void CatalogScreen(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.presentation.catalog.CatalogViewModel viewModel, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.tokobangunan.buildcraft.data.model.Product, kotlin.Unit> onOpenAR, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.tokobangunan.buildcraft.data.model.Product, kotlin.Unit> onOpenEstimator) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void ProductItemCard(@org.jetbrains.annotations.NotNull()
    com.tokobangunan.buildcraft.data.model.Product product, @org.jetbrains.annotations.NotNull()
    java.lang.String formattedPrice, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onOpenAR, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onOpenEstimator) {
    }
}