CREATE TABLE task (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    position INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL,
    due_date TIMESTAMP,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    column_id VARCHAR(36) NOT NULL,
    CONSTRAINT fk_task_column FOREIGN KEY (column_id) REFERENCES kanban_column(id) ON DELETE CASCADE
);

CREATE INDEX idx_task_column_id ON task(column_id);
CREATE INDEX idx_task_position ON task(position);
CREATE INDEX idx_task_due_date ON task(due_date);

