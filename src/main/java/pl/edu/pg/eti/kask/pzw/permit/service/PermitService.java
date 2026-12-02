package pl.edu.pg.eti.kask.pzw.permit.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import pl.edu.pg.eti.kask.pzw.district.entity.District;
import pl.edu.pg.eti.kask.pzw.district.repository.DistrictRepository;
import pl.edu.pg.eti.kask.pzw.logging.LogOperation;
import pl.edu.pg.eti.kask.pzw.permit.entity.Permit;
import pl.edu.pg.eti.kask.pzw.permit.repository.PermitFilter;
import pl.edu.pg.eti.kask.pzw.permit.repository.PermitRepository;
import pl.edu.pg.eti.kask.pzw.security.AccessDeniedException;
import pl.edu.pg.eti.kask.pzw.security.Authorization;
import pl.edu.pg.eti.kask.pzw.user.entity.User;
import pl.edu.pg.eti.kask.pzw.user.entity.UserRoles;
import pl.edu.pg.eti.kask.pzw.user.repository.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Permits are the owning side of their relationships with districts and users. Every change of a permit's district or
 * owner is applied to both sides, so districts and users kept in the persistence context (and the shared cache) never
 * list stale permits.
 * <p>
 * Access rules: administrators see and change all permits, users only their own ones (filtered by the database
 * queries), and the owner of a new permit is always the caller.
 */
@ApplicationScoped
@Transactional
public class PermitService {

    private final PermitRepository permitRepository;

    private final DistrictRepository districtRepository;

    private final UserRepository userRepository;

    private final Authorization authorization;

    /**
     * Required by CDI to create a client proxy.
     */
    protected PermitService() {
        this(null, null, null, null);
    }

    @Inject
    public PermitService(PermitRepository permitRepository, DistrictRepository districtRepository,
                         UserRepository userRepository, Authorization authorization) {
        this.permitRepository = permitRepository;
        this.districtRepository = districtRepository;
        this.userRepository = userRepository;
        this.authorization = authorization;
    }

    /**
     * @throws AccessDeniedException if the permit exists but the caller is neither its owner nor an administrator
     */
    public Optional<Permit> find(UUID id) {
        Optional<Permit> permit = permitRepository.find(id);
        permit.ifPresent(found -> authorization.requireAdminOrOwner(found.getUser()));
        return permit;
    }

    /**
     * @return the permit only if it was issued for the given district
     * @throws AccessDeniedException if the permit exists but the caller is neither its owner nor an administrator
     */
    public Optional<Permit> find(UUID districtId, UUID id) {
        Optional<Permit> permit = permitRepository.find(id)
                .filter(found -> found.getDistrict().getId().equals(districtId));
        permit.ifPresent(found -> authorization.requireAdminOrOwner(found.getUser()));
        return permit;
    }

    /**
     * @return all permits for an administrator, the caller's own permits for a user
     */
    public List<Permit> findAll() {
        authorization.requireAnyRole(UserRoles.ADMIN, UserRoles.USER);
        return permitRepository.findAll(null, visibleOwner(), PermitFilter.NONE);
    }

    /**
     * @return permits of the district ordered by the start date: all of them for an administrator, only the caller's
     * own ones for a user
     * @throws NoSuchElementException if the district does not exist
     */
    public List<Permit> findAllByDistrict(UUID districtId) {
        return findAllByDistrict(districtId, PermitFilter.NONE);
    }

    /**
     * @param filter values all returned permits must match, checked by the database query
     * @return permits of the district matching the filter: all of them for an administrator, only the caller's own
     * ones for a user
     * @throws NoSuchElementException if the district does not exist
     */
    public List<Permit> findAllByDistrict(UUID districtId, PermitFilter filter) {
        authorization.requireAnyRole(UserRoles.ADMIN, UserRoles.USER);
        District district = districtRepository.find(districtId).orElseThrow();
        return permitRepository.findAll(district, visibleOwner(), filter);
    }

    /**
     * @return {@code null} for an administrator, who sees all permits, the caller's login for a regular user
     */
    private String visibleOwner() {
        return authorization.isAdmin() ? null : authorization.callerLogin();
    }

    /**
     * Adds the permit to its district and to its owner, which is always the caller (any owner set by the client is
     * ignored).
     *
     * @throws NoSuchElementException   if the permit's district does not exist
     * @throws IllegalArgumentException if a permit with the same identifier already exists
     */
    @LogOperation("CREATE_PERMIT")
    public void create(Permit permit) {
        authorization.requireAnyRole(UserRoles.ADMIN, UserRoles.USER);
        if (permitRepository.find(permit.getId()).isPresent()) {
            throw new IllegalArgumentException("Permit %s already exists".formatted(permit.getId()));
        }
        District district = districtRepository.find(permit.getDistrict().getId()).orElseThrow();
        User owner = userRepository.findByLogin(authorization.callerLogin()).orElseThrow(
                () -> new AccessDeniedException("Caller %s has no account".formatted(authorization.callerLogin())));
        permit.setDistrict(district);
        permit.setUser(owner);
        permitRepository.create(permit);
        district.getPermits().add(permit);
        owner.getPermits().add(permit);
    }

    /**
     * Updates the permit, moving it to the permits of its new district if the district changed. The owner and the
     * creation time cannot be changed this way and are kept as they are.
     * <p>
     * The permit carries the version the client read. If the stored permit has been changed since then, nothing is
     * saved, so the client does not overwrite changes it has not seen. A change made by someone else between this
     * check and the write is detected by the persistence provider (the version in the {@code UPDATE} condition).
     *
     * @throws NoSuchElementException  if the permit or its district does not exist
     * @throws AccessDeniedException   if the caller is neither the owner nor an administrator
     * @throws OptimisticLockException if the permit has been changed since the client read it
     */
    @LogOperation("UPDATE_PERMIT")
    public void update(Permit permit) {
        Permit current = permitRepository.find(permit.getId()).orElseThrow();
        authorization.requireAdminOrOwner(current.getUser());
        if (!Objects.equals(permit.getVersion(), current.getVersion())) {
            throw new OptimisticLockException("Permit %s has been changed (version %s, read %s)"
                    .formatted(permit.getId(), current.getVersion(), permit.getVersion()), null, current);
        }
        District district = districtRepository.find(permit.getDistrict().getId()).orElseThrow();
        if (current.getDistrict() != district) {
            current.getDistrict().getPermits().remove(current);
            district.getPermits().add(current);
        }
        current.setDistrict(district);
        current.setValidFrom(permit.getValidFrom());
        current.setPrice(permit.getPrice());
        current.setBoatFishing(permit.isBoatFishing());
        permitRepository.update(current);
    }

    /**
     * Removes the permit from its district and owner before deleting it.
     *
     * @throws NoSuchElementException if the permit does not exist
     * @throws AccessDeniedException  if the caller is neither the owner nor an administrator
     */
    @LogOperation("DELETE_PERMIT")
    public void delete(UUID id) {
        Permit permit = permitRepository.find(id).orElseThrow();
        authorization.requireAdminOrOwner(permit.getUser());
        permit.getDistrict().getPermits().remove(permit);
        if (permit.getUser() != null) {
            permit.getUser().getPermits().remove(permit);
        }
        permitRepository.delete(permit);
    }

}
