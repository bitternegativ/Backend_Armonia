package com.armonia.backend.cycle

import com.armonia.backend.cycle.model.CycleStartDocument
import com.armonia.backend.cycle.model.UserCyclePrefsDocument
import com.armonia.backend.cycle.repo.CycleStartRepository
import com.armonia.backend.cycle.repo.UserCyclePrefsRepository
import com.armonia.backend.cycle.service.CycleService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.time.LocalDate
import java.util.*

class CycleServiceTests {

    @Test
    fun `updatePeriod should replace existing start with new date and update prefs`() {
        val startRepo = Mockito.mock(CycleStartRepository::class.java)
        val prefsRepo = Mockito.mock(UserCyclePrefsRepository::class.java)

        val oldDate = LocalDate.of(2025, 11, 1)
        val newDate = LocalDate.of(2025, 11, 2)

        Mockito.`when`(startRepo.findById(oldDate)).thenReturn(Optional.of(CycleStartDocument(oldDate)))
        Mockito.`when`(startRepo.existsById(newDate)).thenReturn(false)
        Mockito.`when`(startRepo.findAllByOrderByDateDesc()).thenReturn(listOf(CycleStartDocument(newDate)))
        Mockito.`when`(prefsRepo.findById("singleton")).thenReturn(Optional.of(UserCyclePrefsDocument()))

        val service = CycleService(startRepo, prefsRepo)
        val (oldD, newD) = service.updatePeriod(oldDate, newDate)

        assertEquals(oldDate, oldD)
        assertEquals(newDate, newD)

        Mockito.verify(startRepo).deleteById(oldDate)
        Mockito.verify(startRepo).save(CycleStartDocument(newDate))
        Mockito.verify(prefsRepo).save(Mockito.any(UserCyclePrefsDocument::class.java))
    }

    @Test
    fun `deletePeriod should delete existing start and update prefs`() {
        val startRepo = Mockito.mock(CycleStartRepository::class.java)
        val prefsRepo = Mockito.mock(UserCyclePrefsRepository::class.java)

        val date = LocalDate.of(2025, 10, 1)

        Mockito.`when`(startRepo.existsById(date)).thenReturn(true)
        Mockito.`when`(startRepo.findAllByOrderByDateDesc()).thenReturn(emptyList())
        Mockito.`when`(prefsRepo.findById("singleton")).thenReturn(Optional.of(UserCyclePrefsDocument(lastPeriodStart = date)))

        val service = CycleService(startRepo, prefsRepo)
        service.deletePeriod(date)

        Mockito.verify(startRepo).deleteById(date)
        Mockito.verify(prefsRepo).save(Mockito.any(UserCyclePrefsDocument::class.java))
    }
}
