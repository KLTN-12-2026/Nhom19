package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryApiIntegrationTest {
    private static final String PATH = "/api/v1/categories";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    private String admin;

    @BeforeEach
    void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,description,active) values "
                + "(50,'Computers','Office computers',true),(51,'Printers',null,false),(52,'Network','Network equipment',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Existing PC',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        admin = authorization(2);
    }

    private String authorization(long role) {
        return "Bearer " + tokens.issue(new UserResponseDTO(100L+role,"account","account@example.com",null,"Account",role));
    }

    @ParameterizedTest
    @ValueSource(longs = {1,2})
    void residentsAndAdminsCanReadListAndDetail(long role) throws Exception {
        String token = authorization(role);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.data[0].id").value(52));
        mvc.perform(get(PATH+"/50").header(HttpHeaders.AUTHORIZATION,token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Computers"))
                .andExpect(jsonPath("$.data.description").value("Office computers"))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void technicianCannotReadCategoriesOrBrowseDevices() throws Exception {
        for (String path : List.of(PATH, PATH + "/50", "/api/v1/devices")) {
            mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, authorization(3)))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/v1/devices/code/PC-500").header(HttpHeaders.AUTHORIZATION, authorization(3)))
                .andExpect(status().isOk());
    }

    @Test
    void detailIncludesAllCategoryDevicesExceptDeletedAndRespectsOwnership() throws Exception {
        jdbc.update("insert into equipment (id,code,name,category_id,status,owner_id) values "
                + "(501,'PC-501','Second PC',50,'INACTIVE',null),"
                + "(502,'PR-502','Printer',51,'ACTIVE',101),"
                + "(503,'PC-503','Deleted PC',50,'ACTIVE',101)");
        jdbc.update("update equipment set deleted_at=CURRENT_TIMESTAMP where id=503");
        mvc.perform(get(PATH + "/50").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.devices.length()").value(2))
                .andExpect(jsonPath("$.data.devices[0].id").value(501))
                .andExpect(jsonPath("$.data.devices[1].id").value(500));
        mvc.perform(get(PATH + "/50").header(HttpHeaders.AUTHORIZATION, authorization(1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.devices.length()").value(1))
                .andExpect(jsonPath("$.data.devices[0].id").value(500));
        mvc.perform(get(PATH + "/52").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.devices").isEmpty());
        mvc.perform(get(PATH + "/51").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.devices[0].id").value(502));
    }

    @Test
    void listSupportsActiveFilterAndStablePagination() throws Exception {
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("active","true").param("size","1").param("page","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.totalPages").value(2)).andExpect(jsonPath("$.data[0].id").value(50));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("active","false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].id").value(51));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("page","10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void adminCreatesCategoryAndCanSetInitialActiveFlag() throws Exception {
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Air conditioners  \",\"description\":\"  Cooling systems  \"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value("Air conditioners"))
                .andExpect(jsonPath("$.data.description").value("Cooling systems"))
                .andExpect(jsonPath("$.data.active").value(true));
        assertThat(jdbc.queryForObject("select count(*) from equipment_categories where name='Air conditioners' and active=true",Long.class))
                .isEqualTo(1);
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Archived\",\"active\":false}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.active").value(false));
    }

    @Test
    void updatePreservesActiveWhenOmittedAndCanReactivateCategory() throws Exception {
        mvc.perform(put(PATH+"/51").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Laser printers\",\"description\":\"Updated\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Laser printers"))
                .andExpect(jsonPath("$.data.active").value(false));
        mvc.perform(put(PATH+"/51").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Laser printers\",\"active\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(true));
        assertThat(jdbc.queryForObject("select active from equipment_categories where id=51",Boolean.class)).isTrue();
    }

    @Test
    void deactivateKeepsCategoryAndEquipmentReferencesAndIsIdempotent() throws Exception {
        mvc.perform(delete(PATH+"/50").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(delete(PATH+"/50").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select active from equipment_categories where id=50",Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("select category_id from equipment where id=500",Long.class)).isEqualTo(50);
        mvc.perform(get(PATH+"/50").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(false));
        mvc.perform(get("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"NEW-PC\",\"name\":\"New PC\",\"categoryId\":50}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void validationRejectsMissingBlankAndOversizedFieldsWithoutChangingData() throws Exception {
        var invalidBodies = List.of("{}","{\"name\":\"   \"}",
                "{\"name\":\""+"x".repeat(151)+"\"}",
                "{\"name\":\"Valid\",\"description\":\""+"x".repeat(10001)+"\"}");
        for (String body : invalidBodies) {
            mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
            mvc.perform(put(PATH+"/50").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        assertThat(jdbc.queryForObject("select name from equipment_categories where id=50",String.class)).isEqualTo("Computers");
        assertThat(jdbc.queryForObject("select count(*) from equipment_categories",Long.class)).isEqualTo(3);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0","-1","abc"})
    void invalidIdsReturn400(String id) throws Exception {
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        mvc.perform(put(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid\"}")).andExpect(status().isBadRequest());
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
    }

    @Test
    void missingCategoryReturns404ForDetailUpdateAndDeactivate() throws Exception {
        mvc.perform(get(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(put(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid\"}")).andExpect(status().isNotFound());
        mvc.perform(delete(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(longs = {1,3})
    void userAndTechnicianCannotWriteCategories(long role) throws Exception {
        String token = authorization(role);
        for (var request : List.of(post(PATH),put(PATH+"/50"),delete(PATH+"/50"))) {
            mvc.perform(request.header(HttpHeaders.AUTHORIZATION,token)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Changed\"}"))
                    .andExpect(status().isForbidden());
        }
        assertThat(jdbc.queryForObject("select name from equipment_categories where id=50",String.class)).isEqualTo("Computers");
    }

    @Test
    void allEndpointsRequireAuthentication() throws Exception {
        for (var request : List.of(get(PATH),get(PATH+"/50"),post(PATH),put(PATH+"/50"),delete(PATH+"/50"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=-1","size=0","size=101","active=invalid"})
    void invalidListParametersReturn400(String parameter) throws Exception {
        String[] parts=parameter.split("=");
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param(parts[0],parts[1]))
                .andExpect(status().isBadRequest());
    }
}
