package io.joyoungc.infrastructure.persistence.shop.repository;

import io.joyoungc.domain.model.member.Grade;
import io.joyoungc.infrastructure.persistence.shop.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/***
 * Created by Aiden Jeong on 2021.12.13
 */
public interface MemberJpaRepository extends JpaRepository<MemberEntity, Long> {

    List<MemberEntity> findByGrade(Grade grade);

    /**
     * 등급을 지정하지 않으면 전체 회원을 조회한다.
     */
    default List<MemberEntity> findMembers(Grade grade) {
        return grade == null ? findAll() : findByGrade(grade);
    }
}
