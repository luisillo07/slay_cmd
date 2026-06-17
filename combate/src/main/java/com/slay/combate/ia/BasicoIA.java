package com.slay.combate.ia;

import com.slay.combate.model.Batalla;

public class BasicoIA implements EstrategiaIA {

    private final int ataqueBase;

    public BasicoIA(int ataqueBase) {
        this.ataqueBase = ataqueBase;
    }

    @Override
    public AccionEnemigo decidirAccion(Batalla b) {
        return new AccionEnemigo(
            "ATACAR",
            ataqueBase,
            b.getNombreEnemigo() + " te ataca con " + ataqueBase + " de daño"
        );
    }
}
