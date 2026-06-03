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
        System.out.print("> Ingresa tu ID de jugador: ");
        String userId = scanner.nextLine();

        try {
            // Hacemos la petición GET al microservicio de Perfil (Puerto 8081)
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8081/perfil/" + userId))
                    .GET()
                    .build();

            // Enviamos la petición y guardamos la respuesta
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("\nCargando datos del servidor...\n");

            if (response.statusCode() == 200) {
                System.out.println("¡Perfil encontrado!");
                // Aquí en el futuro transformaremos este JSON a objetos de Java
                System.out.println("Datos crudos: " + response.body()); 
                
                System.out.println("\n[ Presiona ENTER para entrar a la mazmorra ]");
            } else {
                System.out.println("Error al cargar perfil: " + response.body());
            }

        } catch (Exception e) {
            System.out.println("Los servidores de Slay CMD están caídos.");
        }
        
        scanner.close();
    }
}