package com.example.yritys.views;

import com.example.yritys.entity.Employee;
import com.example.yritys.entity.Project;
import com.example.yritys.layout.MainLayout;
import com.example.yritys.service.ProjectService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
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

@Route(value = "projects", layout = MainLayout.class)
@PageTitle("Projektit | Yritys")
@PermitAll
public class ProjectView extends VerticalLayout {

    private final ProjectService service;
    private final Grid<Project> grid = new Grid<>(Project.class, false);

    public ProjectView(ProjectService service) {
        this.service = service;
        addClassName("project-view");
        setSizeFull();

        add(new H3("Projektit"));
        add(new Button("Lisää projekti", e -> openEditor(new Project())));

        grid.addColumn(Project::getName).setHeader("Nimi").setSortable(true);
        grid.addColumn(Project::getDescription).setHeader("Kuvaus");
        grid.addColumn(Project::getStartDate).setHeader("Aloitus").setSortable(true);
        grid.addColumn(Project::getEndDate).setHeader("Päättyminen");
        
        grid.addColumn(p -> p.getEmployees().stream()
                        .map(Employee::getFullName).collect(Collectors.joining(", ")))
                .setHeader("Työntekijät (M:N)");
        grid.addComponentColumn(p -> {
            Button edit = new Button("Muokkaa", ev -> openEditor(p));
            Button del = new Button("Poista", ev -> {
                service.delete(p);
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

    private void openEditor(Project p) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(p.getId() == null ? "Uusi projekti" : "Muokkaa projektia");

        TextField name = new TextField("Nimi");
        TextArea desc = new TextArea("Kuvaus");
        DatePicker start = new DatePicker("Aloitus");
        DatePicker end = new DatePicker("Päättyminen");

        Binder<Project> binder = new Binder<>(Project.class);
        binder.forField(name).asRequired().bind(Project::getName, Project::setName);
        binder.forField(desc).bind(Project::getDescription, Project::setDescription);
        binder.forField(start).asRequired().bind(Project::getStartDate, Project::setStartDate);
        binder.forField(end).bind(Project::getEndDate, Project::setEndDate);
        binder.readBean(p);

        FormLayout form = new FormLayout(name, desc, start, end);

        Button save = new Button("Tallenna", e -> {
            try {
                binder.writeBean(p);
                service.save(p);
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