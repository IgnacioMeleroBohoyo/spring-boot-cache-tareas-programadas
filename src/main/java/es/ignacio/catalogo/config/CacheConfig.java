package es.ignacio.catalogo.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Caché en memoria del propio proceso: suficiente para practicar y para
 * una sola instancia. Con varias instancias se usaría una caché externa
 * como Redis, pero las anotaciones @Cacheable serían las mismas.
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("productos", "producto");
    }
}
