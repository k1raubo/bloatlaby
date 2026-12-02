package pl.edu.pg.eti.kask.pzw.permit.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import pl.edu.pg.eti.kask.pzw.district.entity.District;
import pl.edu.pg.eti.kask.pzw.permit.entity.Permit;
import pl.edu.pg.eti.kask.pzw.permit.entity.Permit_;
import pl.edu.pg.eti.kask.pzw.repository.Repository;
import pl.edu.pg.eti.kask.pzw.user.entity.User;
import pl.edu.pg.eti.kask.pzw.user.entity.User_;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Permit queries are built with the Criteria API and the static metamodel ({@link Permit_}, {@link User_}), so field
 * names and types are checked by the compiler.
 */
@RequestScoped
public class PermitRepository implements Repository<Permit, UUID> {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Permit> find(UUID id) {
        return Optional.ofNullable(em.find(Permit.class, id));
    }

    @Override
    public List<Permit> findAll() {
        return findAll(null, null, PermitFilter.NONE);
    }

    /**
     * Builds the query from the conditions that are set, all of them joined with AND. Without any condition all
     * permits are returned. Ordered by the start date, then by the identifier.
     *
     * @param district   only permits of this district, {@code null} for all districts
     * @param ownerLogin only permits of this owner (access restriction of regular users), {@code null} for all owners
     * @param filter     values entered by the user
     */
    public List<Permit> findAll(District district, String ownerLogin, PermitFilter filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Permit> query = cb.createQuery(Permit.class);
        Root<Permit> permit = query.from(Permit.class);
        List<Predicate> conditions = new ArrayList<>();

        if (district != null) {
            conditions.add(cb.equal(permit.get(Permit_.district), district));
        }
        if (ownerLogin != null || hasText(filter.owner())) {
            Join<Permit, User> owner = permit.join(Permit_.user);
            if (ownerLogin != null) {
                conditions.add(cb.equal(owner.get(User_.login), ownerLogin));
            }
            if (hasText(filter.owner())) {
                conditions.add(cb.equal(cb.lower(owner.get(User_.login)),
                        filter.owner().strip().toLowerCase(Locale.ROOT)));
            }
        }
        if (filter.validFrom() != null) {
            conditions.add(cb.equal(permit.get(Permit_.validFrom), filter.validFrom()));
        }
        if (filter.price() != null) {
            conditions.add(cb.equal(permit.get(Permit_.price), filter.price()));
        }
        if (filter.boatFishing() != null) {
            conditions.add(cb.equal(permit.get(Permit_.boatFishing), filter.boatFishing()));
        }

        query.select(permit)
                .where(conditions.toArray(Predicate[]::new))
                .orderBy(cb.asc(permit.get(Permit_.validFrom)), cb.asc(permit.get(Permit_.id)));
        return em.createQuery(query).getResultList();
    }

    @Override
    public void create(Permit entity) {
        em.persist(entity);
    }

    /**
     * Writes the changes at once, so a version conflict is reported by this call as
     * {@link jakarta.persistence.OptimisticLockException} and not only when the transaction commits.
     */
    @Override
    public void update(Permit entity) {
        em.merge(entity);
        em.flush();
    }

    @Override
    public void delete(Permit entity) {
        em.remove(em.find(Permit.class, entity.getId()));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

}
