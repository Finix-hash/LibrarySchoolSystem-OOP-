package UI;


import Data.FileHandler;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Screen;
import javafx.stage.Stage;
import model.LibraryMember;
import model.StaffMember;

public class LogInController {
    
    public static LibraryMember currentMember;
    
    @FXML
    private ToggleButton Memberbutton;

    @FXML
    private ToggleButton Staffbutton;
    
    @FXML
    private TextField IdLogin_Field;
    
    @FXML
    private PasswordField Password_Field;
    
    @FXML 
    private Button Login;
    
    @FXML
    private void handlelogin(){
        
        
        String id = IdLogin_Field.getText().trim();
        String password = Password_Field.getText();
        
        if (id.isEmpty() || password.isEmpty()){
            System.out.println("Please enter both username and password.");
            return;
        }
        
        if (Memberbutton.isSelected()){
            
            LibraryMember member = FileHandler.loadMembers(id, password);
            if (member != null){
                currentMember = member;
                System.out.println("Login successful! Welcome, " + member.getName() + ".");
                try {
                    Parent dashboard = FXMLLoader.load(getClass().getResource("Member_Profile.fxml"));
                    Stage stage = (Stage) IdLogin_Field.getScene().getWindow();
                    stage.setScene(new Scene(dashboard));
                    stage.sizeToScene();
                    Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
                    stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
                    stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
                return;
            }
        }else if (Staffbutton.isSelected()){
            for (String[] staff : FileHandler.loadStaff()){
                if (staff.length >= 3 && staff[1].equals(id) && staff[2].equals(password)){
                    
                    try {
                    Parent dashboard = FXMLLoader.load(getClass().getResource("Staff_Dashboard.fxml"));
                    Stage stage = (Stage) IdLogin_Field.getScene().getWindow();
                    stage.setScene(new Scene(dashboard));
                    stage.sizeToScene();
                    Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
                    stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
                    stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
                return;
                }
            }
        }
        else {
            System.out.println("Please select an account type: Member or Staff.");
            return;
        }
        
        System.out.println("Invalid ID or password.");
    }
    
}