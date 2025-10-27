package com.yourcompany.leavesystem.entity;

import javax.persistence.*;

@Entity
@Table(name = "LEAVE_TYPES")
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "leave_type_id")
    private int id;

    @Column(name = "type_name", unique = true)
    private String typeName; // e.g., 'Annual', 'Sick'

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
}