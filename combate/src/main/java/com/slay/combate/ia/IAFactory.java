package com.slay.combate.ia;

public class IAFactory {

    public static EstrategiaIA crear(String iaTipo, int ataqueBase) {
        if (iaTipo == null || iaTipo.trim().isEmpty()) {
            return new BasicoIA(ataqueBase);
        }

        switch (iaTipo.toUpperCase()) {
            case "AGRESIVO":
                return new AgresivoIA(ataqueBase);
            case "DEFENSIVO":
                return new DefensivoIA(ataqueBase);
            case "JEFE":
                return new JefeIA(ataqueBase);
            default:
                return new BasicoIA(ataqueBase);
        }
    }
}
