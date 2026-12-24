package es.ignacio.catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Catálogo de productos para practicar dos cosas que aparecen en casi
 * cualquier backend real: la caché de lecturas frecuentes y las tareas
 * que se ejecutan solas cada cierto tiempo.
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
public class CatalogoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogoApplication.class, args);
    }
}
