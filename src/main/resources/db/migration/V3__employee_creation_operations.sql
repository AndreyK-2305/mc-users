CREATE TABLE employee_creation_operations (
    operation_id VARCHAR(36) NOT NULL PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    restaurant_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_employee_operation_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT fk_employee_operation_employee FOREIGN KEY (employee_id) REFERENCES users (id)
) ENGINE=InnoDB;
