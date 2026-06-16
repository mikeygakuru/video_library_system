import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import javafx.scene.control.Button;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Rental extends Application {
    @Override
    public void start(Stage stage2) {
        // Texts
        Text text1 = new Text("Customer:");
        Text text2 = new Text("Genre:");
        Text text3 = new Text("Movies:");
        Text text4 = new Text("Borrowed:");
        Text text5 = new Text("Returned:");

        // Comboboxes
        ComboBox<String> comboBox1 = new ComboBox<>();
        ComboBox<String> comboBox2 = new ComboBox<>();
        ComboBox<String> comboBox3 = new ComboBox<>();
        ComboBox<String> comboBox4 = new ComboBox<>();
        ComboBox<String> comboBox5 = new ComboBox<>();

        // Editable comboboxes
        comboBox1.setEditable(true);
        comboBox3.setEditable(true);
        comboBox4.setEditable(true);
        comboBox5.setEditable(true);

        // Load clients from database into comboBox1
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT fullname FROM clients WHERE isactive = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                comboBox1.getItems().add(rs.getString("fullname"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading clients: " + ex.getMessage());
        }

        // Load genres from database into comboBox2
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT genre FROM genres WHERE isactive = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                comboBox2.getItems().add(rs.getString("genre"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading genres: " + ex.getMessage());
        }

        // Load borrowed movies from database into comboBox4
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT m.title FROM rentals r JOIN movies m ON r.movie_id = m.id WHERE r.returned = 0";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                comboBox4.getItems().add(rs.getString("title"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading borrowed movies: " + ex.getMessage());
        }

        // Load returned movies from database into comboBox5
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT m.title FROM rentals r JOIN movies m ON r.movie_id = m.id WHERE r.returned = 1";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                comboBox5.getItems().add(rs.getString("title"));
            }
            conn.close();
        } catch (Exception ex) {
            System.out.println("Error loading returned movies: " + ex.getMessage());
        }

        // Genre selection loads movies from database
        comboBox2.setOnAction(e -> {
            String selectedGenre = comboBox2.getValue();
            if (selectedGenre == null) return;
            comboBox3.getItems().clear();

            try {
                Connection conn = DBConnection.getConnection();
                String sql = "SELECT m.title FROM movies m JOIN genres g ON m.genre_id = g.id WHERE g.genre = ? AND m.isactive = 1";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, selectedGenre);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    comboBox3.getItems().add(rs.getString("title"));
                }
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error loading movies: " + ex.getMessage());
            }
        });

        // Buttons
        Button button1 = new Button("Save!");
        Button button2 = new Button("Return!");

        // Borrow button — saves rental to database
        button1.setOnAction(e -> {
            String selectedClient = comboBox1.getValue();
            String selectedMovie  = comboBox3.getValue();

            if (selectedClient == null || selectedMovie == null) {
                System.out.println("Please select a customer and a movie.");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();

                // Get client_id
                String getClientId = "SELECT id FROM clients WHERE fullname = ?";
                PreparedStatement clientStmt = conn.prepareStatement(getClientId);
                clientStmt.setString(1, selectedClient);
                ResultSet clientRs = clientStmt.executeQuery();

                // Get movie_id
                String getMovieId = "SELECT id FROM movies WHERE title = ?";
                PreparedStatement movieStmt = conn.prepareStatement(getMovieId);
                movieStmt.setString(1, selectedMovie);
                ResultSet movieRs = movieStmt.executeQuery();

                if (clientRs.next() && movieRs.next()) {
                    int clientId = clientRs.getInt("id");
                    int movieId  = movieRs.getInt("id");

                    // Insert rental record
                    String sql = "INSERT INTO rentals (client_id, movie_id, returned) VALUES (?, ?, 0)";
                    PreparedStatement rentalStmt = conn.prepareStatement(sql);
                    rentalStmt.setInt(1, clientId);
                    rentalStmt.setInt(2, movieId);
                    rentalStmt.executeUpdate();

                    // Reflect change immediately
                    comboBox4.getItems().add(selectedMovie);
                    System.out.println("Rental saved!");
                }
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error saving rental: " + ex.getMessage());
            }
        });

        // Return button — updates returned to 1 in database
        button2.setOnAction(e -> {
            String borrowedMovie = comboBox4.getValue();

            if (borrowedMovie == null) {
                System.out.println("Please select a movie to return.");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();
                String sql = "UPDATE rentals SET returned = 1 WHERE movie_id = (SELECT id FROM movies WHERE title = ?) AND returned = 0";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, borrowedMovie);
                stmt.executeUpdate();

                // Reflect change immediately
                comboBox5.getItems().add(borrowedMovie);
                comboBox4.getItems().remove(borrowedMovie);
                System.out.println("Movie returned!");
                conn.close();
            } catch (Exception ex) {
                System.out.println("Error returning movie: " + ex.getMessage());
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
        gridpane.add(text1,    0, 0);
        gridpane.add(text2,    0, 1);
        gridpane.add(text3,    0, 2);
        gridpane.add(text4,    0, 4);
        gridpane.add(text5,    0, 6);
        gridpane.add(comboBox1,1, 0);
        gridpane.add(comboBox2,1, 1);
        gridpane.add(comboBox3,1, 2);
        gridpane.add(comboBox4,1, 4);
        gridpane.add(comboBox5,1, 6);
        gridpane.add(button1,  1, 3);
        gridpane.add(button2,  1, 5);

        // Styling
        button1.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        button2.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        gridpane.setStyle("-fx-background-color: #F1948A; -fx-font-family: 'Tahoma';");

        // Scene
        Scene scene = new Scene(gridpane);
        stage2.setTitle("Rental");
        stage2.setScene(scene);
        stage2.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}