package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingMapper;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.BadRequestException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;
    private final ItemRequestRepository requestRepository;

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден: " + userId));
    }

    @Override
    @Transactional
    public ItemDto create(Long userId, ItemDto dto) {
        User owner = getUser(userId);
        Item item = ItemMapper.toItem(dto);
        item.setOwner(owner);
        if (dto.getRequestId() != null) {
            item.setRequest(requestRepository.findById(dto.getRequestId())
                    .orElseThrow(() -> new NotFoundException("Запрос не найден: " + dto.getRequestId())));
        }
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    @Transactional
    public ItemDto update(Long userId, Long itemId, ItemDto dto) {
        getUser(userId);
        Item item = getItem(itemId);
        if (!item.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("Редактировать вещь может только владелец");
        }
        if (dto.getName() != null && !dto.getName().isBlank()) {
            item.setName(dto.getName());
        }
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            item.setDescription(dto.getDescription());
        }
        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    public ItemDetailsDto getById(Long userId, Long itemId) {
        Item item = getItem(itemId);
        boolean isOwner = item.getOwner().getId().equals(userId);
        return toDetails(List.of(item), isOwner).getFirst();
    }

    @Override
    public List<ItemDetailsDto> getByOwner(Long userId) {
        getUser(userId);
        return toDetails(itemRepository.findByOwner_IdOrderById(userId), true);
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return itemRepository.search(text).stream().map(ItemMapper::toItemDto).toList();
    }

    @Override
    @Transactional
    public CommentDto addComment(Long userId, Long itemId, CommentDto dto) {
        User author = getUser(userId);
        Item item = getItem(itemId);
        LocalDateTime now = LocalDateTime.now();
        if (!bookingRepository.existsByBooker_IdAndItem_IdAndStatusAndEndBefore(
                userId, itemId, BookingStatus.APPROVED, now)) {
            throw new BadRequestException("Отзыв можно оставить только после окончания аренды вещи");
        }
        Comment comment = CommentMapper.toComment(dto, item, author, now);
        return CommentMapper.toCommentDto(commentRepository.save(comment));
    }

    private Item getItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь не найдена: " + itemId));
    }

    private List<ItemDetailsDto> toDetails(List<Item> items, boolean withBookings) {
        List<Long> ids = items.stream().map(Item::getId).toList();
        Map<Long, List<CommentDto>> comments = commentRepository.findByItem_IdIn(ids).stream()
                .collect(Collectors.groupingBy(c -> c.getItem().getId(),
                        Collectors.mapping(CommentMapper::toCommentDto, Collectors.toList())));
        Map<Long, List<Booking>> bookings = withBookings
                ? bookingRepository.findByItem_IdInAndStatus(ids, BookingStatus.APPROVED).stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()))
                : Map.of();
        LocalDateTime now = LocalDateTime.now();
        return items.stream().map(item -> {
            ItemDetailsDto dto = ItemMapper.toDetailsDto(item);
            dto.setComments(comments.getOrDefault(item.getId(), List.of()));
            List<Booking> itemBookings = bookings.getOrDefault(item.getId(), List.of());
            itemBookings.stream()
                    .filter(b -> !b.getStart().isAfter(now))
                    .max(Comparator.comparing(Booking::getStart))
                    .ifPresent(b -> dto.setLastBooking(BookingMapper.toShortDto(b)));
            itemBookings.stream()
                    .filter(b -> b.getStart().isAfter(now))
                    .min(Comparator.comparing(Booking::getStart))
                    .ifPresent(b -> dto.setNextBooking(BookingMapper.toShortDto(b)));
            return dto;
        }).toList();
    }
}
