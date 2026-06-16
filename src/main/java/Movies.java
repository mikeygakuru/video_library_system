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

public class Movies extends Application {

    @Override
    public void start(Stage stage1) {
        // Texts
        Text text1 = new Text("Genres:");
        Text text2 = new Text("Name:");
        Text text3 = new Text("Registered:");

        // Textfield
        TextField textField1 = new TextField();
        textField1.setPromptText("Enter movie name");

        // Comboboxes
        ComboBox<String> combobox1 = new ComboBox<>();
        ComboBox<String> combobox2 = new ComboBox<>();

        // Load genres from database into combobox1
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT genre FROM genres WHERE isactive = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combobox1.getItems().add(rs.getString("genre"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading genres: " + ex.getMessage());
        }

        // Load existing movies from database into combobox2
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT title FROM movies WHERE isactive = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combobox2.getItems().add(rs.getString("title"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading movies: " + ex.getMessage());
        }

        // Buttons
        Button button1 = new Button("Save");
        Button button2 = new Button("Remove");

        // Save button — saves movie to database
        button1.setOnAction(e -> {
            String selectedGenre = combobox1.getValue();
            String selectedMovie = textField1.getText();

            if (selectedGenre == null || selectedMovie.trim().isEmpty()) {
                System.out.println("Please select a genre and enter a movie name.");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();

                // Get the genre_id from genres table
                String getGenreId = "SELECT id FROM genres WHERE genre = ?";
                PreparedStatement genreStmt = conn.prepareStatement(getGenreId);
                genreStmt.setString(1, selectedGenre);
                ResultSet rs = genreStmt.executeQuery();

                if (rs.next()) {
                    int genreId = rs.getInt("id");

                    // Insert movie into movies table
                    String sql = "INSERT INTO movies (genre_id, title, isactive) VALUES (?, ?, 1)";
                    PreparedStatement movieStmt = conn.prepareStatement(sql);
                    movieStmt.setInt(1, genreId);
                    movieStmt.setString(2, selectedMovie);
                    movieStmt.executeUpdate();

                    // Add to combobox2 to reflect change immediately
                    combobox2.getItems().add(selectedMovie);
                    textField1.clear();
                    System.out.println("Movie saved!");
                }
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error saving movie: " + ex.getMessage());
            }
        });

        // Remove button — sets isactive to 0 instead of deleting
        button2.setOnAction(e -> {
            String selectedMovie = combobox2.getValue();

            if (selectedMovie == null) {
                System.out.println("Please select a movie to remove.");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();
                String sql = "UPDATE movies SET isactive = 0 WHERE title = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, selectedMovie);
                stmt.executeUpdate();

                // Remove from combobox2 to reflect change immediately
                combobox2.getItems().remove(selectedMovie);
                System.out.println("Movie removed!");
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error removing movie: " + ex.getMessage());
            }
        });

        // GridPane
        GridPane gridpane = new GridPane();
        gridpane.setMinSize(600, 400);
        gridpane.setPadding(new Insets(10, 10, 10, 10));
        gridpane.setVgap(10);
        gridpane.setHgap(10);
        gridpane.setAlignment(Pos.CENTER);

        // Arrangement of nodes
        gridpane.add(text1,      0, 0);
        gridpane.add(combobox1,  1, 0);
        gridpane.add(text2,      0, 1);
        gridpane.add(textField1, 1, 1);
        gridpane.add(button1,    1, 2);
        gridpane.add(text3,      0, 3);
        gridpane.add(combobox2,  1, 3);
        gridpane.add(button2,    1, 4);

        // Styling
        button1.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        button2.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        gridpane.setStyle("-fx-background-color: #FAD7A0; -fx-font-family: 'Verdana';");

        // Scene
        Scene scene = new Scene(gridpane);
        stage1.setTitle("Movies");
        stage1.setScene(scene);
        stage1.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}