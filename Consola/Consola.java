import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Consola {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HttpClient client = HttpClient.newHttpClient();

        System.out.println("==================================");
        System.out.println("           SLAY . CMD             ");
        System.out.println("==================================");
        
        // 1. Pedir credenciales
        System.out.print("> Usuario: ");
        String usuario = scanner.nextLine();
        System.out.print("> Contraseña: ");
        String contrasena = scanner.nextLine();

        try {
            // 2. Armar el JSON de login a mano
            String jsonLogin = String.format("{\"nombre\":\"%s\", \"contrasena\":\"%s\"}", usuario, contrasena);

            // 3. Petición POST al Login (MS-Auth)
            HttpRequest requestLogin = HttpRequest.newBuilder()
                // ¡Asegúrate de que esta ruta apunte al método de LOGIN, no al de crear!
                .uri(new URI("http://localhost:8080/login/entrar")) 
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonLogin))
                .build();

            HttpResponse<String> responseLogin = client.send(requestLogin, HttpResponse.BodyHandlers.ofString());

            if (responseLogin.statusCode() == 200) {
                System.out.println("\n✅ Login exitoso.");
                String body = responseLogin.body();
                
                // 1. Imprimimos el JSON tal cual llega para ver qué nos mandó el servidor
                System.out.println("DEBUG - JSON recibido: " + body);
                
                // 2. Limpiamos todos los espacios en blanco del JSON para que el split no falle
                String jsonLimpio = body.replace(" ", "");
                
                // 1. Agregamos .trim() al final para matar cualquier espacio fantasma
                String idString = jsonLimpio.split("\"idUsuario\":")[1].split(",")[0].replace("}", "").trim();

                // 2. Imprimimos la URL final para confirmar que se armó bien
                System.out.println("DEBUG - URL Perfil: http://localhost:8081/perfil/" + idString);

                HttpRequest requestPerfil = HttpRequest.newBuilder()
                        .uri(new URI("http://localhost:8081/perfil/" + idString))
                        .GET()
                        .build();

                HttpResponse<String> responsePerfil = client.send(requestPerfil, HttpResponse.BodyHandlers.ofString());

                if (responsePerfil.statusCode() == 200) {
                    System.out.println("📊 Datos cargados: " + responsePerfil.body());
                    System.out.println("\n[ Presiona ENTER para entrar a la mazmorra ]");
                    scanner.nextLine();
                } else {
                    System.out.println("❌ Perfil no encontrado para este usuario.");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Error de conexión: " + e.getMessage());
        }
        
        scanner.close();
    }
}