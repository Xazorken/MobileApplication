package com.tokobangunan.buildcraft.presentation.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.repository.ProductRepository
import com.tokobangunan.buildcraft.data.repository.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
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

    suspend fun getProductForProject(productId: String): Product? {
        return productRepository.getProductById(productId)
    }
}
