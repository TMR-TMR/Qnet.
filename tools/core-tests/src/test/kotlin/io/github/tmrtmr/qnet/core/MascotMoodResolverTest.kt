package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class MascotMoodResolverTest {
    @Test
    fun `maps search and generation progress to expressive moods`() {
        assertEquals(MascotMood.SEARCHING, MascotMoodResolver.resolve(true, true, false, "Ищу в интернете", null))
        assertEquals(MascotMood.SPEAKING, MascotMoodResolver.resolve(true, true, false, "Генерирую ответ", null))
    }

    @Test
    fun `maps image music and video requests to distinct moods`() {
        assertEquals(MascotMood.IMAGE, MascotMoodResolver.resolve(true, true, false, "Проверяю генератор изображения", null))
        assertEquals(MascotMood.MUSIC, MascotMoodResolver.resolve(true, true, false, "Проверяю генератор музыки", null))
        assertEquals(MascotMood.VIDEO, MascotMoodResolver.resolve(true, true, false, "Проверяю видеогенератор", null))
        assertNotEquals(MascotMood.IMAGE, MascotMoodResolver.resolve(true, true, false, "Проверяю видеогенератор", null))
    }

    @Test
    fun `maps explicit answer openings to agreement and disagreement`() {
        assertEquals(MascotMood.AGREE, MascotMoodResolver.resolve(true, false, false, null, "Да, это верно."))
        assertEquals(MascotMood.DISAGREE, MascotMoodResolver.resolve(true, false, false, null, "Нет, здесь есть ошибка."))
        assertEquals(MascotMood.WAITING, MascotMoodResolver.resolve(true, false, false, null, "Проверю это."))
    }

    @Test
    fun `busy and runtime error states take priority over previous reply text`() {
        assertEquals(MascotMood.ERROR, MascotMoodResolver.resolve(false, false, false, null, "Да, конечно."))
        assertEquals(MascotMood.THINKING, MascotMoodResolver.resolve(false, false, false, "Загружаю локальный runtime…", null))
        assertEquals(MascotMood.THINKING, MascotMoodResolver.resolve(true, true, false, null, "Нет, это неверно."))
    }

    @Test
    fun `media states have recognizable mascot cues`() {
        assertEquals("✎", MascotMoodResolver.cue(MascotMood.IMAGE))
        assertEquals("♫", MascotMoodResolver.cue(MascotMood.MUSIC))
        assertEquals("●", MascotMoodResolver.cue(MascotMood.VIDEO))
    }
}
