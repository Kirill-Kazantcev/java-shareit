package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.AbstractServiceTest;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceIntegrationTest extends AbstractServiceTest {

    @Test
    void createAndGet() {
        Long id = createUser("anna");

        assertEquals("anna@mail.ru", userService.getById(id).getEmail());
        assertEquals(1, userService.getAll().size());
        assertThrows(ConflictException.class, () -> createUser("anna"));
    }

    @Test
    void update() {
        Long id = createUser("anna");
        createUser("boris");
        UserDto patch = new UserDto();
        patch.setName("Анна");
        patch.setEmail("new@mail.ru");

        UserDto updated = userService.update(id, patch);

        assertEquals("Анна", updated.getName());
        assertEquals("new@mail.ru", updated.getEmail());
        patch.setEmail("boris@mail.ru");
        assertThrows(ConflictException.class, () -> userService.update(id, patch));
        assertThrows(NotFoundException.class, () -> userService.update(999L, patch));
    }

    @Test
    void delete() {
        Long id = createUser("anna");

        userService.delete(id);

        assertThrows(NotFoundException.class, () -> userService.getById(id));
    }
}
