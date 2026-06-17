package com.slay.combate.ia;

import com.slay.combate.model.Batalla;

public interface EstrategiaIA {

    AccionEnemigo decidirAccion(Batalla batalla);
}
