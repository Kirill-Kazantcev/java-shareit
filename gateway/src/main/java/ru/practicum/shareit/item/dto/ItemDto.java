package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import ru.practicum.shareit.user.dto.Create;

@Data
public class ItemDto {
    private Long id;

    @NotBlank(groups = Create.class)
    @Size(max = 255)
    private String name;

    @NotBlank(groups = Create.class)
    @Size(max = 1000)
    private String description;

    @NotNull(groups = Create.class)
    private Boolean available;

    private Long requestId;
}
