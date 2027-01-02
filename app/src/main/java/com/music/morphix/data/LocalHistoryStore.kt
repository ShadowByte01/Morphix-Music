package com.music.morphix.data

import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.music.morphix.data.listentogether.ListenTogether
import com.music.morphix.data.model.Song
import com.music.morphix.data.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class LocalHistoryEntry(
    val song: Song,
    val playedAtMs: Long,
)

/**
 * Persistent on-device listening history (with timestamps) that works signed-in
 * or signed-out, and mirrors both Liked Songs and History into a device backup
 * file under `Documents/Morphix/morphix_userdata.json` so data survives app
 * updates and (via Auto Backup or device restore) uninstalls.
 */
object LocalHistoryStore {
    private const val PREF_NAME = "morphix_local_history"
    private const val KEY_ENTRIES = "history_entries_json"
    private const val KEY_USER_NAME = "user_name"
    private const val MAX_ENTRIES = 500
    private const val BACKUP_DIR_NAME = "Morphix"
    private const val BACKUP_FILE_NAME = "morphix_userdata.json"

    private lateinit var prefs: SharedPreferences
    private lateinit var appContext: Context
    private val lock = Any()
    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _entries = MutableStateFlow<List<LocalHistoryEntry>>(emptyList())
    val entries: StateFlow<List<LocalHistoryEntry>> = _entries.asStateFlow()

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    fun init(context: Context) {
        var needsInitialMirror = false
        synchronized(lock) {
            if (this::prefs.isInitialized) return
            appContext = context.applicationContext
            prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val rawLoaded = readAll()
            val normalized = normalize(rawLoaded)
            _entries.value = normalized
            if (normalized != rawLoaded) {
                prefs.edit().putString(KEY_ENTRIES, encodeEntries(normalized).toString()).apply()
                needsInitialMirror = true
            }
            val savedName = prefs.getString(KEY_USER_NAME, null)?.trim().orEmpty()
            if (savedName.isNotBlank()) {
                _userName.value = savedName
            } else {
                // Upgrade path: capture an already-chosen nickname from ListenTogether.
                val existingNick = runCatching { ListenTogether.nickname().trim() }.getOrDefault("")
                if (existingNick.isNotBlank()) {
                    _userName.value = existingNick
                    prefs.edit().putString(KEY_USER_NAME, existingNick).apply()
                    needsInitialMirror = true
                }
            }
        }
        // Sync persisted name (e.g. restored via Android Auto Backup) into ListenTogether
        // and skip the first-time onboarding prompt automatically.
        val currentName = _userName.value
        if (currentName.isNotBlank()) {
            runCatching {
                if (ListenTogether.nickname().isBlank()) ListenTogether.setNickname(currentName)
            }
            runCatching {
                if (!AppSettings.onboardingComplete.value) AppSettings.setOnboardingComplete()
            }
        }
        // Attempt automatic restore if freshly reinstalled and local stores are empty.
        io.launch {
            restoreFromDeviceIfEmpty()
            if (needsInitialMirror) {
                writeDeviceMirror()
            }
        }
    }

    /** Persists the user's chosen name so reinstalls restore it automatically. */
    fun saveUserName(name: String) {
        val cleaned = name.trim().take(80)
        if (cleaned.isBlank()) return
        synchronized(lock) {
            _userName.value = cleaned
            if (this::prefs.isInitialized) {
                prefs.edit().putString(KEY_USER_NAME, cleaned).apply()
            }
        }
        scheduleDeviceMirror()
    }

    /**
     * Sorts history strictly newest-first and keeps only the latest play for
     * each unique song key (local URI for device files, videoId for streams).
     */
    private fun normalize(list: List<LocalHistoryEntry>): List<LocalHistoryEntry> {
        val seen = HashSet<String>()
        return list
            .filter { entry ->
                val key = LocalLikedSongs.keyOf(entry.song)
                key.isNotBlank() && entry.song.title.isNotBlank()
            }
            .sortedByDescending { it.playedAtMs }
            .filter { entry -> seen.add(LocalLikedSongs.keyOf(entry.song)) }
            .take(MAX_ENTRIES)
    }

    fun record(song: Song, timestampMs: Long = System.currentTimeMillis()) {
        val key = LocalLikedSongs.keyOf(song)
        if (key.isBlank() || song.title.isBlank()) return
        synchronized(lock) {
            val current = _entries.value
            val latest = current.firstOrNull()
            // Skip redundant writes if this exact song is already at the top within 15 seconds.
            if (latest != null &&
                LocalLikedSongs.keyOf(latest.song) == key &&
                timestampMs - latest.playedAtMs < 15_000L
            ) {
                return
            }
            // Remove any older occurrence so each song appears only once at its latest position.
            val updated = normalize(listOf(LocalHistoryEntry(song, timestampMs)) + current)
            _entries.value = updated
            if (this::prefs.isInitialized) {
                prefs.edit().putString(KEY_ENTRIES, encodeEntries(updated).toString()).apply()
            }
        }
        scheduleDeviceMirror()
    }

