package com.example.employee.controller;

import com.example.employee.model.Employee;
import com.example.employee.service.EmployeeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/employees")
@CrossOrigin("*")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service){
        this.service = service;
    }

    @GetMapping
    public List<Employee> getAll(){
        return service.getAll();
    }

    @PostMapping
    public Employee create(@RequestBody Employee e){
        return service.save(e);
    }

    @GetMapping("/department/{dept}")
    public List<Employee> filter(@PathVariable String dept){
        return service.filterByDepartment(dept);
    }

    @GetMapping("/search/{keyword}")
    public List<Employee> search(@PathVariable String keyword){
        return service.search(keyword);
    }
}
