package pl.edu.pg.eti.kask.pzw.permit.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PermitFilter(LocalDate validFrom, BigDecimal price, Boolean boatFishing, String owner) {

    public static final PermitFilter NONE = new PermitFilter(null, null, null, null);

}
