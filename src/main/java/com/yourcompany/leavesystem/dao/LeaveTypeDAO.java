package com.yourcompany.leavesystem.dao;

import com.yourcompany.leavesystem.entity.LeaveType;
import com.yourcompany.leavesystem.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;
import java.util.List;

public class LeaveTypeDAO {

    /**
     * Gets all leave types from the database (e.g., "Annual", "Sick").
     */
    public List<LeaveType> getAllLeaveTypes() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<LeaveType> query = session.createQuery("FROM LeaveType", LeaveType.class);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of(); // Return empty list on error
        }
    }
}