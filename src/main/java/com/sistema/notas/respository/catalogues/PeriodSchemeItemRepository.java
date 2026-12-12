package com.sistema.notas.respository.catalogues;

import com.sistema.notas.entity.catalogues.PeriodSchemeItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PeriodSchemeItemRepository extends JpaRepository<PeriodSchemeItem, Integer>, JpaSpecificationExecutor<PeriodSchemeItem> {

    boolean existsByPeriodSchemeIdAndNameIgnoreCase(Integer periodSchemeId, String name);

    boolean existsByPeriodSchemeIdAndNameIgnoreCaseAndIdNot(Integer periodSchemeId, String name, Integer id);

    boolean existsByPeriodSchemeIdAndSortOrder(Integer periodSchemeId, Integer sortOrder);

    boolean existsByPeriodSchemeIdAndSortOrderAndIdNot(Integer periodSchemeId, Integer sortOrder, Integer id);

    List<PeriodSchemeItem> findByPeriodSchemeIdOrderBySortOrderAsc(Integer periodSchemeId);

    List<PeriodSchemeItem> findAllByOrderByPeriodSchemeIdAscSortOrderAsc();

    // Peso ya asignado entre los items de un esquema (los items de un esquema suman como maximo 100%)
    @Query("SELECT COALESCE(SUM(i.weight), 0.0) FROM PeriodSchemeItem i " +
            "WHERE i.periodScheme.id = :periodSchemeId " +
            "AND (:excludeItemId IS NULL OR i.id != :excludeItemId)")
    Double getAccumulatedWeight(
            @Param("periodSchemeId") Integer periodSchemeId,
            @Param("excludeItemId") Integer excludeItemId);

    // Borrado logico de todos los items de un esquema (se usa al eliminar el esquema)
    @Modifying
    @Query("UPDATE PeriodSchemeItem i SET i.active = false WHERE i.periodScheme.id = :periodSchemeId")
    void softDeleteByPeriodSchemeId(@Param("periodSchemeId") Integer periodSchemeId);
}
