package UI;

import Logic.Features;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.stage.Screen;
import javafx.stage.Stage;
import model.Book;
import model.LibraryMember;

public class MemberMenu_Controller {

    @FXML private Label Welcome_Name;
    @FXML private Label Member_Name;
    @FXML private Label Member_Id;
    @FXML private Label MemberType;
    @FXML private Label MemberType_2;
    @FXML private Label Borrowing_Limit;
    @FXML private Label Remaining_Borrows;
    @FXML private Label Penalty_Balance;
    @FXML private Label Overview_BooksBorrowed;
    @FXML private Label Overview_BorrowsRemaining;

    @FXML private TableView<String[]> CurrentlyBorrowedTable;
    @FXML private TableColumn<String[], String> BorrowedTitleColumn;
    @FXML private TableColumn<String[], String> BorrowedISBNColumn;
    @FXML private TableColumn<String[], String> BorrowedStatusColumn;

    @FXML private TextField BookSearchField;
    @FXML private CheckBox AvailableOnlyCheckBox;
    @FXML private TableView<Book> BrowseBooksTable;
    @FXML private TableColumn<Book, String> BrowseTitleColumn;
    @FXML private TableColumn<Book, String> BrowseAuthorColumn;
    @FXML private TableColumn<Book, String> BrowseISBNColumn;
    @FXML private TableColumn<Book, String> BrowseCopiesColumn;
    @FXML private TableColumn<Book, String> BrowseAvailabilityColumn;

    @FXML private TableView<String[]> ActivityCurrentTable;
    @FXML private TableColumn<String[], String> ActivityCurrentTitleColumn;
    @FXML private TableColumn<String[], String> ActivityCurrentISBNColumn;
    @FXML private TableColumn<String[], String> ActivityCurrentStatusColumn;
    @FXML private TableView<String[]> ActivityHistoryTable;
    @FXML private TableColumn<String[], String> ActivityHistoryTitleColumn;
    @FXML private TableColumn<String[], String> ActivityHistoryISBNColumn;
    @FXML private TableColumn<String[], String> ActivityHistoryStatusColumn;

    @FXML private PasswordField Current_Password;
    @FXML private PasswordField New_Password;
    @FXML private PasswordField Confirm_Password;

    @FXML
    private void initialize() {
        LibraryMember member = LogInController.currentMember;
        if (member == null) return;

        setLabelText(Welcome_Name, "Welcome, " + member.getName());
        setLabelText(Member_Name, member.getName());
        setLabelText(Member_Id, member.getMemberID());
        String type = Features.memberType(member);
        setLabelText(MemberType, type);
        setLabelText(MemberType_2, type);
        setLabelText(Borrowing_Limit, String.valueOf(Features.borrowLimit(member)));
        setLabelText(Remaining_Borrows, String.valueOf(Features.remainingBorrows(member)));
        setLabelText(Penalty_Balance, formatPenalty(member));

        setLabelText(Overview_BooksBorrowed,
                String.valueOf(Features.currentBorrowCount(member)));
        setLabelText(Overview_BorrowsRemaining,
                String.valueOf(Features.remainingBorrows(member)));
        loadCurrentlyBorrowed(member);
        configureBrowseBooks();
        loadMemberActivity(member);
    }

    private void loadCurrentlyBorrowed(LibraryMember member) {
        configureBorrowTable(CurrentlyBorrowedTable, BorrowedTitleColumn,
                BorrowedISBNColumn, BorrowedStatusColumn,
                Features.currentBorrowRecords(member));
    }

    private void loadMemberActivity(LibraryMember member) {
        configureBorrowTable(ActivityCurrentTable, ActivityCurrentTitleColumn,
                ActivityCurrentISBNColumn, ActivityCurrentStatusColumn,
                Features.currentBorrowRecords(member));
        configureBorrowTable(ActivityHistoryTable, ActivityHistoryTitleColumn,
                ActivityHistoryISBNColumn, ActivityHistoryStatusColumn,
                Features.returnedBorrowRecords(member));
    }

