package com.example.yritys.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "employee_profile")
public class EmployeeProfile extends AbstractEntity {

    @Size(max = 200, message = "Osoite enintään 200 merkkiä")
    private String address;

    @Size(max = 20, message = "Puhelinnumero enintään 20 merkkiä")
    private String phone;

    @Past(message = "Syntymäaika ei voi olla tulevaisuudessa")
    private LocalDate birthDate;

    @Size(max = 1000, message = "Bio enintään 1000 merkkiä")
    @Column(length = 1000)
    private String bio;

    // 1:1 - jokaisella profiilillä yksi työntekijä
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", unique = true)
    private Employee employee;

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
}
