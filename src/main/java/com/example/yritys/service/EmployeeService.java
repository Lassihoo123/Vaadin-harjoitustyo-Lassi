package com.example.yritys.service;

import com.example.yritys.entity.Department;
import com.example.yritys.entity.Employee;
import com.example.yritys.entity.Project;
import com.example.yritys.repository.EmployeeRepository;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        List<Employee> employees = repo.findAll();
        // Pakotetaan lazy-relaatiot latautumaan saman session aikana
        employees.forEach(this::initRelations);
        return employees;
    }

    public Employee save(Employee e) {
        return repo.save(e);
    }

    public void delete(Employee e) {
        repo.delete(e);
    }

    
    @Transactional(readOnly = true)
    public List<Employee> search(String searchText,
                                 Department department,
                                 LocalDate hireFrom,
                                 LocalDate hireTo,
                                 Project project) {

        Specification<Employee> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // OR-ryhmä: nimi tai sähköposti sisältää hakusanan (LIKE)
            if (searchText != null && !searchText.isBlank()) {
                String like = "%" + searchText.toLowerCase() + "%";
                Predicate firstNameLike = cb.like(cb.lower(root.get("firstName")), like);
                Predicate lastNameLike  = cb.like(cb.lower(root.get("lastName")),  like);
                Predicate emailLike     = cb.like(cb.lower(root.get("email")),     like);
                predicates.add(cb.or(firstNameLike, lastNameLike, emailLike));
            }

            
            if (department != null) {
                Join<Employee, Department> deptJoin = root.join("department", JoinType.INNER);
                predicates.add(cb.equal(deptJoin.get("id"), department.getId()));
            }

            
            if (hireFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("hireDate"), hireFrom));
            }
            if (hireTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("hireDate"), hireTo));
            }

            
            if (project != null) {
                Join<Employee, Project> projectJoin = root.join("projects", JoinType.INNER);
                predicates.add(cb.equal(projectJoin.get("id"), project.getId()));
                if (query != null) {
                    query.distinct(true);
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        List<Employee> result = repo.findAll(spec);
        
        result.forEach(this::initRelations);
        return result;
    }

    
    private void initRelations(Employee e) {
        e.getProjects().size();
        if (e.getProfile() != null) {
            e.getProfile().getPhone();
        }
    }
}