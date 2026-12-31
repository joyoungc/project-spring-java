package io.joyoungc.api.member.response;

import io.joyoungc.domain.model.member.Grade;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MemberResponse {
    private Long id;
    private String name;
    private Grade grade;
    private String createdBy;

    private LocalDateTime createdAt;

    private String modifiedBy;

    private LocalDateTime modifiedAt;
}
