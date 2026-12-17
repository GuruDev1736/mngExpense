package com.guruprasad.mngexpense.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {

    @Query("SELECT d.*, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id = d.id), 0) AS paid FROM debts d")
    fun observeAll(): Flow<List<DebtRow>>

    @Query("SELECT d.*, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id = d.id), 0) AS paid FROM debts d WHERE d.id = :id")
    fun observe(id: Long): Flow<DebtRow?>

    @Query("SELECT d.*, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id = d.id), 0) AS paid FROM debts d WHERE d.id = :id")
    suspend fun get(id: Long): DebtRow?

    /** Open or not: the caller checks. Only rows with a due date that wasn't reminded yet. */
    @Query(
        "SELECT d.*, IFNULL((SELECT SUM(p.amount) FROM debt_payments p WHERE p.debt_id = d.id), 0) AS paid " +
            "FROM debts d WHERE d.due_day IS NOT NULL AND d.due_day <= :today AND d.reminded = 0"
    )
    suspend fun dueForReminder(today: Long): List<DebtRow>

    /** Names used before, most used first: suggestions while typing. */
    @Query("SELECT person FROM debts GROUP BY person COLLATE NOCASE ORDER BY COUNT(*) DESC, MAX(id) DESC")
    fun observePeople(): Flow<List<String>>

    @Query("SELECT * FROM debt_payments WHERE debt_id = :debtId ORDER BY epoch_day DESC, id DESC")
    fun observePayments(debtId: Long): Flow<List<DebtPaymentEntity>>

    @Upsert
    suspend fun upsert(debt: DebtEntity): Long

    @Query("UPDATE debts SET reminded = 1 WHERE id = :id")
    suspend fun setReminded(id: Long)

    @Insert
    suspend fun insertPayment(payment: DebtPaymentEntity): Long

    @Query("DELETE FROM debt_payments WHERE id = :id")
    suspend fun deletePayment(id: Long)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM debt_payments WHERE debt_id = :debtId")
    suspend fun deletePaymentsOf(debtId: Long)

    @Transaction
    suspend fun deleteWithPayments(id: Long) {
        deletePaymentsOf(id)
        delete(id)
    }

    // ---- Backup & restore ----

    @Query("SELECT * FROM debts ORDER BY id")
    suspend fun getAll(): List<DebtEntity>

    @Query("SELECT * FROM debt_payments ORDER BY id")
    suspend fun getAllPayments(): List<DebtPaymentEntity>

    @Query("DELETE FROM debts")
    suspend fun deleteAll()

    @Query("DELETE FROM debt_payments")
    suspend fun deleteAllPayments()

    @Insert
    suspend fun insertAll(debts: List<DebtEntity>)

    @Insert
    suspend fun insertPayments(payments: List<DebtPaymentEntity>)
}
