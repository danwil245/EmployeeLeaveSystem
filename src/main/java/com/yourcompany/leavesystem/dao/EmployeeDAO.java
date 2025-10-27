package com.yourcompany.leavesystem.dao;

import com.yourcompany.leavesystem.entity.Employee;
import com.yourcompany.leavesystem.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import javax.persistence.NoResultException;

public class EmployeeDAO {

    /**
     * Checks email and password to log a user in.
     * Returns the Employee object on success, or null on failure.
     */
    public Employee login(String email, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Employee E WHERE E.email = :email AND E.password = :password";
            Query<Employee> query = session.createQuery(hql, Employee.class);
            query.setParameter("email", email);
            query.setParameter("password", password); // Note: In real life, HASH passwords!

            return query.getSingleResult();

        } catch (NoResultException e) {
            // This is not an error, it just means login failed
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Updates an existing employee in the database (e.g., to change leave balance).
     */
    public void updateEmployee(Employee employee) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(employee);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
}