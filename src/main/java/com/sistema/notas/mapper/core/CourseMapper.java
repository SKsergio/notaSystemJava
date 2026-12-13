package com.sistema.notas.mapper.core;

import com.sistema.notas.dto.core.course.CourseEditResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.sistema.notas.dto.catalogues.CatalogueSimpleResponseDTO;
import com.sistema.notas.dto.core.course.CourseFullResponseDTO;
import com.sistema.notas.dto.core.course.CourseRequestDTO;
import com.sistema.notas.dto.core.course.CourseResponseDTO;
import com.sistema.notas.dto.core.academicCycle.AcademicCycleSimpleResponseDTO;
import com.sistema.notas.dto.core.teacher.TeacherSimpleResponseDTO;
import com.sistema.notas.entity.catalogues.Subject;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.Teacher;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface  CourseMapper {

    // DE ENTIDAD A RESPONSE
    // asiganmos los nombres de las entidades a las variables del response
    @Mapping(source = "academicCycle.fullName", target = "academicCycleName")
    @Mapping(source = "subject.name", target = "subjectName")
    @Mapping(source = "teacher.fullName", target = "teacherName")
    @Mapping(source = "academicCycle.year", target = "year")
    @Mapping(source = "effectiveStartDate", target = "startDate")
    @Mapping(source = "effectiveEndDate", target = "endDate")
    CourseResponseDTO toResponseDTO(Course entity);

    // DE REQUEST A ENTITY
    // aca vaciamos las entidades para que vayan vacios
    @Mapping(target = "subject", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "academicCycle", ignore = true)
    Course toEntity(CourseRequestDTO requestDTO);

    //DE ENTITY A REQUEST DE EDICION
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "academicCycle.id", target = "academicCycleId")
    @Mapping(source = "teacher.id", target = "teacherId")
    CourseEditResponseDTO toEditResponseDTO(Course entity);

    // DE REQUEST A ENTITY
    @Mapping(target = "subject", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "academicCycle", ignore = true)
    Course updateEntityFromDTO(CourseRequestDTO requestDTO, @MappingTarget Course course);

    @Mapping(source = "entity.academicCycle.year", target = "year")
    @Mapping(source = "totalStudents", target = "totalStudents")
    @Mapping(source = "entity.effectiveStartDate", target = "startDate")
    @Mapping(source = "entity.effectiveEndDate", target = "endDate")
    CourseFullResponseDTO toFullResponseDTO(Course entity, Integer totalStudents, Integer availableSlots, Double evaluatedPercentage);

    default CatalogueSimpleResponseDTO mapSubjectToSimpleDTO(Subject subject) {
        if (subject == null)
            return null;
        return new CatalogueSimpleResponseDTO(subject.getId(), subject.getName());
    }

    default TeacherSimpleResponseDTO mapTeacherToSimpleDTO(Teacher teacher) {
        if (teacher == null)
            return null;
        return new TeacherSimpleResponseDTO(teacher.getId(), teacher.getfullName(),
                teacher.getEmail(), teacher.getRoutePhoto(), teacher.getAge(), teacher.getDui());
    }

    default AcademicCycleSimpleResponseDTO mapAcademicCycleToSimpleDTO(AcademicCycle academicCycle) {
        if (academicCycle == null)
            return null;
        return new AcademicCycleSimpleResponseDTO(
                academicCycle.getId(),
                academicCycle.getStatus(),
                academicCycle.getFullName(),
                academicCycle.getCode(),
                academicCycle.getSection().getName(), 
                academicCycle.getDegree().getName(),
                academicCycle.getTutor().getfullName()
            );
    }

}
