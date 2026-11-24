package cl.kiltro.ventas.client;

import cl.kiltro.ventas.exception.ReglaNegocioException;
import cl.kiltro.ventas.exception.ServicioNoDisponibleException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

/**
 * Cliente HTTP de ms-productos. Es la ÚNICA clase de ms-ventas que sabe cómo hablar con ese
 * microservicio: si cambia la URL o el formato, solo se toca aquí.
 *
 * <p>Traduce los errores remotos a excepciones propias:
 * 409/404 -> ReglaNegocioException (el cliente corrige su carrito);
 * caído, lento o con error interno -> ServicioNoDisponibleException (HTTP 503).</p>
 */
@Component
public class ProductosClient {

    private static final Logger log = LoggerFactory.getLogger(ProductosClient.class);
    private static final String RUTA_STOCK = "/api/v1/productos/stock";
    private static final String ENCABEZADO_CLAVE = "X-Internal-Key";
    private static final String NO_DISPONIBLE = "El servicio de productos no está disponible. Intenta nuevamente en unos minutos";

    /** Lo que se pide descontar o reponer (mismo formato que StockRequest de ms-productos). */
    public record ItemStock(Long productoId, Integer cantidad) {
    }

    /** Lo que ms-productos respondió: nombre y precio vigentes del producto descontado. */
    public record ItemDescontado(Long productoId, String nombre, Integer precioUnitario, Integer cantidad) {
    }

    public record StockRequest(List<ItemStock> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ErrorRemoto(String mensaje) {
    }

    private final RestClient restClient;
    private final String claveInterna;

    public ProductosClient(@Value("${app.productos.url}") String urlBase,
                           @Value("${INTERNAL_API_KEY}") String claveInterna) {
        // Tiempos máximos: sin ellos, un ms-productos "colgado" dejaría pegadas las compras para siempre
        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
        fabrica.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().baseUrl(urlBase).requestFactory(fabrica).build();
        this.claveInterna = claveInterna;
    }

    /** Descuenta todo o nada y devuelve nombre y precio de cada producto. */
    public List<ItemDescontado> descontarStock(List<ItemStock> items) {
        try {
            ItemDescontado[] respuesta = restClient.post()
                    .uri(RUTA_STOCK + "/descontar")
                    .header(ENCABEZADO_CLAVE, claveInterna)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new StockRequest(items))
                    .retrieve()
                    .body(ItemDescontado[].class);
            if (respuesta == null) {
                throw new ServicioNoDisponibleException(NO_DISPONIBLE);
            }
            return List.of(respuesta);
        } catch (HttpClientErrorException e) {
            throw traducir(e);
        } catch (HttpServerErrorException | ResourceAccessException e) {
            log.error("ms-productos no respondió al descontar stock: {}", e.getMessage());
            throw new ServicioNoDisponibleException(NO_DISPONIBLE);
        }
    }

    public void reponerStock(List<ItemStock> items) {
        try {
            restClient.post()
                    .uri(RUTA_STOCK + "/reponer")
                    .header(ENCABEZADO_CLAVE, claveInterna)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new StockRequest(items))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            log.error("ms-productos rechazó reponer stock ({}). Revisa INTERNAL_API_KEY", e.getStatusCode().value());
            throw new ServicioNoDisponibleException(NO_DISPONIBLE);
        } catch (HttpServerErrorException | ResourceAccessException e) {
            log.error("ms-productos no respondió al reponer stock: {}", e.getMessage());
            throw new ServicioNoDisponibleException(NO_DISPONIBLE);
        }
    }

    private RuntimeException traducir(HttpClientErrorException e) {
        int status = e.getStatusCode().value();
        if (status == 409 || status == 404) {
            String mensaje = "Un producto del carrito no está disponible";
            try {
                ErrorRemoto error = e.getResponseBodyAs(ErrorRemoto.class);
                if (error != null && error.mensaje() != null) {
                    mensaje = error.mensaje();
                }
            } catch (RuntimeException ignorado) {
                // se usa el mensaje genérico
            }
            return new ReglaNegocioException(mensaje);
        }
        // 400, 401, 403...: el problema es de configuración nuestra (por ejemplo la clave), no del cliente
        log.error("ms-productos rechazó la petición ({}). Revisa INTERNAL_API_KEY y los formatos", status);
        return new ServicioNoDisponibleException(NO_DISPONIBLE);
    }
}
