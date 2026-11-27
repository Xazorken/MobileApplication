package com.tokobangunan.buildcraft.data.repository

import com.tokobangunan.buildcraft.data.local.dao.ProjectDao
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

class ProjectRepositoryImpl(
    private val projectDao: ProjectDao
) : ProjectRepository {

    override fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    override suspend fun getProjectById(id: Long): ProjectEntity? = projectDao.getProjectById(id)

    override suspend fun saveProject(project: ProjectEntity): Long = projectDao.insertProject(project)

    override suspend fun updateProject(project: ProjectEntity) = projectDao.updateProject(project)

    override suspend fun deleteProject(project: ProjectEntity) = projectDao.deleteProject(project)
}
