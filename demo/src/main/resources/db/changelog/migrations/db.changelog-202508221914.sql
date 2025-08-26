--liquibase formatted sql
--changeset jonh:202408191938
--comment: cards table create

CREATE TABLE CARDS(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    board_column_id bigint not null,
    constraint boards_columns__cards_fk foreign key (board_column_id) references BOARDS_COLUMNS(id) on delete cascade
) ENGINE=InnoDB;
--rollback DROP TABLE CARDS