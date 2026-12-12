package com.filkom.skillswap.data.repository

import com.filkom.skillswap.data.model.LearningSession
import com.filkom.skillswap.data.model.SessionStatus

interface LearningSessionRepository {
    suspend fun getMySessions(userId: String): Result<List<LearningSession>>
    suspend fun getSessionById(id: Long): Result<LearningSession>
    suspend fun updateStatus(id: Long, newStatus: SessionStatus): Result<LearningSession>
    suspend fun updateMaterials(id: Long, materials: String): Result<LearningSession>
}
