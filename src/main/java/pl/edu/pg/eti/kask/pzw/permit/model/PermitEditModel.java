package pl.edu.pg.eti.kask.pzw.permit.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import pl.edu.pg.eti.kask.pzw.district.entity.District;
import pl.edu.pg.eti.kask.pzw.district.model.DistrictModel;
import pl.edu.pg.eti.kask.pzw.permit.entity.Permit;
import pl.edu.pg.eti.kask.pzw.permit.validation.FirstDayOfMonth;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Permit fields which can be set by the user in the create and edit forms. The constraints are the same as in the
 * {@link Permit} entity; Faces checks them for every submitted field and shows the messages next to the fields.
 */
public class PermitEditModel implements Serializable {

    /**
     * Version of the permit when the edit form was opened, {@code null} for a new permit.
     */
    private Long version;

    @NotNull(message = "{permit.validFrom.required}")
    @FirstDayOfMonth
    private LocalDate validFrom;

    @NotNull(message = "{permit.price.required}")
    @DecimalMin(value = "0.00", message = "{permit.price.negative}")
    @Digits(integer = 8, fraction = 2, message = "{permit.price.digits}")
    private BigDecimal price;

    private boolean boatFishing;

    @NotNull(message = "{permit.district.required}")
    private DistrictModel district;

    public static PermitEditModel from(Permit permit) {
        PermitEditModel model = new PermitEditModel();
        model.setVersion(permit.getVersion());
        model.setValidFrom(permit.getValidFrom());
        model.setPrice(permit.getPrice());
        model.setBoatFishing(permit.isBoatFishing());
        model.setDistrict(DistrictModel.from(permit.getDistrict()));
        return model;
    }

    /**
     * @param id identifier of the created or updated permit
     * @return permit entity referencing the selected district only by its identifier
     */
    public Permit toEntity(UUID id) {
        District reference = new District();
        reference.setId(district.getId());
        Permit permit = new Permit();
        permit.setId(id);
        permit.setVersion(version);
        permit.setValidFrom(validFrom);
        permit.setPrice(price);
        permit.setBoatFishing(boatFishing);
        permit.setDistrict(reference);
        return permit;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isBoatFishing() {
        return boatFishing;
    }

    public void setBoatFishing(boolean boatFishing) {
        this.boatFishing = boatFishing;
    }

    public DistrictModel getDistrict() {
        return district;
    }

    public void setDistrict(DistrictModel district) {
        this.district = district;
    }

}
