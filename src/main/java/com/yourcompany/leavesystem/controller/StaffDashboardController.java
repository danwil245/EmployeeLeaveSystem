package com.yourcompany.leavesystem.controller;

import com.yourcompany.leavesystem.dao.LeaveRequestDAO;
import com.yourcompany.leavesystem.dao.LeaveTypeDAO;
import com.yourcompany.leavesystem.entity.Employee;
import com.yourcompany.leavesystem.entity.LeaveRequest;
import com.yourcompany.leavesystem.entity.LeaveType;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class StaffDashboardController {

    // Tab 1: Apply for Leave
    @FXML
    private ComboBox<LeaveType> leaveTypeCombo;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private TextArea reasonArea;
    @FXML
    private Button submitButton;
    @FXML
    private Label statusLabel;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label annualBalanceLabel;
    @FXML
    private Label sickBalanceLabel;
    @FXML
    private Button logoutButton;

    // Tab 2: My Leave History
    @FXML
    private TableView<LeaveRequest> historyTable;
    @FXML
    private TableColumn<LeaveRequest, String> typeCol;
    @FXML
    private TableColumn<LeaveRequest, String> startCol;
    @FXML
    private TableColumn<LeaveRequest, String> endCol;
    @FXML
    private TableColumn<LeaveRequest, String> reasonCol;
    @FXML
    private TableColumn<LeaveRequest, String> statusCol;

    private Employee currentUser;
    private LeaveTypeDAO leaveTypeDAO;
    private LeaveRequestDAO leaveRequestDAO;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void initData(Employee user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getFullName());
        loadLeaveBalances();
        loadLeaveHistory();
    }

    @FXML
    public void initialize() {
        this.leaveTypeDAO = new LeaveTypeDAO();
        this.leaveRequestDAO = new LeaveRequestDAO();

        loadLeaveTypes();
        setupHistoryTable();
    }

    private void loadLeaveBalances() {
        if (currentUser != null) {
            annualBalanceLabel.setText("Annual Leave: " + currentUser.getAnnualLeaveBalance() + " days");
            sickBalanceLabel.setText("Sick Leave: " + currentUser.getSickLeaveBalance() + " days");
        }
    }

    private void loadLeaveTypes() {
        List<LeaveType> types = leaveTypeDAO.getAllLeaveTypes();
        leaveTypeCombo.setItems(FXCollections.observableArrayList(types));

        leaveTypeCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(LeaveType object) {
                return object == null ? "" : object.getTypeName();
            }
            @Override
            public LeaveType fromString(String string) {
                return null;
            }
        });
    }

    private void setupHistoryTable() {
        // 1. Set what data goes in the cell (Cell Value Factory)
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLeaveType().getTypeName()));
        startCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStartDate().format(formatter)));
        endCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEndDate().format(formatter)));
        reasonCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getReason()));
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));

        // --- THIS IS THE FIX ---
        // We bind the column width to a percentage of the table's width.
        // We use .multiply(0.99) to account for potential scrollbars
        typeCol.prefWidthProperty().bind(historyTable.widthProperty().multiply(0.20).multiply(0.99)); // 20%
        startCol.prefWidthProperty().bind(historyTable.widthProperty().multiply(0.15).multiply(0.99)); // 15%
        endCol.prefWidthProperty().bind(historyTable.widthProperty().multiply(0.15).multiply(0.99)); // 15%
        reasonCol.prefWidthProperty().bind(historyTable.widthProperty().multiply(0.30).multiply(0.99)); // 30%
        statusCol.prefWidthProperty().bind(historyTable.widthProperty().multiply(0.20).multiply(0.99)); // 20%
        // --- END OF FIX ---
    }

    private void loadLeaveHistory() {
        if (currentUser != null) {
            List<LeaveRequest> history = leaveRequestDAO.getRequestsByEmployeeId(currentUser.getId());
            historyTable.setItems(FXCollections.observableArrayList(history));
        }
    }

    @FXML
    private void handleSubmit() {
        LeaveType type = leaveTypeCombo.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String reason = reasonArea.getText();

        if (type == null || startDate == null || endDate == null || reason.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error: All fields are required.");
            return;
        }

        if (endDate.isBefore(startDate)) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Error: End date cannot be before start date.");
            return;
        }

        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        int daysToSubtract = (int) daysBetween + 1;

        if ("Annual".equals(type.getTypeName())) {
            if (currentUser.getAnnualLeaveBalance() == null || currentUser.getAnnualLeaveBalance() < daysToSubtract) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error: Not enough annual leave balance for this request.");
                return;
            }
        } else if ("Sick".equals(type.getTypeName())) {
            if (currentUser.getSickLeaveBalance() == null || currentUser.getSickLeaveBalance() < daysToSubtract) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error: Not enough sick leave balance for this request.");
                return;
            }
        }

        LeaveRequest newRequest = new LeaveRequest();
        newRequest.setEmployee(currentUser);
        newRequest.setLeaveType(type);
        newRequest.setStartDate(startDate);
        newRequest.setEndDate(endDate);
        newRequest.setReason(reason);
        newRequest.setStatus("PENDING");

        leaveRequestDAO.saveLeaveRequest(newRequest);

        statusLabel.setStyle("-fx-text-fill: green;");
        statusLabel.setText("Success! Request submitted.");

        reasonArea.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        leaveTypeCombo.setValue(null);

        loadLeaveHistory();
        loadLeaveBalances();
    }

    @FXML
    private void handleLogout() {
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        LoginController.loadLoginScreen(stage);
    }
}