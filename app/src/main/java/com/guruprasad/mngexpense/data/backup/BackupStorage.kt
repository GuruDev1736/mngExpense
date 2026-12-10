package com.guruprasad.mngexpense.data.backup

import com.guruprasad.mngexpense.util.AppText
import com.guruprasad.mngexpense.R
import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** A backup file found in the backup folder. */
data class BackupEntry(
    val uri: Uri,
    val name: String,
    val modifiedAt: Long,
    val sizeBytes: Long,
    /** Android 7–10 only: the file itself. */
    internal val file: File? = null,
    /** Android 11+, found in the picked folder: the folder it is in, to replace it there. */
    internal val parent: Uri? = null
)

/**
 * The backup is **one file**, `Documents/MngExpense/Backups/MngExpense-backup.json`, replaced by
 * every backup (by hand or scheduled), so it always holds the latest data. It lives in shared
 * storage, not in the app's own folder: Android deletes the app's folder on uninstall, but
 * leaves this one alone.
 *
 * Replacing is safe: the new backup is written completely first and only then takes the old
 * file's place, so a crash half-way never leaves a damaged backup. A backup this install didn't
 * write or restore from is never replaced (see [write]).
 *
 * - **Android 11+** (no storage permission): written through MediaStore. After a reinstall the
 *   old file belongs to no app any more, so the user picks the folder once with the system
 *   folder picker ([setFolder]); the app then reads (and, after restoring it, updates) it
 *   through that grant.
 * - **Android 7–10**: a plain file, with the storage permission ([hasAccess]).
 *
 * Older app versions made a new timestamped file each time ("MngExpense-backup-2026-12-08_….json",
 * "MngExpense-auto-….json"): those can still be restored.
 */
object BackupStorage {
    const val FILE_NAME = "MngExpense-backup.json"
    private const val BASE = "MngExpense-backup"
    private const val OLD_PREFIX_AUTO = "MngExpense-auto-"
    private const val EXTENSION = ".json"
    private const val MIME = "application/json"
    private const val TEMP_NAME = "MngExpense-backup.tmp"

    private val NAME_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")

    /** "MngExpense-backup.json", or "MngExpense-backup-2.json" when that name holds a backup to keep. */
    private val CURRENT_NAME = Regex("""MngExpense-backup(-\d{1,3})?\.json""")

    /** Android 11+: MediaStore + folder picker, no storage permission. */
    val isScoped: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    /** The debug build keeps its own folder, so test data never mixes with real backups. */
    private fun folderName(context: Context) =
        if (context.packageName.endsWith(".debug")) "MngExpense Debug" else "MngExpense"

    /** "Documents/MngExpense/Backups", also shown to the user. */
    fun displayPath(context: Context) = "${Environment.DIRECTORY_DOCUMENTS}/${folderName(context)}/Backups"

    /** The current backup file or one from an older app version. */
    internal fun isBackupName(name: String) =
        name.endsWith(EXTENSION) && (name.startsWith(BASE) || name.startsWith(OLD_PREFIX_AUTO))

    /** A backup file this version keeps up to date (not an older timestamped one). */
    internal fun isCurrentName(name: String) = CURRENT_NAME.matches(name)

    /**
     * When an older-version backup was made, from its name ("MngExpense-backup-2026-12-08_21-54-05.json").
     * More reliable than the file's date: MediaStore can hold a stale date for a file written by
     * an older app version.
     */
    internal fun timeFromName(name: String): Long? {
        val stamp = name.removePrefix("$BASE-").removePrefix(OLD_PREFIX_AUTO).take(19)
        return runCatching {
            LocalDateTime.parse(stamp, NAME_TIME).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull()
    }

    private fun entry(
        context: Context, uri: Uri, name: String, modifiedAt: Long, size: Long,
        file: File? = null, parent: Uri? = null
    ) = BackupEntry(
        uri = uri,
        name = name,
        modifiedAt = timeFromName(name) ?: modifiedAt,
        // 0 can be stale (see timeFromName): ask the file itself
        sizeBytes = size.takeIf { it > 0 }
            ?: runCatching { context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } }.getOrNull()
            ?: size,
        file = file,
        parent = parent
    )

    // ---- Access ----

    /** True when the app can write backups: always on Android 11+, with the storage permission before. */
    fun hasAccess(context: Context): Boolean =
        isScoped || ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
            PackageManager.PERMISSION_GRANTED

