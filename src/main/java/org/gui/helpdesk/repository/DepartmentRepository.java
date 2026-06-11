package org.gui.helpdesk.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.gui.helpdesk.domain.Department;

@Stateless
public class DepartmentRepository {

    @PersistenceContext
    private EntityManager em;

    public Optional<Department> findById(Long id) {
        return Optional.ofNullable(em.find(Department.class, id));
    }

    public Optional<Department> findByName(String name) {
        return em.createQuery("SELECT d FROM Department d WHERE d.name = :name", Department.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

    public List<Department> findAll() {
        return em.createQuery("SELECT d FROM Department d ORDER BY d.name", Department.class)
                .getResultList();
    }

    public List<Department> findActiveDepartments() {
        return em.createQuery("SELECT d FROM Department d WHERE d.active = true ORDER BY d.name",
                        Department.class)
                .getResultList();
    }

    public Department save(Department department) {
        if (department.getId() == null) {
            em.persist(department);
            return department;
        }
        return em.merge(department);
    }
}
