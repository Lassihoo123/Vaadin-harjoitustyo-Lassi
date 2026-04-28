package com.example.yritys.security;

import com.example.yritys.entity.*;
import com.example.yritys.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final EmployeeRepository empRepo;
    private final ProjectRepository projRepo;
    private final EmployeeProfileRepository profileRepo;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository userRepo,
                           DepartmentRepository deptRepo,
                           EmployeeRepository empRepo,
                           ProjectRepository projRepo,
                           EmployeeProfileRepository profileRepo,
                           PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.deptRepo = deptRepo;
        this.empRepo = empRepo;
        this.projRepo = projRepo;
        this.profileRepo = profileRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        // Käyttäjät
        if (!userRepo.existsByUsername("admin")) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPasswordHash(encoder.encode("admin123"));
            admin.setRoles(Set.of("ADMIN", "SUPER", "USER"));
            userRepo.save(admin);
        }
        if (!userRepo.existsByUsername("super")) {
            AppUser su = new AppUser();
            su.setUsername("super");
            su.setPasswordHash(encoder.encode("super123"));
            su.setRoles(Set.of("SUPER", "USER"));
            userRepo.save(su);
        }
        if (!userRepo.existsByUsername("user")) {
            AppUser u = new AppUser();
            u.setUsername("user");
            u.setPasswordHash(encoder.encode("user123"));
            u.setRoles(Set.of("USER"));
            userRepo.save(u);
        }

        if (deptRepo.count() > 0) return; // alustettu jo

        // Osastot
        Department it = makeDept("IT", "Tietohallinto ja kehitys");
        Department hr = makeDept("HR", "Henkilöstöhallinto");
        Department sales = makeDept("Myynti", "Asiakkuudet ja sopimukset");
        deptRepo.save(it);
        deptRepo.save(hr);
        deptRepo.save(sales);

        // Projektit
        Project alpha = makeProject("Alpha", "Sisäinen järjestelmäuudistus", LocalDate.of(2025, 1, 15));
        Project beta = makeProject("Beta", "Mobiilisovellus", LocalDate.of(2025, 6, 1));
        Project gamma = makeProject("Gamma", "Tietoturva-auditointi", LocalDate.of(2026, 1, 10));
        projRepo.save(alpha);
        projRepo.save(beta);
        projRepo.save(gamma);

        // Työntekijät
        addEmployee("Matti", "Meikäläinen", "matti.meikalainen@yritys.fi",
                LocalDate.of(2020, 3, 15), 4500.0, it, Set.of(alpha, beta));
        addEmployee("Maija", "Mallikas",   "maija.mallikas@yritys.fi",
                LocalDate.of(2019, 8, 1),  5200.0, it, Set.of(alpha));
        addEmployee("Pekka", "Virtanen",   "pekka.virtanen@yritys.fi",
                LocalDate.of(2022, 1, 10), 3900.0, hr, Set.of(beta));
        addEmployee("Liisa", "Korhonen",   "liisa.korhonen@yritys.fi",
                LocalDate.of(2018, 5, 22), 6100.0, sales, Set.of(gamma, alpha));
        addEmployee("Tomi", "Mäkinen",     "tomi.makinen@yritys.fi",
                LocalDate.of(2024, 2, 1),  3500.0, sales, Set.of(beta, gamma));
    }

    private Department makeDept(String name, String desc) {
        Department d = new Department();
        d.setName(name);
        d.setDescription(desc);
        return d;
    }

    private Project makeProject(String name, String desc, LocalDate start) {
        Project p = new Project();
        p.setName(name);
        p.setDescription(desc);
        p.setStartDate(start);
        return p;
    }

    private void addEmployee(String first, String last, String email,
                             LocalDate hire, double salary,
                             Department dept, Set<Project> projects) {
        Employee e = new Employee();
        e.setFirstName(first);
        e.setLastName(last);
        e.setEmail(email);
        e.setHireDate(hire);
        e.setSalary(salary);
        e.setDepartment(dept);
        e.setProjects(new HashSet<>(projects));

        EmployeeProfile p = new EmployeeProfile();
        p.setAddress("Esimerkkikatu 1, Kuopio");
        p.setPhone("+358 40 123 4567");
        p.setBirthDate(LocalDate.of(1985, 1, 1));
        p.setBio("Kokenut ammattilainen tehtävässään.");
        e.setProfile(p);

        empRepo.save(e);
    }
}
