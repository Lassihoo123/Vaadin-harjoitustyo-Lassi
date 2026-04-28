package com.example.yritys.views;

import com.example.yritys.entity.Department;
import com.example.yritys.entity.Employee;
import com.example.yritys.layout.MainLayout;
import com.example.yritys.service.DepartmentService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.stream.Collectors;

@Route(value = "departments", layout = MainLayout.class)
@PageTitle("Osastot | Yritys")
@PermitAll
public class DepartmentView extends VerticalLayout {

    private final DepartmentService service;
    private final Grid<Department> grid = new Grid<>(Department.class, false);

    public DepartmentView(DepartmentService service) {
        this.service = service;
        addClassName("department-view");
        setSizeFull();

        add(new H3("Osastot"));
        Button add = new Button("Lisää osasto", e -> openEditor(new Department()));
        add(add);

        grid.addColumn(Department::getName).setHeader("Nimi").setSortable(true);
        grid.addColumn(Department::getDescription).setHeader("Kuvaus");
        // 1:N-relaatio näkyy gridissä:
        grid.addColumn(d -> d.getEmployees().stream()
                        .map(Employee::getFullName).collect(Collectors.joining(", ")))
                .setHeader("Työntekijät (1:N)");
        grid.addComponentColumn(d -> {
            Button edit = new Button("Muokkaa", ev -> openEditor(d));
            Button del = new Button("Poista", ev -> {
                if (!d.getEmployees().isEmpty()) {
                    Notification.show("Osastoa ei voi poistaa: työntekijöitä jäljellä");
                    return;
                }
                service.delete(d);
                Notification.show("Poistettu");
                refresh();
            });
            return new HorizontalLayout(edit, del);
        }).setHeader("Toiminnot");

        grid.setSizeFull();
        add(grid);
        refresh();
    }

    private void refresh() {
        grid.setItems(service.findAll());
    }

    private void openEditor(Department dept) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(dept.getId() == null ? "Uusi osasto" : "Muokkaa osastoa");

        TextField name = new TextField("Nimi");
        TextArea desc = new TextArea("Kuvaus");

        Binder<Department> binder = new Binder<>(Department.class);
        binder.forField(name).asRequired().bind(Department::getName, Department::setName);
        binder.forField(desc).bind(Department::getDescription, Department::setDescription);
        binder.readBean(dept);

        FormLayout form = new FormLayout(name, desc);
        Button save = new Button("Tallenna", e -> {
            try {
                binder.writeBean(dept);
                service.save(dept);
                Notification.show("Tallennettu");
                refresh();
                dialog.close();
            } catch (ValidationException ex) {
                Notification.show("Tarkista kentät");
            }
        });
        Button cancel = new Button("Peruuta", e -> dialog.close());

        dialog.add(form);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }
}