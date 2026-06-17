import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Consola {

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final String LOGIN_URL = "http://localhost:8080/login";
    private static final String PERFIL_URL = "http://localhost:8081/perfil";
    private static final String CATALOGO_URL = "http://localhost:8082/catalogo";
    private static final String COMBATE_URL = "http://localhost:8083/combate";
    private static Scanner scanner;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("           SLAY . CMD             ");
        System.out.println("==================================");

        System.out.print("> Usuario: ");
        String usuario = scanner.nextLine();
        System.out.print("> Contraseña: ");
        String contrasena = scanner.nextLine();

        try {
            // ========== 1. LOGIN ==========
            String jsonLogin = String.format("{\"nombre\":\"%s\", \"contrasena\":\"%s\"}", usuario, contrasena);

            HttpRequest requestLogin = HttpRequest.newBuilder()
                    .uri(new URI(LOGIN_URL + "/entrar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonLogin))
                    .build();

            HttpResponse<String> responseLogin = client.send(requestLogin, HttpResponse.BodyHandlers.ofString());

            if (responseLogin.statusCode() != 200) {
                System.out.println("\n❌ Credenciales incorrectas.");
                return;
            }

            System.out.println("\n✅ Login exitoso.");
            String idUsuario = String.valueOf(extractInt(responseLogin.body(), "idUsuario"));
            String nombreJugador = extractString(responseLogin.body(), "nombre");

            // ========== 2. PERFIL ==========
            HttpRequest requestPerfil = HttpRequest.newBuilder()
                    .uri(new URI(PERFIL_URL + "/" + idUsuario))
                    .GET().build();

            HttpResponse<String> responsePerfil = client.send(requestPerfil, HttpResponse.BodyHandlers.ofString());

            int nivel = 1;
            int experiencia = 0;
            if (responsePerfil.statusCode() == 200) {
                nivel = extractInt(responsePerfil.body(), "nivel");
                experiencia = extractInt(responsePerfil.body(), "experiencia");
            }

            mostrarEstado(nombreJugador, nivel, experiencia);

            // ========== 3. MAZO INICIAL ==========
            List<CartaInfo> mazo = cargarMazo(idUsuario);
            if (mazo.isEmpty()) {
                System.out.println("\n⚠️  No tienes cartas en tu mazo.");
                return;
            }

            // ========== BUCLE PRINCIPAL (hasta morir) ==========
            boolean vivo = true;
            while (vivo) {
                // Obtener enemigos del catálogo
                HttpRequest reqEnemigos = HttpRequest.newBuilder()
                        .uri(new URI(CATALOGO_URL + "/enemigos"))
                        .GET().build();

                HttpResponse<String> resEnemigos = client.send(reqEnemigos, HttpResponse.BodyHandlers.ofString());
                List<EnemigoInfo> enemigos = parsearEnemigos(resEnemigos.body());

                if (enemigos.isEmpty()) {
                    System.out.println("\n⚠️  No hay enemigos en el catálogo.");
                    return;
                }

                // Elegir enemigo
                System.out.println("\n=== ELIGE TU RIVAL (0 para salir) ===");
                for (int i = 0; i < enemigos.size(); i++) {
                    EnemigoInfo e = enemigos.get(i);
                    String ia = e.iaTipo != null ? e.iaTipo : "BASICO";
                    System.out.println((i + 1) + ". " + e.nombre + " | " + e.vida + " HP | " + e.ataque + " ATK | IA: " + ia);
                }
                System.out.print("> Opción: ");
                String input = scanner.nextLine();
                if ("0".equals(input)) {
                    System.out.println("👋 ¡Hasta la próxima!");
                    break;
                }
                int idxEnemigo;
                try {
                    idxEnemigo = Integer.parseInt(input) - 1;
                } catch (NumberFormatException e) {
                    System.out.println("Opción inválida.");
                    continue;
                }

                if (idxEnemigo < 0 || idxEnemigo >= enemigos.size()) {
                    System.out.println("Opción inválida.");
                    continue;
                }

                EnemigoInfo enemigoElegido = enemigos.get(idxEnemigo);

                // Iniciar batalla
                System.out.println("\n⚔️  ¡" + enemigoElegido.nombre + " aparece!");

                String jsonIniciar = String.format("{\"usuarioId\":%s, \"enemigoId\":\"%s\"}",
                        idUsuario, enemigoElegido.id);

                HttpRequest reqIniciar = HttpRequest.newBuilder()
                        .uri(new URI(COMBATE_URL + "/iniciar"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonIniciar))
                        .build();

                HttpResponse<String> resIniciar = client.send(reqIniciar, HttpResponse.BodyHandlers.ofString());
                Map<String, Object> estadoBatalla = parsearMapaSimple(resIniciar.body());

                String batallaId = (String) estadoBatalla.get("batallaId");
                System.out.println("   IA del enemigo: " + estadoBatalla.getOrDefault("iaTipoEnemigo", "BASICO"));

                // Bucle de turnos
                while ("EN_CURSO".equals(estadoBatalla.get("estado"))) {
                    int hpJ = ((Number) estadoBatalla.get("hpJugador")).intValue();
                    int hpJMax = ((Number) estadoBatalla.get("hpJugadorMax")).intValue();
                    int hpE = ((Number) estadoBatalla.get("hpEnemigo")).intValue();
                    int hpEMax = ((Number) estadoBatalla.get("hpEnemigoMax")).intValue();
                    String nombreE = (String) estadoBatalla.get("nombreEnemigo");

                    System.out.println("\n══════════════════════════════════");
                    System.out.println("Turno " + estadoBatalla.get("turno"));
                    System.out.println("❤️  " + nombreJugador + ": " + barraVida(hpJ, hpJMax));
                    System.out.println("💀 " + nombreE + ": " + barraVida(hpE, hpEMax));

                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> ultimos = (List<Map<String, Object>>) estadoBatalla.get("ultimosTurnos");
                    if (ultimos != null && !ultimos.isEmpty()) {
                        Map<String, Object> ultimo = ultimos.get(ultimos.size() - 1);
                        System.out.println("   🗡️  " + ultimo.get("accionJugador"));
                        System.out.println("   💥 " + ultimo.get("accionEnemigo"));
                    }

                    @SuppressWarnings("unchecked")
                    List<String> cartasRestantes = (List<String>) estadoBatalla.get("cartasRestantes");
                    if (cartasRestantes == null || cartasRestantes.isEmpty()) {
                        System.out.println("\n⚠️  ¡No te quedan cartas! El mazo se reciclará.");
                        System.out.print("[ Presiona ENTER para continuar ]");
                        scanner.nextLine();

                        String jsonTurnoVacio = String.format("{\"batallaId\":\"%s\", \"cartaId\":\"\"}",
                                batallaId);

                        HttpRequest reqTurno = HttpRequest.newBuilder()
                                .uri(new URI(COMBATE_URL + "/turno"))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(jsonTurnoVacio))
                                .build();

                        HttpResponse<String> resTurno = client.send(reqTurno, HttpResponse.BodyHandlers.ofString());
                        estadoBatalla = parsearMapaSimple(resTurno.body());
                        continue;
                    }

                    System.out.println("\n🃏 Tus cartas disponibles:");
                    for (int i = 0; i < cartasRestantes.size(); i++) {
                        String cartaId = cartasRestantes.get(i);
                        String nombreCarta = "Carta #" + i;
                        int danioCarta = 0;
                        for (CartaInfo c : mazo) {
                            if (c.id.equals(cartaId)) {
                                nombreCarta = c.nombre;
                                danioCarta = c.danio;
                                break;
                            }
                        }
                        System.out.println("  " + (i + 1) + ". " + nombreCarta + " | Daño: " + danioCarta);
                    }
                    System.out.print("> Elige carta (1-" + cartasRestantes.size() + "): ");
                    int idxCarta;
                    try {
                        idxCarta = Integer.parseInt(scanner.nextLine()) - 1;
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Número inválido. Pierdes el turno.");
                        continue;
                    }

                    if (idxCarta < 0 || idxCarta >= cartasRestantes.size()) {
                        System.out.println("❌ Carta inválida. Pierdes el turno.");
                        continue;
                    }

                    String cartaIdElegida = cartasRestantes.get(idxCarta);

                    String jsonTurno = String.format("{\"batallaId\":\"%s\", \"cartaId\":\"%s\"}",
                            batallaId, cartaIdElegida);

                    HttpRequest reqTurno = HttpRequest.newBuilder()
                            .uri(new URI(COMBATE_URL + "/turno"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(jsonTurno))
                            .build();

                    HttpResponse<String> resTurno = client.send(reqTurno, HttpResponse.BodyHandlers.ofString());
                    estadoBatalla = parsearMapaSimple(resTurno.body());

                    String mensaje = (String) estadoBatalla.get("mensaje");
                    if (mensaje != null) {
                        System.out.println("\n" + mensaje);
                    }
                }

                // Resultado
                System.out.println("\n══════════════════════════════════");
                if ("GANADA".equals(estadoBatalla.get("estado"))) {
                    System.out.println("🏆 ¡Victoria!");

                    Object expGanada = estadoBatalla.get("experienciaGanada");
                    if (expGanada != null) {
                        System.out.println("   +" + expGanada + " exp");
                    }

                    // Recompensas
                    System.out.println("\n🎁 RECOMPENSAS");
                    HttpRequest reqRecompensas = HttpRequest.newBuilder()
                            .uri(new URI(COMBATE_URL + "/recompensas/" + batallaId))
                            .GET().build();

                    HttpResponse<String> resRecompensas = client.send(reqRecompensas, HttpResponse.BodyHandlers.ofString());

                    if (resRecompensas.statusCode() == 200) {
                        List<CartaInfo> recompensas = parsearCartasRecompensa(resRecompensas.body());

                        if (!recompensas.isEmpty()) {
                            System.out.println("   Elige UNA carta para agregar a tu mazo:");
                            for (int i = 0; i < recompensas.size(); i++) {
                                CartaInfo c = recompensas.get(i);
                                String rareza = c.rareza != null ? " [" + c.rareza + "]" : "";
                                System.out.println("   " + (i + 1) + ". " + c.nombre + rareza + " | Daño: " + c.danio);
                            }
                            System.out.print("   > Opción (1-" + recompensas.size() + "): ");
                            int idxRec;
                            try {
                                idxRec = Integer.parseInt(scanner.nextLine()) - 1;
                            } catch (NumberFormatException e) {
                                idxRec = -1;
                            }

                            if (idxRec >= 0 && idxRec < recompensas.size()) {
                                String cartaElegidaId = recompensas.get(idxRec).id;
                                String jsonElegir = String.format("{\"batallaId\":\"%s\", \"cartaId\":\"%s\"}",
                                        batallaId, cartaElegidaId);

                                HttpRequest reqElegir = HttpRequest.newBuilder()
                                        .uri(new URI(COMBATE_URL + "/elegir-recompensa"))
                                        .header("Content-Type", "application/json")
                                        .POST(HttpRequest.BodyPublishers.ofString(jsonElegir))
                                        .build();

                                HttpResponse<String> resElegir = client.send(reqElegir, HttpResponse.BodyHandlers.ofString());
                                if (resElegir.statusCode() == 200) {
                                    System.out.println("   ✅ " + recompensas.get(idxRec).nombre + " agregada a tu mazo!");
                                }
                            }
                        }
                    }

                    // Recargar mazo y perfil
                    mazo = cargarMazo(idUsuario);
                    HttpRequest reqPerfilActual = HttpRequest.newBuilder()
                            .uri(new URI(PERFIL_URL + "/" + idUsuario))
                            .GET().build();
                    HttpResponse<String> resPerfilActual = client.send(reqPerfilActual, HttpResponse.BodyHandlers.ofString());
                    if (resPerfilActual.statusCode() == 200) {
                        nivel = extractInt(resPerfilActual.body(), "nivel");
                        experiencia = extractInt(resPerfilActual.body(), "experiencia");
                    }
                    mostrarEstado(nombreJugador, nivel, experiencia);
                    System.out.println("🃏 Cartas en tu mazo: " + mazo.size());

                } else if ("PERDIDA".equals(estadoBatalla.get("estado"))) {
                    System.out.println("💀 ¡Has muerto!");
                    vivo = false;
                } else {
                    System.out.println("🏳️  Te has rendido.");
                }
            }

            // Perfil final
            HttpRequest reqPerfilFinal = HttpRequest.newBuilder()
                    .uri(new URI(PERFIL_URL + "/" + idUsuario))
                    .GET().build();
            HttpResponse<String> resPerfilFinal = client.send(reqPerfilFinal, HttpResponse.BodyHandlers.ofString());
            if (resPerfilFinal.statusCode() == 200) {
                int nivelFinal = extractInt(resPerfilFinal.body(), "nivel");
                int expFinal = extractInt(resPerfilFinal.body(), "experiencia");
                System.out.println("\n👤 " + nombreJugador + " | Nivel " + nivelFinal + " | Exp " + expFinal);
            }
            System.out.println("👋 Fin de la partida.");

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }

        scanner.close();
    }

    static void mostrarEstado(String nombre, int nivel, int exp) {
        int hp = 80 + (nivel * 20);
        System.out.println("\n👤 " + nombre + " | Nivel " + nivel + " | Exp " + exp + " | ❤️ " + hp + " HP");
    }

    static List<CartaInfo> cargarMazo(String idUsuario) {
        List<CartaInfo> mazo = new ArrayList<>();
        try {
            HttpRequest reqMazo = HttpRequest.newBuilder()
                    .uri(new URI(COMBATE_URL + "/mazo/" + idUsuario))
                    .GET().build();

            HttpResponse<String> resMazo = client.send(reqMazo, HttpResponse.BodyHandlers.ofString());
            if (resMazo.statusCode() == 200) {
                mazo = parsearCartasMazo(resMazo.body());
            }
        } catch (Exception ignored) {
        }
        return mazo;
    }

    // ==================== PARSING ====================

    static String extractString(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return "";
        start += search.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return "";
        return json.substring(start, end);
    }

    static int extractInt(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start == -1) return 0;
        start += search.length();
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) {
            end++;
        }
        if (end == start) return 0;
        return Integer.parseInt(json.substring(start, end));
    }

    static List<EnemigoInfo> parsearEnemigos(String json) {
        List<EnemigoInfo> lista = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("[")) return lista;

        json = json.substring(1, json.length() - 1);
        if (json.isEmpty()) return lista;

        String[] partes = json.split("\\},\\{");
        for (int i = 0; i < partes.length; i++) {
            String obj = partes[i];
            if (!obj.startsWith("{")) obj = "{" + obj;
            if (!obj.endsWith("}")) obj = obj + "}";

            EnemigoInfo e = new EnemigoInfo();
            e.id = extractString(obj, "id");
            e.nombre = extractString(obj, "nombre");
            e.vida = extractInt(obj, "vida");
            e.ataque = extractInt(obj, "ataque");
            e.iaTipo = extractString(obj, "iaTipo");
            lista.add(e);
        }
        return lista;
    }

    static List<CartaInfo> parsearCartasMazo(String json) {
        List<CartaInfo> lista = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("[")) return lista;

        json = json.substring(1, json.length() - 1);
        if (json.isEmpty()) return lista;

        String[] partes = json.split("\\},\\{");
        for (int i = 0; i < partes.length; i++) {
            String obj = partes[i];
            if (!obj.startsWith("{")) obj = "{" + obj;
            if (!obj.endsWith("}")) obj = obj + "}";

            CartaInfo c = new CartaInfo();
            c.id = extractString(obj, "id");
            c.nombre = extractString(obj, "nombre");
            c.danio = extractInt(obj, "danio");
            c.rareza = extractString(obj, "rareza");
            lista.add(c);
        }
        return lista;
    }

    static List<CartaInfo> parsearCartasRecompensa(String json) {
        return parsearCartasMazo(json);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> parsearMapaSimple(String json) {
        Map<String, Object> mapa = new java.util.HashMap<>();

        mapa.put("batallaId", extractString(json, "batallaId"));
        mapa.put("turno", extractInt(json, "turno"));
        mapa.put("estado", extractString(json, "estado"));
        mapa.put("hpJugador", extractInt(json, "hpJugador"));
        mapa.put("hpJugadorMax", extractInt(json, "hpJugadorMax"));
        mapa.put("hpEnemigo", extractInt(json, "hpEnemigo"));
        mapa.put("hpEnemigoMax", extractInt(json, "hpEnemigoMax"));
        mapa.put("nombreEnemigo", extractString(json, "nombreEnemigo"));
        mapa.put("iaTipoEnemigo", extractString(json, "iaTipoEnemigo"));

        Object expG = 0;
        if (json.contains("\"experienciaGanada\"")) {
            expG = extractInt(json, "experienciaGanada");
        }
        mapa.put("experienciaGanada", expG);

        mapa.put("mensaje", extractString(json, "mensaje"));

        List<String> cartasRestantes = new ArrayList<>();
        String search = "\"cartasRestantes\":[";
        int start = json.indexOf(search);
        if (start != -1) {
            start += search.length();
            int end = json.indexOf("]", start);
            if (end != -1) {
                String sub = json.substring(start, end);
                String[] ids = sub.split(",");
                for (String id : ids) {
                    id = id.trim().replaceAll("\"", "");
                    if (!id.isEmpty()) cartasRestantes.add(id);
                }
            }
        }
        mapa.put("cartasRestantes", cartasRestantes);

        List<Map<String, Object>> ultimos = new ArrayList<>();
        int idxAccionJ = json.indexOf("\"accionJugador\":\"");
        if (idxAccionJ != -1) {
            Map<String, Object> t = new java.util.HashMap<>();
            t.put("accionJugador", extractString(json, "accionJugador"));
            t.put("accionEnemigo", extractString(json, "accionEnemigo"));
            ultimos.add(t);
        }
        mapa.put("ultimosTurnos", ultimos);

        return mapa;
    }

    static String barraVida(int actual, int max) {
        int bloques = 20;
        int llenos = max > 0 ? (int) (((double) actual / max) * bloques) : 0;
        if (llenos < 0) llenos = 0;
        StringBuilder barra = new StringBuilder("[");
        for (int i = 0; i < bloques; i++) {
            barra.append(i < llenos ? "█" : "░");
        }
        barra.append("] ").append(actual).append("/").append(max);
        return barra.toString();
    }

    // ==================== CLASES INTERNAS ====================

    static class EnemigoInfo {
        String id;
        String nombre;
        int vida;
        int ataque;
        String iaTipo;
    }

    static class CartaInfo {
        String id;
        String nombre;
        int danio;
        String rareza;
    }
}
