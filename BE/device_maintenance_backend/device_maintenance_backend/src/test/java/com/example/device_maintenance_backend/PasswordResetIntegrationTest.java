package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="app.password-reset.demo-enabled=true")
@AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class PasswordResetIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired AccessTokenService tokens;
    private static final String PATH="/api/v1/auth/password-reset";
    @BeforeEach void seed() {
        jdbc.update("insert into role(role_id,description) values(1,'User')");
        jdbc.update("insert into `user`(user_id,user_name,email,password,full_name,role_id,active,available,token_version) values(101,'alice','alice@example.com',?,'Alice',1,true,false,0)",passwords.encode("OldPassword123"));
        jdbc.update("insert into `user`(user_id,user_name,email,password,full_name,role_id,active,available,token_version) values(102,'locked','locked@example.com','unused','Locked',1,false,false,0)");
    }
    private String start(String identifier) throws Exception {
        String body=mvc.perform(post(PATH+"/request").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\""+identifier+"\"}"))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body,"$.data.challengeId");
    }
    private String verify(String id) throws Exception {
        String body=mvc.perform(post(PATH+"/verify").contentType(MediaType.APPLICATION_JSON).content("{\"challengeId\":\""+id+"\",\"otp\":\"123456\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body,"$.data.resetToken");
    }
    private String complete(String id,String token,String confirm) {
        return "{\"challengeId\":\""+id+"\",\"resetToken\":\""+token+"\",\"newPassword\":\"NewPassword123\",\"confirmPassword\":\""+confirm+"\"}";
    }
    @ParameterizedTest @ValueSource(strings={"alice","alice@example.com"})
    void anonymousRecoveryWorksWithUsernameOrEmailAndInvalidatesOldTokens(String identifier) throws Exception {
        String oldToken=tokens.issue(new UserResponseDTO(101L,"alice","alice@example.com",null,"Alice",1L));
        String id=start(identifier), reset=verify(id);
        mvc.perform(post(PATH+"/complete").contentType(MediaType.APPLICATION_JSON).content(complete(id,reset,"NewPassword123"))).andExpect(status().isOk());
        mvc.perform(post(PATH+"/complete").contentType(MediaType.APPLICATION_JSON).content(complete(id,reset,"NewPassword123"))).andExpect(status().isBadRequest());
        assertThat(passwords.matches("NewPassword123",jdbc.queryForObject("select password from `user` where user_id=101",String.class))).isTrue();
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,"Bearer "+oldToken)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\"alice\",\"password\":\"OldPassword123\"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\"alice\",\"password\":\"NewPassword123\"}")).andExpect(status().isOk());
    }
    @Test void cannotResetBeforeOtpAndMismatchCanBeCorrected() throws Exception {
        String id=start("alice");
        mvc.perform(post(PATH+"/complete").contentType(MediaType.APPLICATION_JSON).content(complete(id,"guessed","NewPassword123"))).andExpect(status().isBadRequest());
        String reset=verify(id);
        mvc.perform(post(PATH+"/complete").contentType(MediaType.APPLICATION_JSON).content(complete(id,reset,"Mismatch123"))).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select token_version from `user` where user_id=101",Long.class)).isZero();
        mvc.perform(post(PATH+"/complete").contentType(MediaType.APPLICATION_JSON).content(complete(id,reset,"NewPassword123"))).andExpect(status().isOk());
    }
    @Test void wrongOtpIsLimitedAndMissingOrLockedAccountsCannotBeReset() throws Exception {
        String id=start("alice");
        for(int i=0;i<5;i++)mvc.perform(post(PATH+"/verify").contentType(MediaType.APPLICATION_JSON).content("{\"challengeId\":\""+id+"\",\"otp\":\"000000\"}")).andExpect(status().isBadRequest());
        mvc.perform(post(PATH+"/verify").contentType(MediaType.APPLICATION_JSON).content("{\"challengeId\":\""+id+"\",\"otp\":\"123456\"}")).andExpect(status().isTooManyRequests());
        for(String name:new String[]{"missing","locked"}) {
            String missing=start(name);
            mvc.perform(post(PATH+"/verify").contentType(MediaType.APPLICATION_JSON).content("{\"challengeId\":\""+missing+"\",\"otp\":\"123456\"}")).andExpect(status().isBadRequest());
        }
    }
}
