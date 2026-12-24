package es.ignacio.catalogo;

import es.ignacio.catalogo.producto.CatalogoService;
import es.ignacio.catalogo.producto.InformeStockProgramado;
import es.ignacio.catalogo.producto.Producto;
import es.ignacio.catalogo.producto.ProductoDTO;
import es.ignacio.catalogo.producto.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class CatalogoServiceTest {

    @Autowired
    private CatalogoService service;

    @Autowired
    private InformeStockProgramado informeProgramado;

    @Autowired
    private ProductoRepository repository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void limpiar() {
        repository.deleteAll();
        cacheManager.getCacheNames().forEach(nombre ->
                Objects.requireNonNull(cacheManager.getCache(nombre)).clear());
        service.reiniciarContador();
    }

    @Test
    void laSegundaLecturaSaleDeLaCache() {
        repository.save(new Producto("Ratón", "Accesorios", new BigDecimal("24.99"), 40));

        service.listar();
        service.listar();
        service.listar();

        assertEquals(1, service.consultasBaseDatos(),
                "solo la primera lectura debería ir a la base de datos");
    }

    @Test
    void escribirVaciaLaCacheYLaSiguienteLecturaVeElCambio() {
        Producto raton = repository.save(
                new Producto("Ratón", "Accesorios", new BigDecimal("24.99"), 40));
        assertEquals(new BigDecimal("24.99"), service.buscar(raton.getId()).precio());

        service.cambiarPrecio(raton.getId(), new BigDecimal("19.99"));

        assertEquals(new BigDecimal("19.99"), service.buscar(raton.getId()).precio());
        assertEquals(2, service.consultasBaseDatos(),
                "tras escribir, la lectura vuelve a la base de datos una vez");
    }

    @Test
    void elInformeProgramadoDetectaElStockBajo() {
        repository.saveAll(List.of(
                new Producto("Teclado", "Accesorios", new BigDecimal("59.90"), 3),
                new Producto("Monitor", "Monitores", new BigDecimal("199.00"), 2),
                new Producto("Portátil", "Portátiles", new BigDecimal("749.00"), 12)));

        InformeStockProgramado.Informe informe = informeProgramado.generarInforme();

        assertEquals(2, informe.productosBajoMinimo().size());
        assertEquals("Monitor", informe.productosBajoMinimo().get(0).nombre(),
                "ordenados de menor a mayor stock");
        assertTrue(informeProgramado.ultimoInforme() != null);
    }
}
