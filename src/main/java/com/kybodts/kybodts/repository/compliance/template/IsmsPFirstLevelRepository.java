package com.kybodts.kybodts.repository.compliance.template;

import com.kybodts.kybodts.entity.compliance.IsmsPFirstLevel;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IsmsPFirstLevelRepository extends JpaRepository<IsmsPFirstLevel, Integer> {

    @Query("""
            SELECT DISTINCT f FROM IsmsPFirstLevel f
            LEFT JOIN FETCH f.ismsPSecondLevels s
            LEFT JOIN FETCH s.ismsPThirdLevels t
            LEFT JOIN FETCH t.ismsPFourthLevels fo
            WHERE f.id = :firstDepthId
            """)
    Optional<IsmsPFirstLevel> findByIdWithTree(@Param("firstDepthId") Integer firstDepthId);

}
