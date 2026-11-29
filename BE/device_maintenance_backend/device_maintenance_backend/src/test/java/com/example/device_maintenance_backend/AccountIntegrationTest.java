package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.repository.RevokedAccessTokenRepository;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.example.device_maintenance_backend.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AccountIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired AccountService accounts;
    @Autowired AccessTokenService tokens;
    @Autowired RevokedAccessTokenRepository revokedTokens;
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void seed() {
        jdbc.update("insert into role (role_id, description) values (1, 'User'), (2, 'Admin'), (3, 'Technician')");
        insert(10, "alice", "Alice Nguyen", "alice@example.com", "0901234567", 1, true, false);
        insert(11, "repair", "Repair Team", "repair@example.com", "0907654321", 3, true, true);
        insert(12, "archived", "Archived User", "old@example.com", null, 1, false, false);
        insert(13, "literal_percent", "100% Repair", "percent@example.com", null, 3, true, false);
    }

    private void insert(long id, String name, String fullName, String email, String phone,
                        long role, boolean active, boolean available) {
        jdbc.update("insert into `user` (user_id,user_name,password,email,phone,full_name,role_id,active,available,token_version) "
                        + "values (?,?,?,?,?,?,?,?,?,0)", id, name, "unused-hash", email, phone, fullName, role, active, available);
    }

    @ParameterizedTest
    @ValueSource(longs = {1,2,3})
    void passwordChangeChecksCurrentPasswordHashesNewPasswordAndInvalidatesAllOldTokens(long role) throws Exception {
        jdbc.update("update `user` set password=?,role_id=? where user_id=10",passwordEncoder.encode("OldPassword123"),role);
        var profile = new UserResponseDTO(10L,"alice","alice@example.com",null,"Alice Nguyen",role);
        String first="Bearer "+tokens.issue(profile), second="Bearer "+tokens.issue(profile);
        mvc.perform(post("/api/v1/auth/me/password/verify").header(HttpHeaders.AUTHORIZATION,first)
                .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"WrongPassword123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.valid").value(false))
                .andExpect(header().string("Cache-Control","no-store"));
        mvc.perform(post("/api/v1/auth/me/password/verify").header(HttpHeaders.AUTHORIZATION,first)
                .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"OldPassword123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.valid").value(true));
        mvc.perform(put("/api/v1/auth/me/password").header(HttpHeaders.AUTHORIZATION,first)
                .contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"OldPassword123\",\"newPassword\":\"NewPassword123\",\"confirmPassword\":\"NewPassword123\",\"userId\":11}"))
                .andExpect(status().isOk());
        String hash=jdbc.queryForObject("select password from `user` where user_id=10",String.class);
        assertThat(hash).isNotEqualTo("NewPassword123");
        assertThat(passwordEncoder.matches("NewPassword123",hash)).isTrue();
        assertThat(jdbc.queryForObject("select token_version from `user` where user_id=10",Long.class)).isEqualTo(1L);
        assertThat(jdbc.queryForObject("select password from `user` where user_id=11",String.class)).isEqualTo("unused-hash");
        for(String token:List.of(first,second))mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\"alice\",\"password\":\"OldPassword123\"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\"alice\",\"password\":\"NewPassword123\"}")).andExpect(status().isOk());
    }

    @Test void passwordChangeRejectsInvalidPasswordsAndAlwaysRechecksCurrentPassword() throws Exception {
        String original=passwordEncoder.encode("OldPassword123");
        jdbc.update("update `user` set password=? where user_id=10",original);
        String token="Bearer "+tokens.issue(new UserResponseDTO(10L,"alice","alice@example.com",null,"Alice Nguyen",1L));
        mvc.perform(put("/api/v1/auth/me/password").header(HttpHeaders.AUTHORIZATION,token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"WrongPassword123\",\"newPassword\":\"NewPassword123\",\"confirmPassword\":\"NewPassword123\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/auth/me/password").header(HttpHeaders.AUTHORIZATION,token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"OldPassword123\",\"newPassword\":\"OldPassword123\",\"confirmPassword\":\"OldPassword123\"}"))
                .andExpect(status().isConflict());
        for(String body:List.of("{}", "{\"currentPassword\":\"OldPassword123\",\"newPassword\":\"short\",\"confirmPassword\":\"short\"}",
                "{\"currentPassword\":\"OldPassword123\",\"newPassword\":\"NewPassword123\",\"confirmPassword\":\"Mismatch123\"}",
                "{\"currentPassword\":\"OldPassword123\",\"newPassword\":\""+"ệ".repeat(25)+"\",\"confirmPassword\":\""+"ệ".repeat(25)+"\"}")) {
            mvc.perform(put("/api/v1/auth/me/password").header(HttpHeaders.AUTHORIZATION,token).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/v1/auth/me/password/verify").contentType(MediaType.APPLICATION_JSON).content("{\"currentPassword\":\"OldPassword123\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/auth/me/password").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        assertThat(jdbc.queryForObject("select password from `user` where user_id=10",String.class)).isEqualTo(original);
        assertThat(jdbc.queryForObject("select token_version from `user` where user_id=10",Long.class)).isZero();
    }

    @Test
    void searchCombinesFiltersAndUsesStablePagination() {
        assertThat(accounts.search("repair", 3L, true, true, 0, 10).getContent())
                .extracting(a -> a.userId()).containsExactly(11L);
        assertThat(accounts.search(null, 1L, false, null, 0, 10).getContent())
                .extracting(a -> a.userId()).containsExactly(12L);
        var page = accounts.search(null, null, null, null, 1, 2);
        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent()).extracting(a -> a.userId()).containsExactly(11L, 10L);
    }

    @Test
    void usersCanUpdateOnlyTheirOwnContactInformation() throws Exception {
        String token=tokens.issue(new UserResponseDTO(10L,"alice","alice@example.com","0901234567","Alice Nguyen",1L));
        mvc.perform(put("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,"Bearer "+token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"  New Name  \",\"email\":\"new@example.com\",\"phone\":\"  0900000000  \",\"roleId\":2,\"userId\":11,\"active\":false,\"userName\":\"hacked\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.userId").value(10))
                .andExpect(jsonPath("$.data.fullName").value("New Name"))
                .andExpect(jsonPath("$.data.email").value("new@example.com"))
                .andExpect(jsonPath("$.data.phone").value("0900000000"))
                .andExpect(jsonPath("$.data.roleId").value(1)).andExpect(jsonPath("$.data.active").value(true))
                .andExpect(jsonPath("$.data.userName").value("alice"));
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,"Bearer "+token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.email").value("new@example.com"));
        assertThat(accounts.getById(11).fullName()).isEqualTo("Repair Team");
    }

    @Test
    void ownProfileRequiresAuthenticationAndRejectsDuplicateEmail() throws Exception {
        String body="{\"fullName\":\"Alice\",\"email\":\"repair@example.com\",\"phone\":null}";
        mvc.perform(put("/api/v1/auth/me").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isUnauthorized());
        String token=tokens.issue(new UserResponseDTO(10L,"alice","alice@example.com",null,"Alice",1L));
        mvc.perform(put("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,"Bearer "+token)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings={"{}","{\"fullName\":\"  \",\"email\":\"a@example.com\"}","{\"fullName\":\"Alice\",\"email\":\"invalid\"}"})
    void invalidOwnProfilesAreRejected(String body) throws Exception {
        String token=tokens.issue(new UserResponseDTO(10L,"alice","alice@example.com",null,"Alice",1L));
        mvc.perform(put("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,"Bearer "+token)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    @Test
    void searchMatchesAllSupportedFieldsAndEscapesWildcards() {
        for (String term : List.of(" ALICE ", "Nguyen", "ALICE@EXAMPLE", "1234567")) {
            assertThat(accounts.search(term, null, null, null, 0, 20).getContent())
                    .extracting(a -> a.userId()).containsExactly(10L);
        }
        assertThat(accounts.search("%", null, null, null, 0, 20).getContent())
                .extracting(a -> a.userId()).containsExactly(13L);
        assertThat(accounts.search("_", null, null, null, 0, 20).getContent())
                .extracting(a -> a.userId()).containsExactly(13L);
        assertThat(accounts.search("missing", null, null, null, 0, 20)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"-1,20", "0,0", "0,101"})
    void paginationIsBounded(int page, int size) {
        assertThatThrownBy(() -> accounts.search(null, null, null, null, page, size))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode().value()).isEqualTo(400));
    }

    @Test
    void invalidSearchAndRoleAreRejected() {
        assertThatThrownBy(() -> accounts.search("x".repeat(255), null, null, null, 0, 20))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> accounts.search(null, 0L, null, null, 0, 20))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void meLoadsFreshProfileAndLogoutPersistsOnlyHash() throws Exception {
        String token = tokens.issue(new UserResponseDTO(10L, "stale-name", "stale@example.com", null, "Old", 1L));
        String authorization = "Bearer " + token;
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userName").value("alice"))
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));
        mvc.perform(post("/api/v1/auth/logout").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk());
        assertThat(revokedTokens.count()).isEqualTo(1);
        String hash = jdbc.queryForObject("select token_hash from revoked_access_tokens", String.class);
        assertThat(hash).matches("[0-9a-f]{64}").isNotEqualTo(token);
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/logout").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void repeatedRevocationIsSafeAndExpiredRecordsAreCleanedUp() {
        String hash = "a".repeat(64);
        revokedTokens.revoke(hash, java.time.Instant.now().plusSeconds(100));
        revokedTokens.revoke(hash, java.time.Instant.now().plusSeconds(200));
        assertThat(revokedTokens.count()).isEqualTo(1);
        revokedTokens.deleteExpired(java.time.Instant.now().plusSeconds(300));
        assertThat(revokedTokens.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void adminCreatesAccountWithRequestedRole(long roleId) throws Exception {
        String token = adminToken();
        mvc.perform(post("/api/v1/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"created-account","password":"CreateAccount2026!",
                                 "email":"created@example.com","fullName":"Created Account","roleId":%d}
                                """.formatted(roleId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.roleId").value(roleId))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath());
        assertThat(jdbc.queryForObject("select role_id from `user` where user_name = 'created-account'", Long.class))
                .isEqualTo(roleId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", ",\"roleId\":null", ",\"roleId\":0", ",\"roleId\":-1", ",\"roleId\":999"})
    void missingInvalidOrUnknownRoleDoesNotCreateAccount(String roleField) throws Exception {
        String token = adminToken();
        mvc.perform(post("/api/v1/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userName":"invalid-role","password":"CreateAccount2026!",
                                 "email":"invalid-role@example.com"%s}
                                """.formatted(roleField)))
                .andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select count(*) from `user` where user_name = 'invalid-role'", Long.class))
                .isZero();
    }

    private String adminToken() {
        insert(20, "admin", "Administrator", "admin@example.com", null, 2L, true, false);
        return tokens.issue(new UserResponseDTO(20L, "admin", "admin@example.com", null, "Administrator", 2L));
    }

    private String userToken(long id, long roleId) {
        return tokens.issue(new UserResponseDTO(id, "account", "account@example.com", null, "Account", roleId));
    }

    @Test
    void updateChangesProfileAndRoleWithoutChangingPasswordAndInvalidatesOldToken() throws Exception {
        String admin = "Bearer " + adminToken();
        String oldToken = userToken(11L, 3L);
        mvc.perform(put("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"userName":"updated","email":"updated@example.com","fullName":"Updated User",
                                 "phone":"0901111222","roleId":1}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.userName").value("updated"))
                .andExpect(jsonPath("$.data.roleId").value(1))
                .andExpect(jsonPath("$.data.available").value(false))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath());
        assertThat(jdbc.queryForObject("select password from `user` where user_id=11", String.class)).isEqualTo("unused-hash");
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lockAndUnlockBlockOldTokensAndLoginUsesNewTokenVersion() throws Exception {
        String admin = "Bearer " + adminToken();
        String oldToken = userToken(10L, 1L);
        jdbc.update("update `user` set password=? where user_id=10", passwordEncoder.encode("LoginPass2026!"));
        mvc.perform(patch("/api/v1/admin/users/10/status").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(false));
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"LoginPass2026!\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch("/api/v1/admin/users/10/status").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(true));
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
        String response = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"LoginPass2026!\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String newToken = com.jayway.jsonpath.JsonPath.read(response, "$.data.accessToken");
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + newToken))
                .andExpect(status().isOk());
    }

    @Test
    void softDeleteKeepsRowAndForeignKeysButHidesAccountAndBlocksAccess() throws Exception {
        String admin = "Bearer " + adminToken();
        seedDevices();
        String oldToken = userToken(11L, 3L);
        jdbc.update("update `user` set password=? where user_id=11", passwordEncoder.encode("LoginPass2026!"));
        mvc.perform(delete("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from `user` where user_id=11 and deleted_at is not null and active=false", Long.class))
                .isEqualTo(1L);
        assertThat(jdbc.queryForObject("select technician_id from equipment where id=1000", Long.class)).isEqualTo(11L);
        assertThat(accounts.search("repair", null, null, null, 0, 20).getContent())
                .extracting(a -> a.userId()).doesNotContain(11L);
        mvc.perform(get("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"repair\",\"password\":\"LoginPass2026!\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateAndInvalidUpdatesDoNotChangeAccount() throws Exception {
        String admin = "Bearer " + adminToken();
        String template = """
                {"userName":"%s","email":"updated@example.com","fullName":"Updated","roleId":%d}
                """;
        mvc.perform(put("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content(template.formatted("alice", 3)))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content(template.formatted("updated", 999)))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/admin/users/11").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content(template.formatted("", 3)))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/v1/admin/users/11/status").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertThat(accounts.getById(11).userName()).isEqualTo("repair");
    }

    @Test
    void adminCannotLockDeleteOrDemoteOwnAccount() throws Exception {
        String admin = "Bearer " + adminToken();
        mvc.perform(patch("/api/v1/admin/users/20/status").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/v1/admin/users/20").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/v1/admin/users/20").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"userName":"admin","email":"admin@example.com","fullName":"Admin","roleId":1}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void mutationsRequireAdminAndMissingTokenReturns401() throws Exception {
        String user = "Bearer " + userToken(10, 1);
        for (var request : List.of(put("/api/v1/admin/users/11"),
                patch("/api/v1/admin/users/11/status"), delete("/api/v1/admin/users/11"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
            mvc.perform(request.header(HttpHeaders.AUTHORIZATION, user)).andExpect(status().isForbidden());
        }
    }

    @Test
    void roleEndpointsReturnThreeExistingRolesAndHandleMissingRole() throws Exception {
        String user = "Bearer " + userToken(10, 1);
        mvc.perform(get("/api/v1/roles")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/roles").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].code").value("USER"))
                .andExpect(jsonPath("$.data[1].code").value("ADMIN"))
                .andExpect(jsonPath("$.data[2].code").value("TECHNICIAN"));
        mvc.perform(get("/api/v1/roles/3").header(HttpHeaders.AUTHORIZATION, user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.roleId").value(3));
        mvc.perform(get("/api/v1/roles/99").header(HttpHeaders.AUTHORIZATION, user)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/roles/0").header(HttpHeaders.AUTHORIZATION, user)).andExpect(status().isBadRequest());
    }

    private void seedDevices() {
        jdbc.update("insert into equipment_categories (id, name, active) values (100, 'Computers', true), (101, 'Printers', true)");
        jdbc.update("insert into equipment (id,code,name,description,location,category_id,technician_id) values "
                + "(1000,'PC-001','Office Laptop','Development machine','Floor 1',100,11),"
                + "(1001,'PRINT-001','Laser Printer','100% toner','Floor 2',101,null),"
                + "(1002,'PC_002','Meeting Laptop',null,'Floor 2',100,11)");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
    }

    @Test
    void devicesSupportCombinedFiltersLiteralSearchAndPagination() throws Exception {
        seedDevices();
        String user = "Bearer " + userToken(10, 1);
        mvc.perform(get("/api/v1/devices")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, user)
                        .param("search", " LAPTOP ").param("categoryId", "100").param("technicianId", "11").param("location", "floor 2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].id").value(1002))
                .andExpect(jsonPath("$.data[0].categoryName").value("Computers"));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, user).param("search", "%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].id").value(1001));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, user).param("search", "_"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(1002));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, user).param("page", "1").param("size", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.data[0].id").value(1000));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, user).param("categoryId", "999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"page", "size", "categoryId", "technicianId"})
    void invalidDeviceFiltersReturn400(String field) throws Exception {
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken(10, 1))
                        .param(field, "-1"))
                .andExpect(status().isBadRequest());
    }
}
