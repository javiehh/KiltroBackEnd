package cl.kiltro.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tabla PRODUCTO (ms-productos).*/
@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private Integer precio;

    
    @Builder.Default
    @Column(nullable = false)
    private Integer descuento = 0;

    @Column(nullable = false)
    private Integer stock;

    /** producto aparece en el listado de críticos. */
    @Column(name = "stock_critico", nullable = false)
    private Integer stockCritico;

    /** el servicio pone un ícono por defecto. */
    @Embedded
    private Media media;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    // ---- reglas que dependen solo de los datos del producto  ----

    public boolean enOferta() {
        return descuento != null && descuento > 0;
    }

    /** Precio  */
    public int precioFinal() {
        if (!enOferta()) {
            return precio;
        }
        return (int) Math.round(precio * (100 - descuento) / 100.0);
    }

    public boolean critico() {
        return stock <= stockCritico;
    }
}
