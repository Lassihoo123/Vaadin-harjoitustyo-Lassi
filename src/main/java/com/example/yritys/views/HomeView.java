package com.example.yritys.views;

import com.example.yritys.layout.MainLayout;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Etusivu | Yritys")
@AnonymousAllowed
public class HomeView extends VerticalLayout {

    public HomeView() {
        
        addClassName("home-view");

        H2 title = new H2("Tervetuloa Yritys-sovellukseen");

        
        title.getStyle().set("color", "var(--lumo-primary-color)");
        title.getStyle().set("border-bottom", "3px solid var(--lumo-primary-color)");
        title.getStyle().set("padding-bottom", "0.5rem");

        Paragraph intro = new Paragraph(
                "Tämä on Vaadin + Spring Boot -harjoitustyö. " +
                "Sovellus hallinnoi yrityksen osastoja, työntekijöitä ja projekteja. " +
                "Voit selata tietoja vasemman valikon kautta.");

        Div features = new Div();
        
        features.addClassNames(
                LumoUtility.Background.CONTRAST_5,
                LumoUtility.Padding.LARGE,
                LumoUtility.BorderRadius.LARGE,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Margin.Top.MEDIUM,
                LumoUtility.TextColor.SECONDARY
        );
        features.add(new H3("Toiminnot"));
        UnorderedList list = new UnorderedList();
        list.add(new ListItem("Työntekijöiden hallinta (lisäys, muokkaus, poisto)"));
        list.add(new ListItem("Osastojen hallinta ja työntekijöiden ryhmittely osastoittain"));
        list.add(new ListItem("Projektien hallinta ja työntekijöiden kytkeminen projekteihin"));
        list.add(new ListItem("Edistynyt monikenttähaku Criteria API:lla"));
        list.add(new ListItem("Käyttäjäroolit: kaikki, kirjautunut, super, admin"));
        features.add(list);

        Div info = new Div();
        info.addClassNames(
                LumoUtility.Margin.Top.MEDIUM,
                LumoUtility.TextColor.TERTIARY,
                LumoUtility.FontSize.SMALL
        );
        info.setText("Käytä vasemmasta reunasta löytyvää valikkoa siirtyäksesi sivujen välillä.");

        
        add(title, intro, features, info);
    }
}