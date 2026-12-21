package com.sistema.notas.service.core;

import com.sistema.notas.dto.core.academicCycle.GenerateStructureRequestDTO;
import com.sistema.notas.dto.core.academicCycle.GenerateStructureResponseDTO;

public interface AcademicStructureService {

    // Crea los cursos del ciclo (uno por materia del plan de estudios para su grado) y los periodos de cada curso
    GenerateStructureResponseDTO generateForCycle(Integer academicCycleId, GenerateStructureRequestDTO request);
}
