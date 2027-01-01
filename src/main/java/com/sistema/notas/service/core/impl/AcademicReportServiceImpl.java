package com.sistema.notas.service.core.impl;

import com.sistema.notas.dto.core.grades.CourseAverageDTO;
import com.sistema.notas.dto.core.grades.ReportCardDTO;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.CourseRegistration;
import com.sistema.notas.entity.core.DegreeEnrollment;
import com.sistema.notas.entity.core.EvaluationDetail;
import com.sistema.notas.entity.core.Student;
import com.sistema.notas.entity.enums.EnrollmentStatus;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.ResourceNotFoundException;
import com.sistema.notas.respository.core.CourseRegistrationRepository;
import com.sistema.notas.respository.core.DegreeEnrollmentRepository;
import com.sistema.notas.respository.core.EvaluationDetailRepository;
import com.sistema.notas.respository.core.StudentRepository;
import com.sistema.notas.service.core.AcademicReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AcademicReportServiceImpl implements AcademicReportService {

    private static final double MAX_SCORE = 10.0;
    private static final double PASSING_SCORE = 6.0;
    private static final List<EnrollmentStatus> VALID_STATUSES =
            List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.COMPLETED);

    private final StudentRepository studentRepository;
    private final DegreeEnrollmentRepository degreeEnrollmentRepository;
    private final CourseRegistrationRepository courseRegistrationRepository;
    private final EvaluationDetailRepository evaluationDetailRepository;

    @Override
    @Transactional(readOnly = true)
    public ReportCardDTO generateReportCard(Integer studentId, Integer academicCycleId) {

        // 1. Validar que el alumno exista y esté matriculado en ese grado
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado"));

        // Al cerrar el ciclo la matricula pasa a COMPLETED: la boleta debe seguir disponible
        DegreeEnrollment enrollment = degreeEnrollmentRepository
                .findEnrollment(studentId, academicCycleId, VALID_STATUSES)
                .orElseThrow(() -> new BadRequestException("El estudiante no está matriculado en este grado."));

        // 2. Buscar en qué cursos de este grado está inscrito el alumno.
        // Las reposiciones no son una materia mas: se suman a su curso original
        List<CourseRegistration> courses = courseRegistrationRepository
                .findCoursesByStudentAndGrade(studentId, academicCycleId, VALID_STATUSES).stream()
                .filter(registration -> !Boolean.TRUE.equals(
                        registration.getCourse().getCourseType().getIsReinforcement()))
                .toList();

        Map<Integer, Double> recoveryByCourse = recoveryPointsByCourse(studentId, courses);

        List<CourseAverageDTO> courseAverages = new ArrayList<>();
        double totalScoreSum = 0.0;

        // 3. Calcular la nota por cada curso
        for (CourseRegistration registration : courses) {
            Integer courseId = registration.getCourse().getId();
            CourseScore original = calculateScore(studentId, courseId);

            double recovery = round(recoveryByCourse.getOrDefault(courseId, 0.0));
            double finalScore = round(Math.min(MAX_SCORE, original.score() + recovery));

            courseAverages.add(new CourseAverageDTO(
                    courseId,
                    registration.getCourse().getName(),
                    original.score(),
                    recovery,
                    finalScore,
                    original.evaluatedPercentage(),
                    finalScore >= PASSING_SCORE ? "APROBADO" : "REPROBADO"
            ));

            totalScoreSum += finalScore;
        }

        // 4. Calcular el promedio global de todas las materias
        double globalAverage = courses.isEmpty() ? 0.0 : (totalScoreSum / courses.size());
        globalAverage = Math.round(globalAverage * 100.0) / 100.0;

        // 5. Retornar la boleta armada
        return new ReportCardDTO(
                student.getId(),
                student.getfullName(),
                enrollment.getAcademicCycle().getFullName(),
                globalAverage,
                courseAverages
        );
    }

    // Puntos que aportan las reposiciones a cada curso original: nota de la reposicion * su porcentaje
    private Map<Integer, Double> recoveryPointsByCourse(Integer studentId, List<CourseRegistration> courses) {
        if (courses.isEmpty()) {
            return Map.of();
        }

        List<Integer> courseIds = courses.stream().map(registration -> registration.getCourse().getId()).toList();
        Map<Integer, Double> points = new HashMap<>();
        for (CourseRegistration registration : courseRegistrationRepository
                .findRecoveriesByStudentAndParentCourses(studentId, courseIds, VALID_STATUSES)) {
            Course recovery = registration.getCourse();
            if (recovery.getRecoveryPercentage() == null) {
                continue;
            }
            double contribution = calculateScore(studentId, recovery.getId()).score()
                    * recovery.getRecoveryPercentage() / 100.0;
            points.merge(recovery.getParentCourse().getId(), contribution, Double::sum);
        }
        return points;
    }

    private CourseScore calculateScore(Integer studentId, Integer courseId) {
        double score = 0.0;
        double evaluatedPercentage = 0.0;

        for (EvaluationDetail detail : evaluationDetailRepository.findByStudentIdAndCourseId(studentId, courseId)) {
            // % de la evaluacion dentro de su periodo, ponderado por el peso del periodo en el curso
            // ej: evaluacion 50% de un periodo con peso 30 => aporta 15% al curso
            double periodWeight = detail.getEvaluation().getPeriod().getWeight();
            double effectivePercentage = detail.getEvaluation().getPercentage() * periodWeight / 100.0;

            score += (detail.getGrade() * effectivePercentage) / 100.0;
            evaluatedPercentage += effectivePercentage;
        }
        return new CourseScore(round(score), round(evaluatedPercentage));
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private record CourseScore(double score, double evaluatedPercentage) {
    }
}
