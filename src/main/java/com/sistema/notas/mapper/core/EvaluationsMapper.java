package com.sistema.notas.mapper.core;

import com.sistema.notas.dto.core.evaluations.EvaluationEditResponse;
import com.sistema.notas.entity.catalogues.Period;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.sistema.notas.dto.catalogues.Period.PeriodSimpleResponseDto;
import com.sistema.notas.dto.core.course.CourseSimpleResponseDTO;
import com.sistema.notas.dto.core.evaluations.EvaluationFullResponseDTO;
import com.sistema.notas.dto.core.evaluations.EvaluationRequestDTO;
import com.sistema.notas.dto.core.evaluations.EvaluationsResponseDTO;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.Evaluation;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EvaluationsMapper {
    //de entidad a response
    @Mapping(source = "period.course.name", target = "courseName")
    EvaluationsResponseDTO toResponseDTO(Evaluation entity);

    //de entidad a editResponse para editar
    @Mapping(source = "period.id", target = "periodId")
    EvaluationEditResponse toEditResponseDTO(Evaluation entity);

    //de request a entidad
    @Mapping(target = "period", ignore = true)
    Evaluation toEntity(EvaluationRequestDTO requestDTO);

    //de request a entidad para edicion
    @Mapping(target = "period", ignore = true)
    Evaluation updateEntityFromDTO(EvaluationRequestDTO requestDTO, @MappingTarget Evaluation evaluation);

    // el curso ya no esta en la evaluacion, se obtiene a traves del periodo
    @Mapping(source = "period.course", target = "course")
    EvaluationFullResponseDTO toFullResponseDTO(Evaluation entity);

    default PeriodSimpleResponseDto mapPeriodToSimpleDTO(Period period) {
        if (period == null)
            return null;
        return new PeriodSimpleResponseDto(period.getId(), period.getName(), period.getStartDate(),
                period.getEndDate(), period.getCourse().getId());
    }

    default CourseSimpleResponseDTO mapCourseToSimpleDTo(Course course) {
        if (course == null)
            return null;
        return new CourseSimpleResponseDTO(
            course.getId(),
            course.getName(),
            course.getAcademicCycle() != null ? course.getAcademicCycle().getId() : null,
            course.getCode(),
            course.getStatus(),
            course.getTotalStudents(),
            course.getYear()
        );
    }
}
