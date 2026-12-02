package pl.edu.pg.eti.kask.pzw.permit.view;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.inject.Named;
import pl.edu.pg.eti.kask.pzw.district.model.DistrictModel;
import pl.edu.pg.eti.kask.pzw.district.service.DistrictService;
import pl.edu.pg.eti.kask.pzw.permit.entity.Permit;
import pl.edu.pg.eti.kask.pzw.permit.model.PermitEditModel;
import pl.edu.pg.eti.kask.pzw.permit.model.PermitModel;
import pl.edu.pg.eti.kask.pzw.permit.service.PermitService;
import pl.edu.pg.eti.kask.pzw.security.AccessDeniedException;
import pl.edu.pg.eti.kask.pzw.view.ViewResponses;

import java.io.Serializable;
import java.text.MessageFormat;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/**
 * Backing bean of the permit edit form. View scoped, so the edited permit, together with the version it was read in,
 * survives postbacks.
 * <p>
 * If someone else saves the permit while it is being edited, saving fails with a version conflict. The user's data
 * stays in the form and the current state from the database is shown next to it, so the user can compare them, then
 * either save the own data again (overwriting the other change) or load the current version.
 */
@Named
@ViewScoped
public class PermitEdit implements Serializable {

    private final PermitService permitService;

    private final DistrictService districtService;

    /**
     * Permit identifier set from the {@code id} view parameter.
     */
    private String id;

    private UUID permitId;

    private PermitEditModel permit;

    private List<DistrictModel> districts;

    /**
     * Current state of the permit in the database after a failed save, {@code null} if there was no conflict.
     */
    private PermitModel conflict;

    /**
     * Required by CDI to create a client proxy.
     */
    protected PermitEdit() {
        this(null, null);
    }

    @Inject
    public PermitEdit(PermitService permitService, DistrictService districtService) {
        this.permitService = permitService;
        this.districtService = districtService;
    }

    /**
     * Fills the form with the current permit data. Responds with 404 if the permit does not exist and with 403 if it
     * belongs to someone else.
     */
    public void init() {
        Optional<Permit> found;
        try {
            found = ViewResponses.parseId(id).flatMap(permitService::find);
        } catch (AccessDeniedException e) {
            ViewResponses.forbidden();
            return;
        }
        if (found.isEmpty()) {
            ViewResponses.notFound();
            return;
        }
        permitId = found.get().getId();
        permit = PermitEditModel.from(found.get());
        districts = districtService.findAll().stream().map(DistrictModel::from).toList();
    }

    /**
     * @return redirect to the (possibly changed) district of the permit (POST-redirect-GET), or {@code null} to show
     * the form again after a version conflict
     */
    public String save() {
        try {
            permitService.update(permit.toEntity(permitId));
        } catch (OptimisticLockException e) {
            showConflict();
            return null;
        } catch (NoSuchElementException e) {
            error(ViewResponses.message("permit.deleted"));
            return null;
        }
        return "/district/district_view.xhtml?faces-redirect=true&id=" + permit.getDistrict().getId();
    }

    /**
     * Reads the current state of the permit and accepts its version, so saving the form again overwrites it. The data
     * entered by the user is left in the form.
     */
    private void showConflict() {
        Optional<Permit> current = permitService.find(permitId);
        if (current.isEmpty()) {
            conflict = null;
            error(ViewResponses.message("permit.deleted"));
            return;
        }
        conflict = PermitModel.from(current.get());
        permit.setVersion(conflict.getVersion());
        error(MessageFormat.format(ViewResponses.message("permit.conflict"), conflict.getVersion()));
    }

    private static void error(String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, text, null));
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public PermitEditModel getPermit() {
        return permit;
    }

    public List<DistrictModel> getDistricts() {
        return districts;
    }

    public PermitModel getConflict() {
        return conflict;
    }

    public UUID getPermitId() {
        return permitId;
    }

}
