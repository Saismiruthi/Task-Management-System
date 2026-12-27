package com.example.taskmanagement.dto;

import java.util.List;

public record TaskPageResponseDTO(List<TaskResponseDTO> items, String nextCursor) { }
