package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookingState;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private BookingClient bookingClient;

    private String booking(LocalDateTime start, LocalDateTime end) {
        return "{\"itemId\":1,\"start\":\"" + start + "\",\"end\":\"" + end + "\"}";
    }

    @Test
    void validRequestsAreForwarded() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        mvc.perform(post("/bookings").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content(booking(start, start.plusDays(1))))
                .andExpect(status().isOk());
        mvc.perform(patch("/bookings/2").header(USER_HEADER, 1).param("approved", "true"))
                .andExpect(status().isOk());
        mvc.perform(get("/bookings/2").header(USER_HEADER, 1)).andExpect(status().isOk());
        mvc.perform(get("/bookings").header(USER_HEADER, 1)).andExpect(status().isOk());
        mvc.perform(get("/bookings/owner").header(USER_HEADER, 1).param("state", "past"))
                .andExpect(status().isOk());

        verify(bookingClient).create(eq(1L), any());
        verify(bookingClient).approve(1L, 2L, true);
        verify(bookingClient).getById(1L, 2L);
        verify(bookingClient).getByBooker(1L, BookingState.ALL);
        verify(bookingClient).getByOwner(1L, BookingState.PAST);
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        mvc.perform(post("/bookings").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content(booking(start, start)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/bookings").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON)
                        .content(booking(start.minusDays(3), start)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/bookings").header(USER_HEADER, 1).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/bookings").header(USER_HEADER, 1).param("state", "WRONG"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unknown state: WRONG"));
        verifyNoInteractions(bookingClient);
    }
}
