package io.joyoungc.infrastructure.persistence.shop;

import io.joyoungc.domain.model.member.Address;
import io.joyoungc.domain.model.member.Grade;
import io.joyoungc.domain.model.member.Member;
import io.joyoungc.domain.model.order.Order;
import io.joyoungc.infrastructure.persistence.BaseJpaRepositoryTest;
import io.joyoungc.infrastructure.persistence.shop.entity.MemberEntity;
import io.joyoungc.infrastructure.persistence.shop.entity.OrderEntity;
import io.joyoungc.infrastructure.persistence.shop.mapper.MemberMapperImpl;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Import({MemberRepositoryPersistenceAdapter.class, MemberMapperImpl.class})
class MemberRepositoryPersistenceAdapterTest extends BaseJpaRepositoryTest {

    @Autowired
    MemberRepositoryPersistenceAdapter memberRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void save_keeps_creator_and_address() {
        Member member = new Member("이름", Grade.VIP);
        member.setCreatedBy("creator");
        member.setAddress(new Address("서울", "세종대로", "04524"));

        Long memberId = memberRepository.save(member);
        flushAndClear();

        Member saved = memberRepository.findById(memberId);
        assertThat(saved.getName()).isEqualTo("이름");
        assertThat(saved.getGrade()).isEqualTo(Grade.VIP);
        assertThat(saved.getCreatedBy()).isEqualTo("creator");
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getAddress()).usingRecursiveComparison()
                .isEqualTo(new Address("서울", "세종대로", "04524"));
    }

    @Test
    void findMembers_runs_single_query_regardless_of_member_count() {
        persistMemberWithOrder("회원1");
        persistMemberWithOrder("회원2");
        persistMemberWithOrder("회원3");
        flushAndClear();

        Statistics statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        try {
            statistics.clear();
            List<Member> members = memberRepository.findMembers(Grade.VIP);

            assertThat(members).extracting(Member::getName).contains("회원1", "회원2", "회원3");
            assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }

    @Test
    void findById_includes_orders() {
        MemberEntity member = persistMemberWithOrder("회원");
        flushAndClear();

        assertThat(memberRepository.findById(member.getId()).getOrders())
                .extracting(Order::getDiscountPrice)
                .containsExactly(1000L);
    }

    private MemberEntity persistMemberWithOrder(String name) {
        MemberEntity member = new MemberEntity(name, Grade.VIP);
        entityManager.persist(member);
        entityManager.persist(new OrderEntity(member, null, 1000L, LocalDateTime.now()));
        return member;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
