package com.kybodts.kybodts.entity;

import com.kybodts.kybodts.common.utils.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회사 엔티티 (Sanitized)
 * 
 * 본 파일은 포트폴리오용으로 정리되었으며, 컴플라이언스 엔티티와의 관계를 보여주기 위한 최소한의 구조만 포함합니다.
 */
@Getter
@Entity
@Table(name = "company")
@NoArgsConstructor
public class Company extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id")
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(name = "business_number", nullable = false, unique = true)
    private String businessNumber;

    @Column(name = "is_used", nullable = false)
    private Boolean isUsed;
}
