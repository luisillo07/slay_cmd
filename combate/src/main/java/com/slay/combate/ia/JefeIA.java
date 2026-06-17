package com.slay.combate.ia;

import com.slay.combate.model.Batalla;

public class JefeIA implements EstrategiaIA {

    private final int ataqueBase;

    public JefeIA(int ataqueBase) {
        this.ataqueBase = ataqueBase;
    }

    @Override
    public AccionEnemigo decidirAccion(Batalla b) {
        int fase = (b.getTurnoActual() - 1) % 3;

        switch (fase) {
            case 0:
                return new AccionEnemigo(
                    "ATACAR",
                    ataqueBase,
                    b.getNombreEnemigo() + " te golpea con " + ataqueBase + " de daño"
                );
            case 1:
                return new AccionEnemigo(
                    "CARGAR",
                    0,
                    "¡" + b.getNombreEnemigo() + " está cargando un ataque devastador!"
                );
            case 2:
                int devastador = ataqueBase * 3;
                return new AccionEnemigo(
                    "ATACAR_DEVASTADOR",
                    devastador,
                    "¡ATAQUE DEVASTADOR! " + b.getNombreEnemigo() + " causa " + devastador + " de daño"
                );
            default:
                return new AccionEnemigo("ATACAR", ataqueBase, "");
        }
    }
}
