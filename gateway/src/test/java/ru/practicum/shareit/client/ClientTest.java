package ru.practicum.shareit.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.booking.BookingClient;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingState;
import ru.practicum.shareit.item.ItemClient;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.ItemRequestClient;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserClient;
import ru.practicum.shareit.user.dto.UserDto;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ClientTest {
    private static final String URL = "http://server";

    private MockRestServiceServer server;
    private UserClient users;
    private ItemClient items;
    private BookingClient bookings;
    private ItemRequestClient requests;

    private RestTemplate template;

    /** Настоящий builder, но созданный им RestTemplate подключён к заглушке сервера. */
    private RestTemplateBuilder builder() {
        return new RestTemplateBuilder(rest -> {
            template = rest;
        });
    }

    private <T extends BaseClient> T client(Supplier<T> factory) {
        T client = factory.get();
        server = MockRestServiceServer.bindTo(template).build();
        return client;
    }

    private void check(HttpMethod httpMethod, String path, Supplier<ResponseEntity<Object>> call) {
        server.reset();
        server.expect(requestTo(URL + path)).andExpect(method(httpMethod))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        assertEquals(HttpStatus.OK, call.get().getStatusCode());
        server.verify();
    }

    @BeforeEach
    void setUp() {
        template = null;
    }

    @Test
    void userRequests() {
        users = client(() -> new UserClient(URL, builder()));

        check(HttpMethod.POST, "/users", () -> users.create(new UserDto()));
        check(HttpMethod.PATCH, "/users/1", () -> users.update(1, new UserDto()));
        check(HttpMethod.GET, "/users/1", () -> users.getById(1));
        check(HttpMethod.GET, "/users", () -> users.getAll());
        check(HttpMethod.DELETE, "/users/1", () -> users.deleteById(1));
    }

    @Test
    void itemRequests() {
        items = client(() -> new ItemClient(URL, builder()));

        check(HttpMethod.POST, "/items", () -> items.create(1, new ItemDto()));
        check(HttpMethod.PATCH, "/items/2", () -> items.update(1, 2, new ItemDto()));
        check(HttpMethod.GET, "/items/2", () -> items.getById(null, 2));
        check(HttpMethod.GET, "/items", () -> items.getByOwner(1));
        check(HttpMethod.GET, "/items/search?text=a", () -> items.search("a"));
        check(HttpMethod.POST, "/items/2/comment", () -> items.addComment(1, 2, new CommentDto()));
    }

    @Test
    void bookingRequests() {
        bookings = client(() -> new BookingClient(URL, builder()));

        check(HttpMethod.POST, "/bookings", () -> bookings.create(1, new BookItemRequestDto()));
        check(HttpMethod.PATCH, "/bookings/2?approved=true", () -> bookings.approve(1, 2, true));
        check(HttpMethod.GET, "/bookings/2", () -> bookings.getById(1, 2));
        check(HttpMethod.GET, "/bookings?state=ALL", () -> bookings.getByBooker(1, BookingState.ALL));
        check(HttpMethod.GET, "/bookings/owner?state=PAST", () -> bookings.getByOwner(1, BookingState.PAST));
    }

    @Test
    void itemRequestRequestsAndServerError() {
        requests = client(() -> new ItemRequestClient(URL, builder()));

        check(HttpMethod.POST, "/requests", () -> requests.create(1, new ItemRequestDto()));
        check(HttpMethod.GET, "/requests", () -> requests.getOwn(1));
        check(HttpMethod.GET, "/requests/all", () -> requests.getOthers(1));
        check(HttpMethod.GET, "/requests/2", () -> requests.getById(1, 2));

        server.reset();
        server.expect(requestTo(URL + "/requests/3")).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertEquals(HttpStatus.NOT_FOUND, requests.getById(1, 3).getStatusCode());
    }
}
