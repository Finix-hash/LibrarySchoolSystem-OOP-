package UI;

import Data.FileHandler;
import Logic.Features;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Screen;
import javafx.stage.Stage;
import model.Book;
import model.FacultyMember;
import model.LibraryMember;
import model.StudentMember;

public class Staff_MemberController {

    @FXML private Label RegisteredMember;
    @FXML private Label AvailableCopy;
    @FXML private Label Penalties;

    @FXML private TableView<String[]> RecentActivityTable;
    @FXML private TableColumn<String[], String> ActivityMemberIdColumn;
    @FXML private TableColumn<String[], String> ActivityMemberNameColumn;
    @FXML private TableColumn<String[], String> ActivityBookColumn;
    @FXML private TableColumn<String[], String> ActivityStatusColumn;

    @FXML private TextField MemberSearchField;

    @FXML private TableView<String[]> MemberTable;
    @FXML private TableColumn<String[], String> MemberIdColumn;
    @FXML private TableColumn<String[], String> MemberNameColumn;
    @FXML private TableColumn<String[], String> Member_TypeColumn;
    @FXML private TableColumn<String[], String> BorrowedColumn;
    @FXML private TableColumn<String[], String> PenaltyColumn;

    @FXML private TextField BookSearchField;
 
    @FXML private TableView<Book> BookTable;
    @FXML private TableColumn<Book, String> TitleBookColumn;
    @FXML private TableColumn<Book, String> AuthorBookColumn;
    @FXML private TableColumn<Book, String> ISBNColumn;
    @FXML private TableColumn<Book, String> AvailableBookColumn;
    @FXML private TableColumn<Book, String> TotalBookColumn;
    @FXML private TableColumn<Book, String> StatusBookColumn;

    @FXML private TextField BorrowMemberIdField;
    @FXML private TextField BorrowBookIsbnField;
    @FXML private ComboBox<String> CirculationFilter;
    @FXML private TableView<String[]> CirculationTable;
    @FXML private TableColumn<String[], String> CirculationMemberIdColumn;
    @FXML private TableColumn<String[], String> CirculationMemberTypeColumn;
    @FXML private TableColumn<String[], String> CirculationBookColumn;
    @FXML private TableColumn<String[], String> CirculationIsbnColumn;
    @FXML private TableColumn<String[], String> CirculationStatusColumn;
//---------------Loads staff overview counts and recent borrowing activity----------------------
    @FXML
    private void initialize() {
        List<LibraryMember> members = Features.allMembers();
        List<Book> books = FileHandler.loadBooks();

        setLabelText(RegisteredMember, String.valueOf(members.size()));
        setLabelText(AvailableCopy, String.valueOf(availableCopyCount(books)));
        setLabelText(Penalties, formatPenalty(totalPenalties(members)));
        loadRecentActivity(members);

        if (MemberTable != null) {
            Members_Dashboard(members);
            MemberSearchField.textProperty().addListener((observable, oldValue, newValue) ->
                    refreshMemberTable(newValue));
        }

        StaffBooksTable();
        StaffCirculationTable();
    }

    private int availableCopyCount(List<Book> books) {
        int count = 0;
        for (Book book : books) count += book.getAvailableCopies();
        return count;
    }

    private double totalPenalties(List<LibraryMember> members) {
        double total = 0.0;
        for (LibraryMember member : members) total += member.getPenaltyBalance();
        return total;
    }

    private String formatPenalty(double amount) {
        return String.format("\u20B1%.2f", amount);
    }

    private void loadRecentActivity(List<LibraryMember> members) {
        if (RecentActivityTable == null) return;

        ActivityMemberIdColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[0]));
        ActivityMemberNameColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[1]));
        ActivityBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[2]));
        ActivityStatusColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[3]));

        List<String[]> records = new ArrayList<>();
        for (String[] record : FileHandler.loadBorrowRecords()) {
            if (record.length < 4) continue;
            records.add(new String[]{record[0], memberName(record[0], members), record[2], record[3]});
        }
        Collections.reverse(records);
        RecentActivityTable.setItems(FXCollections.observableArrayList(records));
    }

    private String memberName(String memberId, List<LibraryMember> members) {
        for (LibraryMember member : members) {
            if (member.getMemberID().equalsIgnoreCase(memberId)) return member.getName();
        }
        return "Unknown member";
    }
