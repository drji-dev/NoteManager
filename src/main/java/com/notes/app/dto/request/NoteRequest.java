package com.notes.app.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Data
public class NoteRequest {
    
    @NotBlank(message = "Поле не может быть пустым")
    private String title;

    @NotBlank(message = "Поле не может быть пустым")
    private String content;

    private String tagName;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Цвет должен быть в формате #RRGGBB")
    private String tagColor;

}
