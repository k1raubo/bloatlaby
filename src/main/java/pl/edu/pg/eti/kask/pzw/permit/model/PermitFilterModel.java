package pl.edu.pg.eti.kask.pzw.permit.model;

import pl.edu.pg.eti.kask.pzw.permit.repository.PermitFilter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Values of the permit list filter form. Fields left empty are not taken into account.
 */
public class PermitFilterModel implements Serializable {

    private LocalDate validFrom;

    private BigDecimal price;

    /**
     * {@code null} - any, {@code true} - only boat fishing, {@code false} - only without boat fishing.
     */
    private Boolean boatFishing;

    private String owner;

    public PermitFilter toFilter() {
        return new PermitFilter(validFrom, price, boatFishing, owner == null || owner.isBlank() ? null : owner.strip());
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

    public Boolean getBoatFishing() {
        return boatFishing;
    }

    public void setBoatFishing(Boolean boatFishing) {
        this.boatFishing = boatFishing;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

}
