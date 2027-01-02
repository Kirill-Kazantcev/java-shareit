package ru.practicum.shareit.booking;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByBooker_Id(Long userId, Sort sort);

    List<Booking> findByBooker_IdAndStartBeforeAndEndAfter(Long userId, LocalDateTime start, LocalDateTime end, Sort sort);

    List<Booking> findByBooker_IdAndEndBefore(Long userId, LocalDateTime end, Sort sort);

    List<Booking> findByBooker_IdAndStartAfter(Long userId, LocalDateTime start, Sort sort);

    List<Booking> findByBooker_IdAndStatus(Long userId, BookingStatus status, Sort sort);

    List<Booking> findByItem_Owner_Id(Long userId, Sort sort);

    List<Booking> findByItem_Owner_IdAndStartBeforeAndEndAfter(Long userId, LocalDateTime start, LocalDateTime end, Sort sort);

    List<Booking> findByItem_Owner_IdAndEndBefore(Long userId, LocalDateTime end, Sort sort);

    List<Booking> findByItem_Owner_IdAndStartAfter(Long userId, LocalDateTime start, Sort sort);

    List<Booking> findByItem_Owner_IdAndStatus(Long userId, BookingStatus status, Sort sort);

    List<Booking> findByItem_IdInAndStatus(List<Long> itemIds, BookingStatus status);

    boolean existsByBooker_IdAndItem_IdAndStatusAndEndBefore(Long bookerId, Long itemId,
                                                             BookingStatus status, LocalDateTime end);
}
