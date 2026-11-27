package cl.kiltro.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Media {

    @Column(name = "media_tipo", length = 10)
    private String tipo;

    @Column(name = "media_icono", length = 30)
    private String icono;

    @Column(name = "media_tile", length = 7)
    private String tile;

    @Column(name = "media_url", length = 500)
    private String url;

    @Column(name = "media_alt", length = 200)
    private String alt;
}
