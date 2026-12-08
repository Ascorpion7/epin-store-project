package backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class StockUpdateDTO {

    @NotNull(message = "Stok miktari belirtilmelidir")
    @Min(value = 0, message = "Stok sifirdan kucuk olamaz")
    private Integer stockQuantity;

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}