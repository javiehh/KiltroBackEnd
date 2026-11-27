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

    @Transactional
    public void reponer(List<StockItemRequest> items) {
        agrupar(items).forEach((id, cantidad) ->
                productoRepo.buscarParaActualizar(id).ifPresent(p -> p.setStock(p.getStock() + cantidad)));
    }

    private Map<Long, Integer> agrupar(List<StockItemRequest> items) {
        Map<Long, Integer> porProducto = new TreeMap<>();
        items.forEach(i -> porProducto.merge(i.productoId(), i.cantidad(), Integer::sum));
        return porProducto;
    }
}
