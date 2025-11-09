package com.kybodts.kybodts.repository;

import com.kybodts.kybodts.entity.Company;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 회사 Repository (Sanitized)
 * 
 * 본 파일은 포트폴리오용으로 정리되었으며, 컴플라이언스 서비스에서 사용하는 최소한의 메서드만 포함합니다.
 * 실제 구현에서는 더 많은 메서드가 포함되어 있습니다.
 */
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findById(Long id);
}

