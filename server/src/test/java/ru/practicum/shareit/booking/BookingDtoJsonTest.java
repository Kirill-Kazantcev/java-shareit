package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingDtoJsonTest {
    @Autowired
    private JacksonTester<BookingDto> json;

    @Test
    void datesAreSerializedInIsoFormat() throws IOException {
        BookingDto dto = new BookingDto();
        dto.setStart(LocalDateTime.of(2027, 1, 2, 10, 30, 15));
        dto.setStatus(BookingStatus.WAITING);

        assertThat(json.write(dto)).extractingJsonPathStringValue("$.start").isEqualTo("2027-01-02T10:30:15");
        assertThat(json.write(dto)).extractingJsonPathStringValue("$.status").isEqualTo("WAITING");
    }
}
