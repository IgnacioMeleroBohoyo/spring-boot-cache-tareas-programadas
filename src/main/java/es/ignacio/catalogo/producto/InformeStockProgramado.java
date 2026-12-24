package es.ignacio.catalogo.producto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tarea programada: cada cierto tiempo revisa qué productos están por
 * debajo del stock mínimo y deja el informe listo para consultarlo.
 * En un proyecto real, en vez de guardarlo en memoria se enviaría un
 * correo o se escribiría en una tabla de avisos.
 */
@Component
public class InformeStockProgramado {

    private static final Logger log = LoggerFactory.getLogger(InformeStockProgramado.class);

    private final ProductoRepository repository;
    private final int stockMinimo;
    private final AtomicReference<Informe> ultimoInforme = new AtomicReference<>();

    public InformeStockProgramado(ProductoRepository repository,
                                  @Value("${catalogo.stock.minimo:5}") int stockMinimo) {
        this.repository = repository;
        this.stockMinimo = stockMinimo;
    }

    public record Informe(LocalDateTime generadoEn, int stockMinimo,
                          List<ProductoDTO> productosBajoMinimo) {
    }

    @Scheduled(fixedDelayString = "${catalogo.informe.intervalo-ms:60000}",
               initialDelayString = "${catalogo.informe.retraso-inicial-ms:60000}")
    public Informe generarInforme() {
        List<ProductoDTO> bajoMinimo = repository
                .findByStockLessThanOrderByStockAsc(stockMinimo)
                .stream().map(ProductoDTO::desde).toList();
        Informe informe = new Informe(LocalDateTime.now(), stockMinimo, bajoMinimo);
        ultimoInforme.set(informe);
        log.info("Informe de stock: {} producto(s) por debajo de {}",
                bajoMinimo.size(), stockMinimo);
        return informe;
    }

    public Informe ultimoInforme() {
        return ultimoInforme.get();
    }
}
