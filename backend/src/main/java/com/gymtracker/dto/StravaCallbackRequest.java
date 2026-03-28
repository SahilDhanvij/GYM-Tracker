package com.gymtracker.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StravaCallbackRequest {

    @NotBlank
    private String code;
}
