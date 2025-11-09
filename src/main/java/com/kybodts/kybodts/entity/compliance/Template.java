package com.kybodts.kybodts.entity.compliance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedEntityGraphs;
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
@NamedEntityGraphs({
        @NamedEntityGraph(
                name = "Template.withIso27001",
                attributeNodes = @NamedAttributeNode("iso27001FirstLevels")
        ),
        @NamedEntityGraph(
                name = "Template.withIsmsP",
                attributeNodes = @NamedAttributeNode("ismsPFirstLevels")
        )
})
@Table(name = "template_version")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Template {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // 템플릿 아이디

    @Column(name = "template_name", length = 50)
    private String templateName; // 템플릿 이름

    @Column(name = "revision_date", length = 20)
    private String revisionDate; // 개정일

    @OrderBy("id ASC")
    @AuditMappedBy(mappedBy = "template")
    @OneToMany(mappedBy = "template", fetch = FetchType.LAZY)
    private Set<Iso27001FirstLevel> iso27001FirstLevels = new HashSet<>();

    @OrderBy("id ASC")
    @AuditMappedBy(mappedBy = "template")
    @OneToMany(mappedBy = "template", fetch = FetchType.LAZY)
    private Set<IsmsPFirstLevel> ismsPFirstLevels = new HashSet<>();
}
