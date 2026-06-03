# 🛡️ Microservicio de Autenticación

Este microservicio es el encargado de gestionar a los jugadores y validar sus credenciales de inicio de sesión. Forma parte de un sistema distribuido y se conecta a una base de datos MySQL para la persistencia de datos.

---

## ⚙️ Tecnologías Utilizadas

* **Lenguaje:** Java
* **Framework:** Spring Boot
* **Base de Datos:** MySQL
* **ORM:** Spring Data JPA (Hibernate)

---

## 🏗️ Arquitectura y Patrón de Diseño

El proyecto está estructurado utilizando un patrón de diseño por capas para separar responsabilidades y mantener el código limpio y escalable:

* **Model (`Usuario.java`):** Entidad que representa la tabla en la base de datos.
* **Repository (`UsuarioRepository.java`):** Interfaz que maneja la comunicación directa con MySQL (Consultas, Guardado, Eliminación).
* **Service (`UsuarioService.java`):** Corazón del microservicio. Contiene toda la lógica de negocio, validaciones manuales (nombre no vacío, longitud de contraseña) y decide qué respuesta HTTP enviar.
* **Controller (`AuthController.java`):** Capa externa que expone las rutas web y delega el trabajo al Servicio.

---Documentar donde está el CRUD

## 🔌 Especificación de la API (Endpoints)

Todas las rutas parten desde la base: `http://localhost:8080/login`

| Método HTTP | Endpoint | Descripción | Body (JSON) requerido |
|---|---|---|---|
| **POST** | `/` | Valida las credenciales para iniciar sesión. | `nombre`, `contrasena` |
| **GET** | `/` | Retorna la lista de todos los usuarios registrados. | Ninguno |
| **GET** | `/{id}` | Busca y retorna los datos de un usuario específico. | Ninguno |
| **POST** | `/` | Crea un usuario nuevo validando sus datos. | `nombre`, `contrasena` |
| **PUT** | `/{id}` | Actualiza el nombre y contraseña de un usuario. | `nombre`, `contrasena` |
| **DELETE**| `/{id}` | Elimina a un usuario de la base de datos. | Ninguno |

### 📝 Ejemplo de Body (JSON) para POST y PUT:
```json
{
  "nombre": "Admin",
  "contrasena": "12345"
}