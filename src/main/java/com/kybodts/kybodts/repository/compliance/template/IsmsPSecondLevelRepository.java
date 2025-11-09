package com.kybodts.kybodts.repository.compliance.template;

import com.kybodts.kybodts.entity.compliance.IsmsPSecondLevel;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IsmsPSecondLevelRepository extends JpaRepository<IsmsPSecondLevel, Integer> {

    @Query("SELECT ismsPsl.id FROM IsmsPSecondLevel ismsPsl WHERE ismsPsl.ismsPFirstLevel.id = :areaId")
    List<Integer> findByAreaId(@Param("areaId") Integer areaId);
}
