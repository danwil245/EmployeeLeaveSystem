package com.yourcompany.leavesystem.entity;

import javax.persistence.*;
import java.time.LocalDate; // <-- IMPORTED THIS
import java.util.Date;

@Entity
@Table(name = "LEAVE_REQUESTS")
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private int id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "leave_type_id", nullable = false)
    private LeaveType leaveType;

    @Column(name = "start_date")
    private LocalDate startDate; // <-- CHANGED FROM Date

    @Column(name = "end_date")
    private LocalDate endDate; // <-- CHANGED FROM Date

    @Column(name = "reason")
    private String reason;

    @Column(name = "status")
    private String status = "PENDING";

    @Column(name = "requested_on")
    private Date requestedOn = new Date(); // This one is fine as Date

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee reviewingManager;

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public LeaveType getLeaveType() { return leaveType; }
    public void setLeaveType(LeaveType leaveType) { this.leaveType = leaveType; }
    public LocalDate getStartDate() { return startDate; } // <-- CHANGED
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; } // <-- CHANGED
    public LocalDate getEndDate() { return endDate; } // <-- CHANGED
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; } // <-- CHANGED
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getRequestedOn() { return requestedOn; }
    public void setRequestedOn(Date requestedOn) { this.requestedOn = requestedOn; }
    public Employee getReviewingManager() { return reviewingManager; }
    public void setReviewingManager(Employee reviewingManager) { this.reviewingManager = reviewingManager; }
}