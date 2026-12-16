package app;

import javafx.application.Application;

/**
 * Plain launcher class (it does not extend Application) so the program can be
 * started from the IDE even when JavaFX is on the class path.
 */
public class Main {
    public static void main(String[] args) {
        Application.launch(StoreApp.class, args);
    }
}
