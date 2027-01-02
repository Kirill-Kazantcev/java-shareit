package ru.practicum.shareit.booking;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookItemRequestDtoJsonTest {
    @Autowired
    private JacksonTester<BookItemRequestDto> json;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void serializesOnlyRequestFields() throws IOException {
        LocalDateTime start = LocalDateTime.of(2030, 1, 2, 10, 30, 15);

        var result = json.write(new BookItemRequestDto(1L, start, start.plusDays(1)));

        assertThat(result).extractingJsonPathStringValue("$.start").isEqualTo("2030-01-02T10:30:15");
        assertThat(result).doesNotHaveJsonPath("$.periodValid");
    }

    @Test
    void endMustBeAfterStart() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        assertThat(validator.validate(new BookItemRequestDto(1L, start, start))).hasSize(1);
        assertThat(validator.validate(new BookItemRequestDto(1L, start, start.plusDays(1)))).isEmpty();
    }
}
