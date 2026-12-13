package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CareType(val label: String, val shortHint: String) {
    FEED("Feed Snowy", "Daily Feed"),
    PLAYTIME("Playtime", "Weekend · Playtime"),
    VITAMINS("Vitamins", "Weekend · Vitamins");

    companion object {
        fun fromRaw(raw: String): CareType =
            entries.firstOrNull { it.name == raw } ?: FEED
    }
}

enum class TaskIconKey(val key: String, val label: String) {
    SPELLING("spelling", "Spelling"),
    BOOK("book", "Reading"),
    PENCIL("pencil", "Writing"),
    PIANO("piano", "Piano"),
    ENGLISH("english", "English"),
    MATH("math", "Math"),
    STAR("star", "Magic"),
    HEART("heart", "Care");

    companion object {
        fun fromRaw(raw: String): TaskIconKey =
            entries.firstOrNull { it.key == raw } ?: STAR
    }
}

enum class SnowyMood {
    HUNGRY,
    FED,
    WEEKEND_PLAY,
    DANCING,
    FEEDING_REMINDER,
    SLEEPY,
    SAD_BEDTIME,
}

enum class SnowyGrowthStage(
    val stageNumber: Int,
    val displayName: String,
    val stageCaption: String,
) {
    STAGE_1_DREAMY_EGG(1, "Dreamy Egg", "A cozy magical egg waiting to hatch"),
    STAGE_2_WIGGLING_EGG(2, "Wiggling Egg", "The egg is wiggling with stardust!"),
    STAGE_3_CRACKING_EGG(3, "Cracking Egg", "Golden cracks are glowing on the shell!"),
    STAGE_4_PEEKING_OUT(4, "Peeking Out", "Tiny Snowy is peeking out!"),
    STAGE_5_TINY_HATCHLING(5, "Tiny Hatchling", "Snowy just hatched!"),
    STAGE_6_FLUFFY_BABY(6, "Fluffy Baby Owlet", "Growing soft baby feathers!"),
    STAGE_7_WING_SPROUT(7, "Little Wing Sprout", "Tiny rainbow wings are sprouting!"),
    STAGE_8_CURIOUS_FLEDGLING(8, "Curious Fledgling", "Growing taller little by little!"),
    STAGE_9_FAIRY_OWL(9, "Fluttering Fairy Owl", "Fluttering with rainbow magic!"),
    STAGE_10_STARLIGHT_OWL(10, "Starlight Owl", "Glowing with a golden star gem!"),
    STAGE_11_RAINBOW_GUARDIAN(11, "Rainbow Guardian", "Almost at full strength!"),
    STAGE_12_MAJESTIC_STRONG(12, "Bigger & Stronger!", "Majestic Snowy unlocked the Star Crown!");

    companion object {
        fun fromWeeklyProgress(completed: Int, total: Int): SnowyGrowthStage {
            if (total <= 0 || completed <= 0) return STAGE_1_DREAMY_EGG
            if (completed >= total) return STAGE_12_MAJESTIC_STRONG
            val ratio = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            // Maps (0, 1) evenly across stages 2..11 (indices 1..10)
            val index = (1 + (ratio * 10f).toInt()).coerceIn(1, 10)
            return entries[index]
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val seededDefaults: Boolean = false,
    val soundEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MagicTaskItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val badgeName: String = "",
    val careType: String = CareType.FEED.name,
    val iconKey: String = TaskIconKey.STAR.key,
    val stardustReward: Int = 20,
    val activeDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val sortOrder: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun careTypeEnum(): CareType = CareType.fromRaw(careType)
    fun iconKeyEnum(): TaskIconKey = TaskIconKey.fromRaw(iconKey)
    fun isWeekendOnly(): Boolean = activeDays.isNotEmpty() && activeDays.all { it == 6 || it == 7 }
    fun isEveryDay(): Boolean = activeDays.toSet() == setOf(1, 2, 3, 4, 5, 6, 7)

    fun scheduleLabel(): String = when {
        isEveryDay() -> "Daily"
        activeDays.toSet() == setOf(6, 7) -> "Sat & Sun"
        activeDays.toSet() == setOf(1, 2, 3, 4, 5) -> "Mon–Fri"
        else -> {
            val labels = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
            activeDays.sorted().mapNotNull { labels[it] }.joinToString(", ")
        }
    }
}

@Keep
@IgnoreExtraProperties
data class TaskCompletion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskId: String = "",
    val dateKey: String = "",
    val taskTitle: String = "",
    val badgeName: String = "",
    val careType: String = CareType.FEED.name,
    val iconKey: String = TaskIconKey.STAR.key,
    val stardustEarned: Int = 20,
    @ServerTimestamp val completedAt: Timestamp? = null,
)

data class PresetTaskSpec(
    val docId: String,
    val title: String,
    val badgeName: String,
    val careType: CareType,
    val iconKey: TaskIconKey,
    val stardustReward: Int,
    val activeDays: List<Int>,
    val sortOrder: Int,
)

object DefaultPresetTasks {
    val allDays = listOf(1, 2, 3, 4, 5, 6, 7)
    val weekendDays = listOf(6, 7)

    val presets: List<PresetTaskSpec> = listOf(
        PresetTaskSpec(
            docId = "preset_spelling",
            title = "Spelling",
            badgeName = "Word Wizard",
            careType = CareType.FEED,
            iconKey = TaskIconKey.SPELLING,
            stardustReward = 20,
            activeDays = allDays,
            sortOrder = 0,
        ),
        PresetTaskSpec(
            docId = "preset_comprehension",
            title = "Comprehension",
            badgeName = "Story Seeker",
            careType = CareType.FEED,
            iconKey = TaskIconKey.BOOK,
            stardustReward = 20,
            activeDays = allDays,
            sortOrder = 1,
        ),
        PresetTaskSpec(
            docId = "preset_sentence_writing",
            title = "Sentence Writing",
            badgeName = "Feather Scribe",
            careType = CareType.FEED,
            iconKey = TaskIconKey.PENCIL,
            stardustReward = 20,
            activeDays = allDays,
            sortOrder = 2,
        ),
        PresetTaskSpec(
            docId = "preset_piano",
            title = "Piano",
            badgeName = "Melody Maestro",
            careType = CareType.PLAYTIME,
            iconKey = TaskIconKey.PIANO,
            stardustReward = 30,
            activeDays = weekendDays,
            sortOrder = 3,
        ),
        PresetTaskSpec(
            docId = "preset_english_book",
            title = "English Exercise Book",
            badgeName = "Grammar Guardian",
            careType = CareType.VITAMINS,
            iconKey = TaskIconKey.ENGLISH,
            stardustReward = 25,
            activeDays = weekendDays,
            sortOrder = 4,
        ),
        PresetTaskSpec(
            docId = "preset_math_book",
            title = "Math Exercise Book",
            badgeName = "Number Navigator",
            careType = CareType.VITAMINS,
            iconKey = TaskIconKey.MATH,
            stardustReward = 25,
            activeDays = weekendDays,
            sortOrder = 5,
        ),
    )
}

data class BadgeProgress(
    val badgeName: String,
    val taskTitle: String,
    val iconKey: TaskIconKey,
    val careType: CareType,
    val timesEarned: Int,
    val totalStardust: Int,
)

data class DayStreakInfo(
    val dayOfWeek: Int, // 1 = Mon .. 7 = Sun
    val shortLetter: String,
    val dayName: String,
    val dateKey: String,
    val isToday: Boolean,
    val completedCount: Int,
    val scheduledCount: Int,
) {
    val hasProgress: Boolean get() = completedCount > 0
    val isFullyComplete: Boolean get() = scheduledCount > 0 && completedCount >= scheduledCount
}