    fun remove(entry: LocalHistoryEntry) {
        synchronized(lock) {
            val updated = _entries.value.filterNot {
                it.playedAtMs == entry.playedAtMs &&
                    LocalLikedSongs.keyOf(it.song) == LocalLikedSongs.keyOf(entry.song)
            }
            _entries.value = updated
            if (this::prefs.isInitialized) {
                prefs.edit().putString(KEY_ENTRIES, encodeEntries(updated).toString()).apply()
            }
        }
        scheduleDeviceMirror()
    }

    fun clear() {
        synchronized(lock) {
            _entries.value = emptyList()
            if (this::prefs.isInitialized) {
                prefs.edit().remove(KEY_ENTRIES).apply()
            }
        }
        scheduleDeviceMirror()
    }

    /** Called by LocalLikedSongs when likes change so the device backup stays in sync. */
    fun scheduleDeviceMirror() {
        if (!this::appContext.isInitialized) return
        io.launch {
            writeDeviceMirror()
        }
    }

    private fun readAll(): List<LocalHistoryEntry> {
        if (!this::prefs.isInitialized) return emptyList()
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return decodeEntries(raw)
    }

    private fun encodeEntries(list: List<LocalHistoryEntry>): JSONArray = JSONArray().apply {
        for (entry in list) {
            put(
                JSONObject().apply {
                    put("playedAtMs", entry.playedAtMs)
                    put("song", encodeSong(entry.song))
                },
            )
        }
    }

