package com.kybodts.kybodts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 역할 엔티티 (Sanitized)
 * 
 * 본 파일은 포트폴리오용으로 정리되었으며, 컴플라이언스 엔티티와의 관계를 보여주기 위한 최소한의 구조만 포함합니다.
 */
@Entity
@Getter
@Table(name = "role")
@NoArgsConstructor
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private int id;

    @Column(nullable = false, unique = true)
    private String role;

    @Column(nullable = false, unique = true)
    private String value;
}
