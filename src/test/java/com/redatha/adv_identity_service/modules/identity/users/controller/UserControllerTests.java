package com.redatha.adv_identity_service.modules.identity.users.controller;

import com.redatha.adv_identity_service.modules.identity.users.dto.UserDTO;
import com.redatha.adv_identity_service.modules.identity.users.dto.UserInsertDTO;
import com.redatha.adv_identity_service.modules.identity.users.dto.UserUpdateDTO;
import com.redatha.adv_identity_service.modules.identity.users.repository.UserRepository;
import com.redatha.adv_identity_service.modules.identity.users.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTests {

    private static final String USER_REQUEST = "{\"name\":\"Usuário Teste\","
            + "\"email\":\"usuario@example.test\",\"telephone\":\"11999998888\","
            + "\"active\":true,\"address\":{\"street\":\"Rua Teste\",\"number\":\"123\","
            + "\"neighborhood\":\"Centro\",\"city\":\"São Paulo\",\"state\":\"SP\","
            + "\"zipCode\":\"01001000\"}}";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService service;

    @MockBean
    private UserRepository repository;

    @Test
    void insertWithoutRoles() throws Exception {
        UserDTO user = new UserDTO();
        user.setId(1L);
        when(service.insert(any(UserInsertDTO.class))).thenReturn(user);

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(USER_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.roles").doesNotExist())
                .andExpect(jsonPath("$.roleIds").doesNotExist());
    }

    @Test
    void updateWithoutRoles() throws Exception {
        UserDTO user = new UserDTO();
        user.setId(1L);
        when(service.update(any(Long.class), any(UserUpdateDTO.class))).thenReturn(user);

        mockMvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON).content(USER_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.roles").doesNotExist())
                .andExpect(jsonPath("$.roleIds").doesNotExist());
    }

    @Test
    void invalidEmailStillFailsValidation() throws Exception {
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(USER_REQUEST.replace("usuario@example.test", "email-invalido")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].fieldName").value("email"));
    }
}
