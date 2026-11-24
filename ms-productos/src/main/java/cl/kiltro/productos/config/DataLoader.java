package cl.kiltro.productos.config;

import cl.kiltro.productos.model.Categoria;
import cl.kiltro.productos.model.Media;
import cl.kiltro.productos.model.Producto;
import cl.kiltro.productos.repository.CategoriaRepository;
import cl.kiltro.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Datos iniciales: las mismas categorías y productos del frontend (src/data/seed.js).
 * Se ejecuta al iniciar y SOLO si no hay categorías ni productos, así no pisa lo que ya existe.
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepo.count() > 0 || productoRepo.count() > 0) {
            log.info("Datos iniciales omitidos: ya existen categorías o productos");
            return;
        }

        Categoria perros = categoria("Perros", "Alimento, paseo y juegos para tu perro.", "huellas", "#D9A441");
        Categoria gatos = categoria("Gatos", "Camas, rascadores y todo para consentir a tu gato.", "rascador", "#1F3A2E");
        Categoria aves = categoria("Aves", "Jaulas, comederos y alimento para aves.", "semilla", "#7A4B32");
        Categoria roedores = categoria("Roedores", "Ruedas, heno y accesorios para pequeños roedores.", "rueda", "#D9A441");

        producto("PER-001", "Alimento premium adulto 15kg", "Croquetas con pollo real, sin colorantes artificiales.",
                34990, 15, 24, 5, icono("huellas", "#D9A441"), perros);
        producto("PER-002", "Correa + collar de cuero", "Set resistente, ajustable, para paseos largos por el barrio.",
                12500, 0, 15, 3, icono("hueso", "#7A4B32"), perros);
        producto("GAT-001", "Cama acolchada para gatos", "Base antideslizante y funda desmontable lavable.",
                18900, 0, 10, 2, foto("https://images.unsplash.com/photo-1681128965175-2bb9213eabba?auto=format&fit=crop&w=800&q=80", "Gato blanco descansando sobre un piso de madera"), gatos);
        producto("GAT-002", "Rascador torre con hamaca", "Tres niveles, cuerda de sisal natural, base estable.",
                27990, 20, 6, 2, icono("rascador", "#1F3A2E"), gatos);
        producto("AVE-001", "Jaula decorativa mediana", "Incluye comedero, bebedero y percha de madera.",
                31500, 0, 8, 2, foto("https://images.unsplash.com/photo-1614226355028-9eb93b25cb04?auto=format&fit=crop&w=800&q=80", "Ave pequeña dentro de una jaula"), aves);
        producto("ROE-001", "Rueda de ejercicio silenciosa", "Para hámster o cuyo, giro suave y sin ruido.",
                9990, 0, 3, 4, icono("rueda", "#D9A441"), roedores);
        producto("PER-003", "Snack dental para perros", "Barras masticables que ayudan a limpiar los dientes.",
                4990, 0, 40, 8, icono("hueso", "#7A4B32"), perros);
        producto("GAT-003", "Juguete de plumas para gatos", "Varita con plumas para jugar y ejercitar a tu gato.",
                3990, 0, 30, 6, icono("pelota", "#D9A441"), gatos);
        producto("AVE-002", "Alimento para canarios 1kg", "Mezcla de semillas seleccionadas para canarios.",
                5990, 10, 20, 5, icono("semilla", "#1F3A2E"), aves);
        producto("ROE-002", "Heno premium para conejos", "Heno natural, rico en fibra, ideal para conejos y cuyos.",
                6990, 0, 12, 4, icono("semilla", "#7A4B32"), roedores);
        producto("GAT-004", "Comedero doble de cerámica", "Dos platos antideslizantes, para comida y agua.",
                8990, 0, 14, 3, icono("comedero", "#D9A441"), gatos);
        producto("PER-004", "Pelota resistente para perros", "Goma natural, resistente a mordidas fuertes.",
                3490, 25, 25, 5, icono("pelota", "#1F3A2E"), perros);

        log.info("Datos iniciales cargados: {} categorías y {} productos", categoriaRepo.count(), productoRepo.count());
    }

    private Categoria categoria(String nombre, String descripcion, String icono, String tile) {
        return categoriaRepo.save(Categoria.builder()
                .nombre(nombre).descripcion(descripcion).icono(icono).tile(tile).build());
    }

    private void producto(String codigo, String nombre, String descripcion, int precio, int descuento,
                          int stock, int stockCritico, Media media, Categoria categoria) {
        productoRepo.save(Producto.builder()
                .codigo(codigo).nombre(nombre).descripcion(descripcion).precio(precio).descuento(descuento)
                .stock(stock).stockCritico(stockCritico).media(media).categoria(categoria).build());
    }

    private static Media icono(String icono, String tile) {
        return Media.builder().tipo("icono").icono(icono).tile(tile).build();
    }

    private static Media foto(String url, String alt) {
        return Media.builder().tipo("foto").url(url).alt(alt).build();
    }
}
