package com.stazhio.repository;

import com.stazhio.entity.Internship;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InternshipRepository extends JpaRepository<Internship, Long> {

    // Получение стажировки вместе с этапами отбора
    @EntityGraph(attributePaths = "selectionStages")
    Optional<Internship> findWithSelectionStagesById(Long id);

    // Фильтрация стажировок по компании, направлению и статусу отбора
    @Query("""
            SELECT i
            FROM Internship i
            WHERE (:companyId IS NULL OR i.company.id = :companyId)
              AND (:direction = '' OR LOWER(i.direction) LIKE LOWER(CONCAT('%', :direction, '%')))
              AND (:selectionStatus = '' OR LOWER(i.selectionStatus) = LOWER(:selectionStatus))
            ORDER BY i.deadline
            """)
    List<Internship> findByFilters(
            @Param("companyId") Long companyId,
            @Param("direction") String direction,
            @Param("selectionStatus") String selectionStatus
    );
}
