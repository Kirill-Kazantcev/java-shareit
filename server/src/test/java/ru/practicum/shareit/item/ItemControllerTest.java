package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
class ItemControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ItemService itemService;

    @Test
    void allEndpoints() throws Exception {
        ItemDto item = new ItemDto();
        item.setId(1L);
        ItemDetailsDto details = new ItemDetailsDto();
        details.setId(1L);
        CommentDto comment = new CommentDto();
        comment.setId(1L);
        when(itemService.create(eq(1L), any())).thenReturn(item);
        when(itemService.update(eq(1L), eq(1L), any())).thenReturn(item);
        when(itemService.getById(1L, 1L)).thenReturn(details);
        when(itemService.getByOwner(1L)).thenReturn(List.of(details));
        when(itemService.search("a")).thenReturn(List.of(item));
        when(itemService.addComment(eq(1L), eq(1L), any())).thenReturn(comment);

        mvc.perform(post("/items").header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.id").value(1));
        mvc.perform(patch("/items/1").header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        mvc.perform(get("/items/1").header(USER_HEADER, 1)).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/items").header(USER_HEADER, 1)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/items/search").param("text", "a")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(post("/items/1/comment").header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.id").value(1));
    }
}
