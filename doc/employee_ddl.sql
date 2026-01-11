CREATE TABLE employees.employee (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    birth_date DATE NOT NULL,
    gender CHAR(1) CHECK (gender IN ('F', 'M')) NOT NULL,
    hire_date DATE NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL
);

CREATE TABLE employees.department (
    id SERIAL PRIMARY KEY,
    dept_name VARCHAR(255) NOT NULL
);

CREATE TABLE employees.department_manager (
    id SERIAL PRIMARY KEY,
    employee_id INTEGER NOT NULL REFERENCES employees.employee(id),
    department_id INTEGER NOT NULL REFERENCES employees.department(id),
    from_date DATE NOT NULL,
    to_date DATE NOT NULL
);

CREATE TABLE employees.department_employee (
    id SERIAL PRIMARY KEY
    employee_id INTEGER NOT NULL REFERENCES employees.employee(id),
    department_id INTEGER NOT NULL REFERENCES employees.department(id),
    from_date DATE NOT NULL,
    to_date DATE NOT NULL
);

CREATE TABLE employees.salary (
    id SERIAL PRIMARY KEY,
    employee_id INTEGER NOT NULL REFERENCES employees.employee(id),
    amount NUMERIC(10, 2) NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL
);

CREATE TABLE employees.title (
    id SERIAL PRIMARY KEY,
    employee_id INTEGER NOT NULL REFERENCES employees.employee(id),
    title VARCHAR(255) NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NOT NULL
);