//----------------Handles staff navigation, logout, screen loading, and error message--------------------------------
    private void setLabelText(Label label, String value) {
        if (label != null) label.setText(value);
    }

    @FXML
    private void handleStaffMenuNavigation(ActionEvent event) {
        Button button = (Button) event.getSource();
        String pageName;

        switch (button.getText()) {
            case "Overview": pageName = "Staff_Dashboard.fxml"; break;
            case "Members": pageName = "Staff_Members.fxml"; break;
            case "Books": pageName = "Staff_Books.fxml"; break;
            case "Circulation": pageName = "Staff_Circulation.fxml"; break;
            default: return;
        }

        showPage(event, pageName);
    }

    @FXML
    private void handleStaffLogout(ActionEvent event) {
        showPage(event, "LogIn.fxml");
    }

    private void showPage(ActionEvent event, String pageName) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(pageName));
            Button source = (Button) event.getSource();
            Stage stage = (Stage) source.getScene().getWindow();
            stage.setScene(new Scene(page));
            stage.sizeToScene();
            centerWindow(stage);
        } catch (IOException | NullPointerException exception) {
            exception.printStackTrace();
            showError("Could not open " + pageName + ".");
        }
    }

    private void centerWindow(Stage stage) {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
        stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Page Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
//-----------Builds and refreshes the member table---------------------------------------
    private void Members_Dashboard(List<LibraryMember> members) {
        if (MemberTable == null) return;

        MemberIdColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[0]));
        MemberNameColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[1]));
        Member_TypeColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[2]));
        BorrowedColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[3]));
        PenaltyColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[4]));

        List<String[]> rows = new ArrayList<>();
        for (LibraryMember member : members) {
            rows.add(new String[]{
                member.getMemberID(),
                member.getName(),
                Features.memberType(member),
                String.valueOf(Features.currentBorrowCount(member)),
                formatPenalty(member.getPenaltyBalance())
            });
        }
        MemberTable.setItems(FXCollections.observableArrayList(rows));
    }

    private void refreshMemberTable(String query) {
        if (MemberTable == null) return;

        String search = query == null ? "" : query.trim();
        List<LibraryMember> members = search.isEmpty()
                ? Features.allMembers()
                : Features.searchMembers(search);
        Members_Dashboard(members);
    }
