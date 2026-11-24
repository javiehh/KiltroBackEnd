package cl.kiltro.productos.service;

import cl.kiltro.productos.dto.StockItemRequest;
import cl.kiltro.productos.dto.StockItemResponse;
import cl.kiltro.productos.exception.RecursoNoEncontradoException;
import cl.kiltro.productos.exception.ReglaNegocioException;
import cl.kiltro.productos.model.Producto;
import cl.kiltro.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Operaciones de stock que usa ms-ventas.
 *
 * <p>Descontar es TODO O NADA: es una sola transacción, así que si el tercer producto no tiene
 * stock se deshace también el descuento de los dos primeros.</p>
 */
@Service
@RequiredArgsConstructor
public class StockService {

    private final ProductoRepository productoRepo;

    @Transactional
    public List<StockItemResponse> descontar(List<StockItemRequest> items) {
        List<StockItemResponse> descontados = new ArrayList<>();
        for (Map.Entry<Long, Integer> pedido : agrupar(items).entrySet()) {
            Long id = pedido.getKey();
            int cantidad = pedido.getValue();
            Producto p = productoRepo.buscarParaActualizar(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("El producto " + id + " no existe"));
            if (p.getStock() < cantidad) {
                throw new ReglaNegocioException("Stock insuficiente de \"" + p.getNombre()
                        + "\": quedan " + p.getStock() + " y se pidieron " + cantidad);
            }
            p.setStock(p.getStock() - cantidad);
            descontados.add(new StockItemResponse(p.getId(), p.getNombre(), p.precioFinal(), cantidad));
        }
        return descontados;
    }

    /** Devuelve stock (boleta anulada o compra que no se pudo guardar). Un producto ya eliminado se ignora. */
    @Transactional
    public void reponer(List<StockItemRequest> items) {
        agrupar(items).forEach((id, cantidad) ->
                productoRepo.buscarParaActualizar(id).ifPresent(p -> p.setStock(p.getStock() + cantidad)));
    }

    /**
     * Suma las cantidades del mismo producto (por si viene repetido) y los ordena por id.
     * Bloquear siempre en el mismo orden evita que dos compras se esperen una a la otra (deadlock).
     */
    private Map<Long, Integer> agrupar(List<StockItemRequest> items) {
        Map<Long, Integer> porProducto = new TreeMap<>();
        items.forEach(i -> porProducto.merge(i.productoId(), i.cantidad(), Integer::sum));
        return porProducto;
    }
}
