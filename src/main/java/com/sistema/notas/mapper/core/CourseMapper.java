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
import com.sistema.notas.dto.core.course.CourseSimpleResponseDTO;
import com.sistema.notas.dto.core.studyPlanSubject.StudyPlanSubjectSimpleResponseDTO;
import com.sistema.notas.entity.catalogues.CourseType;
import com.sistema.notas.entity.catalogues.Subject;
import com.sistema.notas.entity.core.Course;
import com.sistema.notas.entity.core.StudyPlanSubject;
import com.sistema.notas.entity.core.AcademicCycle;
import com.sistema.notas.entity.core.Teacher;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    // DE ENTIDAD A RESPONSE
    // asiganmos los nombres de las entidades a las variables del response
    @Mapping(source = "academicCycle.fullName", target = "academicCycleName")
    @Mapping(source = "subject.name", target = "subjectName")
    @Mapping(source = "teacher.fullName", target = "teacherName")
    @Mapping(source = "parentCourse.name", target = "parentName")
    @Mapping(source = "studyPlanSubject.name", target = "studyPlanSubjectName")
    @Mapping(source = "courseType.name", target = "courseTypeName")
    @Mapping(source = "effectiveStartDate", target = "startDate")
    @Mapping(source = "effectiveEndDate", target = "endDate")
    CourseResponseDTO toResponseDTO(Course entity);

    // DE REQUEST A ENTITY
    // aca vaciamos las entidades para que vayan vacios
    @Mapping(target = "subject", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "academicCycle", ignore = true)
    @Mapping(target = "parentCourse", ignore = true)
    @Mapping(target = "studyPlanSubject", ignore = true)
    @Mapping(target = "courseType", ignore = true)
    Course toEntity(CourseRequestDTO requestDTO);

    // DE ENTITY A REQUEST DE EDICION
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "academicCycle.id", target = "academicCycleId")
    @Mapping(source = "teacher.id", target = "teacherId")
    @Mapping(source = "parentCourse.id", target = "parentId")
    @Mapping(source = "studyPlanSubject.id", target = "studyPlanSubjectId")
    @Mapping(source = "courseType.id", target = "courseTypeId")
    CourseEditResponseDTO toEditResponseDTO(Course entity);

    // DE REQUEST A ENTITY
    @Mapping(target = "subject", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "academicCycle", ignore = true)
    @Mapping(target = "parentCourse", ignore = true)
    @Mapping(target = "studyPlanSubject", ignore = true)
    @Mapping(target = "courseType", ignore = true)
    Course updateEntityFromDTO(CourseRequestDTO requestDTO, @MappingTarget Course course);

    @Mapping(source = "entity.id", target = "id")
    @Mapping(source = "entity.name", target = "name")
    @Mapping(source = "entity.code", target = "code")
    @Mapping(source = "entity.label", target = "label")
    @Mapping(source = "entity.recoveryPercentage", target = "recoveryPercentage")
    @Mapping(source = "entity.evaluationMode", target = "evaluationMode")
    @Mapping(source = "entity.ability", target = "ability")
    @Mapping(source = "entity.status", target = "status")
    @Mapping(source = "entity.valorityUnity", target = "valorityUnity")
    @Mapping(source = "entity.year", target = "year")
    @Mapping(source = "entity.effectiveStartDate", target = "startDate")
    @Mapping(source = "entity.effectiveEndDate", target = "endDate")
    @Mapping(source = "entity.subject", target = "subject")
    @Mapping(source = "entity.teacher", target = "teacher")
    @Mapping(source = "entity.academicCycle", target = "academicCycle")
    @Mapping(source = "entity.courseType", target = "courseType")
    @Mapping(source = "entity.parentCourse", target = "parentCourse")
    @Mapping(source = "entity.studyPlanSubject", target = "studyPlanSubject")
    @Mapping(source = "totalStudents", target = "totalStudents")
    @Mapping(source = "availableSlots", target = "availableSlots")
    @Mapping(source = "evaluatedPercentage", target = "evaluatedPercentage")
    CourseFullResponseDTO toFullResponseDTO(
            Course entity,
            Integer totalStudents,
            Integer availableSlots,
            Double evaluatedPercentage);

    default CatalogueSimpleResponseDTO mapSubjectToSimpleDTO(Subject subject) {
        if (subject == null)
            return null;
        return new CatalogueSimpleResponseDTO(subject.getId(), subject.getName());
    }

    default CatalogueSimpleResponseDTO mapCourseTypeToSimpleDTO(CourseType courseType) {
        if (courseType == null)
            return null;
        return new CatalogueSimpleResponseDTO(courseType.getId(), courseType.getName());
    }

    default CourseSimpleResponseDTO mapParentCourseToSimpleDTO(Course parent) {
        if (parent == null)
            return null;
        AcademicCycle cycle = parent.getAcademicCycle();
        return new CourseSimpleResponseDTO(
                parent.getId(),
                parent.getName(),
                cycle != null ? cycle.getId() : null,
                parent.getCode(),
                parent.getStatus(),
                parent.getTotalStudents(),
                parent.getYear());
    }

    default StudyPlanSubjectSimpleResponseDTO mapStudyPlanSubjectToSimpleDTO(StudyPlanSubject planSubject) {
        if (planSubject == null)
            return null;
        return new StudyPlanSubjectSimpleResponseDTO(
                planSubject.getId(),
                planSubject.getSortOrder(),
                planSubject.getSubject() != null ? planSubject.getSubject().getId() : null,
                planSubject.getSubject() != null ? planSubject.getSubject().getName() : null,
                planSubject.getDegree() != null ? planSubject.getDegree().getId() : null,
                planSubject.getDegree() != null ? planSubject.getDegree().getName() : null);
    }

    default TeacherSimpleResponseDTO mapTeacherToSimpleDTO(Teacher teacher) {
        if (teacher == null)
            return null;
        return new TeacherSimpleResponseDTO(teacher.getId(), teacher.getPerson().getId(), teacher.getfullName(),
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
                academicCycle.getSection() != null ? academicCycle.getSection().getName() : null,
                academicCycle.getDegree() != null ? academicCycle.getDegree().getName() : null,
                academicCycle.getTutor() != null ? academicCycle.getTutor().getfullName() : null);
    }

}
