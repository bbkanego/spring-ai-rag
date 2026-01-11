SELECT e.first_name,
    e.last_name,
    e.gender,
    e.hire_date,
    dm.to_date AS end_of_employment,
    e.birth_date,
    e.id
FROM employees.employee AS e
    JOIN employees.department_manager AS dm ON e.id = dm.employee_id
    JOIN employees.department AS d ON dm.department_id = d.id
WHERE d.dept_name = 'Marketing'
    AND dm.to_date < CURRENT_DATE;