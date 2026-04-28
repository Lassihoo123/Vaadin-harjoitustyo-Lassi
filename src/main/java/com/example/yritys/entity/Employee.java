package com.example.yritys.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "employee")
public class Employee extends AbstractEntity {

    @NotBlank(message = "Etunimi on pakollinen")
    @Size(min = 2, max = 50, message = "Etunimen pituus 2-50 merkkiä")
    @Column(nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "Sukunimi on pakollinen")
    @Size(min = 2, max = 50, message = "Sukunimen pituus 2-50 merkkiä")
    @Column(nullable = false, length = 50)
    private String lastName;

    @Email(message = "Virheellinen sähköpostiosoite")
    @NotBlank(message = "Sähköposti on pakollinen")
    @Column(nullable = false, unique = true)
    private String email;

    @NotNull(message = "Palkkauspäivä on pakollinen")
    @PastOrPresent(message = "Palkkauspäivä ei voi olla tulevaisuudessa")
    @Column(nullable = false)
    private LocalDate hireDate;

    @Min(value = 0, message = "Palkka ei voi olla negatiivinen")
    @Max(value = 1000000, message = "Palkka liian suuri")
    private Double salary;

    // 1:1 - työntekijällä on yksi profiili
    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private EmployeeProfile profile;

    // N:1 - monta työntekijää voi kuulua yhteen osastoon
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    // M:N - työntekijä voi olla monessa projektissa
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "employee_project",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "project_id")
    )
    private Set<Project> projects = new HashSet<>();

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public Double getSalary() { return salary; }
    public void setSalary(Double salary) { this.salary = salary; }

    public EmployeeProfile getProfile() { return profile; }
    public void setProfile(EmployeeProfile profile) {
        this.profile = profile;
        if (profile != null) profile.setEmployee(this);
    }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public Set<Project> getProjects() { return projects; }
    public void setProjects(Set<Project> projects) { this.projects = projects; }

    public String getFullName() {
        return (firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName);
    }

    @Override
    public String toString() {
        return getFullName().trim();
    }
}
