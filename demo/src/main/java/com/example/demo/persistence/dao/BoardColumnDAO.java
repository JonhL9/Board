package com.example.demo.persistence.dao;

import com.example.demo.dto.BoardColumnDTO;
import com.example.demo.persistence.entity.BoardColumnEntity;
import com.example.demo.persistence.entity.BoardColumnKindEnum;
import com.example.demo.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.isNull;

@AllArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public BoardColumnDAO(Connection connection) {
        this.connection = connection;
    }

    public BoardColumnEntity insert(final BoardColumnEntity entity) throws SQLException {
        var sql = "INSERT INTO BOARDS_COLUMNS (name, `order`, kind, board_id) VALUES (?,?,?,?);";
        try(var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            var i = 1;
            statement.setString(i ++, entity.getName());
            statement.setInt(i ++, entity.getOrder());
            statement.setString(i ++, entity.getKind().name());
            statement.setLong(i, entity.getBoard().getId());
            statement.executeUpdate();
            try (var rs = statement.getGeneratedKeys()){
                if (rs.next()){
                    entity.setId(rs.getLong(1));
                }
            }
            return entity;
        }

    }

    public List<BoardColumnEntity> findByBoardId(final Long board_id) throws SQLException{
        List<BoardColumnEntity> entities = new ArrayList<>();
        var sql = "SELECT id, name, `order`, kind FROM BOARDS_COLUMNS WHERE board_id = ? ORDER BY `order`";
        try (var statament = connection.prepareStatement(sql)){
            statament.setLong(1, board_id);
            statament.executeQuery();
            var resultSet = statament.getResultSet();
            while (resultSet.next()){
                var entity = new BoardColumnEntity();
                entity.setId(resultSet.getLong("id"));
                entity.setName(resultSet.getString("name"));
                entity.setOrder(resultSet.getInt("order"));
                var kind = resultSet.getString("kind");
                entity.setKind(BoardColumnKindEnum.findByName(kind));
                entities.add(entity);
            }
            return entities;
        }
    }

    public List<BoardColumnDTO> findByBoardIdWithDetails(final Long board_id) throws SQLException{
        List<BoardColumnDTO> dtos = new ArrayList<>();
        var sql = """
                SELECT bc.id,
                       bc.name,
                       bc.kind,
                       (SELECT COUNT(c.id)
                               FROM CARDS c
                              WHERE c.board_column_id = bc.id) cards_amount
                  FROM BOARDS_COLUMNS bc
                 WHERE board_id = ?
                 ORDER BY `order`;
                """;
        try (var statament = connection.prepareStatement(sql)){
            statament.setLong(1, board_id);
            statament.executeQuery();
            var resultSet = statament.getResultSet();
            while (resultSet.next()){
                var dto = new BoardColumnDTO(resultSet.getLong("bc.id"),
                        resultSet.getString("bc.name"),
                        BoardColumnKindEnum.findByName(resultSet.getString("bc.kind")),
                        resultSet.getInt("cards_amount"));
                dtos.add(dto);
            }
            return dtos;
        }
    }

    public Optional<BoardColumnEntity> findById(final Long board_id) throws SQLException{
        //List<BoardColumnEntity> entities = new ArrayList<>();
        var sql = """
        SELECT bc.name,
               bc.kind,
               c.id,
               c.title,
               c.description
          FROM BOARDS_COLUMNS bc
          LEFT JOIN CARDS c
            ON c.board_column_id = bc.id
         WHERE bc.id = ?;
        """;
        try (var statament = connection.prepareStatement(sql)){
            statament.setLong(1, board_id);
            statament.executeQuery();
            var resultSet = statament.getResultSet();
            if (resultSet.next()){
                var entity = new BoardColumnEntity();
                entity.setName(resultSet.getString("bc.name"));
                var kind = resultSet.getString("bc.kind");
                entity.setKind(BoardColumnKindEnum.findByName(kind));
                //entities.add(entity);
                do{
                    if(isNull(resultSet.getString("c.title"))){
                        break;
                    }
                    var card = new CardEntity();
                    card.setId(resultSet.getLong("c.id"));
                    card.setTitle(resultSet.getString("c.title"));
                    card.setDescription(resultSet.getString("c.description"));
                    entity.getCards().add(card);
                } while (resultSet.next());
                return Optional.of(entity);
            }
            return Optional.empty();
        }
    }


}
