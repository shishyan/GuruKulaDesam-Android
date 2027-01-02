package org.gurukuladesam.app

import kotlinx.serialization.json.Json
import org.gurukuladesam.app.data.model.AcademyPayload
import org.gurukuladesam.app.data.model.BookAudioPayload
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.BookVideosPayload
import org.gurukuladesam.app.data.model.Chanting1008Payload
import org.gurukuladesam.app.data.model.CharacterCoursesPayload
import org.gurukuladesam.app.data.model.MediaVault
import org.gurukuladesam.app.data.model.NriChantingPayload
import org.gurukuladesam.app.data.model.ThirukkuralIndex
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ModelsParsingTest {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private fun seedFile(name: String): String {
        val candidates = listOf(
            File("src/main/assets/seed/$name"),
            File("app/src/main/assets/seed/$name")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Missing seed file $name")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun allSeedJsonFilesDeserializeCleanly() {
        val books = json.decodeFromString<List<BookItem>>(seedFile("library_index.json"))
        assertTrue("Expected 400+ books, got ${books.size}", books.size > 400)
        assertTrue("Expected Upanishads tier mapped", books.any { it.tierLabel == "Upanishads" })

        val vault = json.decodeFromString<MediaVault>(seedFile("media_vault.json"))
        assertTrue("Expected playlists", vault.playlists.size > 20)
        assertTrue("Expected audio albums", vault.driveAudioAlbums.isNotEmpty())
        assertTrue("Expected yt music releases", vault.ytMusicReleases.size > 50)

        val kural = json.decodeFromString<ThirukkuralIndex>(seedFile("thirukkural_133_index.json"))
        assertTrue("Expected 133 chapters", kural.chapters.size == 133)

        val courses = json.decodeFromString<CharacterCoursesPayload>(seedFile("character_courses.json"))
        assertTrue("Expected 100+ courses", courses.courses.size >= 100)

        val academy = json.decodeFromString<AcademyPayload>(seedFile("academy_levels.json"))
        assertTrue("Expected 7 levels", academy.levels.size == 7)

        val audio = json.decodeFromString<BookAudioPayload>(seedFile("book_audio.json"))
        assertTrue("Expected 30+ audiobook series, got ${audio.books.size}", audio.books.size >= 30)

        val videos = json.decodeFromString<BookVideosPayload>(seedFile("book_videos.json"))
        assertTrue("Expected 15+ book video series, got ${videos.books.size}", videos.books.size >= 15)

        val chanting = json.decodeFromString<Chanting1008Payload>(seedFile("chanting_1008_master_manifest.json"))
        assertTrue("Expected 1008 chanting steps, got ${chanting.steps.size}", chanting.steps.size == 1008)
        assertTrue("Expected 1008/1008 ready chants, got ${chanting.readySteps}", chanting.readySteps == 1008)

        val nri = json.decodeFromString<NriChantingPayload>(seedFile("nri_chanting_5_manifest.json"))
        assertTrue("Expected 5 NRI chanting books, got ${nri.books.size}", nri.books.size == 5)

        // Verify cover URL, stream URL, and duration helpers
        val bookA = books.first { it.key == "A" }
        assertTrue(
            "Cover URL must use https://gurukuladesam.org/",
            bookA.coverUrl(org.gurukuladesam.app.data.model.AppLang.TA).orEmpty()
                .startsWith("https://gurukuladesam.org/")
        )
        assertTrue(
            "Reader URL must use clean mobile embed=1 flipbook mode by default",
            bookA.readerUrl(org.gurukuladesam.app.data.model.AppLang.EN).let {
                it.contains("embed=1") && it.contains("view=book")
            }
        )
        val firstTrack = vault.driveAudioAlbums.first().tracks.first()
        assertTrue(
            "Stream URL must proxy through gdrive-audio",
            firstTrack.streamUrl.startsWith("https://gurukuladesam.org/api/gdrive-audio/")
        )
        val sampleVideo = vault.playlists.first { it.items.any { v -> v.durationSec > 0 } }
            .items.first { it.durationSec > 0 }
        assertTrue("Duration must format as m:ss or h:mm:ss", sampleVideo.formattedDuration.contains(":"))
        val chRegex = Regex("""அதிகாரம்\s*(\d+)""")
        val matchedChapters = vault.playlists
            .filter { it.category == "thirukkural" || it.title.contains("திருக்குறள்") }
            .flatMap { it.items }
            .mapNotNull { chRegex.find(it.title)?.groupValues?.getOrNull(1)?.toIntOrNull() }
            .toSet()
        assertTrue("Expected matched Thirukkural YouTube chapters from media_vault, got ${matchedChapters.size}", matchedChapters.size >= 80)
    }
}
