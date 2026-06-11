package org.gui.helpdesk.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.gui.helpdesk.domain.Category;

@Stateless
public class CategoryRepository {

    @PersistenceContext
    private EntityManager em;

    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(em.find(Category.class, id));
    }

    public List<Category> findActiveCategories() {
        return em.createQuery("SELECT c FROM Category c WHERE c.active = true ORDER BY c.name",
                        Category.class)
                .getResultList();
    }

    /**
     * JOIN FETCH loads the lazy department in the same query, so pages can
     * render category.department outside the transaction without a
     * LazyInitializationException.
     */
    public List<Category> findActiveCategoriesWithDepartment() {
        return em.createQuery(
                        "SELECT c FROM Category c JOIN FETCH c.department WHERE c.active = true ORDER BY c.name",
                        Category.class)
                .getResultList();
    }

    public List<Category> findActiveCategoriesByDepartment(Long departmentId) {
        return em.createQuery(
                        "SELECT c FROM Category c WHERE c.active = true AND c.department.id = :departmentId ORDER BY c.name",
                        Category.class)
                .setParameter("departmentId", departmentId)
                .getResultList();
    }

    public List<Category> findAllWithDepartment() {
        return em.createQuery(
                        "SELECT c FROM Category c JOIN FETCH c.department ORDER BY c.department.name, c.name",
                        Category.class)
                .getResultList();
    }

    public Optional<Category> findByNameAndDepartment(String name, Long departmentId) {
        return em.createQuery(
                        "SELECT c FROM Category c WHERE c.name = :name AND c.department.id = :departmentId",
                        Category.class)
                .setParameter("name", name)
                .setParameter("departmentId", departmentId)
                .getResultStream()
                .findFirst();
    }

    public Category save(Category category) {
        if (category.getId() == null) {
            em.persist(category);
            return category;
        }
        return em.merge(category);
    }
}
