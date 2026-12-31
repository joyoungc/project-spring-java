package io.joyoungc.infrastructure.persistence.admin.repository;

import io.joyoungc.domain.model.admin.AdminUser;
import io.joyoungc.infrastructure.constant.Profiles;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jooq.test.autoconfigure.JooqTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static io.joyoungc.infrastructure.database.Tables.ADMIN_USER;
import static org.assertj.core.api.Assertions.assertThat;

@JooqTest
@ActiveProfiles(Profiles.TEST)
@Import(AdminUserJooqRepository.class)
class AdminUserJooqRepositoryTest {

    @Autowired
    AdminUserJooqRepository adminUserJooqRepository;

    @Autowired
    DSLContext dslContext;

    @Test
    void test_selectAdminUsers() {
        List<AdminUser> adminUsers = adminUserJooqRepository.selectUsers();
        assertThat(adminUsers).isNotEmpty();
    }

    @Test
    void reads_admin_user_from_common_data() {
        var adminUser = dslContext.selectFrom(ADMIN_USER).where(ADMIN_USER.NAME.eq("test01")).fetchSingle();

        assertThat(adminUser.getEmail()).isEqualTo("test01@test.com");
        assertThat(adminUser.getStatus()).isEqualTo(AdminUser.Status.ACTIVE);
    }

    @Test
    void stores_status_as_name() {
        dslContext.insertInto(ADMIN_USER)
                .set(ADMIN_USER.NAME, "관리자")
                .set(ADMIN_USER.STATUS, AdminUser.Status.INACTIVE)
                .execute();

        Object status = dslContext.fetchValue("select status from admin_user where name = '관리자'");
        assertThat(status).isEqualTo("INACTIVE");
    }
}
