package com.slay.combate.ia;

import com.slay.combate.model.Batalla;

public class DefensivoIA implements EstrategiaIA {

    private final int ataqueBase;

    public DefensivoIA(int ataqueBase) {
        this.ataqueBase = ataqueBase;
    }

    @Override
    public AccionEnemigo decidirAccion(Batalla b) {
        if (b.getTurnoActual() % 3 == 0 && b.getHpEnemigo() < b.getHpEnemigoMax()) {
            int curacion = (int) (b.getHpEnemigoMax() * 0.20);
            return new AccionEnemigo(
                "CURAR",
                curacion,
                b.getNombreEnemigo() + " se fortalece y recupera " + curacion + " HP"
            );
        }
        return new AccionEnemigo(
            "ATACAR",
            ataqueBase,
            b.getNombreEnemigo() + " te ataca con " + ataqueBase + " de daño"
        );
    }
}
