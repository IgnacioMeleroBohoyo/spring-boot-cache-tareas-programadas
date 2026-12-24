package es.ignacio.catalogo.producto;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByStockLessThanOrderByStockAsc(int stockMinimo);
}
