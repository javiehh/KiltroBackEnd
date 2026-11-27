package cl.kiltro.ventas.service;

import cl.kiltro.ventas.client.ProductosClient;
import cl.kiltro.ventas.client.ProductosClient.ItemDescontado;
import cl.kiltro.ventas.client.ProductosClient.ItemStock;
import cl.kiltro.ventas.dto.BoletaResponse;
import cl.kiltro.ventas.dto.CompraRequest;
import cl.kiltro.ventas.exception.AccesoDenegadoException;
import cl.kiltro.ventas.exception.RecursoNoEncontradoException;
import cl.kiltro.ventas.exception.ReglaNegocioException;
import cl.kiltro.ventas.model.Boleta;
import cl.kiltro.ventas.model.DetalleBoleta;
import cl.kiltro.ventas.model.EstadoBoleta;
import cl.kiltro.ventas.repository.BoletaRepository;
import cl.kiltro.ventas.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private static final Logger log = LoggerFactory.getLogger(BoletaService.class);

    private final BoletaRepository boletaRepo;
    private final ProductosClient productosClient;

    public BoletaResponse crearCompra(CompraRequest req, Long usuarioId) {
        List<ItemStock> pedido = agrupar(req.items());
        List<ItemDescontado> descontados = productosClient.descontarStock(pedido);

        try {
            Boleta boleta = boletaRepo.save(construirBoleta(req, usuarioId, descontados));
            return BoletaResponse.from(boleta);
        } catch (RuntimeException e) {
            devolverStock(pedido);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepo.findAllByOrderByFechaDescIdDesc().stream().map(BoletaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, UsuarioAutenticado actual) {
        Boleta b = boletaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La boleta " + id + " no existe"));
        if (!actual.esPersonal() && !actual.id().equals(b.getUsuarioId())) {
            throw new AccesoDenegadoException("No puedes ver las boletas de otros usuarios");
        }
        return BoletaResponse.from(b);
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> porUsuario(Long usuarioId) {
        return boletaRepo.findByUsuarioIdOrderByFechaDescIdDesc(usuarioId).stream().map(BoletaResponse::from).toList();
    }

    @Transactional
    public BoletaResponse cambiarEstado(Long id, EstadoBoleta nuevo) {
        Boleta b = boletaRepo.buscarParaActualizar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La boleta " + id + " no existe"));
        if (b.getEstado() == EstadoBoleta.ANULADA) {
            throw new ReglaNegocioException("La boleta #" + id + " está anulada y no se puede modificar");
        }
        if (nuevo == EstadoBoleta.ANULADA) {
            productosClient.reponerStock(b.getDetalles().stream()
                    .map(d -> new ItemStock(d.getProductoId(), d.getCantidad()))
                    .toList());
        }
        b.setEstado(nuevo);
        return BoletaResponse.from(b);
    }

    private static List<ItemStock> agrupar(List<CompraRequest.Item> items) {
        Map<Long, Integer> porProducto = new LinkedHashMap<>();
        items.forEach(i -> porProducto.merge(i.productoId(), i.cantidad(), Integer::sum));
        return porProducto.entrySet().stream().map(e -> new ItemStock(e.getKey(), e.getValue())).toList();
    }

    private Boleta construirBoleta(CompraRequest req, Long usuarioId, List<ItemDescontado> items) {
        Boleta b = new Boleta();
        b.setFecha(LocalDateTime.now());
        b.setEstado(EstadoBoleta.PAGADA);
        b.setUsuarioId(usuarioId);
        b.setClienteNombre(req.cliente().nombre().trim());
        b.setClienteApellidos(req.cliente().apellidos().trim());
        b.setClienteCorreo(req.cliente().correo().trim().toLowerCase());
        b.setCalle(req.direccion().calle().trim());
        b.setDepartamento(vacioANull(req.direccion().departamento()));
        b.setRegion(req.direccion().region().trim());
        b.setComuna(req.direccion().comuna().trim());
        b.setIndicaciones(vacioANull(req.direccion().indicaciones()));

        int total = 0;
        for (ItemDescontado i : items) {
            DetalleBoleta detalle = new DetalleBoleta(i.productoId(), i.nombre(), i.cantidad(), i.precioUnitario());
            b.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }
        b.setTotal(total);
        return b;
    }

    private void devolverStock(List<ItemStock> pedido) {
        try {
            productosClient.reponerStock(pedido);
        } catch (RuntimeException ex) {
            log.error("No se pudo devolver el stock tras fallar el guardado de la boleta. Revisar a mano: {}", pedido, ex);
        }
    }

    private static String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
