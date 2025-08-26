--liquibase formatted sql
--changeset jonh:202408191938
--comment: blocks table create

CREATE TABLE BLOCKS(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    block_reason varchar(255) not null,
    unblocked_at TIMESTAMP NULL,
    unblock_reason varchar(255) not null,
    card_id BIGINT NOT NULL,
    CONSTRAINT cards__blocks_fk FOREIGN KEY (card_id) references CARDS(id) on delete cascade
) ENGINE=InnoDB;
--rollback DROP TABLE BLOCKS