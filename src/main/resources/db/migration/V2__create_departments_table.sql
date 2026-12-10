CREATE TABLE departments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id)
);

INSERT INTO departments (name) VALUES
    ('Finance'),
    ('Human Resources'),
    ('Engineering'),
    ('Sales'),
    ('Marketing'),
    ('Operations'),
    ('Customer Support'),
    ('Legal'),
    ('Product'),
    ('IT');
