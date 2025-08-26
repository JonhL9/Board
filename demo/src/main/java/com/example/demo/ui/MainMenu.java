package com.example.demo.ui;

import com.example.demo.persistence.entity.BoardColumnEntity;
import com.example.demo.persistence.entity.BoardColumnKindEnum;
import com.example.demo.persistence.entity.BoardEntity;
import com.example.demo.service.BoardQueryService;
import com.example.demo.service.BoardService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static com.example.demo.persistence.config.connectionConfig.getConnection;

public class MainMenu {
    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    public void execute() throws SQLException {
        System.out.println("Escolha uma opção");
        var option = -1;

        while(true){
            System.out.println("1 - Criar um novo board");
            System.out.println("2 - Selecionar um board existente");
            System.out.println("3 - Excluir um board");
            System.out.println("4 - Sair");
            option = scanner.nextInt();

            switch (option){
                case 1 -> createBoard();
                case 2 -> selectBoard();
                case 3 -> deleteBoard();
                case 4 -> System.exit(0);
                default -> System.out.println("Dado inválido.");
            }
        }
    }


    private void deleteBoard() throws SQLException {
        System.out.println("Informe o id do board a ser excluido.");
        var id = scanner.nextLong();
        try(var connection = getConnection()){
            var service = new BoardService(connection);
            if(service.delete(id)){
                System.out.printf("O board %s foi excluido\n", id);
            }
            else {
                System.out.printf("Não foi encontrado um board com id %s\n", id);
            }

        }
    }

    private void selectBoard() throws SQLException {
        System.out.println("Informe o id do board que deseja selecionar.");
        var id = scanner.nextLong();
        try(var connection = getConnection()){
            var queryService = new BoardQueryService(connection);
            var optinal = queryService.findById(id);
            if(optinal.isPresent()){
                var boardMenu = new BoardMenu(optinal.get());
                boardMenu.execute();
            }else{
                System.out.printf("Não foi encontrado um board com id %d\n", id);
            }
        }
    }

    private void createBoard() throws SQLException {
        var entity = new BoardEntity();
        System.out.println("Informe o nome do novo board");
        entity.setName(scanner.next());

        System.out.println("Digite a quantidade colunas adicionais (3 por padrão)");
        var addition = scanner.nextInt();

        List<BoardColumnEntity> columns = new ArrayList<>();

        System.out.println("Informe o nome da coluna inicial");

        var initialColumnName = scanner.next();
        var initialColumn = createColumn(initialColumnName, BoardColumnKindEnum.INITIAL, 0);
        columns.add(initialColumn);

        for (int i =0; i < addition; i++){
            System.out.println("Informe o nome da coluna seguinte");
            var newColumnName = scanner.next();
            var newColumn = createColumn(newColumnName, BoardColumnKindEnum.PENDING, i+1);
            columns.add(newColumn);
        }

        System.out.println("Informe o nome da coluna final");
        var finalColumnName = scanner.next();
        var finalColumn = createColumn(finalColumnName, BoardColumnKindEnum.FINAL, addition+1);
        columns.add(finalColumn);

        System.out.println("Informe o nome da coluna de cancelamento");
        var cancelColumnName = scanner.next();
        var cancelColumn = createColumn(cancelColumnName, BoardColumnKindEnum.CANCEL, addition+2);
        columns.add(cancelColumn);

        entity.setBoardColumns(columns);
        try(var connection = getConnection()){
            var service = new BoardService(connection);
            service.insert(entity);
        }
    }

    private BoardColumnEntity createColumn(final String name, final BoardColumnKindEnum kind, final int order){
        var boardColumn = new BoardColumnEntity();
        boardColumn.setName(name);
        boardColumn.setKind(kind);
        boardColumn.setOrder(order);
        return boardColumn;
    }

}
