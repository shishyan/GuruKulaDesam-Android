package org.gurukuladesam.app.data.repo

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import org.gurukuladesam.app.data.model.AcademyPayload
import org.gurukuladesam.app.data.model.BookAudioPayload
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.BookVideosPayload
import org.gurukuladesam.app.data.model.Chanting1008Payload
import org.gurukuladesam.app.data.model.CharacterCoursesPayload
import org.gurukuladesam.app.data.model.MediaVault
import org.gurukuladesam.app.data.model.NriChantingPayload
import org.gurukuladesam.app.data.model.ThirukkuralIndex
import java.io.File
import java.util.concurrent.TimeUnit

data class GkdBundle(
    val books: List<BookItem> = emptyList(),
    val mediaVault: MediaVault = MediaVault(),
    val thirukkural: ThirukkuralIndex = ThirukkuralIndex(),
    val counseling: CharacterCoursesPayload = CharacterCoursesPayload(),
    val academy: AcademyPayload = AcademyPayload(),
    val bookAudio: BookAudioPayload = BookAudioPayload(),
    val bookVideos: BookVideosPayload = BookVideosPayload(),
    val chanting: Chanting1008Payload = Chanting1008Payload(),
    val nriChanting: NriChantingPayload = NriChantingPayload(),
    val loadedFromLive: Boolean = false
)

class GkdRepository(private val context: Context) {
    private val baseUrl = "https://gurukuladesam.org/data/"
    private val cacheDir = File(context.filesDir, "api_cache").apply { mkdirs() }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private fun readLocal(filename: String): String {
        val cached = File(cacheDir, filename)
        if (cached.exists() && cached.length() > 16) {
            return cached.readText(Charsets.UTF_8)
        }
        return context.assets.open("seed/$filename").bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun fetchAndCache(filename: String): Boolean {
        return try {
            val req = Request.Builder()
                .url("$baseUrl$filename")
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return false
                val body = res.body?.string() ?: return false
                if (body.length < 32 || (!body.trimStart().startsWith("{") && !body.trimStart().startsWith("["))) {
                    return false
                }
                val tmp = File(cacheDir, "$filename.tmp")
                tmp.writeText(body, Charsets.UTF_8)
                tmp.renameTo(File(cacheDir, filename))
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun loadOfflineBundle(): GkdBundle = withContext(Dispatchers.IO) {
        GkdBundle(
            books = runCatching { json.decodeFromString<List<BookItem>>(readLocal("library_index.json")) }.getOrDefault(emptyList()),
            mediaVault = runCatching { json.decodeFromString<MediaVault>(readLocal("media_vault.json")) }.getOrDefault(MediaVault()),
            thirukkural = runCatching { json.decodeFromString<ThirukkuralIndex>(readLocal("thirukkural_133_index.json")) }.getOrDefault(ThirukkuralIndex()),
            counseling = runCatching { json.decodeFromString<CharacterCoursesPayload>(readLocal("character_courses.json")) }.getOrDefault(CharacterCoursesPayload()),
            academy = runCatching { json.decodeFromString<AcademyPayload>(readLocal("academy_levels.json")) }.getOrDefault(AcademyPayload()),
            bookAudio = runCatching { json.decodeFromString<BookAudioPayload>(readLocal("book_audio.json")) }.getOrDefault(BookAudioPayload()),
            bookVideos = runCatching { json.decodeFromString<BookVideosPayload>(readLocal("book_videos.json")) }.getOrDefault(BookVideosPayload()),
            chanting = runCatching { json.decodeFromString<Chanting1008Payload>(readLocal("chanting_1008_master_manifest.json")) }.getOrDefault(Chanting1008Payload()),
            nriChanting = runCatching { json.decodeFromString<NriChantingPayload>(readLocal("nri_chanting_5_manifest.json")) }.getOrDefault(NriChantingPayload()),
            loadedFromLive = false
        )
    }

    suspend fun refreshFromLive(): Pair<Boolean, GkdBundle> = withContext(Dispatchers.IO) {
        val files = listOf(
            "library_index.json",
            "media_vault.json",
            "thirukkural_133_index.json",
            "character_courses.json",
            "academy_levels.json",
            "book_audio.json",
            "book_videos.json",
            "chanting_1008_master_manifest.json",
            "nri_chanting_5_manifest.json"
        )
        var anyUpdated = false
        for (f in files) {
            if (fetchAndCache(f)) anyUpdated = true
        }
        val bundle = loadOfflineBundle().copy(loadedFromLive = anyUpdated)
        anyUpdated to bundle
    }
}
