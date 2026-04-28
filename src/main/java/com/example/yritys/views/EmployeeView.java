package com.example.yritys.views;

import com.example.yritys.entity.*;
import com.example.yritys.repository.*;
import com.example.yritys.layout.MainLayout;
import com.example.yritys.service.EmployeeService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.HashSet;
import java.util.stream.Collectors;

@Route(value = "employees", layout = MainLayout.class)
@PageTitle("Työntekijät | Yritys")
@PermitAll
public class EmployeeView extends VerticalLayout {

    private final EmployeeService service;
    private final DepartmentRepository deptRepo;
    private final ProjectRepository projectRepo;

    private final Grid<Employee> grid = new Grid<>(Employee.class, false);

    public EmployeeView(EmployeeService service,
                        DepartmentRepository deptRepo,
                        ProjectRepository projectRepo) {
        this.service = service;
        this.deptRepo = deptRepo;
        this.projectRepo = projectRepo;

        addClassName("employee-view");
        setSizeFull();

        add(new H3("Työntekijät"));
        add(toolbar());
        add(configureGrid());

        refresh();
    }

    private HorizontalLayout toolbar() {
        Button add = new Button("Lisää työntekijä", e -> openEditor(new Employee()));
        // Tyylit kohta 2c: addThemeVariants
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        return new HorizontalLayout(add);
    }

    private Grid<Employee> configureGrid() {
        grid.addColumn(Employee::getFirstName).setHeader("Etunimi").setSortable(true);
        grid.addColumn(Employee::getLastName).setHeader("Sukunimi").setSortable(true);
        grid.addColumn(Employee::getEmail).setHeader("Sähköposti");
        grid.addColumn(Employee::getHireDate).setHeader("Palkattu").setSortable(true);
        grid.addColumn(e -> e.getDepartment() != null ? e.getDepartment().getName() : "")
                .setHeader("Osasto (1:N)");
        grid.addColumn(e -> e.getProfile() != null ? e.getProfile().getPhone() : "")
                .setHeader("Puhelin (1:1 profiilista)");
        grid.addColumn(e -> e.getProjects().stream()
                .map(Project::getName).collect(Collectors.joining(", ")))
                .setHeader("Projektit (M:N)");

        grid.addComponentColumn(emp -> {
            Button edit = new Button("Muokkaa", ev -> openEditor(emp));
            Button del = new Button("Poista", ev -> {
                service.delete(emp);
                Notification.show("Poistettu");
                refresh();
            });
            return new HorizontalLayout(edit, del);
        }).setHeader("Toiminnot");

        grid.setSizeFull();
        return grid;
    }

    private void refresh() {
        grid.setItems(service.findAll());
    }

    private void openEditor(Employee employee) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(employee.getId() == null ? "Uusi työntekijä" : "Muokkaa työntekijää");

        FormLayout form = new FormLayout();

        TextField firstName = new TextField("Etunimi");
        TextField lastName = new TextField("Sukunimi");
        TextField email = new TextField("Sähköposti");
        DatePicker hireDate = new DatePicker("Palkkauspäivä");
        NumberField salary = new NumberField("Palkka");

        ComboBox<Department> department = new ComboBox<>("Osasto");
        department.setItems(deptRepo.findAll());
        department.setItemLabelGenerator(Department::getName);

        Select<Project> projectAdd = new Select<>();
        projectAdd.setLabel("Lisää projektiin");
        projectAdd.setItems(projectRepo.findAll());
        projectAdd.setItemLabelGenerator(Project::getName);

        TextField phone = new TextField("Puhelin (profiili)");
        TextField address = new TextField("Osoite (profiili)");

        form.add(firstName, lastName, email, hireDate, salary, department, projectAdd, phone, address);

        Binder<Employee> binder = new Binder<>(Employee.class);
        binder.forField(firstName).asRequired("Etunimi vaaditaan").bind(Employee::getFirstName, Employee::setFirstName);
        binder.forField(lastName).asRequired("Sukunimi vaaditaan").bind(Employee::getLastName, Employee::setLastName);
        binder.forField(email)
        .asRequired("Sähköposti vaaditaan")
        .withValidator(new com.vaadin.flow.data.validator.EmailValidator("Anna kelvollinen sähköpostiosoite"))
        .bind(Employee::getEmail, Employee::setEmail);
        binder.forField(hireDate).asRequired("Palkkauspäivä vaaditaan").bind(Employee::getHireDate, Employee::setHireDate);
        binder.forField(salary).bind(Employee::getSalary, Employee::setSalary);
        binder.forField(department).bind(Employee::getDepartment, Employee::setDepartment);

        // Profiilin lataus
        if (employee.getProfile() != null) {
            phone.setValue(employee.getProfile().getPhone() == null ? "" : employee.getProfile().getPhone());
            address.setValue(employee.getProfile().getAddress() == null ? "" : employee.getProfile().getAddress());
        }

        binder.readBean(employee);

        Button save = new Button("Tallenna", ev -> {
            try {
                binder.writeBean(employee);

                // Profiili 1:1 - varmista että profiili on olemassa
                EmployeeProfile p = employee.getProfile();
                if (p == null) {
                    p = new EmployeeProfile();
                    employee.setProfile(p);
                }
                p.setPhone(phone.getValue());
                p.setAddress(address.getValue());

                // Lisätään projekti jos valittu
                if (projectAdd.getValue() != null) {
                    if (employee.getProjects() == null) {
                        employee.setProjects(new HashSet<>());
                    }
                    employee.getProjects().add(projectAdd.getValue());
                }

                service.save(employee);
                Notification n = Notification.show("Tallennettu");
                n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                refresh();
                dialog.close();
            } catch (ValidationException ex) {
                Notification n = Notification.show("Tarkista kentät");
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            } catch (Exception ex) {
                // Näytetään tarkka virhe käyttäjälle
                Notification n = Notification.show("Virhe tallennuksessa: " + ex.getMessage(), 5000,
                        Notification.Position.MIDDLE);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
                ex.printStackTrace();
            }
        });
        Button cancel = new Button("Peruuta", ev -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }
}