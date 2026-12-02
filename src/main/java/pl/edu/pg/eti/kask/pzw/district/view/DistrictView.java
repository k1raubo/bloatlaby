package pl.edu.pg.eti.kask.pzw.district.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pl.edu.pg.eti.kask.pzw.district.entity.District;
import pl.edu.pg.eti.kask.pzw.district.model.DistrictModel;
import pl.edu.pg.eti.kask.pzw.district.service.DistrictService;
import pl.edu.pg.eti.kask.pzw.permit.model.PermitFilterModel;
import pl.edu.pg.eti.kask.pzw.permit.model.PermitModel;
import pl.edu.pg.eti.kask.pzw.permit.repository.PermitFilter;
import pl.edu.pg.eti.kask.pzw.permit.service.PermitService;
import pl.edu.pg.eti.kask.pzw.view.ViewResponses;

import java.io.Serializable;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Backing bean of the district details view. View scoped, so the loaded district and the filter survive postbacks
 * (filtering and deleting permits with AJAX).
 */
@Named
@ViewScoped
public class DistrictView implements Serializable {

    private final DistrictService districtService;

    private final PermitService permitService;

    /**
     * District identifier set from the {@code id} view parameter.
     */
    private String id;

    private DistrictModel district;

    private List<PermitModel> permits;

    private PermitFilterModel filter = new PermitFilterModel();

    /**
     * Required by CDI to create a client proxy.
     */
    protected DistrictView() {
        this(null, null);
    }

    @Inject
    public DistrictView(DistrictService districtService, PermitService permitService) {
        this.districtService = districtService;
        this.permitService = permitService;
    }

    /**
     * Loads the district and the permits visible to the caller: all for an administrator, own for a regular user.
     * Responds with 404 if the district does not exist.
     */
    public void init() {
        Optional<District> found = ViewResponses.parseId(id).flatMap(districtService::find);
        if (found.isEmpty()) {
            ViewResponses.notFound();
            return;
        }
        district = DistrictModel.from(found.get());
        loadPermits();
    }

    /**
     * Loads the permits of the district matching the filter. The query is built by the database layer.
     */
    private void loadPermits() {
        permits = permitService.findAllByDistrict(district.getId(), filter.toFilter()).stream()
                .map(PermitModel::from)
                .toList();
    }

    /**
     * Shows only the permits matching all entered filter values. Called with AJAX.
     */
    public void applyFilter() {
        loadPermits();
    }

    /**
     * Clears the filter and shows all permits again. Called with AJAX.
     */
    public void clearFilter() {
        filter = new PermitFilterModel();
        loadPermits();
    }

    /**
     * Deletes the permit. Called with AJAX, the refreshed list is rendered in response. A permit already deleted by
     * someone else simply disappears from the list.
     */
    public void deletePermit(PermitModel permit) {
        try {
            permitService.delete(permit.getId());
        } catch (NoSuchElementException e) {
            // Already deleted, the list is refreshed below.
        }
        loadPermits();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public DistrictModel getDistrict() {
        return district;
    }

    public List<PermitModel> getPermits() {
        return permits;
    }

    public PermitFilterModel getFilter() {
        return filter;
    }

    /**
     * @return whether any filter value is entered
     */
    public boolean isFiltered() {
        return !filter.toFilter().equals(PermitFilter.NONE);
    }

}
