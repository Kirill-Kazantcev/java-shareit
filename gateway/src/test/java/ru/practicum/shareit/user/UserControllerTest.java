package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UserClient userClient;

    @Test
    void validRequestsAreForwarded() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"a\",\"email\":\"a@b.ru\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch("/users/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"b\"}")).andExpect(status().isOk());
        mvc.perform(get("/users/1")).andExpect(status().isOk());
        mvc.perform(get("/users")).andExpect(status().isOk());
        mvc.perform(delete("/users/1")).andExpect(status().isOk());

        verify(userClient).create(any());
        verify(userClient).update(eq(1L), any());
        verify(userClient).getById(1L);
        verify(userClient).getAll();
        verify(userClient).deleteById(1L);
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"a\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        mvc.perform(patch("/users/1").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"bad\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{")).andExpect(status().isBadRequest());
        mvc.perform(get("/users/abc")).andExpect(status().isBadRequest());
        mvc.perform(put("/users/1")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/unknown")).andExpect(status().isNotFound());
        verifyNoInteractions(userClient);
    }
}
