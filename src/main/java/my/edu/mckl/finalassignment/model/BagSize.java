package my.edu.mckl.finalassignment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Represents an available coffee bean bag weight and its price multiplier relative to a product's base price.
 */
@Entity
@Table(name = "bag_size")
public class BagSize {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bag_size_id")
    private Long bagSizeId;

    @NotNull(message = "Weight in grams is required")
    @Min(value = 1, message = "Weight must be at least 1 gram")
    @Column(name = "weight_grams", nullable = false, unique = true)
    private Integer weightGrams;

    @NotNull(message = "Price multiplier is required")
    @DecimalMin(value = "0.01", message = "Price multiplier must be greater than 0")
    @Column(name = "price_multiplier", nullable = false, precision = 5, scale = 2)
    private BigDecimal priceMultiplier;

    public BagSize() {
    }

    public BagSize(Integer weightGrams, BigDecimal priceMultiplier) {
        this.weightGrams = weightGrams;
        this.priceMultiplier = priceMultiplier;
    }

    /**
     * Returns a user-friendly weight label (e.g., "250g" or "1kg").
     */
    public String getDisplayLabel() {
        if (weightGrams == null) {
            return "";
        }
        if (weightGrams >= 1000 && weightGrams % 1000 == 0) {
            return (weightGrams / 1000) + "kg";
        }
        return weightGrams + "g";
    }

    public Long getBagSizeId() {
        return bagSizeId;
    }

    public void setBagSizeId(Long bagSizeId) {
        this.bagSizeId = bagSizeId;
    }

    public Integer getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(Integer weightGrams) {
        this.weightGrams = weightGrams;
    }

    public BigDecimal getPriceMultiplier() {
        return priceMultiplier;
    }

    public void setPriceMultiplier(BigDecimal priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }
}
