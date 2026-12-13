package com.sistema.notas.utils;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.sistema.notas.entity.catalogues.Period;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.respository.catalogues.PeriodRespository;
import com.sistema.notas.respository.core.CoursesRespository;
import com.sistema.notas.respository.core.EvaluationsRepository;

import lombok.RequiredArgsConstructor;

/**
 * Reglas para poder CERRAR un periodo, curso o ciclo.
 * El promedio final se calcula como nota * (% evaluacion) * (peso periodo), asi que si los porcentajes
 * no suman 100 el alumno queda evaluado sobre menos del 100% y su nota sale artificialmente baja.
 * - Las evaluaciones de un periodo deben sumar 100%.
 * - Los periodos de un curso deben sumar 100% de peso.
 */
@Component
@RequiredArgsConstructor
public class AcademicClosureValidator {

    private static final double TOTAL = 100.0;
    private static final double TOLERANCE = 0.01;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final PeriodRespository periodRespository;
    private final EvaluationsRepository evaluationsRepository;
    private final CoursesRespository coursesRespository;

    public void requirePeriodReadyToClose(Period period) {
        String error = periodError(period);
        if (error != null) {
            throw new BadRequestException("No se puede cerrar el periodo: " + error);
        }
    }

    public void requireCourseReadyToClose(Integer courseId) {
        List<String> errors = courseErrors(courseId);
        if (!errors.isEmpty()) {
            throw new BadRequestException("No se puede cerrar el curso: " + String.join(" ", errors));
        }
    }

    public void requireAcademicCycleReadyToClose(Integer academicCycleId) {
        List<String> errors = new ArrayList<>();
        for (Course course : coursesRespository.findByAcademicCycleId(academicCycleId)) {
            List<String> courseErrors = courseErrors(course.getId());
            if (!courseErrors.isEmpty()) {
                errors.add("[" + course.getName() + "] " + String.join(" ", courseErrors));
            }
        }
        if (!errors.isEmpty()) {
            throw new BadRequestException("No se puede cerrar el ciclo, hay cursos incompletos: " + String.join(" ", errors));
        }
    }

    private List<String> courseErrors(Integer courseId) {
        List<String> errors = new ArrayList<>();
        List<Period> periods = periodRespository.findByCourseId(courseId);

        if (periods.isEmpty()) {
            errors.add("El curso no tiene periodos.");
            return errors;
        }

        double weight = periodRespository.getAccumulatedWeight(courseId, null);
        if (!isComplete(weight)) {
            errors.add("Los pesos de los periodos suman " + weight + "% y deben sumar 100%.");
        }

        for (Period period : periods) {
            String error = periodError(period);
            if (error != null) {
                errors.add(error);
            }
        }
        return errors;
    }

    private String periodError(Period period) {
        double percentage = evaluationsRepository.getAccumulatedPercentage(period.getId(), null);
        if (isComplete(percentage)) {
            return null;
        }
        return "Las evaluaciones del periodo " + period.getStartDate().format(FORMAT) + " a "
                + period.getEndDate().format(FORMAT) + " suman " + percentage + "% y deben sumar 100%.";
    }

    private boolean isComplete(double value) {
        return Math.abs(value - TOTAL) <= TOLERANCE;
    }
}
