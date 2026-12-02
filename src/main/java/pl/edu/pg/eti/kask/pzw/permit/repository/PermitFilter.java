package pl.edu.pg.eti.kask.pzw.permit.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Values the permits are filtered by. Every value is optional: {@code null} (or a blank owner) is not taken into
 * account, the remaining ones must all match (AND).
 *
 * @param validFrom   exact start date
 * @param price       exact price
 * @param boatFishing whether boat fishing is allowed
 * @param owner       login of the owner, case-insensitive
 */
public record PermitFilter(LocalDate validFrom, BigDecimal price, Boolean boatFishing, String owner) {

    /**
     * Filter matching all permits.
     */
    public static final PermitFilter NONE = new PermitFilter(null, null, null, null);

}
