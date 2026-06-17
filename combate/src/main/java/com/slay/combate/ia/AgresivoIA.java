package com.slay.combate.ia;

import com.slay.combate.model.Batalla;

public class AgresivoIA implements EstrategiaIA {

    private final int ataqueBase;

    public AgresivoIA(int ataqueBase) {
        this.ataqueBase = ataqueBase;
    }

    @Override
    public AccionEnemigo decidirAccion(Batalla b) {
        int danio = (int) (ataqueBase * 1.25);
        return new AccionEnemigo(
            "ATACAR",
            danio,
            b.getNombreEnemigo() + " ataca con furia y causa " + danio + " de daño"
        );
    }
}
