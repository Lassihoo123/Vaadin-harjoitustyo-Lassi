package com.example.yritys.views;

import com.example.yritys.layout.MainLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Hallinta | Yritys")
@RolesAllowed("ADMIN")
public class AdminView extends VerticalLayout {

    public AdminView() {
        addClassName("admin-view");
        add(new H3("Ylläpitosivu"));
        add(new Paragraph("Tämä sivu on vain ADMIN-roolille."));
    }
}
