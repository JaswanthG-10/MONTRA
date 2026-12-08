package com.montra.app.core.domain.i18n

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MontraI18nTest {

    @Test
    fun `only English Tamil and Hindi are supported with English default`() {
        assertThat(MontraLanguage.entries.map { it.tag }).containsExactly("en", "ta", "hi").inOrder()
        assertThat(MontraLanguage.fromTag(null)).isEqualTo(MontraLanguage.ENGLISH)
        assertThat(MontraLanguage.fromTag("")).isEqualTo(MontraLanguage.ENGLISH)
        assertThat(MontraLanguage.fromTag("es")).isEqualTo(MontraLanguage.ENGLISH)
        assertThat(MontraLanguage.fromTag("fr")).isEqualTo(MontraLanguage.ENGLISH)
        assertThat(MontraLanguage.fromTag("ta")).isEqualTo(MontraLanguage.TAMIL)
        assertThat(MontraLanguage.fromTag("hi")).isEqualTo(MontraLanguage.HINDI)
    }

    @Test
    fun `all 11 journeys and core labels are localized cleanly in Tamil and Hindi`() {
        val journeyIds = listOf(
            "restful_nights", "unrushed_mornings", "deep_focus_reset",
            "nourish_gently", "exhale_and_unwind", "quiet_confidence",
            "screen_sunset", "move_every_day", "clear_desk_mind",
            "mindful_moments", "hydration_vitality"
        )
        listOf(EnglishStrings, TamilStrings, HindiStrings).forEach { s ->
            assertThat(s.journeysTitle).isNotEmpty()
            assertThat(s.settingsTitle).isNotEmpty()
            assertThat(s.tasksTitle).isNotEmpty()
            assertThat(s.statsTitle).isNotEmpty()
            assertThat(s.focusTitle).isNotEmpty()
            assertThat(s.goodMorning).isNotEmpty()
            assertThat(s.goodAfternoon).isNotEmpty()
            assertThat(s.goodEvening).isNotEmpty()
            assertThat(s.goodNight).isNotEmpty()
            assertThat(s.customDurationBtn).isNotEmpty()
            assertThat(s.todaysFocusTitle).isNotEmpty()
            assertThat(s.onboardingDailyGoalsTitle).isNotEmpty()
            assertThat(s.deleteTaskConfirmTitle).isNotEmpty()
            assertThat(s.enterTaskNameHint).isNotEmpty()
            assertThat(s.dueDateLabel).isNotEmpty()
            assertThat(s.prioritySectionLabel).isNotEmpty()
            assertThat(s.recentSoundSessionsTitle).isNotEmpty()
            assertThat(s.soundHistoryEmptyHint).isNotEmpty()
            journeyIds.forEach { id ->
                assertThat(s.challengeInfoById[id]?.title).isNotNull()
                assertThat(s.challengeInfoById[id]?.title).isNotEmpty()
            }
        }
        assertThat(TamilStrings.journeysTitle.any { it in '\u0B80'..'\u0BFF' }).isTrue()
        assertThat(HindiStrings.journeysTitle.any { it in '\u0900'..'\u097F' }).isTrue()
    }
}
