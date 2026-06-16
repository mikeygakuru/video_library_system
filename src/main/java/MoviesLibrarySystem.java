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


public class MoviesLibrarySystem extends Application {

    @Override
    public void start(Stage stage) {
        Text text1 = new Text("Name:");
        Text text2 = new Text("Registered:");
        TextField textfield1 = new TextField();
        textfield1.setPromptText("Enter your names");
        ComboBox<String> combobox = new ComboBox<>();
        Button button1 = new Button("Save");
        Button button2 = new Button("Remove");
        //GridPane
        GridPane gridpane = new GridPane();
        //Size of Pane
        gridpane.setMinSize(600, 400);
        //Padding
        gridpane.setPadding(new Insets(10, 10, 10, 10));
        //Vertical and horizontal gaps between columns
        gridpane.setVgap(10);
        gridpane.setHgap(10);
        //Grid alignment
        gridpane.setAlignment(Pos.CENTER);
        //Arrangement of nodes in the grid
        gridpane.add(text1, 0, 0);
        gridpane.add(textfield1, 1, 0);
        gridpane.add(button1, 1, 1);
        gridpane.add(text2, 0, 2);
        gridpane.add(combobox, 1, 2);
        gridpane.add(button2, 1, 3);
        //Styling Nodes
        button1.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        button2.setStyle("-fx-background-color: black; -fx-text-fill: white;");
        gridpane.setStyle("-fx-background-color: #AED6F1;");
        gridpane.setStyle("-fx-background-color: #AED6F1; -fx-font-family: 'Arial';");
        //Scene Object
        Scene scene = new Scene(gridpane);


        //Title of Stage
        stage.setTitle("Movie Library System");
        //Adding scene to stage
        stage.setScene(scene);
        //Displaying contents of stage
        stage.show();
    }
        public static void main(String[] args){
            launch(args);
        }





    }





