package es.ignacio.catalogo;

import es.ignacio.catalogo.producto.Producto;
import es.ignacio.catalogo.producto.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DatosDeEjemplo {

    @Bean
    CommandLineRunner cargarProductos(ProductoRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.saveAll(List.of(
                    new Producto("Portátil 14 pulgadas", "Portátiles", new BigDecimal("749.00"), 12),
                    new Producto("Ratón inalámbrico", "Accesorios", new BigDecimal("24.99"), 40),
                    new Producto("Teclado mecánico", "Accesorios", new BigDecimal("59.90"), 3),
                    new Producto("Monitor 27 pulgadas", "Monitores", new BigDecimal("199.00"), 2),
                    new Producto("Móvil gama media", "Móviles", new BigDecimal("349.99"), 8)));
        };
    }
}
