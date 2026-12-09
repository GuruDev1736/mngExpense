package com.guruprasad.mngexpense.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class BackupStorageTest {

    private fun millis(t: LocalDateTime) = t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test
    fun timeComesFromTheFileName() {
        val t = LocalDateTime.of(2026, 12, 8, 21, 54, 5)
        assertEquals(millis(t), BackupStorage.timeFromName("MngExpense-backup-2026-12-08_21-54-05.json"))
        assertEquals(millis(t), BackupStorage.timeFromName("MngExpense-auto-2026-12-08_21-54-05.json"))
        // Same-second duplicates and names MediaStore made unique
        assertEquals(millis(t), BackupStorage.timeFromName("MngExpense-backup-2026-12-08_21-54-05-2.json"))
    }

    @Test
    fun otherNamesHaveNoTime() {
        assertNull(BackupStorage.timeFromName("MngExpense-backup-latest.json"))
        assertNull(BackupStorage.timeFromName("notes.json"))
    }

    @Test
    fun oneCurrentFileIsKeptUpToDate() {
        assertEquals("MngExpense-backup.json", BackupStorage.FILE_NAME)
        assertTrue(BackupStorage.isCurrentName("MngExpense-backup.json"))
        // A second file, when MngExpense-backup.json holds a backup the user chose to keep
        assertTrue(BackupStorage.isCurrentName("MngExpense-backup-2.json"))
        // Android's own rename on a name clash is never ours
        assertFalse(BackupStorage.isBackupName("MngExpense-backup.json (1)"))
        // Timestamped files from older app versions: still restorable, removed after the next backup
        assertFalse(BackupStorage.isCurrentName("MngExpense-backup-2026-12-08_21-54-05.json"))
        assertFalse(BackupStorage.isCurrentName("MngExpense-auto-2026-12-08_21-54-04.json"))
        assertTrue(BackupStorage.isBackupName("MngExpense-backup-2026-12-08_21-54-05.json"))
        assertTrue(BackupStorage.isBackupName("MngExpense-auto-2026-12-08_21-54-04.json"))
        assertTrue(BackupStorage.isBackupName("MngExpense-backup.json"))
        // The temporary file and anything else are never listed
        assertFalse(BackupStorage.isBackupName("MngExpense-backup.tmp"))
        assertFalse(BackupStorage.isBackupName("notes.json"))
        assertNull(BackupStorage.timeFromName("MngExpense-backup.json"))
    }
}
