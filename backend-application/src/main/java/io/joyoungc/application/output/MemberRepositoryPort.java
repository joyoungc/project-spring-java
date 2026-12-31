package io.joyoungc.application.output;

import io.joyoungc.domain.model.member.Grade;
import io.joyoungc.domain.model.member.Member;

import java.util.List;

/**
 * Persistence Port
 */
public interface MemberRepositoryPort {

    Member findById(Long memberId);

    Long save(Member member);

    /**
     * 회원 목록을 조회한다. 각 회원의 주문은 포함하지 않는다.
     */
    List<Member> findMembers(Grade grade);
}
