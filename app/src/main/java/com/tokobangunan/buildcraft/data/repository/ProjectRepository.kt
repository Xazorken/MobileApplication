package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getAllProjects(): Flow<List<ProjectEntity>>
    suspend fun getProjectById(id: Long): ProjectEntity?
    suspend fun saveProject(project: ProjectEntity): Long
    suspend fun updateProject(project: ProjectEntity)
    suspend fun deleteProject(project: ProjectEntity)
}
