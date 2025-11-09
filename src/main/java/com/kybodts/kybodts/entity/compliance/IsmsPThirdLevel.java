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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.envers.AuditMappedBy;
import org.hibernate.envers.Audited;

@Getter
@Entity
@Audited
@Immutable
@Table(name = "ISMS_P_3depth")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IsmsPThirdLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 10)
    private String number;

    @Column(nullable = false, length = 50)
    private String content;

    @Column(nullable = false, length = 500)
    private String details;

    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "second_level_id", nullable = false)
    private IsmsPSecondLevel ismsPSecondLevel;

    @OrderBy("id ASC")
    @AuditMappedBy(mappedBy = "ismsPThirdLevel")
    @OneToMany(mappedBy = "ismsPThirdLevel", fetch = FetchType.LAZY)
    private Set<IsmsPFourthLevel> ismsPFourthLevels = new HashSet<>();
}
