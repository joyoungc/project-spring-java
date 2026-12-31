package io.joyoungc.infrastructure.persistence.admin.entity;

import io.joyoungc.domain.model.admin.AdminUser;
import io.joyoungc.infrastructure.persistence.BaseJpaRepositoryTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class AdminUserEntityTest extends BaseJpaRepositoryTest {

    @Autowired
    EntityManager entityManager;

    @Test
    void reads_admin_user_from_common_data() {
        AdminUserEntity adminUser = entityManager
                .createQuery("select a from AdminUserEntity a where a.name = 'test01'", AdminUserEntity.class)
                .getSingleResult();

        assertThat(adminUser.getEmail()).isEqualTo("test01@test.com");
        assertThat(adminUser.getStatus()).isEqualTo(AdminUser.Status.ACTIVE);
    }

    @Test
    void stores_status_as_name() {
        AdminUserEntity adminUser = new AdminUserEntity();
        adminUser.setName("관리자");
        adminUser.setStatus(AdminUser.Status.INACTIVE);
        entityManager.persist(adminUser);
        entityManager.flush();

        Object status = entityManager.createNativeQuery("select status from admin_user where name = '관리자'")
                .getSingleResult();
        assertThat(status).isEqualTo("INACTIVE");
    }
}
