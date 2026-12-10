ALTER TABLE contracts
    ADD COLUMN department_id BIGINT NULL,
    ADD COLUMN role VARCHAR(100) NULL;

UPDATE contracts
SET department_id = (SELECT MIN(id) FROM departments),
    role = 'Unassigned'
WHERE department_id IS NULL;

ALTER TABLE contracts
    MODIFY department_id BIGINT NOT NULL,
    MODIFY role VARCHAR(100) NOT NULL,
    ADD CONSTRAINT fk_contract_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id);
