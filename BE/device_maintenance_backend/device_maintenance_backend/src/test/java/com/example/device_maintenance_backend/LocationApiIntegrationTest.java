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
class LocationApiIntegrationTest {
    private static final String PATH = "/api/v1/locations";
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
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into locations (id,name,description,active) values "
                + "(10,'Floor 1','First floor',true),(11,'Old room',null,false),(12,'Floor 2',null,true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status,location,location_id) values "
                + "(500,'PC-500','Existing PC',50,'ACTIVE','Floor 1',10),"
                + "(501,'PC-501','Legacy PC',50,'ACTIVE','Legacy room',null)");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        admin = authorization(2);
    }

    private String authorization(long role) {
        return "Bearer " + tokens.issue(new UserResponseDTO(100L+role,"account","account@example.com",null,"Account",role));
    }

    @ParameterizedTest
    @ValueSource(longs = {1,2,3})
    void allThreeRolesReadLocations(long role) throws Exception {
        String token = authorization(role);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3));
        mvc.perform(get(PATH+"/10").header(HttpHeaders.AUTHORIZATION,token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Floor 1"))
                .andExpect(jsonPath("$.data.description").value("First floor"));
    }

    @Test
    void listFiltersAndPaginates() throws Exception {
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("active","true").param("page","1").param("size","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.totalPages").value(2)).andExpect(jsonPath("$.data[0].id").value(10));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("active","false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(11));
    }

    @Test
    void adminCreatesUpdatesAndReactivatesLocation() throws Exception {
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  New room  \",\"description\":\"  Office  \"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.name").value("New room"))
                .andExpect(jsonPath("$.data.description").value("Office"))
                .andExpect(jsonPath("$.data.active").value(true));
        mvc.perform(put(PATH+"/11").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Renamed room\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(false));
        mvc.perform(put(PATH+"/11").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Renamed room\",\"active\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void renamingLocationSynchronizesDeviceDisplayAndSearch() throws Exception {
        mvc.perform(put(PATH+"/10").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Building A\",\"description\":\"New name\"}"))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select location from equipment where id=500",String.class)).isEqualTo("Building A");
        mvc.perform(get("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.location").value("Building A"))
                .andExpect(jsonPath("$.data.locationId").value(10));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin).param("location","building a"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"equipment","devices"})
    void adminTransfersDeviceWithBothSupportedRoutes(String route) throws Exception {
        mvc.perform(patch("/api/v1/"+route+"/500/location").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"locationId\":12}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.locationId").value(12))
                .andExpect(jsonPath("$.data.location").value("Floor 2"));
        assertThat(jdbc.queryForObject("select location_id from equipment where id=500",Long.class)).isEqualTo(12);
        assertThat(jdbc.queryForObject("select location from equipment where id=500",String.class)).isEqualTo("Floor 2");
    }

    @Test
    void deactivateKeepsEquipmentReferenceAndRejectsTransfersToInactiveLocation() throws Exception {
        mvc.perform(delete(PATH+"/10").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(delete(PATH+"/10").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select active from locations where id=10",Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("select location_id from equipment where id=500",Long.class)).isEqualTo(10);
        mvc.perform(get("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.location").value("Floor 1"));
        mvc.perform(patch("/api/v1/equipment/501/location").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"locationId\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void legacyDeviceUpdateDoesNotLeaveStaleLocationId() throws Exception {
        mvc.perform(put("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated PC\",\"ownerId\":101,\"categoryId\":50,\"location\":\"Legacy new room\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.location").value("Legacy new room"));
        assertThat(jdbc.queryForObject("select location_id from equipment where id=500",Long.class)).isNull();
    }

    @Test
    void missingOrDeletedDeviceAndMissingLocationReturn404() throws Exception {
        mvc.perform(patch("/api/v1/equipment/999/location").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"locationId\":12}"))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/api/v1/equipment/500/location").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"locationId\":999}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(patch("/api/v1/equipment/500/location").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"locationId\":12}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidTransfersReturn400WithoutMovingEquipment() throws Exception {
        for (String body : List.of("{}","{\"locationId\":null}","{\"locationId\":0}","{\"locationId\":-1}")) {
            mvc.perform(patch("/api/v1/equipment/500/location").header(HttpHeaders.AUTHORIZATION,admin)
                            .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        }
        assertThat(jdbc.queryForObject("select location_id from equipment where id=500",Long.class)).isEqualTo(10);
    }

    @Test
    void locationValidationRejectsMissingAndOversizedNamesAndDescriptions() throws Exception {
        for (String body : List.of("{}","{\"name\":\"  \"}","{\"name\":\""+"x".repeat(256)+"\"}",
                "{\"name\":\"Valid\",\"description\":\""+"x".repeat(10001)+"\"}")) {
            mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
            mvc.perform(put(PATH+"/10").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"0","-1","abc"})
    void invalidLocationIdsReturn400(String id) throws Exception {
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
    }

    @Test
    void missingLocationReturns404ForAllIdRoutes() throws Exception {
        mvc.perform(get(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(put(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid\"}")).andExpect(status().isNotFound());
        mvc.perform(delete(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(longs = {1,3})
    void onlyAdminCanWriteAndMove(long role) throws Exception {
        for (var request : List.of(post(PATH),put(PATH+"/10"),delete(PATH+"/10"),
                patch("/api/v1/equipment/500/location"),patch("/api/v1/devices/500/location"))) {
            mvc.perform(request.header(HttpHeaders.AUTHORIZATION,authorization(role)).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"New\",\"locationId\":12}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void allEndpointsRequireAuthentication() throws Exception {
        for (var request : List.of(get(PATH),get(PATH+"/10"),post(PATH),put(PATH+"/10"),delete(PATH+"/10"),
                patch("/api/v1/equipment/500/location"),patch("/api/v1/devices/500/location"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=-1","size=0","size=101","active=invalid"})
    void invalidListParametersReturn400(String input) throws Exception {
        String[] parts=input.split("=");
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }
}
