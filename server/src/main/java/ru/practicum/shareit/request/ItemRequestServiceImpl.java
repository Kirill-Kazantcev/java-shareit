package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemRequestServiceImpl implements ItemRequestService {
    private final ItemRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    @Transactional
    public ItemRequestDto create(Long userId, ItemRequestDto dto) {
        User requestor = getUser(userId);
        ItemRequest request = ItemRequestMapper.toItemRequest(dto, requestor, LocalDateTime.now());
        return ItemRequestMapper.toDto(requestRepository.save(request), List.of());
    }

    @Override
    public List<ItemRequestDto> getOwn(Long userId) {
        getUser(userId);
        return withItems(requestRepository.findByRequestor_IdOrderByCreatedDesc(userId));
    }

    @Override
    public List<ItemRequestDto> getOthers(Long userId) {
        getUser(userId);
        return withItems(requestRepository.findByRequestor_IdNotOrderByCreatedDesc(userId));
    }

    @Override
    public ItemRequestDto getById(Long userId, Long requestId) {
        getUser(userId);
        ItemRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос не найден: " + requestId));
        return withItems(List.of(request)).getFirst();
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден: " + userId));
    }

    private List<ItemRequestDto> withItems(List<ItemRequest> requests) {
        List<Long> ids = requests.stream().map(ItemRequest::getId).toList();
        Map<Long, List<Item>> items = itemRepository.findByRequest_IdIn(ids).stream()
                .collect(Collectors.groupingBy(item -> item.getRequest().getId()));
        return requests.stream()
                .map(r -> ItemRequestMapper.toDto(r, items.getOrDefault(r.getId(), List.of())))
                .toList();
    }
}
