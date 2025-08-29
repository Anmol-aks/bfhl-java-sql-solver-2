package org.example;


import org.springframework.stereotype.Component;

@Component
public class SqlSolver {

    public String solveForQuestion1(String dialect) {
        if ("MYSQL".equalsIgnoreCase(dialect)) {
            return mysqlQ1();
        }
        // default Postgres
        return postgresQ1();
    }

    public String solveForQuestion2(String dialect) {
        // Placeholder: implement if you obtain Question 2 PDF
        if ("MYSQL".equalsIgnoreCase(dialect)) {
            return "-- TODO: Implement Q2 for MySQL";
        }
        return "-- TODO: Implement Q2 for Postgres";
    }

    private String postgresQ1() {
        return String.join("\n",
                "SELECT p.amount AS salary,",
                "       e.first_name || ' ' || e.last_name AS name,",
                "       DATE_PART('year', AGE(CURRENT_DATE, e.dob)) AS age,",
                "       d.department_name AS department_name",
                "FROM payments p",
                "JOIN employee e ON e.emp_id = p.emp_id",
                "JOIN department d ON d.department_id = e.department",
                "WHERE EXTRACT(DAY FROM p.payment_time) <> 1",
                "ORDER BY p.amount DESC",
                "LIMIT 1;"
        );
    }

    private String mysqlQ1() {
        return String.join("\n",
                "SELECT p.amount AS salary,",
                "       CONCAT(e.first_name, ' ', e.last_name) AS name,",
                "       FLOOR(DATEDIFF(CURDATE(), e.dob) / 365.25) AS age,",
                "       d.department_name AS department_name",
                "FROM payments p",
                "JOIN employee e ON e.emp_id = p.emp_id",
                "JOIN department d ON d.department_id = e.department",
                "WHERE DAY(p.payment_time) <> 1",
                "ORDER BY p.amount DESC",
                "LIMIT 1;"
        );
    }
}
