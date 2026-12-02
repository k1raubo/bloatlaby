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

    public void init() {
        Optional<District> found = ViewResponses.parseId(id).flatMap(districtService::find);
        if (found.isEmpty()) {
            ViewResponses.notFound();
            return;
        }
        district = DistrictModel.from(found.get());
        loadPermits();
    }

    private void loadPermits() {
        permits = permitService.findAllByDistrict(district.getId(), filter.toFilter()).stream()
                .map(PermitModel::from)
                .toList();
    }

    public void applyFilter() {
        loadPermits();
    }

    public void clearFilter() {
        filter = new PermitFilterModel();
        loadPermits();
    }

    public void deletePermit(PermitModel permit) {
        try {
            permitService.delete(permit.getId());
        } catch (NoSuchElementException e) {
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

    public boolean isFiltered() {
        return !filter.toFilter().equals(PermitFilter.NONE);
    }

}
