package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UserService userService;

    @Test
    void allEndpoints() throws Exception {
        UserDto user = new UserDto();
        user.setId(1L);
        when(userService.create(any())).thenReturn(user);
        when(userService.update(eq(1L), any())).thenReturn(user);
        when(userService.getById(1L)).thenReturn(user);
        when(userService.getAll()).thenReturn(List.of(user));

        mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(patch("/users/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        mvc.perform(get("/users/1")).andExpect(status().isOk());
        mvc.perform(get("/users")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(delete("/users/1")).andExpect(status().isOk());
        verify(userService).delete(1L);
    }

    @Test
    void errors() throws Exception {
        when(userService.getById(1L)).thenThrow(new NotFoundException("нет"));
        when(userService.getById(2L)).thenThrow(new ConflictException("занят"));
        when(userService.getById(3L)).thenThrow(new ForbiddenException("нельзя"));
        when(userService.getById(4L)).thenThrow(new BadRequestException("плохо"));
        when(userService.getById(5L)).thenThrow(new IllegalStateException("сбой"));

        mvc.perform(get("/users/1")).andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("нет"));
        mvc.perform(get("/users/2")).andExpect(status().isConflict());
        mvc.perform(get("/users/3")).andExpect(status().isForbidden());
        mvc.perform(get("/users/4")).andExpect(status().isBadRequest());
        mvc.perform(get("/users/5")).andExpect(status().isInternalServerError());
        mvc.perform(put("/users/1")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/unknown")).andExpect(status().isNotFound());
    }
}
