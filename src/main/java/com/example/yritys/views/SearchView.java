package com.example.yritys.views;

import com.example.yritys.entity.*;
import com.example.yritys.layout.MainLayout;
import com.example.yritys.repository.DepartmentRepository;
import com.example.yritys.repository.ProjectRepository;
import com.example.yritys.service.EmployeeService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;

import java.util.stream.Collectors;


@Route(value = "search", layout = MainLayout.class)
@PageTitle("Edistynyt haku | Yritys")
@PermitAll
public class SearchView extends VerticalLayout {

    private final EmployeeService service;
    private final Grid<Employee> grid = new Grid<>(Employee.class, false);

    public SearchView(EmployeeService service,
                      DepartmentRepository deptRepo,
                      ProjectRepository projRepo) {
        this.service = service;

        addClassName("search-view");

        H3 title = new H3("Edistynyt haku");
        add(title);

        
        Div searchPanel = new Div();
        searchPanel.addClassNames(
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.Padding.LARGE,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Margin.Bottom.MEDIUM
        );

        TextField text = new TextField("Hakusana (nimi tai sähköposti)");
        text.setHelperText("OR-haku: etunimi, sukunimi tai sähköposti");

        ComboBox<Department> dept = new ComboBox<>("Osasto");
        dept.setItems(deptRepo.findAll());
        dept.setItemLabelGenerator(Department::getName);

        DatePicker hireFrom = new DatePicker("Palkattu alkaen");
        DatePicker hireTo = new DatePicker("Palkattu päättyen");

        ComboBox<Project> project = new ComboBox<>("Projekti");
        project.setItems(projRepo.findAll());
        project.setItemLabelGenerator(Project::getName);

        Button searchBtn = new Button("Hae");
        Button clearBtn = new Button("Tyhjennä");

        FormLayout form = new FormLayout(text, dept, hireFrom, hireTo, project);
        searchPanel.add(form, new HorizontalLayout(searchBtn, clearBtn));

        add(searchPanel);

        
        grid.addColumn(Employee::getFirstName).setHeader("Etunimi");
        grid.addColumn(Employee::getLastName).setHeader("Sukunimi");
        grid.addColumn(Employee::getEmail).setHeader("Sähköposti");
        grid.addColumn(Employee::getHireDate).setHeader("Palkattu");
        grid.addColumn(e -> e.getDepartment() != null ? e.getDepartment().getName() : "")
                .setHeader("Osasto");
        grid.addColumn(e -> e.getProjects().stream()
                        .map(Project::getName).collect(Collectors.joining(", ")))
                .setHeader("Projektit");

        add(grid);

        searchBtn.addClickListener(e ->
                grid.setItems(service.search(
                        text.getValue(),
                        dept.getValue(),
                        hireFrom.getValue(),
                        hireTo.getValue(),
                        project.getValue())));

        clearBtn.addClickListener(e -> {
            text.clear();
            dept.clear();
            hireFrom.clear();
            hireTo.clear();
            project.clear();
            grid.setItems();
        });

        
        grid.setItems(service.findAll());
    }
}