//---------------------Handles adding and removing members, changing penalties, prompting for input, and confirming actions---------------
    @FXML
    private void handleAddMember(ActionEvent event) {
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>(
                "Student", List.of("Student", "Faculty", "Member"));
        typeDialog.setTitle("Add member");
        typeDialog.setHeaderText("Choose the member type");
        typeDialog.setContentText("Type:");
        Optional<String> type = typeDialog.showAndWait();
        if (type.isEmpty()) return;

        Optional<String> name = promptText("Add member", "Enter the member's name:");
        if (name.isEmpty()) return;
        Optional<String> memberId = promptText("Add member", "Enter the member ID:");
        if (memberId.isEmpty()) return;
        Optional<String> password = promptPassword();
        if (password.isEmpty()) return;

        String cleanName = name.get().trim();
        String cleanId = memberId.get().trim();
        String cleanPassword = password.get().trim();
        if (cleanName.isEmpty() || cleanId.isEmpty() || cleanPassword.trim().isEmpty()) {
            showError("Name, member ID, and password are required.");
            return;
        }
        if (containsFileDelimiter(cleanName) || containsFileDelimiter(cleanId)
                || containsFileDelimiter(cleanPassword)) {
            showError("These fields cannot contain a vertical bar or a line break.");
            return;
        }

        LibraryMember newMember;
        switch (type.get()) {
            case "Faculty":
                newMember = new FacultyMember(cleanName, cleanId, cleanPassword, 0.0);
                break;
            case "Member":
                newMember = new LibraryMember(cleanName, cleanId, cleanPassword, 0.0);
                break;
            default:
                newMember = new StudentMember(cleanName, cleanId, cleanPassword, 0.0);
                break;
        }

        if (!Features.addMember(newMember)) {
            showError("Member details are invalid or the ID is already in use.");
            return;
        }
        refreshMemberTable(MemberSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Member added", "The member was added successfully.");
    }

    @FXML
    private void handleRemoveMember(ActionEvent event) {
        String memberId = selectedMemberId();
        if (memberId == null) return;

        LibraryMember member = findMember(memberId, Features.allMembers());
        if (member == null) {
            showError("The selected member could not be found.");
            refreshMemberTable(MemberSearchField.getText());
            return;
        }

        if (!confirm("Remove member", "Remove " + member.getName() + " (" + memberId + ")?")) {
            return;
        }

        if (!Features.removeMember(memberId)) {
            showError("Return this member's borrowed books before removing the account.");
            return;
        }
        refreshMemberTable(MemberSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Member removed", "The member was removed.");
    }

    @FXML
    private void handleAddPenalty(ActionEvent event) {
        String memberId = selectedMemberId();
        if (memberId == null) return;

        Optional<String> amountText = promptText("Add penalty", "Enter the penalty amount:");
        if (amountText.isEmpty()) return;

        double amount;
        try {
            amount = Double.parseDouble(amountText.get().trim());
        } catch (NumberFormatException exception) {
            showError("Enter a valid number for the penalty amount.");
            return;
        }
        if (!Double.isFinite(amount) || amount <= 0.0) {
            showError("The penalty amount must be greater than zero.");
            return;
        }

        LibraryMember member = findMember(memberId, Features.allMembers());
        if (member == null) {
            showError("The selected member could not be found.");
            return;
        }

        if (!Features.addPenalty(memberId, amount)) {
            showError("Could not update this member's penalty balance.");
            return;
        }
        refreshMemberTable(MemberSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Penalty added",
                formatPenalty(amount) + " was added to " + member.getName() + "'s balance.");
    }

    @FXML
    private void handleClearPenalty(ActionEvent event) {
        String memberId = selectedMemberId();
        if (memberId == null) return;

        LibraryMember member = findMember(memberId, Features.allMembers());
        if (member == null) {
            showError("The selected member could not be found.");
            return;
        }
        if (member.getPenaltyBalance() <= 0.0) {
            showMessage(Alert.AlertType.INFORMATION, "No penalty", "This member has no penalty balance.");
            return;
        }
        if (!confirm("Clear penalty", "Clear the penalty balance for " + member.getName() + "?")) {
            return;
        }

        if (!Features.clearPenalty(memberId)) {
            showError("Could not clear this member's penalty balance.");
            return;
        }
        refreshMemberTable(MemberSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Penalty cleared", "The member's penalty balance is now zero.");
    }

    private String selectedMemberId() {
        if (MemberTable == null) return null;
        String[] selectedRow = MemberTable.getSelectionModel().getSelectedItem();
        if (selectedRow == null) {
            showError("Select a member from the table first.");
            return null;
        }
        return selectedRow[0];
    }

    private LibraryMember findMember(String memberId, List<LibraryMember> members) {
        for (LibraryMember member : members) {
            if (member.getMemberID().equalsIgnoreCase(memberId)) return member;
        }
        return null;
    }

    private Optional<String> promptText(String title, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    private Optional<String> promptPassword() {
        javafx.scene.control.Dialog<String> dialog = new javafx.scene.control.Dialog<>();
        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();
        dialog.setTitle("Add member");
        dialog.setHeaderText("Set the member's password");
        dialog.getDialogPane().setContent(passwordField);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ButtonType.OK ? passwordField.getText() : null);
        return dialog.showAndWait();
    }

    private boolean containsFileDelimiter(String value) {
        return value.contains("|") || value.contains("\n") || value.contains("\r");
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void StaffBooksTable() {
        if (BookTable == null) return;

        TitleBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getTitle()));
        AuthorBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getAuthor()));
        ISBNColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getIsbn()));
        AvailableBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(String.valueOf(cell.getValue().getAvailableCopies())));
        TotalBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(String.valueOf(cell.getValue().getTotalCopies())));
        StatusBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getAvailableCopies() > 0
                        ? "Available" : "Unavailable"));

        BookSearchField.textProperty().addListener((observable, oldValue, newValue) ->
                refreshBookTable(newValue));
        refreshBookTable("");
    }

    private void refreshBookTable(String query) {
        if (BookTable == null) return;
        BookTable.setItems(FXCollections.observableArrayList(
                Features.findBooks(query, false)));
    }
