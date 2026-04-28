package com.example.yritys.service;

import com.example.yritys.entity.Project;
import com.example.yritys.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository repo;

    public ProjectService(ProjectRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Project> findAll() {
        List<Project> all = repo.findAll();
        all.forEach(p -> p.getEmployees().size());
        return all;
    }

    public Project save(Project p) {
        return repo.save(p);
    }

    public void delete(Project p) {
        repo.delete(p);
    }
}