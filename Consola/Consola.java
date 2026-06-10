import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Consola {

    private static final HttpClient client = HttpClient.newHttpClient();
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
                    .uri(new URI("http://localhost:8080/login/entrar"))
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
                    .uri(new URI("http://localhost:8081/perfil/" + idUsuario))
                    .GET().build();

            HttpResponse<String> responsePerfil = client.send(requestPerfil, HttpResponse.BodyHandlers.ofString());

            int nivel = 1;
            int experiencia = 0;
            if (responsePerfil.statusCode() == 200) {
                nivel = extractInt(responsePerfil.body(), "nivel");
                experiencia = extractInt(responsePerfil.body(), "experiencia");
            }

            int playerHp = 80 + (nivel * 20);
            int playerMaxHp = playerHp;

            System.out.println("👤 " + nombreJugador + " | Nivel " + nivel + " | Exp " + experiencia);
            System.out.println("❤️  Vida: " + playerHp);

            // ========== 3. CATÁLOGO: ENEMIGOS ==========
            HttpRequest reqEnemigos = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8082/catalogo/enemigos"))
                    .GET().build();

            HttpResponse<String> resEnemigos = client.send(reqEnemigos, HttpResponse.BodyHandlers.ofString());
            List<Enemigo> enemigos = parsearEnemigos(resEnemigos.body());

            if (enemigos.isEmpty()) {
                System.out.println("\n⚠️  No hay enemigos en el catálogo. Pide a un admin que los cargue.");
                return;
            }

            // ========== 4. CATÁLOGO: CARTAS ==========
            HttpRequest reqCartas = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8082/catalogo/cartas"))
                    .GET().build();

            HttpResponse<String> resCartas = client.send(reqCartas, HttpResponse.BodyHandlers.ofString());
            List<Carta> cartas = parsearCartas(resCartas.body());

            if (cartas.isEmpty()) {
                System.out.println("\n⚠️  No hay cartas en el catálogo. Pide a un admin que las cargue.");
                return;
            }

            // ========== 5. ELEGIR ENEMIGO ==========
            System.out.println("\n=== ELIGE TU RIVAL ===");
            for (int i = 0; i < enemigos.size(); i++) {
                Enemigo e = enemigos.get(i);
                System.out.println((i + 1) + ". " + e.nombre + " (" + e.vida + " HP, " + e.ataque + " ATK)");
            }
            System.out.print("> Opción: ");
            int idxEnemigo = Integer.parseInt(scanner.nextLine()) - 1;

            if (idxEnemigo < 0 || idxEnemigo >= enemigos.size()) {
                System.out.println("Opción inválida.");
                return;
            }

            Enemigo enemigo = enemigos.get(idxEnemigo);
            int enemigoHp = enemigo.vida;

            // ========== 6. COMBATE ==========
            System.out.println("\n⚔️  ¡" + enemigo.nombre + " aparece!");
            System.out.println("[ Presiona ENTER para luchar ]");
            scanner.nextLine();

            while (playerHp > 0 && enemigoHp > 0) {
                System.out.println("\n══════════════════════════════════");
                System.out.println("❤️  " + nombreJugador + ": " + barraVida(playerHp, playerMaxHp));
                System.out.println("💀 " + enemigo.nombre + ": " + barraVida(enemigoHp, enemigo.vida));

                System.out.println("\n🃏 Tus cartas:");
                for (int i = 0; i < cartas.size(); i++) {
                    Carta c = cartas.get(i);
                    System.out.println("  " + (i + 1) + ". " + c.nombre + " | Daño: " + c.coste);
                }
                System.out.print("> Elige carta (1-" + cartas.size() + "): ");
                int idxCarta = Integer.parseInt(scanner.nextLine()) - 1;

                if (idxCarta < 0 || idxCarta >= cartas.size()) {
                    System.out.println("❌ Carta inválida. Pierdes el turno.");
                } else {
                    Carta elegida = cartas.get(idxCarta);
                    int dano = elegida.coste;
                    enemigoHp -= dano;
                    System.out.println("🗡️  " + elegida.nombre + " → infliges " + dano + " de daño!");
                }

                if (enemigoHp <= 0) break;

                // Turno del enemigo
                System.out.println("💥 " + enemigo.nombre + " te ataca con " + enemigo.ataque + " de daño!");
                playerHp -= enemigo.ataque;
            }

            // ========== 7. RESULTADO ==========
            System.out.println("\n══════════════════════════════════");
            if (playerHp <= 0) {
                System.out.println("💀 ¡Has muerto! Fin de la partida.");
            } else {
                int expGanada = enemigo.vida / 2;
                experiencia += expGanada;
                System.out.println("🏆 ¡Victoria! +" + expGanada + " exp");
                System.out.println("👤 " + nombreJugador + " | Nivel " + nivel + " | Exp " + experiencia);

                // Actualizar perfil
                String jsonPerfil = String.format("{\"nivel\":%d, \"experiencia\":%d}", nivel, experiencia);
                HttpRequest updatePerfil = HttpRequest.newBuilder()
                        .uri(new URI("http://localhost:8081/perfil/" + idUsuario))
                        .header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(jsonPerfil))
                        .build();

                HttpResponse<String> respUpdate = client.send(updatePerfil, HttpResponse.BodyHandlers.ofString());
                if (respUpdate.statusCode() == 200) {
                    System.out.println("💾 Experiencia guardada.");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }

        scanner.close();
    }

    // ==================== PARSING ====================

    static String extractString(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1) return "";
        start += search.length();
        int end = json.indexOf("\"", start);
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
        return Integer.parseInt(json.substring(start, end));
    }

    static List<Enemigo> parsearEnemigos(String json) {
        List<Enemigo> lista = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("[")) return lista;

        json = json.substring(1, json.length() - 1); // quitar [ ]
        if (json.isEmpty()) return lista;

        String[] partes = json.split("\\},\\{");
        for (int i = 0; i < partes.length; i++) {
            String obj = partes[i];
            if (!obj.startsWith("{")) obj = "{" + obj;
            if (!obj.endsWith("}")) obj = obj + "}";

            Enemigo e = new Enemigo();
            e.nombre = extractString(obj, "nombre");
            e.vida = extractInt(obj, "vida");
            e.ataque = extractInt(obj, "ataque");
            lista.add(e);
        }
        return lista;
    }

    static List<Carta> parsearCartas(String json) {
        List<Carta> lista = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("[")) return lista;

        json = json.substring(1, json.length() - 1);
        if (json.isEmpty()) return lista;

        String[] partes = json.split("\\},\\{");
        for (int i = 0; i < partes.length; i++) {
            String obj = partes[i];
            if (!obj.startsWith("{")) obj = "{" + obj;
            if (!obj.endsWith("}")) obj = obj + "}";

            Carta c = new Carta();
            c.nombre = extractString(obj, "nombre");
            c.coste = extractInt(obj, "coste");
            lista.add(c);
        }
        return lista;
    }

    static String barraVida(int actual, int max) {
        int bloques = 20;
        int llenos = (int) (((double) actual / max) * bloques);
        if (llenos < 0) llenos = 0;
        StringBuilder barra = new StringBuilder("[");
        for (int i = 0; i < bloques; i++) {
            barra.append(i < llenos ? "█" : "░");
        }
        barra.append("] ").append(actual).append("/").append(max);
        return barra.toString();
    }

    // ==================== CLASES INTERNAS ====================

    static class Enemigo {
        String nombre;
        int vida;
        int ataque;
    }

    static class Carta {
        String nombre;
        int coste;
    }
}
