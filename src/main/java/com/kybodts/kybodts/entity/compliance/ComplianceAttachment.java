package com.kybodts.kybodts.entity.compliance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kybodts.kybodts.common.utils.BaseTimeEntity;
import com.kybodts.kybodts.dto.complianceAttachment.AttachmentMetaDataDto;
import com.kybodts.kybodts.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Where;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;

@Getter
@Entity
@Audited
@Where(clause = "is_deleted = false")
@Table(name = "compliance_attachment", indexes = {@Index(name = "idx_response_id", columnList = "response_id")})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ComplianceAttachment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_path", length = 300)
    private String filePath;

    @Column(name = "file_type", length = 10)
    private String fileType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;


    @Column(name = "response_id")
    private Long responseId;


    @JsonIgnore // 무한 순환 방지
    @ManyToOne(fetch = FetchType.EAGER)
    @NotAudited
    @JoinColumn(name = "response_id", nullable = false, insertable = false, updatable = false)
    private ComplianceResponse complianceResponse; // 응답아이디


    @Column(name = "user_id")
    private Long userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @JoinColumn(name = "user_id", nullable = false, insertable = false, updatable = false)
    private User user; // 유저 아이디

    private ComplianceAttachment(String fileName, String filePath, String fileType, Long fileSize, Long responseId,
            Long userId) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.responseId = responseId;
        this.userId = userId;

    }

    public static ComplianceAttachment create(AttachmentMetaDataDto fileCreationDto) {
        return new ComplianceAttachment(fileCreationDto.getOriginalName(),
                String.valueOf(fileCreationDto.getFilePath()),
                fileCreationDto.getFileType(), fileCreationDto.getFileSize(), fileCreationDto.getResponseId(),
                fileCreationDto.getUserId());
    }

    public void changeIsDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
}