    private void configureBorrowTable(TableView<String[]> table,
            TableColumn<String[], String> titleColumn,
            TableColumn<String[], String> isbnColumn,
            TableColumn<String[], String> statusColumn,
            java.util.List<String[]> records) {
        if (table == null) return;

        titleColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[2]));
        isbnColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[1]));
        statusColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[3]));
        statusColumn.setCellFactory(column -> new TableCell<String[], String>() {
            private final Label statusPill = new Label();

            {
                getStyleClass().add("borrow-status-cell");
                statusPill.getStyleClass().add("borrow-status-pill");
            }

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null || status.trim().isEmpty()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    statusPill.getStyleClass().remove("returned-status-pill");
                    if (status.equalsIgnoreCase("RETURNED")) {
                        statusPill.getStyleClass().add("returned-status-pill");
                    }
                    String formattedStatus = status.trim();
                    statusPill.setText(formattedStatus.substring(0, 1).toUpperCase()
                            + formattedStatus.substring(1).toLowerCase());
                    setGraphic(statusPill);
                    setText(null);
                }
            }
        });

        table.setItems(FXCollections.observableArrayList(records));
    }

    private void configureBrowseBooks() {
        if (BrowseBooksTable == null) return;

        BrowseTitleColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getTitle()));
        BrowseAuthorColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getAuthor()));
        BrowseISBNColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getIsbn()));
        BrowseCopiesColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getAvailableCopies()
                        + " / " + cell.getValue().getTotalCopies()));
        BrowseAvailabilityColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getAvailableCopies() > 0
                        ? "Available" : "Unavailable"));
        BrowseAvailabilityColumn.setCellFactory(column -> new TableCell<Book, String>() {
            private final Label statusPill = new Label();

            {
                getStyleClass().add("browse-status-cell");
                statusPill.getStyleClass().add("borrow-status-pill");
            }

            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null || status.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                statusPill.getStyleClass().remove("unavailable-status-pill");
                if (status.equalsIgnoreCase("Unavailable")) {
                    statusPill.getStyleClass().add("unavailable-status-pill");
                }
                statusPill.setText(status);
                setGraphic(statusPill);
                setText(null);
            }
        });

        BookSearchField.textProperty().addListener((observable, oldValue, newValue) ->
                refreshBookCatalog());
        AvailableOnlyCheckBox.selectedProperty().addListener((observable, oldValue, newValue) ->
                refreshBookCatalog());
        refreshBookCatalog();
    }

    private void refreshBookCatalog() {
        if (BrowseBooksTable == null) return;

        String query = BookSearchField.getText();
        boolean availableOnly = AvailableOnlyCheckBox.isSelected();
        BrowseBooksTable.setItems(FXCollections.observableArrayList(
                Features.findBooks(query, availableOnly)));
    }

    private void setLabelText(Label label, String text) {
        if (label != null) label.setText(text);
    }

    private String formatPenalty(LibraryMember member) {
        return String.format("\u20B1%.2f", member.getPenaltyBalance());
    }

    @FXML
    private void handleMenuNavigation(ActionEvent event) {
        Button button = (Button) event.getSource();
        String pageName;

        switch (button.getText()) {
            case "Profile": 
                pageName = "Member_Profile.fxml"; break;
            case "Overview": 
                pageName = "Member_Dashboard.fxml"; break;
            case "Browse books": 
                pageName = "Member_Browse.fxml"; break;
            case "My activity": 
                pageName = "Member_MyActivity.fxml"; break;
            default: return;
        }

        showPage(event, pageName);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        LogInController.currentMember = null;
        showPage(event, "LogIn.fxml");
    }

    private void showPage(ActionEvent event, String pageName) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(pageName));
            Button button = (Button) event.getSource();
            Stage stage = (Stage) button.getScene().getWindow();
            stage.setScene(new Scene(page));
            stage.sizeToScene();
            centerWindow(stage);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Page Error", "Could not open " + pageName);
        }
    }

    private void centerWindow(Stage stage) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
        stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
    }

    @FXML
    private void handleUpdatePassword() {
        LibraryMember member = LogInController.currentMember;
        if (member == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "No member is logged in.");
            return;
        }

        String currentPassword = Current_Password.getText();
        String newPassword = New_Password.getText();

        if (!member.verifyPassword(currentPassword)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Current password is incorrect.");
            return;
        }
        if (newPassword.trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "New password cannot be empty.");
            return;
        }
        if (!newPassword.equals(Confirm_Password.getText())) {
            showAlert(Alert.AlertType.ERROR, "Error", "New passwords do not match.");
            return;
        }

        LibraryMember updatedMember = Features.updatePassword(member, newPassword);
        if (updatedMember == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Member account was not found.");
            return;
        }

        LogInController.currentMember = updatedMember;
        Current_Password.clear();
        New_Password.clear();
        Confirm_Password.clear();
        showAlert(Alert.AlertType.INFORMATION, "Success", "Password updated successfully.");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
