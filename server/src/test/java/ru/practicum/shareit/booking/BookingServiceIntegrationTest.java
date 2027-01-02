package ru.practicum.shareit.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.practicum.shareit.AbstractServiceTest;
import ru.practicum.shareit.booking.dto.BookingCreateDto;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceIntegrationTest extends AbstractServiceTest {
    @Autowired
    private BookingService bookingService;

    private Long owner;
    private Long booker;
    private Long item;

    @BeforeEach
    void setUp() {
        owner = createUser("owner");
        booker = createUser("booker");
        item = createItem(owner, "Дрель");
    }

    private BookingCreateDto request(Long itemId) {
        BookingCreateDto dto = new BookingCreateDto();
        dto.setItemId(itemId);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(LocalDateTime.now().plusDays(2));
        return dto;
    }

    @Test
    void createAndApprove() {
        Long id = bookingService.create(booker, request(item)).getId();

        assertThrows(ForbiddenException.class, () -> bookingService.approve(booker, id, true));
        assertEquals(BookingStatus.APPROVED, bookingService.approve(owner, id, true).getStatus());
        assertThrows(BadRequestException.class, () -> bookingService.approve(owner, id, false));
    }

    @Test
    void createValidation() {
        assertThrows(BadRequestException.class, () -> bookingService.create(owner, request(item)));
        assertThrows(NotFoundException.class, () -> bookingService.create(booker, request(999L)));
        BookingCreateDto wrongDates = request(item);
        wrongDates.setEnd(wrongDates.getStart());
        assertThrows(BadRequestException.class, () -> bookingService.create(booker, wrongDates));
        itemRepository.findById(item).orElseThrow().setAvailable(false);
        assertThrows(BadRequestException.class, () -> bookingService.create(booker, request(item)));
    }

    @Test
    void getById() {
        Long id = saveBooking(item, booker, 1, BookingStatus.WAITING);
        Long other = createUser("other");

        assertEquals(id, bookingService.getById(owner, id).getId());
        assertEquals(id, bookingService.getById(booker, id).getId());
        assertThrows(ForbiddenException.class, () -> bookingService.getById(other, id));
        assertThrows(NotFoundException.class, () -> bookingService.getById(owner, 999L));
    }

    @Test
    void listsFilteredByState() {
        saveBooking(item, booker, -2, BookingStatus.APPROVED);
        saveBooking(item, booker, 1, BookingStatus.WAITING);
        saveBooking(item, booker, 2, BookingStatus.REJECTED);
        int[] expected = {3, 0, 1, 2, 1, 1};
        BookingState[] states = {BookingState.ALL, BookingState.CURRENT, BookingState.PAST,
            BookingState.FUTURE, BookingState.WAITING, BookingState.REJECTED};

        for (int i = 0; i < states.length; i++) {
            assertEquals(expected[i], bookingService.getByBooker(booker, states[i]).size(), states[i].name());
            assertEquals(expected[i], bookingService.getByOwner(owner, states[i]).size(), states[i].name());
        }
        assertThrows(NotFoundException.class, () -> bookingService.getByOwner(999L, BookingState.ALL));
    }
}
