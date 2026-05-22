package com.gemma.mentorai.data.memory

import com.gemma.mentorai.data.local.VaultDao
import com.gemma.mentorai.data.local.VaultItem
import com.gemma.mentorai.data.local.VaultType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultManager @Inject constructor(
    private val vaultDao: VaultDao
) {
    val allItems: Flow<List<VaultItem>> = vaultDao.getAllItems()

    fun getItemsByType(type: VaultType): Flow<List<VaultItem>> = vaultDao.getItemsByType(type)

    fun searchVault(query: String): Flow<List<VaultItem>> = vaultDao.searchVault(query)

    suspend fun saveToVault(
        id: String,
        title: String,
        content: String,
        type: VaultType,
        category: String,
        metadata: String? = null
    ) {
        val item = VaultItem(
            id = id,
            title = title,
            content = content,
            type = type,
            category = category,
            metadata = metadata
        )
        vaultDao.insertItem(item)
    }

    suspend fun togglePin(id: String, isPinned: Boolean) {
        vaultDao.updatePinnedStatus(id, isPinned)
    }

    suspend fun deleteItem(item: VaultItem) {
        vaultDao.deleteItem(item)
    }
}
