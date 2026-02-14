CREATE TABLE kanban_column (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    position INTEGER NOT NULL,
    board_id VARCHAR(36) NOT NULL,
    CONSTRAINT fk_column_board FOREIGN KEY (board_id) REFERENCES board(id) ON DELETE CASCADE
);

CREATE INDEX idx_column_board_id ON kanban_column(board_id);
CREATE INDEX idx_column_position ON kanban_column(position);

