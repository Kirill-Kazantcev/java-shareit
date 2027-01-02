package ru.practicum.shareit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public abstract class AbstractServiceTest {
    @Autowired
    protected UserService userService;
    @Autowired
    protected ItemService itemService;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected ItemRepository itemRepository;
    @Autowired
    protected BookingRepository bookingRepository;

    protected Long createUser(String name) {
        UserDto dto = new UserDto();
        dto.setName(name);
        dto.setEmail(name + "@mail.ru");
        return userService.create(dto).getId();
    }

    protected ItemDto itemDto(String name, Long requestId) {
        ItemDto dto = new ItemDto();
        dto.setName(name);
        dto.setDescription("Описание: " + name);
        dto.setAvailable(true);
        dto.setRequestId(requestId);
        return dto;
    }

    protected Long createItem(Long ownerId, String name) {
        return itemService.create(ownerId, itemDto(name, null)).getId();
    }

    protected Long saveBooking(Long itemId, Long bookerId, int startDays, BookingStatus status) {
        Booking booking = new Booking();
        booking.setItem(itemRepository.findById(itemId).orElseThrow());
        booking.setBooker(userRepository.findById(bookerId).orElseThrow());
        booking.setStart(LocalDateTime.now().plusDays(startDays));
        booking.setEnd(LocalDateTime.now().plusDays(startDays).plusHours(1));
        booking.setStatus(status);
        return bookingRepository.save(booking).getId();
    }
}
