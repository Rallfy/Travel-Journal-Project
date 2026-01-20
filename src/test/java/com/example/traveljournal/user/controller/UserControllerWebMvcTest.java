package com.example.traveljournal.user.controller;

import com.example.traveljournal.user.dto.CreateUserRequest;
import com.example.traveljournal.user.dto.LoginRequest;
import com.example.traveljournal.user.dto.UpdateUserRequest;
import com.example.traveljournal.user.dto.UserResponse;
import com.example.traveljournal.user.service.UserNotFoundException;
import com.example.traveljournal.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureJsonTesters
class UserControllerWebMvcTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JacksonTester<CreateUserRequest> createUserJson;
    @Autowired
    JacksonTester<UpdateUserRequest> updateUserJson;
    @Autowired
    JacksonTester<LoginRequest> loginJson;


    @MockitoBean
    UserService userService;

    @Test
    void createUser_returns201_andBody() throws Exception {
        var req = new CreateUserRequest("Ana", "Pop", "ana.pop@test.com", "hash123");
        var resp = new UserResponse(1L, "Ana", "Pop", "ana.pop@test.com");

        Mockito.when(userService.createUser(Mockito.any())).thenReturn(resp);

        mvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createUserJson.write(req).getJson()))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ana.pop@test.com"));
    }

    @Test
    void getUser_returns200() throws Exception {
        Mockito.when(userService.getUser(1L))
                .thenReturn(new UserResponse(1L, "Ana", "Pop", "ana.pop@test.com"));

        mvc.perform(get("/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana"));
    }

    @Test
    void getAllUsers_returns200_andList() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(
                new UserResponse(1L, "Ana", "Pop", "ana@test.com"),
                new UserResponse(2L, "Ion", "Ionescu", "ion@test.com")
        ));

        mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].email").value("ion@test.com"));
    }

    @Test
    void deleteUser_returns204() throws Exception {
        mvc.perform(delete("/user/1"))
                .andExpect(status().isNoContent());

        Mockito.verify(userService).deleteUser(1L);
    }

    @Test
    void updateUser_returns200_andBody() throws Exception {
        var req = new UpdateUserRequest("Ana2", "Pop2");
        var resp = new UserResponse(1L, "Ana2", "Pop2", "ana@test.com");

        Mockito.when(userService.updateUser(Mockito.eq(1L), Mockito.any(UpdateUserRequest.class)))
                .thenReturn(resp);

        mvc.perform(put("/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateUserJson.write(req).getJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ana2"))
                .andExpect(jsonPath("$.surname").value("Pop2"));
    }


    @Test
    void login_returns200_andBody() throws Exception {
        var req = new LoginRequest("ana@test.com", "hash123");
        var resp = new UserResponse(1L, "Ana", "Pop", "ana@test.com");

        Mockito.when(userService.login(Mockito.any(LoginRequest.class)))
                .thenReturn(resp);

        mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson.write(req).getJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@test.com"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        Mockito.when(userService.getUser(99L)).thenThrow(new UserNotFoundException(99L));

        mvc.perform(get("/user/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

}
