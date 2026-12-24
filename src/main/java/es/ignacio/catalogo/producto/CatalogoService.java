package es.ignacio.catalogo.producto;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * La idea de la caché: el catálogo se lee muchísimo y cambia poco, así
 * que la primera lectura va a la base de datos y las siguientes salen de
 * memoria. Al escribir (crear o cambiar un precio) se vacía la caché
 * para no servir datos viejos: ese es el compromiso clásico de cachear.
 */
@Service
public class CatalogoService {

    private final ProductoRepository repository;

    /** Solo para poder comprobar en los tests y en /estadisticas-cache
     *  cuántas veces se ha ido de verdad a la base de datos. */
    private final AtomicInteger consultasBaseDatos = new AtomicInteger();

    public CatalogoService(ProductoRepository repository) {
        this.repository = repository;
    }

    @Cacheable("productos")
    @Transactional(readOnly = true)
    public List<ProductoDTO> listar() {
        consultasBaseDatos.incrementAndGet();
        return repository.findAll().stream().map(ProductoDTO::desde).toList();
    }

    @Cacheable("producto")
    @Transactional(readOnly = true)
    public ProductoDTO buscar(Long id) {
        consultasBaseDatos.incrementAndGet();
        return repository.findById(id)
                .map(ProductoDTO::desde)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el producto " + id));
    }

    @CacheEvict(value = {"productos", "producto"}, allEntries = true)
    @Transactional
    public ProductoDTO crear(ProductoDTO.NuevoProducto nuevo) {
        Producto guardado = repository.save(new Producto(
                nuevo.nombre(), nuevo.categoria(), nuevo.precio(), nuevo.stock()));
        return ProductoDTO.desde(guardado);
    }

    @CacheEvict(value = {"productos", "producto"}, allEntries = true)
    @Transactional
    public ProductoDTO cambiarPrecio(Long id, BigDecimal nuevoPrecio) {
        Producto producto = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el producto " + id));
        producto.cambiarPrecio(nuevoPrecio);
        return ProductoDTO.desde(repository.save(producto));
    }

    public int consultasBaseDatos() {
        return consultasBaseDatos.get();
    }

    public void reiniciarContador() {
        consultasBaseDatos.set(0);
    }
}
