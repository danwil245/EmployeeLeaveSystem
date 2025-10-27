package com.yourcompany.leavesystem.controller;

import com.yourcompany.leavesystem.dao.EmployeeDAO;
import com.yourcompany.leavesystem.dao.LeaveRequestDAO;
import com.yourcompany.leavesystem.entity.Employee;
import com.yourcompany.leavesystem.entity.LeaveRequest;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ManagerDashboardController {

    @FXML
    private TableView<LeaveRequest> pendingRequestsTable;
    @FXML
    private TableColumn<LeaveRequest, String> employeeNameCol;
    @FXML
    private TableColumn<LeaveRequest, String> leaveTypeCol;
    @FXML
    private TableColumn<LeaveRequest, String> startDateCol;
    @FXML
    private TableColumn<LeaveRequest, String> endDateCol;
    @FXML
    private TableColumn<LeaveRequest, String> reasonCol;
    @FXML
    private Button logoutButton;

    private LeaveRequestDAO leaveRequestDAO;
    private EmployeeDAO employeeDAO;
    private ObservableList<LeaveRequest> observableRequestList;
    private Employee currentUser;

    public void initData(Employee user) {
        this.currentUser = user;
    }

    @FXML
    public void initialize() {
        this.leaveRequestDAO = new LeaveRequestDAO();
        this.employeeDAO = new EmployeeDAO();
        setupTableColumns();
        loadPendingRequests();
    }

    private void setupTableColumns() {
        // 1. Set what data goes in the cell (Cell Value Factory)
        employeeNameCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmployee().getFullName())
        );
        leaveTypeCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLeaveType().getTypeName())
        );
        reasonCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getReason())
        );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        startDateCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStartDate().format(formatter))
        );
        endDateCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEndDate().format(formatter))
        );

        // --- THIS IS THE FIX ---
        // We bind the column width to a percentage of the table's width.
        // This forces them to resize properly.
        // We use .multiply(0.99) to account for potential scrollbars
        employeeNameCol.prefWidthProperty().bind(pendingRequestsTable.widthProperty().multiply(0.25).multiply(0.99)); // 25%
        leaveTypeCol.prefWidthProperty().bind(pendingRequestsTable.widthProperty().multiply(0.15).multiply(0.99)); // 15%
        startDateCol.prefWidthProperty().bind(pendingRequestsTable.widthProperty().multiply(0.15).multiply(0.99)); // 15%
        endDateCol.prefWidthProperty().bind(pendingRequestsTable.widthProperty().multiply(0.15).multiply(0.99)); // 15%
        reasonCol.prefWidthProperty().bind(pendingRequestsTable.widthProperty().multiply(0.30).multiply(0.99)); // 30%
        // --- END OF FIX ---
    }

    private void loadPendingRequests() {
        List<LeaveRequest> requests = leaveRequestDAO.getPendingRequests();
        observableRequestList = FXCollections.observableArrayList(requests);
        pendingRequestsTable.setItems(observableRequestList);
        System.out.println("Found " + requests.size() + " pending requests.");
    }

    @FXML
    private void handleApprove() {
        LeaveRequest selectedRequest = pendingRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedRequest == null) {
            showAlert("No Selection", "Please select a request to approve.");
            return;
        }

        try {
            Employee employee = selectedRequest.getEmployee();
            String leaveType = selectedRequest.getLeaveType().getTypeName();
            long daysBetween = ChronoUnit.DAYS.between(selectedRequest.getStartDate(), selectedRequest.getEndDate());
            int daysToSubtract = (int) daysBetween + 1;

            if ("Annual".equals(leaveType)) {
                if (employee.getAnnualLeaveBalance() == null || employee.getAnnualLeaveBalance() < daysToSubtract) {
                    showAlert("Error", "Not enough annual leave balance.");
                    return;
                }
                employee.setAnnualLeaveBalance(employee.getAnnualLeaveBalance() - daysToSubtract);
            } else if ("Sick".equals(leaveType)) {
                if (employee.getSickLeaveBalance() == null || employee.getSickLeaveBalance() < daysToSubtract) {
                    showAlert("Error", "Not enough sick leave balance.");
                    return;
                }
                employee.setSickLeaveBalance(employee.getSickLeaveBalance() - daysToSubtract);
            }

            employeeDAO.updateEmployee(employee);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not update leave balance. " + e.getMessage());
            return;
        }

        selectedRequest.setStatus("APPROVED");
        leaveRequestDAO.updateLeaveRequest(selectedRequest);
        observableRequestList.remove(selectedRequest);
        showAlert("Success", "Leave request approved and balance updated.");
    }

    @FXML
    private void handleReject() {
        LeaveRequest selectedRequest = pendingRequestsTable.getSelectionModel().getSelectedItem();
        if (selectedRequest != null) {
            selectedRequest.setStatus("REJECTED");
            leaveRequestDAO.updateLeaveRequest(selectedRequest);
            observableRequestList.remove(selectedRequest);
            showAlert("Success", "Leave request rejected.");
        } else {
            showAlert("No Selection", "Please select a request to reject.");
        }
    }

    @FXML
    private void handleLogout() {
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        LoginController.loadLoginScreen(stage);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}