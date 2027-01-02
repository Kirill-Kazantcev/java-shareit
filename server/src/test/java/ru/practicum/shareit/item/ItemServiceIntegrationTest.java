package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.AbstractServiceTest;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemServiceIntegrationTest extends AbstractServiceTest {

    @Test
    void getByOwnerReturnsBookingsAndComments() {
        Long owner = createUser("owner");
        Long booker = createUser("booker");
        Long item = createItem(owner, "Дрель");
        Long last = saveBooking(item, booker, -2, BookingStatus.APPROVED);
        Long next = saveBooking(item, booker, 2, BookingStatus.APPROVED);
        CommentDto comment = new CommentDto();
        comment.setText("Отлично");
        itemService.addComment(booker, item, comment);

        List<ItemDetailsDto> items = itemService.getByOwner(owner);

        assertEquals(1, items.size());
        assertEquals(last, items.getFirst().getLastBooking().getId());
        assertEquals(next, items.getFirst().getNextBooking().getId());
        assertEquals("booker", items.getFirst().getComments().getFirst().getAuthorName());
        assertNull(itemService.getById(booker, item).getNextBooking());
    }

    @Test
    void createWithUnknownRequestOrUserFails() {
        Long owner = createUser("owner");

        assertThrows(NotFoundException.class, () -> itemService.create(owner, itemDto("Дрель", 999L)));
        assertThrows(NotFoundException.class, () -> createItem(999L, "Дрель"));
    }

    @Test
    void updateOnlyByOwner() {
        Long owner = createUser("owner");
        Long other = createUser("other");
        Long item = createItem(owner, "Дрель");
        ItemDto patch = new ItemDto();
        patch.setName("Пила");
        patch.setDescription("Острая");
        patch.setAvailable(false);

        assertThrows(ForbiddenException.class, () -> itemService.update(other, item, patch));
        ItemDto updated = itemService.update(owner, item, patch);

        assertEquals("Пила", updated.getName());
        assertFalse(updated.getAvailable());
    }

    @Test
    void searchFindsOnlyMatchingItems() {
        createItem(createUser("owner"), "Дрель");

        assertEquals(1, itemService.search("дрЕль").size());
        assertTrue(itemService.search(" ").isEmpty());
        assertTrue(itemService.search("пила").isEmpty());
    }

    @Test
    void commentWithoutFinishedBookingFails() {
        Long owner = createUser("owner");
        Long other = createUser("other");
        Long item = createItem(owner, "Дрель");
        CommentDto comment = new CommentDto();
        comment.setText("Отлично");

        assertThrows(BadRequestException.class, () -> itemService.addComment(other, item, comment));
    }
}
