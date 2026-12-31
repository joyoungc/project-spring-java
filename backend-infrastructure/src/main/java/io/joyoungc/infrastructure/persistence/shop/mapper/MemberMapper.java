package io.joyoungc.infrastructure.persistence.shop.mapper;

import io.joyoungc.domain.model.member.Member;
import io.joyoungc.infrastructure.persistence.shop.entity.MemberEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", uses = OrderMapper.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class MemberMapper {

    @Mapping(target = "orders", ignore = true)
    public abstract MemberEntity toMemberEntity(Member member);

    /**
     * 주문을 제외하고 변환한다. 지연 로딩되는 주문을 조회하지 않는다.
     */
    @Mapping(target = "orders", ignore = true)
    public abstract Member toMember(MemberEntity memberEntity);

    public abstract List<Member> toMemberList(List<MemberEntity> memberEntities);

    @Named("toMemberWithOrders")
    public Member toMemberWithOrders(MemberEntity memberEntity) {
        Member member = toMember(memberEntity);
        member.setOrders(OrderMapper.INSTANCE.toOrderList(memberEntity.getOrders()));
        return member;
    }
}
