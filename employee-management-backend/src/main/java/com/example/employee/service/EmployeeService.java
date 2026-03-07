package com.example.employee.service;

import com.example.employee.model.Employee;
import com.example.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository){
        this.repository = repository;
    }

    public List<Employee> getAll(){
        return repository.findAll();
    }

    public Employee save(Employee e){
        return repository.save(e);
    }

    public List<Employee> filterByDepartment(String dept){
        return repository.findByDepartment(dept);
    }

    public List<Employee> search(String keyword){
        return repository.findByNameContainingIgnoreCase(keyword);
    }
}
