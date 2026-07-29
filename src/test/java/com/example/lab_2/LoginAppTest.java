package com.example.lab_2;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxAssert;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.matcher.control.LabeledMatchers;
import org.testfx.matcher.control.TextInputControlMatchers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * מעבדה 9 - מטלה 3
 * בדיקות יחידה בעזרת TestFX עבור מסך ההתחברות שנכתב במעבדה 2.
 */
@ExtendWith(ApplicationExtension.class)
public class LoginAppTest {

    /** משתמש תקין מתוך הקובץ Users.txt */
    private static final String VALID_EMAIL = "B_Kernighan@mail.com";
    private static final String VALID_PASSWORD = "!a01011942";

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    @Start
    private void start(Stage stage) throws IOException {
        Scene scene = new Scene(loadFXML("login"), 400, 300);
        stage.setScene(scene);
        stage.show();
    }

    /** 1) בעליית המסך שני שדות הקלט ריקים. */
    @Test
    void test_input_fields_are_empty_on_startup(FxRobot robot) {
        FxAssert.verifyThat("#usernameField", TextInputControlMatchers.hasText(""));
        FxAssert.verifyThat("#passwordField", TextInputControlMatchers.hasText(""));
    }

    /** 2) בעליית המסך תווית השגיאה ריקה, והטקסט של הכפתור הוא Login. */
    @Test
    void test_error_label_is_empty_and_button_has_text(FxRobot robot) {
        FxAssert.verifyThat("#errorLabel", LabeledMatchers.hasText(""));
        FxAssert.verifyThat(".button", LabeledMatchers.hasText("Login"));
    }

    /** 3) הקלדה בשדות הקלט אכן מעדכנת את תוכנם. */
    @Test
    void test_typing_updates_the_fields(FxRobot robot) {
        robot.clickOn("#usernameField").write(VALID_EMAIL);
        robot.clickOn("#passwordField").write(VALID_PASSWORD);

        FxAssert.verifyThat("#usernameField", TextInputControlMatchers.hasText(VALID_EMAIL));
        FxAssert.verifyThat("#passwordField", TextInputControlMatchers.hasText(VALID_PASSWORD));
    }

    /** 4) התחברות עם פרטים שגויים מציגה הודעת שגיאה ולא מחליפה מסך. */
    @Test
    void test_login_with_wrong_credentials_shows_error(FxRobot robot) {
        robot.clickOn("#usernameField").write("no_such_user@mail.com");
        robot.clickOn("#passwordField").write("Wrong1234!");
        robot.clickOn(".button");

        FxAssert.verifyThat("#errorLabel", LabeledMatchers.hasText("user or password do not match"));
        FxAssert.verifyThat("#usernameField", TextInputControlMatchers.hasText("no_such_user@mail.com"));
    }

    /** 5) התחברות עם משתמש תקין מהקובץ Users.txt מעבירה למסך הברוכים הבאים. */
    @Test
    void test_login_with_valid_credentials_opens_welcome_screen(FxRobot robot) {
        robot.clickOn("#usernameField").write(VALID_EMAIL);
        robot.clickOn("#passwordField").write(VALID_PASSWORD);
        robot.clickOn(".button");

        FxAssert.verifyThat(".label", LabeledMatchers.hasText("Welcome"));
    }

    /** 6) סיסמה נכונה עם שם משתמש שאינו קיים אינה מאפשרת התחברות. */
    @Test
    void test_valid_password_with_unknown_user_is_rejected(FxRobot robot) {
        robot.clickOn("#usernameField").write("someone.else@mail.com");
        robot.clickOn("#passwordField").write(VALID_PASSWORD);
        robot.clickOn(".button");

        FxAssert.verifyThat("#errorLabel", LabeledMatchers.hasText("user or password do not match"));
    }
}
