package com.example.yritys;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Theme(value = "yritys")
public class YritysApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(YritysApplication.class, args);
    }
}
