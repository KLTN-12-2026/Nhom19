package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfileDeviceImageIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    private String admin, resident, other, tech;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'resident','unused','resident@example.com','Resident',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Tech',3,true,true,0),"
                + "(104,'other','unused','other@example.com','Other',1,true,false,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status,owner_id) values (500,'PC-500','PC',50,'ACTIVE',101)");
        resident = token(101, 1); admin = token(102, 2); tech = token(103, 3); other = token(104, 1);
    }
    private String token(long id, long role) {
        return "Bearer " + tokens.issue(new UserResponseDTO(id,"account","a@example.com",null,"Account",role));
    }
    private MockMultipartFile png() throws Exception {
        var output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), "png", output);
        return new MockMultipartFile("file","photo.png","image/png",output.toByteArray());
    }

    @Test void avatarUploadIsReturnedByProfileAndReplacementRemovesOldImage() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,resident))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.avatarUrl").isEmpty());
        for (int i=0; i<2; i++) {
            mvc.perform(multipart("/api/v1/auth/me/avatar").file(png()).header(HttpHeaders.AUTHORIZATION,resident))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.avatarUrl").isString());
            mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,resident))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.avatarUrl").value(org.hamcrest.Matchers.startsWith("/api/v1/accounts/101/avatar?v=")));
        }
        assertThat(jdbc.queryForObject("select count(*) from uploaded_images",Long.class)).isEqualTo(1);
        mvc.perform(get("/api/v1/accounts/101/avatar").header(HttpHeaders.AUTHORIZATION,resident))
                .andExpect(status().isOk()).andExpect(content().contentType("image/png"))
                .andExpect(header().string("X-Content-Type-Options","nosniff"));
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,other))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.avatarUrl").isEmpty());
    }

    @Test void deviceImageIsReturnedByDetailAndPreservesOwnershipAndAdminPermissions() throws Exception {
        for (String token : new String[]{resident,tech}) {
            mvc.perform(multipart("/api/v1/devices/500/image").file(png()).header(HttpHeaders.AUTHORIZATION,token))
                    .andExpect(status().isForbidden());
        }
        for (int i=0; i<2; i++) {
            mvc.perform(multipart("/api/v1/devices/500/image").file(png()).header(HttpHeaders.AUTHORIZATION,admin))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.imageUrl").isString());
        }
        assertThat(jdbc.queryForObject("select count(*) from uploaded_images",Long.class)).isEqualTo(1);
        mvc.perform(get("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,resident))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.imageUrl").value(org.hamcrest.Matchers.startsWith("/api/v1/devices/500/image?v=")));
        mvc.perform(get("/api/v1/devices/500/image").header(HttpHeaders.AUTHORIZATION,resident))
                .andExpect(status().isOk()).andExpect(content().contentType("image/png"));
        mvc.perform(get("/api/v1/devices/500/image").header(HttpHeaders.AUTHORIZATION,other)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/devices/500/image").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
    }

    @Test void invalidEmptyOversizedAndUnauthenticatedUploadsDoNotSaveImages() throws Exception {
        for (var file : new MockMultipartFile[]{new MockMultipartFile("file","bad.png","image/png","fake".getBytes()),
                new MockMultipartFile("file","empty.png","image/png",new byte[0]),
                new MockMultipartFile("file","bad.svg","image/svg+xml","<svg/>".getBytes())}) {
            mvc.perform(multipart("/api/v1/auth/me/avatar").file(file).header(HttpHeaders.AUTHORIZATION,resident)).andExpect(status().isBadRequest());
        }
        mvc.perform(multipart("/api/v1/auth/me/avatar").file(new MockMultipartFile("file","large.png","image/png",new byte[5*1024*1024+1]))
                .header(HttpHeaders.AUTHORIZATION,resident)).andExpect(status().is(413));
        mvc.perform(multipart("/api/v1/auth/me/avatar").file(png())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/accounts/101/avatar")).andExpect(status().isUnauthorized());
        mvc.perform(multipart("/api/v1/devices/999/image").file(png()).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select count(*) from uploaded_images",Long.class)).isZero();
    }
}
