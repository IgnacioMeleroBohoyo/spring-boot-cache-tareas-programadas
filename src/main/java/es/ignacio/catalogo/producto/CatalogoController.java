package es.ignacio.catalogo.producto;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
public class CatalogoController {

    private final CatalogoService service;
    private final InformeStockProgramado informeProgramado;

    public CatalogoController(CatalogoService service,
                              InformeStockProgramado informeProgramado) {
        this.service = service;
        this.informeProgramado = informeProgramado;
    }

    @GetMapping
    public List<ProductoDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ProductoDTO buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoDTO.NuevoProducto nuevo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(nuevo));
    }

    @PutMapping("/{id}/precio")
    public ProductoDTO cambiarPrecio(@PathVariable Long id,
                                     @Valid @RequestBody ProductoDTO.NuevoPrecio nuevoPrecio) {
        return service.cambiarPrecio(id, nuevoPrecio.precio());
    }

    /** Para ver la caché en acción: llama dos veces a GET /api/productos
     *  y este contador solo sube la primera. */
    @GetMapping("/estadisticas-cache")
    public Map<String, Integer> estadisticasCache() {
        return Map.of("consultasBaseDatos", service.consultasBaseDatos());
    }

    /** Último informe generado por la tarea programada (null hasta que
     *  se ejecuta la primera vez). */
    @GetMapping("/informe-stock")
    public InformeStockProgramado.Informe informeStock() {
        return informeProgramado.ultimoInforme();
    }
}
