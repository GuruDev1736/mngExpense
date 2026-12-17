package com.guruprasad.mngexpense.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtDirection
import com.guruprasad.mngexpense.domain.DebtPayment
import java.time.LocalDate

/** Money lent or borrowed. Dates are epoch days, like [ExpenseEntity.epochDay]. */
@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val person: String,
    /** [DebtDirection] name. */
    val direction: String,
    val amount: Double,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "due_day") val dueDay: Long?,
    val note: String,
    val reminded: Boolean
)

/**
 * A payment back. No foreign key (the rest of the database has none either):
 * [DebtDao.deleteWithPayments] removes a debt's payments with it.
 */
@Entity(tableName = "debt_payments", indices = [Index("debt_id")])
data class DebtPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "debt_id") val debtId: Long,
    val amount: Double,
    @ColumnInfo(name = "epoch_day") val epochDay: Long
)

/** A debt with how much of it was paid back. */
data class DebtRow(
    @Embedded val debt: DebtEntity,
    val paid: Double
)

fun DebtRow.toDomain() = Debt(
    id = debt.id,
    person = debt.person,
    direction = DebtDirection.fromName(debt.direction),
    amount = debt.amount,
    date = LocalDate.ofEpochDay(debt.epochDay),
    dueDate = debt.dueDay?.let(LocalDate::ofEpochDay),
    note = debt.note,
    paid = paid,
    reminded = debt.reminded
)

fun Debt.toEntity() = DebtEntity(
    id = id,
    person = person,
    direction = direction.name,
    amount = amount,
    epochDay = date.toEpochDay(),
    dueDay = dueDate?.toEpochDay(),
    note = note,
    reminded = reminded
)

fun DebtPaymentEntity.toDomain() = DebtPayment(id, debtId, amount, LocalDate.ofEpochDay(epochDay))

fun DebtPayment.toEntity() = DebtPaymentEntity(id, debtId, amount, date.toEpochDay())
