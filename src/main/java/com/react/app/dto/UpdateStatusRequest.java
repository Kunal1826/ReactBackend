package com.react.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @NotBlank
    private String status;   // IN_PROGRESS, RESOLVED, CLOSED, REOPENED

    private String note;     // Optional resolution note
}
