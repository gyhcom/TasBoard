-- TaskBoard 초기 스키마 생성

-- 사용자 테이블
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 보드 테이블  
CREATE TABLE boards (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 보드 컬럼 테이블
CREATE TABLE board_columns (
    id BIGSERIAL PRIMARY KEY,
    board_id BIGINT NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    order_index INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 태스크 테이블
CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    board_id BIGINT NOT NULL REFERENCES boards(id) ON DELETE CASCADE,
    column_id BIGINT NOT NULL REFERENCES board_columns(id) ON DELETE CASCADE,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'IN_PROGRESS', 'DONE')),
    due_date TIMESTAMP,
    tags TEXT[], -- PostgreSQL 배열 타입 사용
    assignee_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스 생성 (성능 최적화)
CREATE INDEX idx_boards_owner_id ON boards(owner_id);
CREATE INDEX idx_board_columns_board_id ON board_columns(board_id);
CREATE INDEX idx_tasks_board_id ON tasks(board_id);
CREATE INDEX idx_tasks_column_id ON tasks(column_id);
CREATE INDEX idx_tasks_assignee_id ON tasks(assignee_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);

-- 기본 데이터 삽입 (개발/테스트용)
INSERT INTO users (email, password_hash) VALUES 
('admin@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.'); -- password: 'password'

INSERT INTO boards (name, owner_id) VALUES 
('개발 프로젝트', 1),
('개인 할 일', 1);

INSERT INTO board_columns (board_id, name, order_index) VALUES 
(1, 'To Do', 0),
(1, 'In Progress', 1), 
(1, 'Done', 2),
(2, 'Backlog', 0),
(2, 'Working', 1),
(2, 'Completed', 2);

INSERT INTO tasks (board_id, column_id, title, description, priority, status, tags) VALUES 
(1, 1, 'API 설계', 'REST API 스펙 문서 작성', 'HIGH', 'OPEN', ARRAY['backend', 'api']),
(1, 2, '데이터베이스 설계', 'ERD 작성 및 테이블 생성', 'MEDIUM', 'IN_PROGRESS', ARRAY['database', 'schema']),
(1, 3, '프로젝트 초기 설정', 'Spring Boot 프로젝트 생성', 'HIGH', 'DONE', ARRAY['setup', 'spring']);