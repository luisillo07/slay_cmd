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
    private static final String MAZMORRA_URL = "http://localhost:8084/mazmorra";
    private static final String TIENDA_URL = "http://localhost:8085/tienda";
    private static final String HISTORIAL_URL = "http://localhost:8086/historial";
    private static final String LOGROS_URL = "http://localhost:8087/logros";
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
            int oro = 0;
            if (responsePerfil.statusCode() == 200) {
                nivel = extractInt(responsePerfil.body(), "nivel");
                experiencia = extractInt(responsePerfil.body(), "experiencia");
                oro = extractInt(responsePerfil.body(), "oro");
            }

            mostrarEstado(nombreJugador, nivel, experiencia, oro);

            // ========== 3. MAZO INICIAL ==========
            List<CartaInfo> mazo = cargarMazo(idUsuario);
            if (mazo.isEmpty()) {
                System.out.println("\n⚠️  No tienes cartas en tu mazo.");
                return;
            }

            // ========== 4. INICIAR MAZMORRA ==========
            boolean salir = false;
            int intentos = 0;
            int salasCompletadasTotal = 0;
            String resultadoFinal = "PERDIDA";
            while (!salir && intentos < 10) {
                intentos++;
                System.out.println("\n═══ GENERANDO MAZMORRA ═══");

                String jsonIniciarMaz = String.format("{\"usuarioId\":%s}", idUsuario);
                HttpRequest reqMazIni = HttpRequest.newBuilder()
                        .uri(new URI(MAZMORRA_URL + "/iniciar"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonIniciarMaz))
                        .build();

                HttpResponse<String> resMazIni = client.send(reqMazIni, HttpResponse.BodyHandlers.ofString());
                String mazmorraId = extractString(resMazIni.body(), "mazmorraId");
                int salaActual = extractInt(resMazIni.body(), "salaActual");
                int totalSalas = extractInt(resMazIni.body(), "totalSalas");
                if (totalSalas == 0) totalSalas = 5;
                List<SalaInfo> salas = parsearSalas(resMazIni.body());

                for (SalaInfo s : salas) {
                    String tipoStr = "JEFE".equals(s.tipo) ? " [JEFE]" : "";
                    System.out.println("  Sala " + s.numeroSala + ": " + s.nombreEnemigo + tipoStr);
                }

                // ========== 5. BUCLE DE SALAS ==========
                boolean vivo = true;
                salasCompletadasTotal = 0;
                for (int i = salaActual; i < totalSalas && vivo; i++) {
                    SalaInfo sala = salas.get(i);
                    int numeroSala = i + 1;

                    System.out.println("\n==========================================");
                    System.out.println("  SALA " + numeroSala + "/" + totalSalas);
                    System.out.println("  " + sala.nombreEnemigo + " [" + sala.tipo + "]");
                    System.out.println("==========================================");

                    HttpRequest reqEntrar = HttpRequest.newBuilder()
                            .uri(new URI(MAZMORRA_URL + "/" + mazmorraId + "/sala/" + numeroSala + "/entrar"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("{}"))
                            .build();

                    HttpResponse<String> resEntrar = client.send(reqEntrar, HttpResponse.BodyHandlers.ofString());
                    String batallaId = extractNestedId(resEntrar.body(), "batalla", "batallaId");

                    if (batallaId.isEmpty()) {
                        System.out.println("❌ No se pudo iniciar la batalla.");
                        System.out.println("   HTTP " + resEntrar.statusCode() + ": " + resEntrar.body());
                        abandonarMazmorra(mazmorraId);
                        vivo = false;
                        break;
                    }

                    HttpRequest reqBatalla = HttpRequest.newBuilder()
                            .uri(new URI(COMBATE_URL + "/batalla/" + batallaId))
                            .GET().build();
                    HttpResponse<String> resBatalla = client.send(reqBatalla, HttpResponse.BodyHandlers.ofString());
                    Map<String, Object> estadoBatalla = parsearMapaSimple(resBatalla.body());

                    System.out.println("⚔️  IA del enemigo: " + estadoBatalla.getOrDefault("iaTipoEnemigo", "BASICO"));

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
                        for (int j = 0; j < cartasRestantes.size(); j++) {
                            String cartaId = cartasRestantes.get(j);
                            String nombreCarta = "Carta #" + j;
                            int danioCarta = 0;
                            for (CartaInfo c : mazo) {
                                if (c.id.equals(cartaId)) {
                                    nombreCarta = c.nombre;
                                    danioCarta = c.danio;
                                    break;
                                }
                            }
                            System.out.println("  " + (j + 1) + ". " + nombreCarta + " | Daño: " + danioCarta);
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

                    System.out.println("\n══════════════════════════════════");
                    if ("GANADA".equals(estadoBatalla.get("estado"))) {
                        System.out.println("🏆 ¡Sala " + numeroSala + " completada!");

                        Object expGanada = estadoBatalla.get("experienciaGanada");
                        if (expGanada != null) {
                            System.out.println("   +" + expGanada + " exp");
                        }
                        Object oroGanado = estadoBatalla.get("oroGanado");
                        if (oroGanado != null) {
                            System.out.println("   +" + oroGanado + " oro");
                        }

                        System.out.println("\n🎁 RECOMPENSAS");
                        HttpRequest reqRecompensas = HttpRequest.newBuilder()
                                .uri(new URI(COMBATE_URL + "/recompensas/" + batallaId))
                                .GET().build();

                        HttpResponse<String> resRecompensas = client.send(reqRecompensas, HttpResponse.BodyHandlers.ofString());

                        if (resRecompensas.statusCode() == 200) {
                            List<CartaInfo> recompensas = parsearCartasRecompensa(resRecompensas.body());

                            if (!recompensas.isEmpty()) {
                                System.out.println("   Elige UNA carta para agregar a tu mazo:");
                                for (int j = 0; j < recompensas.size(); j++) {
                                    CartaInfo c = recompensas.get(j);
                                    String rareza = c.rareza != null ? " [" + c.rareza + "]" : "";
                                    System.out.println("   " + (j + 1) + ". " + c.nombre + rareza + " | Daño: " + c.danio);
                                }
                                System.out.print("   > Opción (1-" + recompensas.size() + "): ");
                                int idxRec = -1;
                                while (idxRec < 0 || idxRec >= recompensas.size()) {
                                    try {
                                        idxRec = Integer.parseInt(scanner.nextLine()) - 1;
                                    } catch (NumberFormatException e) {
                                        System.out.print("   ❌ Inválido. Elige 1-" + recompensas.size() + ": ");
                                        continue;
                                    }
                                    if (idxRec < 0 || idxRec >= recompensas.size()) {
                                        System.out.print("   ❌ Fuera de rango. Elige 1-" + recompensas.size() + ": ");
                                    }
                                }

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

                        HttpRequest reqCompletar = HttpRequest.newBuilder()
                                .uri(new URI(MAZMORRA_URL + "/" + mazmorraId + "/sala/" + numeroSala + "/completar"))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                                .build();
                        HttpResponse<String> resCompletar = client.send(reqCompletar, HttpResponse.BodyHandlers.ofString());
                        if (resCompletar.statusCode() != 200) {
                            System.out.println("⚠️  Error al completar sala: HTTP " + resCompletar.statusCode() + " " + resCompletar.body());
                        }
                        salasCompletadasTotal++;

                        mazo = cargarMazo(idUsuario);
                        HttpRequest reqPerfilActual = HttpRequest.newBuilder()
                                .uri(new URI(PERFIL_URL + "/" + idUsuario))
                                .GET().build();
                        HttpResponse<String> resPerfilActual = client.send(reqPerfilActual, HttpResponse.BodyHandlers.ofString());
                        if (resPerfilActual.statusCode() == 200) {
                            nivel = extractInt(resPerfilActual.body(), "nivel");
                            experiencia = extractInt(resPerfilActual.body(), "experiencia");
                            oro = extractInt(resPerfilActual.body(), "oro");
                        }
                        mostrarEstado(nombreJugador, nivel, experiencia, oro);
                        System.out.println("🃏 Cartas en tu mazo: " + mazo.size());

                        String irTienda;
                        do {
                            System.out.print("🛒 ¿Visitar la tienda? (s/n): ");
                            irTienda = scanner.nextLine();
                        } while (!"s".equalsIgnoreCase(irTienda)
                                 && !"si".equalsIgnoreCase(irTienda)
                                 && !"n".equalsIgnoreCase(irTienda)
                                 && !"no".equalsIgnoreCase(irTienda));

                        if ("s".equalsIgnoreCase(irTienda) || "si".equalsIgnoreCase(irTienda)) {
                            visitarTienda(idUsuario);
                            mazo = cargarMazo(idUsuario);
                            HttpRequest reqPerfilTienda = HttpRequest.newBuilder()
                                    .uri(new URI(PERFIL_URL + "/" + idUsuario))
                                    .GET().build();
                            HttpResponse<String> resPerfilTienda = client.send(reqPerfilTienda, HttpResponse.BodyHandlers.ofString());
                            if (resPerfilTienda.statusCode() == 200) {
                                nivel = extractInt(resPerfilTienda.body(), "nivel");
                                experiencia = extractInt(resPerfilTienda.body(), "experiencia");
                                oro = extractInt(resPerfilTienda.body(), "oro");
                            }
                            mostrarEstado(nombreJugador, nivel, experiencia, oro);
                            System.out.println("🃏 Cartas en tu mazo: " + mazo.size());
                        }

                    } else if ("PERDIDA".equals(estadoBatalla.get("estado"))) {
                        System.out.println("💀 ¡Has muerto en la sala " + numeroSala + "!");
                        abandonarMazmorra(mazmorraId);
                        vivo = false;
                        salir = true;
                    } else {
                        System.out.println("🏳️  Batalla finalizada.");
                        abandonarMazmorra(mazmorraId);
                        vivo = false;
                    }
                }

                if (vivo) {
                    System.out.println("\n══════════════════════════════════");
                    System.out.println("   🏆 ¡MAZMORRA COMPLETADA! 🏆");
                    System.out.println("══════════════════════════════════");
                    salir = true;
                    resultadoFinal = "GANADA";
                } else if (!salir) {
                    System.out.println("\n🔄 Generando nueva mazmorra...");
                }
            }

            if (intentos >= 10) {
                System.out.println("❌ Demasiados intentos. Reconstruye los servicios con:");
                System.out.println("   docker compose build mazmorra-service && docker compose up -d");
            }

            // Registrar en historial
            registrarHistorial(idUsuario, resultadoFinal, salasCompletadasTotal, nivel, mazo.size());

            // Verificar logros
            boolean tieneLegendaria = false;
            for (CartaInfo c : mazo) {
                if ("LEGENDARIA".equalsIgnoreCase(c.rareza)) {
                    tieneLegendaria = true;
                    break;
                }
            }
            verificarLogros(idUsuario, nivel, mazo.size(), tieneLegendaria);

            // Perfil final
            HttpRequest reqPerfilFinal = HttpRequest.newBuilder()
                    .uri(new URI(PERFIL_URL + "/" + idUsuario))
                    .GET().build();
            HttpResponse<String> resPerfilFinal = client.send(reqPerfilFinal, HttpResponse.BodyHandlers.ofString());
            if (resPerfilFinal.statusCode() == 200) {
                int nivelFinal = extractInt(resPerfilFinal.body(), "nivel");
                int expFinal = extractInt(resPerfilFinal.body(), "experiencia");
                int oroFinal = extractInt(resPerfilFinal.body(), "oro");
                System.out.println("\n👤 " + nombreJugador + " | Nivel " + nivelFinal + " | Exp " + expFinal + " | Oro " + oroFinal);
            }
            System.out.println("👋 Fin de la partida.");

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }

        scanner.close();
    }

    static void mostrarEstado(String nombre, int nivel, int exp, int oro) {
        int hp = 80 + (nivel * 20);
        System.out.println("\n👤 " + nombre + " | Nivel " + nivel + " | Exp " + exp + " | 💰 " + oro + " oro | ❤️ " + hp + " HP");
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

    static void abandonarMazmorra(String mazmorraId) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(new URI(MAZMORRA_URL + "/" + mazmorraId + "/abandonar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{}"))
                    .build();
            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                System.out.println("   ⚠️  Abandonar HTTP " + res.statusCode());
            }
        } catch (Exception e) {
            System.out.println("   ⚠️  No se pudo abandonar la mazmorra: " + e.getMessage());
        }
    }

    static void visitarTienda(String idUsuario) {
        try {
            HttpRequest reqCartas = HttpRequest.newBuilder()
                    .uri(new URI(TIENDA_URL + "/cartas"))
                    .GET().build();
            HttpResponse<String> resCartas = client.send(reqCartas, HttpResponse.BodyHandlers.ofString());

            if (resCartas.statusCode() != 200) {
                System.out.println("⚠️  Tienda no disponible.");
                return;
            }

            List<CartaInfo> catalogo = parsearCartasMazo(resCartas.body());
            if (catalogo.isEmpty()) {
                System.out.println("⚠️  Catálogo vacío.");
                return;
            }

            while (true) {
                System.out.println("\n🛒 === TIENDA ===");
                System.out.println("   (0 para salir)");
                for (int i = 0; i < catalogo.size(); i++) {
                    CartaInfo c = catalogo.get(i);
                    String rareza = c.rareza != null ? " [" + c.rareza + "]" : "";
                    System.out.println("   " + (i + 1) + ". " + c.nombre + rareza + " | Daño: " + c.danio + " | 💰 " + c.precio + " oro");
                }
                System.out.print("> Comprar carta (1-" + catalogo.size() + ", 0 salir): ");
                int idx;
                try {
                    idx = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    continue;
                }
                if (idx == 0) break;
                if (idx < 1 || idx > catalogo.size()) {
                    System.out.println("   Opción inválida.");
                    continue;
                }
                idx--;

                String cartaId = catalogo.get(idx).id;
                String jsonComprar = String.format("{\"usuarioId\":%s, \"cartaId\":\"%s\"}", idUsuario, cartaId);
                HttpRequest reqComprar = HttpRequest.newBuilder()
                        .uri(new URI(TIENDA_URL + "/comprar"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonComprar))
                        .build();

                HttpResponse<String> resComprar = client.send(reqComprar, HttpResponse.BodyHandlers.ofString());
                if (resComprar.statusCode() == 200) {
                    System.out.println("   ✅ " + catalogo.get(idx).nombre + " comprada!");
                } else {
                    System.out.println("   ❌ " + resComprar.body());
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️  Error en tienda: " + e.getMessage());
        }
    }

    static void registrarHistorial(String idUsuario, String resultado,
                                    int salasCompletadas, int nivel, int cartasEnMazo) {
        try {
            String json = String.format(
                    "{\"usuarioId\":%s, \"resultado\":\"%s\", \"salasCompletadas\":%d, \"nivelFinal\":%d, \"cartasEnMazo\":%d}",
                    idUsuario, resultado, salasCompletadas, nivel, cartasEnMazo);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(new URI(HISTORIAL_URL + "/registrar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) {
                System.out.println("📊 Partida registrada en el historial.");
            }
        } catch (Exception ignored) {
        }
    }

    static void verificarLogros(String idUsuario, int nivel, int cartasEnMazo, boolean tieneLegendaria) {
        try {
            String json = String.format(
                    "{\"usuarioId\":%s, \"nivel\":%d, \"cartasEnMazo\":%d, \"tieneLegendaria\":%b}",
                    idUsuario, nivel, cartasEnMazo, tieneLegendaria);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(new URI(LOGROS_URL + "/verificar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());

            if (res.statusCode() != 200) return;

            List<String> nuevos = extraerListaStrings(res.body(), "nuevosLogros");
            List<String> todos = extraerListaStrings(res.body(), "todosDesbloqueados");

            if (!nuevos.isEmpty()) {
                System.out.println("\n🏅 === LOGROS DESBLOQUEADOS ===");
            }

            for (String nombre : nuevos) {
                System.out.println("   ✨ " + nombre);
            }

            if (!todos.isEmpty()) {
                System.out.print("\n   Logros totales: ");
                for (int i = 0; i < todos.size(); i++) {
                    System.out.print(todos.get(i));
                    if (i < todos.size() - 1) System.out.print(", ");
                }
                System.out.println();
            }
        } catch (Exception ignored) {
        }
    }

    static List<String> extraerListaStrings(String json, String key) {
        List<String> lista = new ArrayList<>();
        String search = "\"" + key + "\":[";
        int start = json.indexOf(search);
        if (start == -1) return lista;
        start += search.length();
        int end = json.indexOf("]", start);
        if (end == -1) return lista;
        String sub = json.substring(start, end);
        String[] partes = sub.split(",");
        for (String p : partes) {
            p = p.trim().replaceAll("\"", "");
            if (!p.isEmpty()) lista.add(p);
        }
        return lista;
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
            c.precio = extractInt(obj, "precio");
            if (c.precio == 0) c.precio = extractInt(obj, "coste");
            lista.add(c);
        }
        return lista;
    }

    static List<CartaInfo> parsearCartasRecompensa(String json) {
        return parsearCartasMazo(json);
    }

    static List<SalaInfo> parsearSalas(String json) {
        List<SalaInfo> lista = new ArrayList<>();
        String search = "\"salas\":[";
        int start = json.indexOf(search);
        if (start == -1) return lista;
        start += search.length();

        int depth = 0;
        int end = -1;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') depth--;
            else if (c == ']' && depth == 0) { end = i; break; }
        }
        if (end == -1) return lista;

        String sub = json.substring(start, end);
        if (sub.isEmpty()) return lista;

        String[] partes = sub.split("\\},\\{");
        for (String obj : partes) {
            if (!obj.startsWith("{")) obj = "{" + obj;
            if (!obj.endsWith("}")) obj = obj + "}";

            SalaInfo s = new SalaInfo();
            s.numeroSala = extractInt(obj, "numeroSala");
            s.enemigoId = extractString(obj, "enemigoId");
            s.nombreEnemigo = extractString(obj, "nombreEnemigo");
            s.tipo = extractString(obj, "tipo");
            s.estadoSala = extractString(obj, "estadoSala");
            s.batallaId = extractString(obj, "batallaId");
            lista.add(s);
        }
        return lista;
    }

    static String extractNestedId(String json, String outerKey, String innerKey) {
        String marker = "\"" + outerKey + "\":{";
        int start = json.indexOf(marker);
        if (start == -1) return "";
        return extractString(json.substring(start), innerKey);
    }

    static String extractLastString(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.lastIndexOf(search);
        if (start == -1) return "";
        start += search.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return "";
        return json.substring(start, end);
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

        Object oroG = 0;
        if (json.contains("\"oroGanado\"")) {
            oroG = extractInt(json, "oroGanado");
        }
        mapa.put("oroGanado", oroG);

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
        int idxAccionJ = json.lastIndexOf("\"accionJugador\":\"");
        if (idxAccionJ != -1) {
            Map<String, Object> t = new java.util.HashMap<>();
            t.put("accionJugador", extractLastString(json, "accionJugador"));
            t.put("accionEnemigo", extractLastString(json, "accionEnemigo"));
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
        int precio;
    }

    static class SalaInfo {
        int numeroSala;
        String enemigoId;
        String nombreEnemigo;
        String tipo;
        String estadoSala;
        String batallaId;
    }
}
