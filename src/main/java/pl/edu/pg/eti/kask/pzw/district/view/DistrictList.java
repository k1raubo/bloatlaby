package pl.edu.pg.eti.kask.pzw.district.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pl.edu.pg.eti.kask.pzw.district.model.DistrictModel;
import pl.edu.pg.eti.kask.pzw.district.service.DistrictService;

import java.io.Serializable;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Backing bean of the district list view. View scoped, so an AJAX request refers to the same rows that were displayed.
 */
@Named
@ViewScoped
public class DistrictList implements Serializable {

    private final DistrictService districtService;

    private List<DistrictModel> districts;

    /**
     * Required by CDI to create a client proxy.
     */
    protected DistrictList() {
        this(null);
    }

    @Inject
    public DistrictList(DistrictService districtService) {
        this.districtService = districtService;
    }

    /**
     * @return all districts, fetched when the view is opened and after a change
     */
    public List<DistrictModel> getDistricts() {
        if (districts == null) {
            districts = districtService.findAll().stream().map(DistrictModel::from).toList();
        }
        return districts;
    }

    /**
     * Deletes the district together with its permits. Called with AJAX, the refreshed list is rendered in response. A
     * district already deleted by someone else simply disappears from the list.
     */
    public void delete(DistrictModel district) {
        try {
            districtService.delete(district.getId());
        } catch (NoSuchElementException e) {
            // Already deleted, the list is refreshed below.
        }
        districts = null;
    }

}
