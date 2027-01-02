package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.practicum.shareit.AbstractServiceTest;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import static org.junit.jupiter.api.Assertions.*;

class ItemRequestServiceIntegrationTest extends AbstractServiceTest {
    @Autowired
    private ItemRequestService requestService;

    private Long createRequest(Long userId) {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setDescription("Нужна дрель");
        return requestService.create(userId, dto).getId();
    }

    @Test
    void requestsWithAnswers() throws InterruptedException {
        Long requestor = createUser("requestor");
        Long owner = createUser("owner");
        Long first = createRequest(requestor);
        Thread.sleep(5);
        Long second = createRequest(requestor);
        Long item = itemService.create(owner, itemDto("Дрель", first)).getId();

        assertEquals(second, requestService.getOwn(requestor).getFirst().getId());
        assertEquals(2, requestService.getOthers(owner).size());
        assertTrue(requestService.getOthers(requestor).isEmpty());
        ItemRequestDto found = requestService.getById(owner, first);
        assertEquals(item, found.getItems().getFirst().getId());
        assertEquals(owner, found.getItems().getFirst().getOwnerId());
    }

    @Test
    void unknownUserOrRequestFails() {
        Long user = createUser("user");

        assertThrows(NotFoundException.class, () -> requestService.getOwn(999L));
        assertThrows(NotFoundException.class, () -> requestService.getById(user, 999L));
    }
}
