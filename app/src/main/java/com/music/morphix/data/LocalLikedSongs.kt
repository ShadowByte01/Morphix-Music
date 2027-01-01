package com.music.morphix.data

import android.content.Context
import android.content.SharedPreferences
import com.music.morphix.data.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistent on-device Liked Songs store for ALL tracks (streaming, downloaded,
 * and local files), regardless of whether the user is signed in to Google.
 */
object LocalLikedSongs {
    private const val PREF_NAME = "morphix_liked_songs"
    private const val KEY_SONGS = "liked_songs_json"

    private lateinit var prefs: SharedPreferences
    private val lock = Any()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _keys = MutableStateFlow<Set<String>>(emptySet())
    val keys: StateFlow<Set<String>> = _keys.asStateFlow()

    fun keyOf(song: Song): String =
        song.localUri?.takeIf { it.isNotBlank() } ?: song.videoId

    fun init(context: Context) {
        synchronized(lock) {
            if (this::prefs.isInitialized) return
            prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val loaded = readAll()
            _songs.value = loaded
            _keys.value = loaded.mapTo(LinkedHashSet()) { keyOf(it) }
        }
    }

    fun isLiked(song: Song): Boolean = keyOf(song) in _keys.value

    /**
     * Toggles [song] in Liked Songs. Returns true if it was added, false if removed.
     */
    fun toggle(song: Song): Boolean {
        val k = keyOf(song)
        if (k.isBlank()) return false
        return synchronized(lock) {
            val current = _songs.value
            val exists = current.any { keyOf(it) == k }
            val updated = if (exists) {
                current.filterNot { keyOf(it) == k }
            } else {
                listOf(song) + current
            }
            _songs.value = updated
            _keys.value = updated.mapTo(LinkedHashSet()) { keyOf(it) }
            persist(updated)
            LocalHistoryStore.scheduleDeviceMirror()
            !exists
        }
    }

    fun restoreIfEmpty(restored: List<Song>) {
        synchronized(lock) {
            if (_songs.value.isNotEmpty() || restored.isEmpty()) return
            _songs.value = restored
            _keys.value = restored.mapTo(LinkedHashSet()) { keyOf(it) }
            persist(restored)
        }
    }

    private fun readAll(): List<Song> {
        if (!this::prefs.isInitialized) return emptyList()
        val raw = prefs.getString(KEY_SONGS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val videoId = obj.optString("videoId", "")
                    val title = obj.optString("title", "")
                    if (title.isBlank() && videoId.isBlank()) continue
                    add(
                        Song(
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
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persist(list: List<Song>) {
        if (!this::prefs.isInitialized) return
        val arr = JSONArray()
        for (song in list) {
            arr.put(
                JSONObject().apply {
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
                },
            )
        }
        prefs.edit().putString(KEY_SONGS, arr.toString()).apply()
    }
}
