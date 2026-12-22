package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val amountToman: Long,
  val type: String,
  val categoryId: String,
  val jalaliYear: Int,
  val jalaliMonth: Int,
  val jalaliDay: Int,
  val timeText: String,
  val note: String,
  val source: String,
  val createdAtMillis: Long
) {
  fun toDomain(): TransactionItem = TransactionItem(
    id = id,
    title = title,
    amountToman = amountToman,
    type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE),
    category = ExpenseCategory.fromId(categoryId),
    jalaliYear = jalaliYear,
    jalaliMonth = jalaliMonth,
    jalaliDay = jalaliDay,
    timeText = timeText,
    note = note,
    source = source,
    createdAtMillis = createdAtMillis
  )

  companion object {
    fun fromDomain(item: TransactionItem): TransactionEntity = TransactionEntity(
      id = item.id,
      title = item.title,
      amountToman = item.amountToman,
      type = item.type.name,
      categoryId = item.category.id,
      jalaliYear = item.jalaliYear,
      jalaliMonth = item.jalaliMonth,
      jalaliDay = item.jalaliDay,
      timeText = item.timeText,
      note = item.note,
      source = item.source,
      createdAtMillis = item.createdAtMillis
    )
  }
}