//-------------------------------------------------------------------------------------------------
    //-----------------------------------------------
    
    private void StaffCirculationTable() {
        if (CirculationTable == null) return;

        CirculationMemberIdColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[0]));
        CirculationMemberTypeColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[1]));
        CirculationBookColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[2]));
        CirculationIsbnColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[3]));
        CirculationStatusColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue()[4]));

        CirculationFilter.setItems(FXCollections.observableArrayList(
                "All records", "Currently borrowed", "Returned"));
        CirculationFilter.setValue("Currently borrowed");
        CirculationFilter.valueProperty().addListener((observable, oldValue, newValue) ->
                refreshCirculationTable());
        refreshCirculationTable();
    }

    private void refreshCirculationTable() {
        if (CirculationTable == null) return;

        String filter = CirculationFilter.getValue();
        List<LibraryMember> members = Features.allMembers();
        List<String[]> rows = new ArrayList<>();
        List<String[]> records = FileHandler.loadBorrowRecords();
        Collections.reverse(records);

        for (String[] record : records) {
            if (record.length < 4) continue;
            String status = record[3];

            if ("Currently borrowed".equals(filter)
                    && !"BORROWED".equalsIgnoreCase(status)) continue;
            if ("Returned".equals(filter)
                    && !"RETURNED".equalsIgnoreCase(status)) continue;

            LibraryMember member = findMember(record[0], members);
            String type = member == null ? "Unknown" : Features.memberType(member);
            rows.add(new String[]{record[0], type, record[2], record[1], status});
        }

        CirculationTable.setItems(FXCollections.observableArrayList(rows));
    }

    @FXML
    private void handleAssignBorrow(ActionEvent event) {
        String memberId = BorrowMemberIdField.getText().trim();
        String isbn = BorrowBookIsbnField.getText().trim();

        if (memberId.isEmpty() || isbn.isEmpty()) {
            showError("Enter both a member ID and a book ISBN.");
            return;
        }
        if (containsFileDelimiter(memberId) || containsFileDelimiter(isbn)) {
            showError("Member ID and ISBN cannot contain | or line breaks.");
            return;
        }

        LibraryMember member = findMember(memberId, Features.allMembers());
        if (member == null) {
            showError("No member was found with that ID.");
            return;
        }
        if (Features.remainingBorrows(member) <= 0) {
            showError("This member has reached their borrowing limit.");
            return;
        }

        List<Book> books = FileHandler.loadBooks();
        Book selectedBook = null;
        for (Book book : books) {
            if (book.getIsbn().equalsIgnoreCase(isbn)) {
                selectedBook = book;
                break;
            }
        }
        if (selectedBook == null) {
            showError("No book was found with that ISBN.");
            return;
        }
        if (selectedBook.getAvailableCopies() <= 0) {
            showError("There are no available copies of this book.");
            return;
        }

        selectedBook.setAvailableCopies(selectedBook.getAvailableCopies() - 1);
        FileHandler.rewriteBooks(books);
        FileHandler.addBorrowRecord(member.getMemberID(), selectedBook.getIsbn(),
                selectedBook.getTitle(), "BORROWED");

        BorrowMemberIdField.clear();
        BorrowBookIsbnField.clear();
        refreshCirculationTable();
        refreshBookTable(BookSearchField == null ? "" : BookSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Book borrowed",
                selectedBook.getTitle() + " was assigned to " + member.getName() + ".");
    }

    @FXML
    private void handleMarkReturned(ActionEvent event) {
        String[] selectedRow = CirculationTable.getSelectionModel().getSelectedItem();
        if (selectedRow == null) {
            showError("Select a borrow record first.");
            return;
        }
        if (!"BORROWED".equalsIgnoreCase(selectedRow[4])) {
            showError("This book has already been returned.");
            return;
        }

        String memberId = selectedRow[0];
        String isbn = selectedRow[3];
        List<String[]> records = FileHandler.loadBorrowRecords();
        String[] matchingRecord = null;
        for (String[] record : records) {
            if (record.length >= 4
                    && record[0].equalsIgnoreCase(memberId)
                    && record[1].equalsIgnoreCase(isbn)
                    && "BORROWED".equalsIgnoreCase(record[3])) {
                matchingRecord = record;
                break;
            }
        }
        if (matchingRecord == null) {
            showError("The active borrow record could not be found.");
            refreshCirculationTable();
            return;
        }

        List<Book> books = FileHandler.loadBooks();
        Book returnedBook = null;
        for (Book book : books) {
            if (book.getIsbn().equalsIgnoreCase(isbn)) {
                returnedBook = book;
                break;
            }
        }
        if (returnedBook == null) {
            showError("The book is missing from the catalogue, so the return was not saved.");
            return;
        }

        matchingRecord[3] = "RETURNED";
        returnedBook.setAvailableCopies(Math.min(returnedBook.getTotalCopies(),
                returnedBook.getAvailableCopies() + 1));
        FileHandler.rewriteBorrowRecords(records);
        FileHandler.rewriteBooks(books);

        refreshCirculationTable();
        refreshBookTable(BookSearchField == null ? "" : BookSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Book returned",
                returnedBook.getTitle() + " was marked as returned.");
    }
    
    @FXML
    private void handleAddBooks (ActionEvent event){
        Optional<String> titleInput =
            promptText("Add Book", "Enter the book title:");
    if (titleInput.isEmpty()) return;
        Optional<String> authorInput =
            promptText("Add Book", "Enter the author's name:");
    if (authorInput.isEmpty()) return;

    Optional<String> isbnInput =
            promptText("Add Book", "Enter the ISBN:");
    if (isbnInput.isEmpty()) return;

    Optional<String> copiesInput =
            promptText("Add Book", "Enter the number of copies:");
    if (copiesInput.isEmpty()) return;
    
    String title = titleInput.get().trim();
    String author = authorInput.get().trim();
    String isbn = isbnInput.get().trim();
    if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()
            || containsFileDelimiter(title)
            || containsFileDelimiter(author)
            || containsFileDelimiter(isbn)) {
        showError("Enter valid details. Fields cannot contain | or line breaks.");
        return;
    }

    int copies;
    try {
        copies = Integer.parseInt(copiesInput.get().trim());
    } catch (NumberFormatException exception) {
        showError("Enter a whole number for the copies.");
        return;
    }

    if (copies < 1) {
        showError("The book must have at least one copy.");
        return;
    }

    for (Book book : FileHandler.loadBooks()) {
        if (book.getIsbn().equalsIgnoreCase(isbn)) {
            showError("A book with that ISBN already exists.");
            return;
        }
    }

    FileHandler.saveBook(title, author, isbn, copies);
    refreshBookTable(BookSearchField.getText());
    showMessage(Alert.AlertType.INFORMATION, "Book added",
            "The book was added successfully.");
        

    }
    
    @FXML
    private void handleRemoveBook (ActionEvent event){
      Book selectedBook = BookTable.getSelectionModel().getSelectedItem();
        if (selectedBook == null) {
           showError("Select a book from the table first.");
            return;
        }
        String isbn = selectedBook.getIsbn();
        String bookTitle = selectedBook.getTitle();
        if (!confirm ("Remove Book", "Remove " + selectedBook.getTitle() + "(" + isbn + ")?")){
            return;
        }
        List<Book> books = FileHandler.loadBooks();
        boolean removed = books.removeIf(book -> book.getIsbn().equalsIgnoreCase(isbn));
        
        if (!removed) {
        showError("The selected book could not be found.");
        return;
    }
        FileHandler.rewriteBooks(books);
        refreshBookTable(BookSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Book removed",
            "The book was removed successfully.");
    }
    
    @FXML
    private void editCopies (ActionEvent event){
        Book selectedBook = BookTable.getSelectionModel().getSelectedItem();
        
        if (selectedBook == null) {
           showError("Select a book from the table first.");
            return;
        }
        
        Optional<String> copiesInput = promptText("Edit Copies", "Enter the new total number of copies for " + selectedBook.getTitle() + ":");
        
        if (copiesInput.isEmpty()) return;
        
        int newTotalCopies;
        
        try {
            
            newTotalCopies = Integer.parseInt(copiesInput.get().trim());
        } 
            catch (NumberFormatException exception) {
            showError("Enter a whole number.");
            return;
        }
        
        int borrowedCopies = selectedBook.getTotalCopies() - selectedBook.getAvailableCopies();
        
        if (newTotalCopies < 1 || newTotalCopies < borrowedCopies) {
        showError("The total must be at least " + Math.max(1, borrowedCopies) + " because some copies may be borrowed.");
        
        return;
        
        
    }
        List<Book> books = FileHandler.loadBooks();

        for (Book book : books) {
            if (book.getIsbn().equalsIgnoreCase(selectedBook.getIsbn())) {
                book.setTotalCopies(newTotalCopies);
                book.setAvailableCopies(newTotalCopies - borrowedCopies);
                break;
            }
        }

        FileHandler.rewriteBooks(books);
        refreshBookTable(BookSearchField.getText());
        showMessage(Alert.AlertType.INFORMATION, "Copies updated", "The book's copy count was updated.");
        
    }
    
}
