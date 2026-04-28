package com.example.yritys.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "department")
public class Department extends AbstractEntity {

    @NotBlank(message = "Osaston nimi on pakollinen")
    @Size(min = 2, max = 100, message = "Nimen pituus 2-100 merkkiä")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Size(max = 500, message = "Kuvaus enintään 500 merkkiä")
    @Column(length = 500)
    private String description;

    // 1:N - osastolla on monta työntekijää
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Employee> employees = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }

    @Override
    public String toString() {
        return name != null ? name : "(uusi osasto)";
    }
}
