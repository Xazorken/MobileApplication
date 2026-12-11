package com.tokobangunan.buildcraft.presentation.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import com.tokobangunan.buildcraft.data.repository.ProjectRepository
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.domain.design.DesignKind
import com.tokobangunan.buildcraft.domain.design.RoomSummaryBuilder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectViewModel(
    private val projectRepository: ProjectRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    val projects: StateFlow<List<ProjectEntity>> = projectRepository.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            projectRepository.deleteProject(project)
        }
    }

    /**
     * Fase 7: simpan perabot yang ditaruh di AR ke Desain Ruangan. Baris perabot lama pada desain
     * yang sama diganti agar menyimpan dua kali tidak menggandakan item.
     */
    fun saveFurniture(furniture: List<FurnitureItem>, projectName: String, roomName: String) {
        if (furniture.isEmpty()) return
        viewModelScope.launch {
            projectRepository.getAllProjects().first()
                .filter {
                    it.projectName == projectName && it.roomName == roomName &&
                        DesignKind.ofCategory(it.productCategory) == DesignKind.PERABOTAN
                }
                .forEach { projectRepository.deleteProject(it) }
            RoomSummaryBuilder.furnitureProjects(furniture, projectName, roomName, System.currentTimeMillis())
                .forEach { projectRepository.saveProject(it) }
        }
    }

    suspend fun getProductForProject(productId: String): Product? {
        return productRepository.getProductById(productId)
    }
}
