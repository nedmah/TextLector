package com.nedmah.textlector.domain.repository

import com.nedmah.textlector.domain.model.DownloadState
import com.nedmah.textlector.domain.model.SupertonicModelPaths
import com.nedmah.textlector.domain.model.SupertonicModelState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SupertonicRepository {
    val downloadState: StateFlow<DownloadState>

    // runs in the repository's own scope
    fun download()
    fun deleteModel()
    fun getModelPaths(): SupertonicModelPaths? // null if the model isn't fully downloaded
}