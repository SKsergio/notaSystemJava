package com.sistema.notas.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.sistema.notas.exceptions.BadRequestException;

/**
 * Validaciones de rangos de fechas para la jerarquia academica:
 * AcademicCycle (ciclo) -> Course -> Period -> Evaluation.
 * Cada hijo debe quedar dentro del rango de su padre (limites incluidos).
 */
public final class DateRangeValidator {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateRangeValidator() {
    }

    public static void requireValidOrder(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new BadRequestException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }
    }

    /**
     * Verifica que [childStart, childEnd] este dentro de [parentStart, parentEnd].
     * @param childLabel  ej. "el periodo"
     * @param parentLabel ej. "el curso"
     */
    public static void requireWithin(LocalDate childStart, LocalDate childEnd,
                                     LocalDate parentStart, LocalDate parentEnd,
                                     String childLabel, String parentLabel) {
        requireValidOrder(childStart, childEnd);

        if (childStart.isBefore(parentStart) || childEnd.isAfter(parentEnd)) {
            throw new BadRequestException(
                    "Las fechas de " + childLabel + " (" + format(childStart) + " a " + format(childEnd) +
                    ") deben estar dentro del rango de " + parentLabel +
                    " (" + format(parentStart) + " a " + format(parentEnd) + ").");
        }
    }

    /**
     * Validacion inversa: al cambiar el rango de un padre, ningun hijo puede quedar fuera.
     * @param childrenLabel ej. "periodos"
     */
    public static void requireNoChildrenOutside(long outsideCount, String childrenLabel,
                                                LocalDate newStart, LocalDate newEnd) {
        if (outsideCount > 0) {
            throw new BadRequestException(
                    "No se puede cambiar el rango de fechas: hay " + outsideCount + " " + childrenLabel +
                    " fuera del nuevo rango (" + format(newStart) + " a " + format(newEnd) +
                    "). Ajústelos primero.");
        }
    }

    private static String format(LocalDate date) {
        return date.format(FORMAT);
    }
}
