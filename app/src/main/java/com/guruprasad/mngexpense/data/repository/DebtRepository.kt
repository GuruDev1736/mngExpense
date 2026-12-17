package com.guruprasad.mngexpense.data.repository

import androidx.room.withTransaction
import com.guruprasad.mngexpense.data.local.AppDatabase
import com.guruprasad.mngexpense.data.local.toDomain
import com.guruprasad.mngexpense.data.local.toEntity
import com.guruprasad.mngexpense.domain.Debt
import com.guruprasad.mngexpense.domain.DebtPayment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Lend & borrow: debts and the payments back. Kept apart from expenses on purpose. */
class DebtRepository(private val db: AppDatabase) {
    private val dao = db.debtDao()

    fun observeAll(): Flow<List<Debt>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    fun observe(id: Long): Flow<Debt?> = dao.observe(id).map { it?.toDomain() }

    fun observePayments(debtId: Long): Flow<List<DebtPayment>> =
        dao.observePayments(debtId).map { list -> list.map { it.toDomain() } }

    fun observePeople(): Flow<List<String>> = dao.observePeople()

    suspend fun get(id: Long): Debt? = dao.get(id)?.toDomain()

    /**
     * Adds or updates a debt. A new or changed due date gets its reminder again.
     * @return the debt's id
     */
    suspend fun save(debt: Debt): Long = db.withTransaction {
        val old = if (debt.id == 0L) null else dao.get(debt.id)?.toDomain()
        val reminded = old != null && old.reminded && old.dueDate == debt.dueDate
        val id = dao.upsert(debt.copy(reminded = reminded).toEntity())
        // Upsert returns -1 when it updated an existing row
        if (id == -1L) debt.id else id
    }

    suspend fun addPayment(debtId: Long, amount: Double, date: LocalDate) {
        dao.insertPayment(DebtPayment(debtId = debtId, amount = amount, date = date).toEntity())
    }

    /** Records whatever is left as paid back today. */
    suspend fun settle(debtId: Long, today: LocalDate = LocalDate.now()) = db.withTransaction {
        val debt = dao.get(debtId)?.toDomain() ?: return@withTransaction
        if (!debt.isSettled) addPayment(debtId, debt.remaining, today)
    }

    suspend fun deletePayment(id: Long) = dao.deletePayment(id)

    /** Deletes the debt and its payments. */
    suspend fun delete(id: Long) = dao.deleteWithPayments(id)

    /** Open debts due today or earlier whose reminder wasn't shown yet. */
    suspend fun dueForReminder(today: LocalDate): List<Debt> =
        dao.dueForReminder(today.toEpochDay()).map { it.toDomain() }.filter { it.reminderDue(today) }

    suspend fun markReminded(id: Long) = dao.setReminded(id)
}
