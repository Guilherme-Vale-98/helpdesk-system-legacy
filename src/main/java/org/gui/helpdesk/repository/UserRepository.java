package org.gui.helpdesk.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.UserRole;

@Stateless
public class UserRepository {

    @PersistenceContext
    private EntityManager em;

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    public Optional<User> findByEmail(String email) {
        return em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst();
    }

    public List<User> findActiveAgents() {
        return em.createQuery(
                        "SELECT u FROM User u WHERE u.active = true AND :role MEMBER OF u.roles ORDER BY u.fullName",
                        User.class)
                .setParameter("role", UserRole.AGENT)
                .getResultList();
    }

    public List<User> findAllWithDepartments() {
        return em.createQuery(
                        "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.departments ORDER BY u.fullName",
                        User.class)
                .getResultList();
    }

    public long count() {
        return em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
    }

    public User save(User user) {
        if (user.getId() == null) {
            em.persist(user);
            return user;
        }
        return em.merge(user);
    }
}
