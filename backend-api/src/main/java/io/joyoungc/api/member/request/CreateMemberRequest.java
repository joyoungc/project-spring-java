package io.joyoungc.api.member.request;

import io.joyoungc.domain.model.member.Grade;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateMemberRequest {

    @NotBlank(message = "이름은 필수입니다")
    private String name;
    @NotBlank(message = "등록자는 필수입니다")
    private String createdBy;

    private Grade grade = Grade.BASIC;

    public CreateMemberRequest(String name, String createdBy) {
        this.name = name;
        this.createdBy = createdBy;
    }
}
