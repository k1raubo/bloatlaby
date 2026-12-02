package pl.edu.pg.eti.kask.pzw.district.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pl.edu.pg.eti.kask.pzw.district.model.DistrictModel;
import pl.edu.pg.eti.kask.pzw.district.service.DistrictService;

import java.io.Serializable;
import java.util.List;
import java.util.NoSuchElementException;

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

    public List<DistrictModel> getDistricts() {
        if (districts == null) {
            districts = districtService.findAll().stream().map(DistrictModel::from).toList();
        }
        return districts;
    }

    public void delete(DistrictModel district) {
        try {
            districtService.delete(district.getId());
        } catch (NoSuchElementException e) {
        }
        districts = null;
    }

}
