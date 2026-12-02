package pl.edu.pg.eti.kask.pzw.district.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import pl.edu.pg.eti.kask.pzw.district.entity.District;
import pl.edu.pg.eti.kask.pzw.district.entity.District_;
import pl.edu.pg.eti.kask.pzw.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequestScoped
public class DistrictRepository implements Repository<District, UUID> {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<District> find(UUID id) {
        return Optional.ofNullable(em.find(District.class, id));
    }

    @Override
    public List<District> findAll() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<District> query = cb.createQuery(District.class);
        Root<District> district = query.from(District.class);
        query.select(district).orderBy(cb.asc(district.get(District_.name)));
        return em.createQuery(query).getResultList();
    }

    public Optional<District> findByName(String name) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<District> query = cb.createQuery(District.class);
        Root<District> district = query.from(District.class);
        query.select(district).where(cb.equal(district.get(District_.name), name));
        return em.createQuery(query).getResultStream().findFirst();
    }

    @Override
    public void create(District entity) {
        em.persist(entity);
    }

    @Override
    public void update(District entity) {
        em.merge(entity);
    }

    @Override
    public void delete(District entity) {
        em.remove(em.find(District.class, entity.getId()));
    }

}
