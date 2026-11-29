package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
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
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.zip.ZipInputStream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.startsWith;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EquipmentQrCodeIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    private String admin;
    private String technician;
    private String user;

    @BeforeEach
    void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values "
                + "(500,'PC-500','Computer',50,'ACTIVE'),(501,'MáyIn-01','Printer',50,'ACTIVE'),"
                + "(502,'../manual','Special code',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        admin=authorization(2);
        technician=authorization(3);
        user=authorization(1);
    }

    private String authorization(long role) {
        return "Bearer " + tokens.issue(new UserResponseDTO(100L+role,"account","account@example.com",null,"Account",role));
    }

    private String decode(byte[] png, int expectedSize) throws Exception {
        var image=ImageIO.read(new ByteArrayInputStream(png));
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(expectedSize);
        assertThat(image.getHeight()).isEqualTo(expectedSize);
        int[] pixels=image.getRGB(0,0,image.getWidth(),image.getHeight(),null,0,image.getWidth());
        var source=new RGBLuminanceSource(image.getWidth(),image.getHeight(),pixels);
        return new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(source))).getText();
    }

    @ParameterizedTest
    @ValueSource(strings = {"equipment","devices"})
    void adminGeneratesPngThatDecodesToOriginalCode(String route) throws Exception {
        byte[] png=mvc.perform(post("/api/v1/"+route+"/500/qr-code").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("Cache-Control","no-store"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(decode(png,320)).isEqualTo("PC-500");
    }

    @Test
    void technicianViewsAndDownloadsUtf8QrAtRequestedSize() throws Exception {
        byte[] png=mvc.perform(get("/api/v1/equipment/501/qr-code").header(HttpHeaders.AUTHORIZATION,technician)
                        .param("size","512").param("download","true"))
                .andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,startsWith("attachment;")))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(decode(png,512)).isEqualTo("MáyIn-01");
        mvc.perform(get("/api/v1/devices/500/qr-code").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,startsWith("inline;")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"equipment","devices"})
    void batchZipContainsSafeFilenamesAndCorrectDecodableQrImages(String route) throws Exception {
        byte[] zip=mvc.perform(post("/api/v1/"+route+"/qr-codes/batch").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentIds\":[502,500,501]}"))
                .andExpect(status().isOk()).andExpect(content().contentType("application/zip"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,startsWith("attachment;")))
                .andReturn().getResponse().getContentAsByteArray();
        var decoded=new LinkedHashMap<String,String>();
        try(var archive=new ZipInputStream(new ByteArrayInputStream(zip))) {
            for(var entry=archive.getNextEntry(); entry!=null; entry=archive.getNextEntry()) {
                assertThat(entry.getName()).doesNotContain("..","/");
                decoded.put(entry.getName(),decode(archive.readAllBytes(),320));
            }
        }
        assertThat(decoded.keySet()).containsExactly("equipment-502.png","equipment-500.png","equipment-501.png");
        assertThat(decoded).containsAllEntriesOf(Map.of("equipment-502.png","../manual","equipment-500.png","PC-500","equipment-501.png","MáyIn-01"));
    }

    @Test
    void missingOrDeletedEquipmentIsRejectedForSingleAndBatch() throws Exception {
        mvc.perform(get("/api/v1/equipment/999/qr-code").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/equipment/500/qr-code").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/equipment/qr-codes/batch").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentIds\":[500,501]}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/equipment/code/PC-500").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}","{\"equipmentIds\":[]}","{\"equipmentIds\":[500,500]}",
            "{\"equipmentIds\":[null]}","{\"equipmentIds\":[0]}","{\"equipmentIds\":[-1]}"})
    void invalidBatchRequestsReturn400(String body) throws Exception {
        mvc.perform(post("/api/v1/equipment/qr-codes/batch").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void batchSizeIsBounded() throws Exception {
        String ids=LongStream.rangeClosed(1,101).mapToObj(Long::toString).collect(Collectors.joining(","));
        mvc.perform(post("/api/v1/equipment/qr-codes/batch").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentIds\":["+ids+"]}"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0","-1","abc"})
    void invalidEquipmentIdsReturn400(String id) throws Exception {
        mvc.perform(get("/api/v1/equipment/"+id+"/qr-code").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"127","1025","abc"})
    void invalidImageSizesReturn400(String size) throws Exception {
        mvc.perform(get("/api/v1/equipment/500/qr-code").header(HttpHeaders.AUTHORIZATION,admin).param("size",size))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/equipment/qr-codes/batch").header(HttpHeaders.AUTHORIZATION,admin).param("size",size)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentIds\":[500]}"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(longs = {1,2,3})
    void allThreeRolesCanLookUpEquipmentAfterScanning(long role) throws Exception {
        mvc.perform(get("/api/v1/equipment/code/PC-500").header(HttpHeaders.AUTHORIZATION,authorization(role)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(500));
        mvc.perform(get("/api/v1/devices/code/PC-500").header(HttpHeaders.AUTHORIZATION,authorization(role)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.code").value("PC-500"));
        mvc.perform(get("/api/v1/equipment/code").param("code","../manual").header(HttpHeaders.AUTHORIZATION,authorization(role)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(502));
    }

    @Test
    void invalidAndUnknownCodesReturn400And404() throws Exception {
        mvc.perform(get("/api/v1/equipment/code").param("code"," ").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/equipment/code").param("code","x".repeat(101)).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/equipment/code/MISSING").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"equipment","devices"})
    void qrEndpointsEnforceRolesOnBothRouteFamilies(String route) throws Exception {
        String path="/api/v1/"+route;
        byte[] png=mvc.perform(get(path+"/500/qr-code").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG)).andReturn().getResponse().getContentAsByteArray();
        assertThat(decode(png,320)).isEqualTo("PC-500");
        mvc.perform(get(path+"/500/qr-code").param("download","true").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,org.hamcrest.Matchers.startsWith("attachment;")));
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values (104,'resident-b','unused','b@example.com','Resident B',1,true,false,0)");
        jdbc.update("update equipment set owner_id=104 where id=501");
        mvc.perform(get(path+"/501/qr-code").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(get(path+"/501/qr-code").param("download","true").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        for(String token:List.of(user,technician)) {
            mvc.perform(post(path+"/500/qr-code").header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isForbidden());
            mvc.perform(post(path+"/qr-codes/batch").header(HttpHeaders.AUTHORIZATION,token)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentIds\":[500]}"))
                    .andExpect(status().isForbidden());
        }
        for(var request:List.of(get(path+"/500/qr-code"),post(path+"/500/qr-code"),
                post(path+"/qr-codes/batch"),get(path+"/code/PC-500"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }
}