    /** Android 7–10: the runtime permissions to request. */
    val legacyPermissions = arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)

    /**
     * True when the app can see a backup made before a reinstall: Android 7–10 with the
     * permission, Android 11+ once the user picked the backup folder.
     */
    fun canFindOldBackups(context: Context): Boolean = if (isScoped) folder(context) != null else hasAccess(context)

    /** Where the folder picker opens: the backup folder itself. */
    fun pickerStart(context: Context): Uri = DocumentsContract.buildDocumentUri(
        "com.android.externalstorage.documents", "primary:${displayPath(context)}"
    )

    /** Keeps access to the folder the user picked, across app restarts (not across a reinstall). */
    fun setFolder(context: Context, tree: Uri) {
        val resolver = context.contentResolver
        try {
            resolver.takePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        } catch (_: SecurityException) {
            resolver.takePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        BackupPrefs.setFolder(context, tree.toString())
    }

    /** The picked folder, if the app can still read it. */
    private fun folder(context: Context): Uri? {
        val uri = BackupPrefs.folder(context)?.let(Uri::parse) ?: return null
        return uri.takeIf { context.contentResolver.persistedUriPermissions.any { p -> p.uri == uri && p.isReadPermission } }
    }

    private fun canWriteFolder(context: Context, tree: Uri) =
        context.contentResolver.persistedUriPermissions.any { it.uri == tree && it.isWritePermission }

    // ---- List ----

    /** Backups in the folder, newest first: normally just the one, plus any from older app versions. */
    fun list(context: Context): List<BackupEntry> {
        val entries = if (isScoped) {
            // A file can show up both ways (written in this install, inside the picked folder): keep one
            (listOwn(context) + listPicked(context)).distinctBy { it.name }
        } else {
            listFiles(context)
        }
        return entries.sortedByDescending { it.modifiedAt }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun collection() = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

    /** Android 11+: the backups this install wrote. */
    private fun listOwn(context: Context): List<BackupEntry> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        val projection = arrayOf(
            MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_MODIFIED, MediaStore.MediaColumns.SIZE
        )
        val result = mutableListOf<BackupEntry>()
        context.contentResolver.query(
            collection(), projection, "${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
            arrayOf(displayPath(context) + "/"), null
        )?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(1) ?: continue
                if (!isBackupName(name)) continue
                val uri = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY, c.getLong(0))
                result += entry(context, uri, name, modifiedAt = c.getLong(2) * 1000, size = c.getLong(3))
            }
        }
        return result
    }

    /**
     * Android 11+: the backups in the folder the user picked. Also looks one or two folders down,
     * in case they picked Documents or Documents/MngExpense instead of the Backups folder.
     */
    private fun listPicked(context: Context): List<BackupEntry> {
        val tree = folder(context) ?: return emptyList()
        val result = mutableListOf<BackupEntry>()
        fun visit(docId: String, depth: Int) {
            val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
            val parent = DocumentsContract.buildDocumentUriUsingTree(tree, docId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                DocumentsContract.Document.COLUMN_SIZE
            )
            val folders = mutableListOf<String>()
            runCatching {
                context.contentResolver.query(children, projection, null, null, null)?.use { c ->
                    while (c.moveToNext()) {
                        val id = c.getString(0) ?: continue
                        val name = c.getString(1) ?: continue
                        if (c.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR) {
                            if (name == folderName(context) || name == "Backups") folders += id
                        } else if (isBackupName(name)) {
                            val uri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
                            result += entry(context, uri, name, modifiedAt = c.getLong(3), size = c.getLong(4), parent = parent)
                        }
                    }
                }
            }
            if (depth < 2) folders.forEach { visit(it, depth + 1) }
        }
        visit(DocumentsContract.getTreeDocumentId(tree), 0)
        return result
    }

    /** Android 7–10: plain files. */
    @Suppress("DEPRECATION") // still the way to reach Documents/ with direct file access before Android 11
    private fun legacyDirectory(context: Context): File =
        File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "${folderName(context)}/Backups")

    private fun listFiles(context: Context): List<BackupEntry> {
        if (!hasAccess(context)) return emptyList()
        val files = legacyDirectory(context).listFiles() ?: return emptyList()
        return files.filter { it.isFile && isBackupName(it.name) }
            .map { BackupEntry(Uri.fromFile(it), it.name, timeFromName(it.name) ?: it.lastModified(), it.length(), it) }
    }

    // ---- Write ----

    /**
     * Replaces this install's backup file with [content] and returns its name.
     *
     * This install's file is the one it last wrote or restored from ([BackupPrefs.target]). A
     * backup it doesn't own is never overwritten: after "Start fresh" on a reinstall, the old
     * backup stays as it was for a later restore, and this install writes MngExpense-backup-2.json.
     */
    fun write(context: Context, content: String): String {
        val entries = list(context)
        val target = BackupPrefs.target(context)?.let { t -> entries.firstOrNull { it.name == t } }
        val name = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) writeScoped(context, content, target, entries)
        else writeFile(context, content, target?.name ?: freeName(entries))
        BackupPrefs.setTarget(context, name)
        removeOwnOldVersions(context)
        return name
    }

    /** MngExpense-backup.json, or -2, -3… if a backup to keep already has the name. */
    private fun freeName(entries: List<BackupEntry>, skip: Set<String> = emptySet()): String {
        val taken = entries.map { it.name }.toSet() + skip
        return (sequenceOf(FILE_NAME) + (2..999).asSequence().map { "$BASE-$it$EXTENSION" }).first { it !in taken }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun writeScoped(context: Context, content: String, target: BackupEntry?, entries: List<BackupEntry>): String {
        if (target != null) {
            if (!DocumentsContract.isDocumentUri(context, target.uri)) {
                return replaceMediaStore(context, content, old = target, entries)
            }
            // From before a reinstall (MediaStore won't let us touch it): replace it through the folder grant
            val tree = folder(context)
            if (tree != null && target.parent != null && canWriteFolder(context, tree)) {
                return replaceInFolder(context, content, old = target)
            }
        }
        return replaceMediaStore(context, content, old = null, entries)
    }

    /** Android 11+: writes a pending (hidden) entry, then swaps it in for [old] (or adds it). */
    @RequiresApi(Build.VERSION_CODES.R)
    private fun replaceMediaStore(context: Context, content: String, old: BackupEntry?, entries: List<BackupEntry>): String {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, TEMP_NAME)
            put(MediaStore.MediaColumns.RELATIVE_PATH, displayPath(context) + "/")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection(), values) ?: throw IOException(AppText.get(R.string.backup_error_create_in, displayPath(context)))
        fun nameNow() = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null }
        try {
            resolver.openOutputStream(uri, "wt")?.use { it.write(content.toByteArray()) }
                ?: throw IOException(AppText.get(R.string.backup_error_write))
            // The new backup is complete: only now remove the old one and take its name
            old?.let { resolver.delete(it.uri, null, null) }
            var wanted = old?.name ?: freeName(entries)
            val tried = mutableSetOf<String>()
            while (true) {
                resolver.update(uri, ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, wanted)
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }, null, null)
                // A file we can't see (from before a reinstall) has the name, so MediaStore
                // renamed ours ("….json (1)"): take the next free name instead
                if (nameNow() == wanted || tried.size >= 5) break
                tried += wanted
                wanted = freeName(entries, skip = tried)
            }
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return nameNow() ?: FILE_NAME
    }

    /** Android 11+: replaces [old] inside the picked folder, through the folder grant. */
    private fun replaceInFolder(context: Context, content: String, old: BackupEntry): String {
        val resolver = context.contentResolver
        val parent = old.parent ?: throw IOException(AppText.get(R.string.backup_error_no_folder))
        val temp = DocumentsContract.createDocument(resolver, parent, "application/octet-stream", TEMP_NAME)
            ?: throw IOException(AppText.get(R.string.backup_error_create))
        try {
            resolver.openOutputStream(temp, "wt")?.use { it.write(content.toByteArray()) }
                ?: throw IOException(AppText.get(R.string.backup_error_write))
            DocumentsContract.deleteDocument(resolver, old.uri)
            DocumentsContract.renameDocument(resolver, temp, old.name)
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            throw e
        }
        return old.name
    }

    /** Android 7–10: writes a temporary file, then renames it over the old one. */
    private fun writeFile(context: Context, content: String, name: String): String {
        val dir = legacyDirectory(context)
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException(AppText.get(R.string.backup_error_create_folder, displayPath(context)))
        val target = File(dir, name)
        val temp = File(dir, TEMP_NAME)
        temp.writeText(content)
        if (!temp.renameTo(target)) {
            temp.delete()
            throw IOException(AppText.get(R.string.backup_error_save, name))
        }
        return name
    }

    /**
     * Removes the timestamped backups an older app version made **in this install** (Android 11+).
     * Never one from before a reinstall: the user may have chosen to keep it for later.
     */
    private fun removeOwnOldVersions(context: Context) {
        list(context)
            .filter { !isCurrentName(it.name) && it.file == null && !DocumentsContract.isDocumentUri(context, it.uri) }
            .forEach { delete(context, it) }
    }

    private fun delete(context: Context, entry: BackupEntry) {
        runCatching {
            when {
                entry.file != null -> entry.file.delete()
                DocumentsContract.isDocumentUri(context, entry.uri) -> DocumentsContract.deleteDocument(context.contentResolver, entry.uri)
                else -> context.contentResolver.delete(entry.uri, null, null)
            }
        }
    }

    // ---- Read ----

    fun read(context: Context, entry: BackupEntry): String = entry.file?.readText() ?: read(context, entry.uri)

    /** A file from the list, or one the user picked with the system file picker. */
    fun read(context: Context, uri: Uri): String =
        context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
            ?: throw IOException(AppText.get(R.string.backup_error_open))
}
