package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {
    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private BookingService bookingService;

    @Test
    void allEndpoints() throws Exception {
        BookingDto booking = new BookingDto();
        booking.setId(1L);
        when(bookingService.create(eq(1L), any())).thenReturn(booking);
        when(bookingService.approve(anyLong(), anyLong(), anyBoolean())).thenReturn(booking);
        when(bookingService.getById(1L, 1L)).thenReturn(booking);
        when(bookingService.getByBooker(1L, BookingState.ALL)).thenReturn(List.of(booking));
        when(bookingService.getByOwner(1L, BookingState.PAST)).thenReturn(List.of(booking));

        mvc.perform(post("/bookings").header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.id").value(1));
        mvc.perform(patch("/bookings/1").header(USER_HEADER, 1).param("approved", "true"))
                .andExpect(status().isOk());
        mvc.perform(get("/bookings/1").header(USER_HEADER, 1)).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get("/bookings").header(USER_HEADER, 1)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/bookings/owner").header(USER_HEADER, 1).param("state", "PAST"))
                .andExpect(jsonPath("$.length()").value(1));
    }
}
