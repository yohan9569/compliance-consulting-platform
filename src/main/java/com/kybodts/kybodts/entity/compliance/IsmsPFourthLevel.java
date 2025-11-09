package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.envers.Audited;

@Getter
@Entity
@Audited
@Immutable
@Table(name = "ISMS_P_4depth")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IsmsPFourthLevel {

    @Id
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "content", length = 500)
    private String content;

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "third_level_id", nullable = false)
    private IsmsPThirdLevel ismsPThirdLevel;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "response_node_registry_id", nullable = false)
    private ResponseNodeRegistry responseNodeRegistry;
}
