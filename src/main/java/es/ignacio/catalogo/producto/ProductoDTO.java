package es.ignacio.catalogo.producto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductoDTO(Long id, String nombre, String categoria,
                          BigDecimal precio, int stock) {

    public static ProductoDTO desde(Producto producto) {
        return new ProductoDTO(producto.getId(), producto.getNombre(),
                producto.getCategoria(), producto.getPrecio(), producto.getStock());
    }

    public record NuevoProducto(
            @NotBlank String nombre,
            @NotBlank String categoria,
            @NotNull @Positive BigDecimal precio,
            @PositiveOrZero int stock) {
    }

    public record NuevoPrecio(@NotNull @Positive BigDecimal precio) {
    }
}
