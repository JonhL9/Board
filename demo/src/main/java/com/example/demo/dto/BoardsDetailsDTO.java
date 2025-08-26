package com.example.demo.dto;

import java.util.List;

public record BoardsDetailsDTO(Long id,
                               String name,
                               List<BoardColumnDTO> columns) {
}
