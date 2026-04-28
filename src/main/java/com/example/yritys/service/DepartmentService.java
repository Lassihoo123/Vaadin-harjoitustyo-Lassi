package com.example.yritys.service;

import com.example.yritys.entity.Department;
import com.example.yritys.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository repo;

    public DepartmentService(DepartmentRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        List<Department> all = repo.findAll();
        // Pakotetaan lazy-relaatiot latautumaan
        all.forEach(d -> d.getEmployees().size());
        return all;
    }

    public Department save(Department d) {
        return repo.save(d);
    }

    public void delete(Department d) {
        repo.delete(d);
    }
}