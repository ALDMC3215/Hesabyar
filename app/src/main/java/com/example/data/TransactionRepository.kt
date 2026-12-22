package com.example.data

import com.example.model.TransactionItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepository(
  private val dao: TransactionDao,
  private val settingsRepository: SettingsRepository
) {
  val allTransactions: Flow<List<TransactionItem>> = dao.getAllTransactions()
    .map { entities -> entities.map { it.toDomain() } }

  suspend fun ensureSeededIfNeeded() {
    if (!settingsRepository.hasSeeded()) {
      dao.deleteAll()
      dao.insertAll(SeedData.createDemoTransactions().map { TransactionEntity.fromDomain(it.copy(id = 0L)) })
      settingsRepository.markSeeded()
    }
  }

  suspend fun insert(item: TransactionItem): Long =
    dao.insert(TransactionEntity.fromDomain(item.copy(id = 0L)))

  suspend fun insertAll(items: List<TransactionItem>) {
    dao.insertAll(items.map { TransactionEntity.fromDomain(it.copy(id = 0L)) })
  }

  suspend fun update(item: TransactionItem) {
    dao.update(TransactionEntity.fromDomain(item))
  }

  suspend fun restoreDeleted(item: TransactionItem) {
    dao.insert(TransactionEntity.fromDomain(item))
  }

  suspend fun deleteById(id: Long) {
    dao.deleteById(id)
  }

  suspend fun replaceAll(items: List<TransactionItem>) {
    dao.deleteAll()
    dao.insertAll(items.map { TransactionEntity.fromDomain(it.copy(id = 0L)) })
  }

  suspend fun resetToDemoData() {
    dao.deleteAll()
    dao.insertAll(SeedData.createDemoTransactions().map { TransactionEntity.fromDomain(it.copy(id = 0L)) })
    settingsRepository.setMonthlyBudget(SeedData.DEFAULT_MONTHLY_BUDGET_TOMAN)
    settingsRepository.markSeeded()
  }
}
