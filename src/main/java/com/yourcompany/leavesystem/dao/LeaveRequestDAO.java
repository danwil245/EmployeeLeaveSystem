package com.yourcompany.leavesystem.dao;

import com.yourcompany.leavesystem.entity.LeaveRequest;
import com.yourcompany.leavesystem.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class LeaveRequestDAO {

    /**
     * Gets all PENDING requests (for the Manager).
     */
    public List<LeaveRequest> getPendingRequests() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM LeaveRequest lr JOIN FETCH lr.employee JOIN FETCH lr.leaveType WHERE lr.status = :status";
            Query<LeaveRequest> query = session.createQuery(hql, LeaveRequest.class);
            query.setParameter("status", "PENDING");
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * --- NEW METHOD ---
     * Gets all requests for a specific employee (for the Staff History).
     */
    public List<LeaveRequest> getRequestsByEmployeeId(int employeeId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM LeaveRequest lr JOIN FETCH lr.leaveType WHERE lr.employee.id = :empId ORDER BY lr.startDate DESC";
            Query<LeaveRequest> query = session.createQuery(hql, LeaveRequest.class);
            query.setParameter("empId", employeeId);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Updates an existing leave request (for the Manager).
     */
    public void updateLeaveRequest(LeaveRequest request) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(request);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    /**
     * --- NEW METHOD ---
     * Saves a new leave request to the database (for the Staff).
     */
    public void saveLeaveRequest(LeaveRequest request) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(request);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
}