package org.example.mcpserver.tools;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class McpTools {

    @Bean
    public ToolCallback getEmployeeTool() {
        return FunctionToolCallback.builder("getEmployee", this::getEmployee)
                .description("Get information about a given employee")
                .inputType(EmployeeRequest.class)
                .build();
    }

    @Bean
    public ToolCallback getAllEmployeesTool() {
        return FunctionToolCallback.builder("getAllEmployees", this::getAllEmployees)
                .description("Get All Employees")
                .build();
    }

    public Employee getEmployee(EmployeeRequest request) {
        return new Employee(request.name(), 12300, 4);
    }

    public List<Employee> getAllEmployees() {
        return List.of(
                new Employee("Hajar", 40000, 4),
                new Employee("Hind", 30000, 1),
                new Employee("Mehdi", 50000, 5));
    }
}

record EmployeeRequest(String name) {
}

record Employee(String nom, double salary, int seniority) {
}