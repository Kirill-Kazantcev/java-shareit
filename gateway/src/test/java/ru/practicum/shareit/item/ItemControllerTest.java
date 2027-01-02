package ru.practicum.shareit.item;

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

@WebMvcTest(ItemController.class)
class ItemControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ItemClient itemClient;

    @Test
    void validRequestsAreForwarded() throws Exception {
        String item = "{\"name\":\"a\",\"description\":\"b\",\"available\":true}";

        mvc.perform(post("/items").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content(item)).andExpect(status().isOk());
        mvc.perform(patch("/items/2").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isOk());
        mvc.perform(get("/items/2").header(USER_HEADER, 1)).andExpect(status().isOk());
        mvc.perform(get("/items").header(USER_HEADER, 1)).andExpect(status().isOk());
        mvc.perform(get("/items/search").param("text", "a")).andExpect(status().isOk());
        mvc.perform(post("/items/2/comment").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"ok\"}"))
                .andExpect(status().isOk());

        verify(itemClient).create(eq(1L), any());
        verify(itemClient).update(eq(1L), eq(2L), any());
        verify(itemClient).getById(1L, 2L);
        verify(itemClient).getByOwner(1L);
        verify(itemClient).search("a");
        verify(itemClient).addComment(eq(1L), eq(2L), any());
    }

    @Test
    void invalidRequestsAreNotForwarded() throws Exception {
        mvc.perform(post("/items").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"a\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/items")).andExpect(status().isBadRequest());
        mvc.perform(get("/items/search")).andExpect(status().isBadRequest());
        mvc.perform(get("/items/search").param("text", " ")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(post("/items/2/comment").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{\"text\":\" \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(itemClient);
    }
}
