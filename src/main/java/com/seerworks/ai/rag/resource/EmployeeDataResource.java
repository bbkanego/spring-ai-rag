package com.seerworks.ai.rag.resource;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmployeeDataResource {
    private final ChatClient chatClient;
    private final JdbcTemplate jdbcTemplate;

    public EmployeeDataResource(@Qualifier("sqlRagJdbcTemplate") JdbcTemplate jdbcTemplate,
                                ChatClient.Builder chatClient) {
        this.jdbcTemplate = jdbcTemplate;
        this.chatClient = chatClient.build();
    }

    public List<Map<String, Object>> processQuestion(String question) {
        String prompt = """
                You are an experienced SQL Expert with deep understanding of RDBMS databases.
                You have access to database with tables:
                Table: employee, columns: (id, first_name, last_name, birth_date, gender, hire_date)
                Details of "employee" table: In employee table "id" is the primary key and can be used for joins with
                tables "department_employee", "department_manager", "salary" and "title". Gender column has values F for Female and M for Male

                Table: department, columns: (id, dept_name)
                Details of "department" table: In department table "id" is the primary key and id of the department and can be used for joins
                with other tables. The "dept_name" is the name of the department.

                Table: department_employee, columns: (employee_id, department_id, from_date, to_date)
                Details of "department_employee" table: In department_employee table, "employee_id" and "department_id" 
                together form a "composite" primary key. The from_date, to_date describe how long was the record valid.
                The "from_date" indicates when the employee started in the department. The "to_date" indicates 
                when the employee stopped working in the department. If the "to_date" is the future, 
                then the employee still works in the department. Make sure that you check these dates to determine if the person is STILL working in the department.

                Table: department_manager, columns: (employee_id, department_id, from_date, to_date)
                Details of "department_manager" table: In department_manager table, "employee_id" and "department_id" 
                together form a "composite" primary key. The from_date, to_date describe how long was the record valid.
                The "from_date" indicates when the employee became the manager of the department. The "to_date" indicates 
                when the employee stopped being the manager of the department. If the "to_date" is the future, 
                then the employee is still the manager of the department. Make sure that you check these dates to determine if the person is STILL the manager of the department.

                Table: salary, columns: (employee_id, amount, from_date, to_date)
                Details of "salary" table: In salary table, "employee_id" and "from_date" together form a "composite" 
                primary key. The from_date, to_date describe how long was the record valid.
                The "from_date" indicates when the employee started getting the salary. The "to_date" indicates 
                when the employee stopped getting the salary. If the "to_date" is the future, 
                then the employee is still getting the salary. Make sure that you check these dates to determine if the person is STILL getting the salary.

                Table: title, columns: (employee_id, title, from_date, to_date)
                Details of "title" table: In title table, "employee_id", "title" and "from_date" together form a 
                "composite" primary key. The from_date, to_date describe how long was the record valid.
                The "from_date" indicates when the employee got the title/position. The "to_date" indicates 
                when the employee stopped being in the title/position. If the "to_date" is the future, 
                then the employee is still the title/position. Make sure that you check these dates to determine if the person STILL has the title.
             
                User Question: "%s"
                
                Return only a valid Postgres syntax SQL statement based on the question.
                Remember, that from_date and to_date are used to check validity or expiration of a record. If these dates are available then use these dates to pick active records, unless asked to look for expired records. It should not be used for any other purpose.
                Makes sure that you create and use correct table aliases when you perform joins in complex queries.
                Make sure that you validate the syntax and validity of the SQL query that you create.
                Make sure you append the schema name "employees." before the name of the table in the "FROM" 
                clause of the JOIN clauses of your query.
                DO NOT EXPLAIN anything, Only raw SQL. No markdowns, no comments.
                If you do not under the question OR not able to come up the SQL statement return "NO_SQL"
                """.formatted(question);

        log.info("The prompt created is \n {}", prompt);

        String sql = this.cleanSql(this.chatClient.prompt(prompt).call().content());
        if (!sql.toUpperCase().startsWith("SELECT")) {
            throw new IllegalStateException("NON Select SQL generated!");
        }
        log.info("The SQL query is = {}", sql);

        return executeQuery(sql);
    }

    private String cleanSql(String raw) {
        return raw.replaceAll("```sql", "")
                .replaceAll("```", "")
                .trim();
    }

    private List<Map<String, Object>> executeQuery(String query) {
        return this.jdbcTemplate.queryForList(query);
    }
}