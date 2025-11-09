package com.kybodts.kybodts.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 클라이언트 엔티티 (Sanitized)
 * 
 * 본 파일은 포트폴리오용으로 정리되었으며, 컴플라이언스 엔티티와의 관계를 보여주기 위한 최소한의 구조만 포함합니다.
 */
@Getter
@Entity
@Table(name = "clients")
@NoArgsConstructor
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_id")
    private Long id;

    @Column(name = "phone_number")
    private String phoneNumber;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}
