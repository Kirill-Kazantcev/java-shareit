package ru.practicum.shareit.request;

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

@WebMvcTest(ItemRequestController.class)
class ItemRequestControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ItemRequestClient requestClient;

    @Test
    void validRequestsAreForwarded() throws Exception {
        mvc.perform(post("/requests").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{\"description\":\"a\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/requests").header(USER_HEADER, 1)).andExpect(status().isOk());
        mvc.perform(get("/requests/all").header(USER_HEADER, 1)).andExpect(status().isOk());
        mvc.perform(get("/requests/2").header(USER_HEADER, 1)).andExpect(status().isOk());

        verify(requestClient).create(eq(1L), any());
        verify(requestClient).getOwn(1L);
        verify(requestClient).getOthers(1L);
        verify(requestClient).getById(1L, 2L);
    }

    @Test
    void emptyDescriptionIsRejected() throws Exception {
        mvc.perform(post("/requests").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(requestClient);
    }
}
