import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Customers extends Application {
    @Override
    public void start(Stage stage3) {
        // Texts
        Text text1 = new Text("Name: ");
        Text text2 = new Text("Phone: ");
        Text text3 = new Text("Email: ");
        Text text4 = new Text("Registered: ");

        // TextFields
        TextField textfield1 = new TextField();
        textfield1.setPromptText("Enter your names");
        TextField textfield2 = new TextField();
        textfield2.setPromptText("Enter your phone number");
        TextField textfield3 = new TextField();
        textfield3.setPromptText("Enter your email");

        // Buttons
        Button button1 = new Button("Save");
        Button button2 = new Button("Remove");

        // ComboBox
        ComboBox<String> combobox = new ComboBox<>();

        // Load existing clients from database into combobox
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT fullname FROM clients WHERE isactive = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combobox.getItems().add(rs.getString("fullname"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading clients: " + ex.getMessage());
        }

        // Save button — saves customer with phone and email to database
        button1.setOnAction(e -> {
            String fullname = textfield1.getText();
            String phone    = textfield2.getText();
            String email    = textfield3.getText();

            if (fullname.trim().isEmpty()) {
                System.out.println("Please enter a name.");
                return;
            }
            if (phone.trim().isEmpty()) {
                System.out.println("Please enter a phone number.");
                return;
            }
            if (email.trim().isEmpty()) {
                System.out.println("Please enter an email.");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();
                String sql = "INSERT INTO clients (fullname, phone, email, isactive) VALUES (?, ?, ?, 1)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, fullname);
                stmt.setString(2, phone);
                stmt.setString(3, email);
                stmt.executeUpdate();

                // Add to combobox to reflect change immediately
                combobox.getItems().add(fullname);
                textfield1.clear();
                textfield2.clear();
                textfield3.clear();
                System.out.println("Customer saved!");
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error saving customer: " + ex.getMessage());
            }
        });

        // Remove button — sets isactive to 0 instead of deleting
        button2.setOnAction(e -> {
            String selectedClient = combobox.getValue();

            if (selectedClient == null) {
                System.out.println("Please select a customer to remove.");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();
                String sql = "UPDATE clients SET isactive = 0 WHERE fullname = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, selectedClient);
                stmt.executeUpdate();

                // Remove from combobox to reflect change immediately
                combobox.getItems().remove(selectedClient);
                System.out.println("Customer removed!");
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error removing customer: " + ex.getMessage());
            }
        });

        // GridPane setup
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(20));

        // Add nodes to GridPane (column, row)
        gridPane.add(text1,      0, 0);
        gridPane.add(textfield1, 1, 0);
        gridPane.add(text2,      0, 1);
        gridPane.add(textfield2, 1, 1);
        gridPane.add(text3,      0, 2);
        gridPane.add(textfield3, 1, 2);
        gridPane.add(text4,      0, 3);
        gridPane.add(combobox,   1, 3);
        gridPane.add(button1,    0, 4);
        gridPane.add(button2,    1, 4);

        // Styling
        button1.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        button2.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        gridPane.setStyle("-fx-background-color: #707B7C; -fx-font-family: 'Calibri';");

        // Set scene and show
        Scene scene = new Scene(gridPane, 400, 300);
        stage3.setScene(scene);
        stage3.setTitle("Customers");
        stage3.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}