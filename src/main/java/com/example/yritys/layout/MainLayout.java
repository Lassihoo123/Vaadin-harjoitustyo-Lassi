package com.example.yritys.layout;

import com.example.yritys.views.*;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class MainLayout extends AppLayout {

    private final AuthenticationContext authContext;

    public MainLayout(AuthenticationContext authContext) {
        this.authContext = authContext;
        addToNavbar(createHeader());
        addToDrawer(createDrawer());
    }

    private Component createHeader() {
        DrawerToggle toggle = new DrawerToggle();

        H1 title = new H1("Yritys");
        title.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE);

        Span userInfo = new Span(currentUsername());
        userInfo.addClassNames(LumoUtility.Margin.Horizontal.MEDIUM);

        
        Button logout = new Button("Kirjaudu ulos", e -> {
            authContext.logout();
            UI.getCurrent().getPage().setLocation("/login");
        });

        HorizontalLayout right = new HorizontalLayout(userInfo, logout);
        right.setSpacing(true);

        HorizontalLayout header = new HorizontalLayout(toggle, title, right);
        header.expand(title);
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM);
        return header;
    }

    private Component createDrawer() {
    VerticalLayout nav = new VerticalLayout();
    nav.setSpacing(false);
    nav.setPadding(true);

    
    nav.add(navLink(VaadinIcon.HOME, "Etusivu", HomeView.class));

    
    if (authContext.isAuthenticated()) {
        nav.add(navLink(VaadinIcon.USERS, "Työntekijät", EmployeeView.class));
        nav.add(navLink(VaadinIcon.OFFICE, "Osastot", DepartmentView.class));
        nav.add(navLink(VaadinIcon.CLIPBOARD, "Projektit", ProjectView.class));
        nav.add(navLink(VaadinIcon.SEARCH, "Edistynyt haku", SearchView.class));
    }

    
    if (authContext.hasRole("ADMIN")) {
        nav.add(navLink(VaadinIcon.COG, "Hallinta (Admin)", AdminView.class));
    }

    nav.addAndExpand(new Div());

    Footer footer = new Footer();
    footer.add(new Paragraph("© 2026 Yritys-sovellus"));
    footer.add(new Paragraph("Tekijä: Lassi Hirvasvuopio"));
    footer.add(new Anchor("https://github.com", "GitHub"));
    footer.addClassNames(
            LumoUtility.Background.CONTRAST_5,
            LumoUtility.Padding.MEDIUM,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.TextColor.SECONDARY,
            LumoUtility.FontSize.SMALL
    );
    nav.add(footer);

    return nav;
}

    private RouterLink navLink(VaadinIcon icon, String text, Class<? extends Component> view) {
        RouterLink link = new RouterLink();
        link.setRoute(view);
        link.add(icon.create(), new Span(" " + text));
        link.setHighlightCondition((rl, ae) ->
                ae.getActiveChain().stream().anyMatch(c -> c.getClass().equals(view)));
        link.getElement().getStyle().set("padding", "0.5rem");
        link.getElement().getStyle().set("display", "block");
        return link;
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || "anonymousUser".equals(auth.getName())) {
            return "Anonyymi";
        }
        return auth.getName();
    }
}