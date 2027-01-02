package org.gurukuladesam.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

enum class AppLang(val code: String, val label: String, val shortLabel: String) {
    EN("en", "English", "EN"),
    TA("ta", "தமிழ்", "தமிழ்"),
    HI("hi", "हिन्दी", "हिन्दी"),
    TE("te", "తెలుగు", "తెలుగు");

    companion object {
        fun fromCode(code: String?): AppLang = entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class ThemePref(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemePref = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

@Serializable
data class BookItem(
    val key: String = "",
    val slug: String = "",
    val series: String = "",
    @SerialName("series_id") val seriesId: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("desc_en") val descEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("title_hi") val titleHi: String = "",
    @SerialName("title_te") val titleTe: String = "",
    val tier: JsonElement? = null,
    val cert: String = "",
    val level: JsonElement? = null,
    @SerialName("rank_en") val rankEn: String = "",
    @SerialName("rank_ta") val rankTa: String = "",
    val ribbon: String = "",
    val chapters: Int = 0,
    val cov: Map<String, String> = emptyMap()
) {
    val tierLabel: String
        get() {
            val raw = (tier as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            return when {
                raw == "7" || slug.startsWith("upanishad-") -> "Upanishads"
                seriesId.contains("sacred-lives") || key.toIntOrNull()?.let { it in 99..206 } == true -> "Sacred Lives"
                raw.isBlank() -> "Research"
                else -> raw
            }
        }

    fun localizedTitle(lang: AppLang): String = when (lang) {
        AppLang.TA -> titleTa.ifBlank { titleEn }
        AppLang.HI -> titleHi.ifBlank { titleEn }
        AppLang.TE -> titleTe.ifBlank { titleEn }
        AppLang.EN -> titleEn.ifBlank { titleTa }
    }

    fun coverUrl(lang: AppLang, baseUrl: String = "https://gurukuladesam.org/"): String? {
        val path = cov[lang.code] ?: cov["en"] ?: cov.values.firstOrNull() ?: return null
        val clean = path.trimStart('/')
        return if (clean.startsWith("http")) clean else "$baseUrl$clean"
    }

    fun readerUrl(lang: AppLang, view: String = "book"): String =
        "https://gurukuladesam.org/reader/?book=${key}&ch=1&view=${view}&lang=${lang.code}&embed=1"
}

@Serializable
data class MediaVault(
    val version: String = "",
    @SerialName("generated_at") val generatedAt: String = "",
    val stats: MediaStats = MediaStats(),
    val channels: List<MediaChannel> = emptyList(),
    val playlists: List<MediaPlaylist> = emptyList(),
    @SerialName("drive_audio_albums") val driveAudioAlbums: List<DriveAudioAlbum> = emptyList(),
    @SerialName("yt_music_releases") val ytMusicReleases: List<YtMusicRelease> = emptyList()
)

@Serializable
data class MediaStats(
    val channels: Int = 0,
    val playlists: Int = 0,
    @SerialName("unique_videos") val uniqueVideos: Int = 0,
    @SerialName("audio_playlists") val audioPlaylists: Int = 0,
    @SerialName("yt_music_releases") val ytMusicReleases: Int = 0,
    @SerialName("yt_music_tracks") val ytMusicTracks: Int = 0
)

@Serializable
data class MediaChannel(
    val key: String = "",
    val handle: String = "",
    @SerialName("channel_id") val channelId: String = "",
    @SerialName("name_en") val nameEn: String = "",
    @SerialName("name_ta") val nameTa: String = "",
    @SerialName("tagline_en") val taglineEn: String = "",
    @SerialName("tagline_ta") val taglineTa: String = "",
    val lang: String = ""
) {
    fun localizedName(appLang: AppLang): String =
        if (appLang == AppLang.TA) nameTa.ifBlank { nameEn } else nameEn.ifBlank { nameTa }
}

@Serializable
data class MediaPlaylist(
    val id: String = "",
    val channel: String = "",
    val title: String = "",
    val category: String = "",
    @SerialName("cat_en") val catEn: String = "",
    @SerialName("cat_ta") val catTa: String = "",
    @SerialName("in_videos") val inVideos: Boolean = true,
    @SerialName("in_audio") val inAudio: Boolean = false,
    val poster: String = "",
    val count: Int = 0,
    @SerialName("total_minutes") val totalMinutes: JsonElement? = null,
    @SerialName("yt_playlist_url") val ytPlaylistUrl: String = "",
    val items: List<MediaVideoItem> = emptyList()
) {
    val minutesInt: Int
        get() = (totalMinutes as? JsonPrimitive)?.doubleOrNull?.toInt() ?: 0
}

@Serializable
data class MediaVideoItem(
    val ep: JsonElement? = null,
    @SerialName("yt_id") val ytId: String = "",
    val title: String = "",
    @SerialName("duration_s") val durationS: JsonElement? = null,
    val thumb: String = "",
    @SerialName("drive_id") val driveId: String = ""
) {
    val durationSec: Int
        get() = (durationS as? JsonPrimitive)?.doubleOrNull?.toInt() ?: 0

    val episodeNum: Int
        get() = (ep as? JsonPrimitive)?.intOrNull ?: 0

    val thumbnailUrl: String
        get() = thumb.ifBlank { if (ytId.isNotBlank()) "https://i.ytimg.com/vi/$ytId/hqdefault.jpg" else "" }

    val formattedDuration: String
        get() {
            val s = durationSec
            if (s <= 0) return ""
            val h = s / 3600
            val m = (s % 3600) / 60
            val rem = s % 60
            return if (h > 0) "%d:%02d:%02d".format(h, m, rem) else "%d:%02d".format(m, rem)
        }
}

@Serializable
data class DriveAudioAlbum(
    val id: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    val title: String = "",
    @SerialName("cat_en") val catEn: String = "",
    @SerialName("cat_ta") val catTa: String = "",
    val count: Int = 0,
    val tracks: List<DriveAudioTrack> = emptyList()
) {
    fun localizedTitle(lang: AppLang): String =
        if (lang == AppLang.TA) titleTa.ifBlank { title.ifBlank { titleEn } }
        else titleEn.ifBlank { title.ifBlank { titleTa } }
}

@Serializable
data class DriveAudioTrack(
    val title: String = "",
    val album: String = "",
    @SerialName("drive_id") val driveId: String = "",
    val ext: String = "",
    @SerialName("size_mb") val sizeMb: JsonElement? = null
) {
    val streamUrl: String
        get() = "https://gurukuladesam.org/api/gdrive-audio/$driveId"
}

@Serializable
data class YtMusicRelease(
    val id: String = "",
    val title: String = "",
    val group: String = "",
    val cover: String = "",
    val count: Int = 0,
    @SerialName("total_minutes") val totalMinutes: JsonElement? = null,
    @SerialName("ytm_url") val ytmUrl: String = "",
    val tracks: List<MediaVideoItem> = emptyList()
)

@Serializable
data class ThirukkuralIndex(
    val version: String = "",
    @SerialName("total_chapters") val totalChapters: Int = 133,
    @SerialName("total_kurals") val totalKurals: Int = 1330,
    val chapters: List<KuralChapter> = emptyList()
)

@Serializable
data class KuralChapter(
    val ch: Int = 0,
    val code: String = "",
    @SerialName("paal_ta") val paalTa: String = "",
    @SerialName("iyal_ta") val iyalTa: String = "",
    @SerialName("adhikaram_ta") val adhikaramTa: String = "",
    @SerialName("kural_start") val kuralStart: Int = 0,
    @SerialName("kural_end") val kuralEnd: Int = 0,
    val kurals: List<KuralVerse> = emptyList(),
    val song: JsonElement? = null
) {
    val matchedYoutubeId: String?
        get() {
            val s = song ?: return null
            val raw = s.toString()
            val ytIdRegex = Regex(""""(?:yt_id|id|youtube_id)"\s*:\s*"([A-Za-z0-9_-]{11})"""")
            return ytIdRegex.find(raw)?.groupValues?.getOrNull(1)
        }
}

@Serializable
data class KuralVerse(
    val num: Int = 0,
    val line1: String = "",
    val line2: String = "",
    val ta: String = ""
)

@Serializable
data class CharacterCoursesPayload(
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("subtitle_en") val subtitleEn: String = "",
    @SerialName("subtitle_ta") val subtitleTa: String = "",
    val courses: List<CounselingCourse> = emptyList()
)

@Serializable
data class CounselingCourse(
    val id: String = "",
    val num: Int = 0,
    val category: String = "",
    @SerialName("category_ta") val categoryTa: String = "",
    @SerialName("category_hi") val categoryHi: String = "",
    @SerialName("category_te") val categoryTe: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("title_hi") val titleHi: String = "",
    @SerialName("title_te") val titleTe: String = "",
    @SerialName("pain_en") val painEn: String = "",
    @SerialName("wish_en") val wishEn: String = "",
    @SerialName("wish_ta") val wishTa: String = "",
    @SerialName("badge_en") val badgeEn: String = "",
    @SerialName("badge_ta") val badgeTa: String = "",
    val color: String = "#7b1d26",
    val duration: String = "",
    val ages: String = "",
    @SerialName("missions_en") val missionsEn: List<String> = emptyList(),
    @SerialName("missions_ta") val missionsTa: List<String> = emptyList()
) {
    fun localizedTitle(lang: AppLang): String = when (lang) {
        AppLang.TA -> titleTa.ifBlank { titleEn }
        AppLang.HI -> titleHi.ifBlank { titleEn }
        AppLang.TE -> titleTe.ifBlank { titleEn }
        AppLang.EN -> titleEn.ifBlank { titleTa }
    }

    fun localizedCategory(lang: AppLang): String = when (lang) {
        AppLang.TA -> categoryTa.ifBlank { category }
        AppLang.HI -> categoryHi.ifBlank { category }
        AppLang.TE -> categoryTe.ifBlank { category }
        AppLang.EN -> category
    }

    val webUrl: String
        get() = "https://gurukuladesam.org/courses/$id/"
}

@Serializable
data class AcademyPayload(
    @SerialName("academy_name_en") val nameEn: String = "Vedic Wisdom Academy",
    @SerialName("academy_name_ta") val nameTa: String = "வேத ஞானக் கழகம்",
    @SerialName("guru_dakshina_policy_en") val policyEn: String = "",
    @SerialName("guru_dakshina_policy_ta") val policyTa: String = "",
    val levels: List<AcademyLevel> = emptyList()
)

@Serializable
data class AcademyLevel(
    val level: Int = 0,
    @SerialName("rank_en") val rankEn: String = "",
    @SerialName("rank_ta") val rankTa: String = "",
    @SerialName("age_band") val ageBand: String = "",
    @SerialName("age_band_ta") val ageBandTa: String = "",
    @SerialName("weekly_hours") val weeklyHours: String = "",
    @SerialName("kali_path") val kaliPath: String = "",
    @SerialName("cert_name") val certName: String = "",
    @SerialName("duration_en") val durationEn: String = "",
    @SerialName("duration_ta") val durationTa: String = "",
    @SerialName("color_hex") val colorHex: String = "#7b1d26",
    @SerialName("meaning_en") val meaningEn: String = "",
    @SerialName("meaning_ta") val meaningTa: String = "",
    val slug: String = ""
)

@Serializable
data class BookAudioPayload(
    val version: String = "",
    val engine: String = "",
    val books: Map<String, BookAudioSeries> = emptyMap()
)

@Serializable
data class BookAudioSeries(
    val folder: String = "",
    @SerialName("lessons_count") val lessonsCount: Int = 0,
    @SerialName("total_duration_min") val totalDurationMin: Double = 0.0,
    val lessons: Map<String, BookAudioLesson> = emptyMap()
)

@Serializable
data class BookAudioLesson(
    val id: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("title_en") val titleEn: String = "",
    val ta: BookAudioLangMeta? = null,
    val en: BookAudioLangMeta? = null
) {
    fun localizedTitle(lang: AppLang): String =
        if (lang == AppLang.TA) titleTa.ifBlank { titleEn } else titleEn.ifBlank { titleTa }

    val preferredMeta: BookAudioLangMeta?
        get() = ta ?: en
}

@Serializable
data class BookAudioLangMeta(
    val voice: String = "",
    @SerialName("duration_sec") val durationSec: Double = 0.0,
    @SerialName("duration_label") val durationLabel: String = "",
    @SerialName("drive_id") val driveId: String = ""
) {
    val streamUrl: String
        get() = "https://gurukuladesam.org/api/gdrive-audio/$driveId"
}

@Serializable
data class BookVideosPayload(
    val version: String = "",
    val books: Map<String, BookVideoSeries> = emptyMap()
)

@Serializable
data class BookVideoSeries(
    val folder: String = "",
    @SerialName("youtube_playlist_id") val youtubePlaylistId: String = "",
    @SerialName("youtube_playlist_url") val youtubePlaylistUrl: String = "",
    @SerialName("rendered_videos_count") val renderedVideosCount: Int = 0,
    @SerialName("total_duration_min") val totalDurationMin: Double = 0.0,
    val lessons: Map<String, BookVideoLesson> = emptyMap()
)

@Serializable
data class BookVideoLesson(
    val id: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("duration_label") val durationLabel: String = "",
    @SerialName("youtube_id") val youtubeId: String = "",
    @SerialName("drive_id") val driveId: String = ""
)

data class PlayerTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val artworkUrl: String? = null
)

@Serializable
data class Chanting1008Payload(
    val version: String = "",
    @SerialName("title_en") val titleEn: String = "1,008 Steps to Sacred Chanting Mastery",
    @SerialName("title_ta") val titleTa: String = "1,008 புனித பாராயணப் படிகள்",
    @SerialName("total_steps") val totalSteps: Int = 0,
    @SerialName("ready_steps") val readySteps: Int = 0,
    @SerialName("total_volumes") val totalVolumes: Int = 9,
    val mathams: List<ChantingMatham> = emptyList(),
    val volumes: List<ChantingVolume> = emptyList(),
    val steps: List<ChantingStep> = emptyList()
)

@Serializable
data class ChantingMatham(
    val id: String = "",
    @SerialName("name_en") val nameEn: String = "",
    @SerialName("name_ta") val nameTa: String = "",
    @SerialName("scroll_color") val scrollColor: String = "gold"
) {
    fun localizedName(lang: AppLang): String =
        if (lang == AppLang.TA) nameTa.ifBlank { nameEn } else nameEn.ifBlank { nameTa }
}

@Serializable
data class ChantingVolume(
    val vol: Int = 0,
    val count: Int = 0,
    val age: String = "",
    val stage: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = ""
) {
    fun localizedTitle(lang: AppLang): String =
        if (lang == AppLang.TA) titleTa.ifBlank { titleEn } else titleEn.ifBlank { titleTa }
}

@Serializable
data class ChantingStep(
    val step: Int = 0,
    @SerialName("episode_id") val episodeId: String = "",
    val vol: Int = 0,
    @SerialName("age_tier") val ageTier: String = "",
    val matham: String = "",
    @SerialName("matham_en") val mathamEn: String = "",
    @SerialName("matham_ta") val mathamTa: String = "",
    @SerialName("scroll_color") val scrollColor: String = "gold",
    val status: String = "",
    @SerialName("book_key") val bookKey: String = "",
    @SerialName("lesson_code") val lessonCode: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    val source: String = ""
) {
    fun localizedTitle(lang: AppLang): String =
        if (lang == AppLang.TA) titleTa.ifBlank { titleEn } else titleEn.ifBlank { titleTa }

    fun localizedMatham(lang: AppLang): String =
        if (lang == AppLang.TA) mathamTa.ifBlank { mathamEn } else mathamEn.ifBlank { mathamTa }

    fun readerUrl(lang: AppLang): String {
        val bk = bookKey.ifBlank { "821" }
        return "https://gurukuladesam.org/reader/?book=$bk&ch=1&view=book&lang=${lang.code}&embed=1"
    }
}

@Serializable
data class NriChantingPayload(
    val version: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("total_books") val totalBooks: Int = 0,
    val books: List<NriChantingBook> = emptyList()
)

@Serializable
data class NriChantingBook(
    val key: String = "",
    val level: Int = 0,
    val slug: String = "",
    @SerialName("short_en") val shortEn: String = "",
    @SerialName("title_en") val titleEn: String = "",
    @SerialName("title_ta") val titleTa: String = "",
    @SerialName("title_hi") val titleHi: String = "",
    @SerialName("title_te") val titleTe: String = ""
)
