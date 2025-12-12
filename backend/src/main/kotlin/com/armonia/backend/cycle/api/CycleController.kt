package com.armonia.backend.cycle.api

import com.armonia.backend.cycle.api.dto.*
import com.armonia.backend.cycle.model.UserCyclePrefsDocument
import com.armonia.backend.cycle.repo.UserCyclePrefsRepository
import com.armonia.backend.cycle.service.CycleService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import jakarta.validation.Valid

@RestController
@RequestMapping("/api")
@Validated
@Tag(name = "Cycles", description = "Endpoints para gestión de ciclos menstruales")
class CycleController(
    private val service: CycleService,
    private val prefsRepo: UserCyclePrefsRepository
) {
    @GetMapping("/cycles")
    @Operation(summary = "Listar todos los ciclos registrados", description = "Retorna una lista de todas las fechas de inicio de período registradas, ordenadas de forma descendente")
    @ApiResponse(responseCode = "200", description = "Lista de ciclos", content = [Content(mediaType = "application/json", schema = Schema(implementation = Array<CycleStartDto>::class))])
    fun listCycles(): List<CycleStartDto> = service.listStarts().map { CycleStartDto(it) }

    @PostMapping("/cycles")
    @Operation(summary = "Registrar nuevo período", description = "Crea un nuevo registro de inicio de período y recalcula promedios")
    @ApiResponse(responseCode = "201", description = "Período registrado exitosamente")
    @ApiResponse(responseCode = "400", description = "Fecha inválida")
    fun register(@RequestBody @Valid req: PeriodStartRequest): ResponseEntity<Unit> {
        service.registerNewPeriod(req.date)
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    @GetMapping("/cycles/next-period")
    @Operation(summary = "Predecir próximo período", description = "Predice la fecha del próximo inicio de período basado en el histórico y parámetros configurados")
    @ApiResponse(responseCode = "200", description = "Fecha predicha", content = [Content(mediaType = "application/json", schema = Schema(implementation = CyclePredictionResponse::class))])
    @ApiResponse(responseCode = "204", description = "Sin datos suficientes para predecir")
    fun nextPeriod(): ResponseEntity<CyclePredictionResponse> = service.nextPeriod()?.let { ResponseEntity.ok(CyclePredictionResponse(it)) } ?: ResponseEntity.noContent().build()

    @GetMapping("/cycles/ovulation")
    @Operation(summary = "Calcular día de ovulación", description = "Retorna el día predicho de ovulación basado en parámetros del ciclo")
    @ApiResponse(responseCode = "200", description = "Fecha de ovulación", content = [Content(mediaType = "application/json", schema = Schema(implementation = CyclePredictionResponse::class))])
    @ApiResponse(responseCode = "204", description = "Sin datos suficientes")
    fun ovulation(): ResponseEntity<CyclePredictionResponse> = service.ovulationDay()?.let { ResponseEntity.ok(CyclePredictionResponse(it)) } ?: ResponseEntity.noContent().build()

    @GetMapping("/cycles/fertile-window")
    @Operation(summary = "Obtener ventana fértil", description = "Retorna el rango de días fértiles (start, peak, end)")
    @ApiResponse(responseCode = "200", description = "Ventana fértil", content = [Content(mediaType = "application/json", schema = Schema(implementation = FertileWindowResponse::class))])
    @ApiResponse(responseCode = "204", description = "Sin datos suficientes")
    fun fertileWindow(): ResponseEntity<FertileWindowResponse> = service.fertileWindow()?.let { ResponseEntity.ok(it.toResponse()) } ?: ResponseEntity.noContent().build()

    @GetMapping("/cycles/day-of-cycle")
    @Operation(summary = "Obtener día del ciclo", description = "Retorna en qué día del ciclo se encuentra una fecha específica")
    @ApiResponse(responseCode = "200", description = "Día del ciclo")
    @ApiResponse(responseCode = "400", description = "Fecha inválida")
    fun dayOfCycle(
        @RequestParam("date") @Parameter(description = "Fecha en formato YYYY-MM-DD", example = "2025-12-07") date: String
    ): ResponseEntity<DayOfCycleResponse> =
        service.dayOfCycle(LocalDate.parse(date))?.let { ResponseEntity.ok(DayOfCycleResponse(it)) } ?: ResponseEntity.noContent().build()

    @GetMapping("/prefs")
    @Operation(summary = "Obtener preferencias del ciclo", description = "Retorna las preferencias guardadas del usuario (duración promedio, fase lútea, etc.)")
    @ApiResponse(responseCode = "200", description = "Preferencias", content = [Content(mediaType = "application/json", schema = Schema(implementation = UserPrefsResponse::class))])
    @ApiResponse(responseCode = "204", description = "Sin preferencias configuradas")
    fun getPrefs(): ResponseEntity<UserPrefsResponse> = service.getPrefs()?.let { ResponseEntity.ok(it.toResponse()) } ?: ResponseEntity.noContent().build()

    @PutMapping("/prefs")
    @Operation(summary = "Actualizar preferencias del ciclo", description = "Actualiza parámetros del ciclo (duración, fase lútea, menstruación, observaciones de ovulación)")
    @ApiResponse(responseCode = "200", description = "Preferencias actualizadas")
    @ApiResponse(responseCode = "400", description = "Valores fuera de rango")
    fun updatePrefs(@RequestBody req: UpdatePrefsRequest): UserPrefsResponse {
        val existing = service.getPrefs() ?: UserCyclePrefsDocument()
        val updated = existing.copy(
            lastPeriodStart = req.lastPeriodStart ?: existing.lastPeriodStart,
            avgCycleLength = req.avgCycleLength ?: existing.avgCycleLength,
            lutealLength = req.lutealLength ?: existing.lutealLength,
            mensesLength = req.mensesLength ?: existing.mensesLength
        )
        prefsRepo.save(updated)
        return updated.toResponse()
    }

    @PostMapping("/ovulation-observed")
    @Operation(summary = "Registrar ovulación observada", description = "Registra evidencia de ovulación (test OPK positivo o alza de temperatura basal)")
    @ApiResponse(responseCode = "204", description = "Ovulación registrada")
    fun setObserved(@RequestBody req: OvulationObservationRequest): ResponseEntity<Unit> {
        service.setObservedOvulation(req.opkDate, req.bbtRiseDate)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/cycles/{date}")
    @Operation(summary = "Actualizar fecha de período", description = "Cambia la fecha de un período registrado y recalcula promedios")
    @ApiResponse(responseCode = "200", description = "Período actualizado", content = [Content(mediaType = "application/json", schema = Schema(implementation = CycleUpdateResponse::class))])
    @ApiResponse(responseCode = "404", description = "Período no encontrado")
    @ApiResponse(responseCode = "400", description = "Fecha destino ya existe")
    fun updateCycle(
        @PathVariable("date") @Parameter(description = "Fecha actual en formato YYYY-MM-DD", example = "2025-11-01") date: String,
        @RequestBody @Valid req: UpdateCycleRequest
    ): ResponseEntity<CycleUpdateResponse> {
        val oldDate = LocalDate.parse(date)
        val (oldD, newD) = service.updatePeriod(oldDate, req.newDate)
        return ResponseEntity.ok(CycleUpdateResponse(oldD, newD))
    }

    @DeleteMapping("/cycles/{date}")
    @Operation(summary = "Eliminar período", description = "Elimina un período registrado y recalcula promedios")
    @ApiResponse(responseCode = "204", description = "Período eliminado")
    @ApiResponse(responseCode = "404", description = "Período no encontrado")
    fun deleteCycle(
        @PathVariable("date") @Parameter(description = "Fecha en formato YYYY-MM-DD", example = "2025-11-01") date: String
    ): ResponseEntity<Unit> {
        val d = LocalDate.parse(date)
        service.deletePeriod(d)
        return ResponseEntity.noContent().build()
    }
}
