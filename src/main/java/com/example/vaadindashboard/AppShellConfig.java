package com.example.vaadindashboard;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;

@PWA(
    name = "Auto Parts Management",
    shortName = "APM",
    offlineResources = {
        "./icons/icon.png",
        "./images/logo.png"
    }
)
@Theme(themeClass = Lumo.class, variant = Lumo.DARK)
public class AppShellConfig implements AppShellConfigurator {
    // Configuration for the application shell
}
