package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDto {
    private Long id;

    @NotBlank(groups = Create.class)
    @Size(max = 255)
    private String name;

    @NotBlank(groups = Create.class)
    @Email
    @Size(max = 512)
    private String email;
}
