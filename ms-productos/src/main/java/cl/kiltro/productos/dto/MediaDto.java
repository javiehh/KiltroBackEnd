package cl.kiltro.productos.dto;

import cl.kiltro.productos.model.Media;

public record MediaDto(String tipo, String icono, String tile, String url, String alt) {

    private static final MediaDto POR_DEFECTO = new MediaDto("icono", "huellas", "#D9A441", null, null);

    public static MediaDto from(Media m) {
        if (m == null || m.getTipo() == null) {
            return POR_DEFECTO;
        }
        return new MediaDto(m.getTipo(), m.getIcono(), m.getTile(), m.getUrl(), m.getAlt());
    }
}
