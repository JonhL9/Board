package com.example.demo.service;

import com.example.demo.dto.BoardsDetailsDTO;
import com.example.demo.persistence.dao.BoardColumnDAO;
import com.example.demo.persistence.dao.BoardDAO;
import com.example.demo.persistence.entity.BoardColumnEntity;
import com.example.demo.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class BoardColumnQueryService {
    private final Connection connection;

    public BoardColumnQueryService(Connection connection) {
        this.connection = connection;
    }

    public Optional<BoardColumnEntity> findById(final Long id) throws SQLException {
        var dao = new BoardColumnDAO(connection);
        return dao.findById(id);
    }
}
