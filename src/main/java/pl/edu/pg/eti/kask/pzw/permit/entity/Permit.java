package pl.edu.pg.eti.kask.pzw.permit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import pl.edu.pg.eti.kask.pzw.district.entity.District;
import pl.edu.pg.eti.kask.pzw.permit.validation.FirstDayOfMonth;
import pl.edu.pg.eti.kask.pzw.user.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Fishing permit. Changes are guarded by optimistic locking ({@link #version}), the creation and last update times are
 * set automatically by the entity callbacks. The constraints are checked by the persistence provider before the
 * permit is stored.
 */
@Entity
@Table(name = "permits")
public class Permit {

    @Id
    private UUID id;

    /**
     * Incremented by the persistence provider on every update. An update of a permit read with an older version fails
     * with {@link jakarta.persistence.OptimisticLockException}.
     */
    @Version
    private Long version;

    @NotNull(message = "{permit.validFrom.required}")
    @FirstDayOfMonth
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @NotNull(message = "{permit.price.required}")
    @DecimalMin(value = "0.00", message = "{permit.price.negative}")
    @Digits(integer = 8, fraction = 2, message = "{permit.price.digits}")
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "boat_fishing")
    private boolean boatFishing;

    @NotNull(message = "{permit.district.required}")
    @ManyToOne
    @JoinColumn(name = "district", nullable = false)
    private District district;

    /**
     * Owner of the permit, {@code null} for permits not issued to any user yet.
     */
    @ManyToOne
    @JoinColumn(name = "owner")
    private User user;

    @Column(name = "creation_date_time", nullable = false, updatable = false)
    private LocalDateTime creationDateTime;

    @Column(name = "update_date_time", nullable = false)
    private LocalDateTime updateDateTime;

    @PrePersist
    void onCreate() {
        creationDateTime = LocalDateTime.now();
        updateDateTime = creationDateTime;
    }

    @PreUpdate
    void onUpdate() {
        updateDateTime = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Long getVersion() {
        return version;
    }

    /**
     * Sets the version the client read, compared with the stored one before an update.
     */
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

    public District getDistrict() {
        return district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    public LocalDateTime getUpdateDateTime() {
        return updateDateTime;
    }

}
