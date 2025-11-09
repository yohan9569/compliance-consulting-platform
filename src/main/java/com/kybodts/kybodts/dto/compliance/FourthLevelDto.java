package com.kybodts.kybodts.dto.compliance;

import com.kybodts.kybodts.entity.compliance.ComplianceResponseAnswer;
import com.kybodts.kybodts.entity.compliance.IsmsPFourthLevel;
import com.kybodts.kybodts.entity.compliance.Iso27001FourthLevel;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FourthLevelDto {

    Integer questionId;
    String questionText;
    Long responseId;
    ComplianceResponseAnswer answer; //"Y", "N", "P", "N/A", "UNSELECTED"
    List<AttachmentDto> attachments;

    public static FourthLevelDto from(Iso27001FourthLevel fourth) {
        return new FourthLevelDto(
                fourth.getId(),
                fourth.getContent(),
                null,         // responseId
                null,         // answer
                List.of()     // attachments
        );
    }

    public static FourthLevelDto from(IsmsPFourthLevel fourth) {
        return new FourthLevelDto(
                fourth.getId(),
                fourth.getContent(),
                null,  // responseId
                null,  // answer
                List.of() // attachments
        );
    }

    public void changeResponseId(Long responseId) {
        this.responseId = responseId;
    }

    public void changeAnswer(ComplianceResponseAnswer answer) {
        this.answer = answer;
    }

    public void changeAttachments(List<AttachmentDto> attachments) {
        this.attachments = attachments;
    }
}
