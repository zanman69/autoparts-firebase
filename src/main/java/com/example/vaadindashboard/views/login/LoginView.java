package com.example.vaadindashboard.views.login;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Login")
@Route("")
public class LoginView extends VerticalLayout {

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        var username = new TextField("Username");
        var password = new PasswordField("Password");
        var loginButton = new Button("Login", event -> {
            // Simple validation - in a real app, you would validate credentials here
            if (!username.getValue().trim().isEmpty() && !password.getValue().trim().isEmpty()) {
                // Navigate to dashboard on successful "login"
                getUI().ifPresent(ui -> ui.navigate("dashboard"));
            } else {
                Notification.show("Please enter both username and password");
            }
        });

        add(
            new H1("Welcome"),
            username,
            password,
            loginButton
        );
    }
}