    private fun decodeEntries(raw: String): List<LocalHistoryEntry> = runCatching {
        val arr = JSONArray(raw)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val playedAt = obj.optLong("playedAtMs", 0L)
                val songObj = obj.optJSONObject("song") ?: continue
                val song = decodeSong(songObj) ?: continue
                add(LocalHistoryEntry(song, playedAt))
            }
        }
    }.getOrDefault(emptyList())

    internal fun encodeSong(song: Song): JSONObject = JSONObject().apply {
        put("videoId", song.videoId)
        put("title", song.title)
        put("artist", song.artist)
        song.thumbnailUrl?.let { put("thumbnailUrl", it) }
        song.durationText?.let { put("durationText", it) }
        song.artistId?.let { put("artistId", it) }
        song.albumId?.let { put("albumId", it) }
        song.albumName?.let { put("albumName", it) }
        song.localUri?.let { put("localUri", it) }
        song.localPath?.let { put("localPath", it) }
        put("isVideo", song.isVideo)
        song.isExplicit?.let { put("isExplicit", it) }
    }

    internal fun decodeSong(obj: JSONObject): Song? {
        val videoId = obj.optString("videoId", "")
        val title = obj.optString("title", "")
        if (title.isBlank() && videoId.isBlank()) return null
        return Song(
            videoId = videoId,
            title = title,
            artist = obj.optString("artist", ""),
            thumbnailUrl = obj.optString("thumbnailUrl").takeIf { it.isNotBlank() },
            durationText = obj.optString("durationText").takeIf { it.isNotBlank() },
            artistId = obj.optString("artistId").takeIf { it.isNotBlank() },
            albumId = obj.optString("albumId").takeIf { it.isNotBlank() },
            albumName = obj.optString("albumName").takeIf { it.isNotBlank() },
            localUri = obj.optString("localUri").takeIf { it.isNotBlank() },
            localPath = obj.optString("localPath").takeIf { it.isNotBlank() },
            isVideo = obj.optBoolean("isVideo", false),
            isExplicit = if (obj.has("isExplicit")) obj.optBoolean("isExplicit") else null,
            fromAutoplay = false,
        )
    }

    /** Formats a listening timestamp into a readable Sketch-friendly string. */
    fun formatPlayedAt(timestampMs: Long): String {
        if (timestampMs <= 0L) return ""
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val timeStr = timeFmt.format(Date(timestampMs))
        val isToday = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
        val isYesterday = yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
        return when {
            isToday -> "Today · $timeStr"
            isYesterday -> "Yesterday · $timeStr"
            else -> SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(timestampMs))
        }
    }

    private fun buildBackupJson(): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("updatedAtMs", System.currentTimeMillis())
        val nameToSave = _userName.value.ifBlank {
            runCatching { ListenTogether.nickname().trim() }.getOrDefault("")
        }
        if (nameToSave.isNotBlank()) {
            root.put("userName", nameToSave)
        }
        root.put(
            "onboardingComplete",
            runCatching { AppSettings.onboardingComplete.value }.getOrDefault(false),
        )
        root.put("history", encodeEntries(_entries.value))
        val likedArr = JSONArray()
        for (song in LocalLikedSongs.songs.value) {
            likedArr.put(encodeSong(song))
        }
        root.put("likedSongs", likedArr)
        return root.toString()
    }

    private fun writeDeviceMirror() {
        runCatching {
            val payload = buildBackupJson().toByteArray(Charsets.UTF_8)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = appContext.contentResolver
                val relPath = "${Environment.DIRECTORY_DOCUMENTS}/$BACKUP_DIR_NAME/"
                val collection = MediaStore.Files.getContentUri("external")
                val existing = resolver.query(
                    collection,
                    arrayOf(MediaStore.MediaColumns._ID),
                    "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
                    arrayOf(BACKUP_FILE_NAME, relPath),
                    null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getLong(0) else null
                }
                val uri = if (existing != null) {
                    android.content.ContentUris.withAppendedId(collection, existing)
                } else {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, BACKUP_FILE_NAME)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
                    }
                    resolver.insert(collection, values)
                } ?: return@runCatching
                resolver.openOutputStream(uri, "wt")?.use { out ->
                    out.write(payload)
                }
            } else {
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    BACKUP_DIR_NAME,
                ).apply { mkdirs() }
                File(dir, BACKUP_FILE_NAME).writeBytes(payload)
            }
        }
    }

    private fun restoreFromDeviceIfEmpty() {
        val needHistory = _entries.value.isEmpty()
        val needLikes = LocalLikedSongs.songs.value.isEmpty()
        val needName = _userName.value.isBlank() ||
            runCatching { ListenTogether.nickname().isBlank() }.getOrDefault(false)
        val needOnboarding = runCatching { !AppSettings.onboardingComplete.value }.getOrDefault(false)
        if (!needHistory && !needLikes && !needName && !needOnboarding) return
        runCatching {
            val raw = readDeviceBackup() ?: return@runCatching
            val root = JSONObject(raw)
            val historyArr = root.optJSONArray("history")
            if (historyArr != null && historyArr.length() > 0 && needHistory) {
                val restored = normalize(decodeEntries(historyArr.toString()))
                if (restored.isNotEmpty()) {
                    synchronized(lock) {
                        _entries.value = restored
                        prefs.edit().putString(KEY_ENTRIES, encodeEntries(restored).toString()).apply()
                    }
                }
            }
            val likedArr = root.optJSONArray("likedSongs")
            if (likedArr != null && likedArr.length() > 0 && needLikes) {
                val likedList = buildList(likedArr.length()) {
                    for (i in 0 until likedArr.length()) {
                        val songObj = likedArr.optJSONObject(i) ?: continue
                        decodeSong(songObj)?.let(::add)
                    }
                }
                if (likedList.isNotEmpty()) {
                    LocalLikedSongs.restoreIfEmpty(likedList)
                }
            }
            val restoredName = root.optString("userName", "").trim().take(80)
            if (restoredName.isNotBlank() && needName) {
                synchronized(lock) {
                    _userName.value = restoredName
                    if (this::prefs.isInitialized) {
                        prefs.edit().putString(KEY_USER_NAME, restoredName).apply()
                    }
                }
                runCatching { ListenTogether.setNickname(restoredName) }
                runCatching { AppSettings.setOnboardingComplete() }
            } else if (restoredName.isNotBlank() && needOnboarding) {
                runCatching { AppSettings.setOnboardingComplete() }
            } else if (root.optBoolean("onboardingComplete", false) && needOnboarding && _userName.value.isNotBlank()) {
                runCatching { AppSettings.setOnboardingComplete() }
            }
        }
    }

    private fun readDeviceBackup(): String? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = appContext.contentResolver
                val relPath = "${Environment.DIRECTORY_DOCUMENTS}/$BACKUP_DIR_NAME/"
                val collection = MediaStore.Files.getContentUri("external")
                resolver.query(
                    collection,
                    arrayOf(MediaStore.MediaColumns._ID),
                    "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
                    arrayOf(BACKUP_FILE_NAME, relPath),
                    null,
                )?.use { cursor ->
                    if (!cursor.moveToFirst()) return@use null
                    val uri = android.content.ContentUris.withAppendedId(collection, cursor.getLong(0))
                    resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
            } else {
                val file = File(
                    File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                        BACKUP_DIR_NAME,
                    ),
                    BACKUP_FILE_NAME,
                )
                if (file.isFile) file.readText() else null
            }
        }.getOrNull()
    }
}
