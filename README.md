# ms-saludo

API REST con Spring Boot 4 y Java 21 que expone un saludo y el CRUD de empleados, productos y carros sobre MySQL 8. Se empaqueta en Docker y se despliega en una instancia EC2 con GitHub Actions.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/hello?nombre=Ana` | Saludo de prueba |
| GET | `/api/empleados` | Lista los empleados |
| GET | `/api/empleados/{id}` | Busca un empleado |
| POST | `/api/empleados` | Crea un empleado |
| PUT | `/api/empleados/{id}` | Actualiza un empleado |
| DELETE | `/api/empleados/{id}` | Elimina un empleado |
| GET | `/api/productos` | Lista los productos |
| GET | `/api/productos/{id}` | Busca un producto |
| POST | `/api/productos` | Crea un producto |
| PUT | `/api/productos/{id}` | Actualiza un producto |
| DELETE | `/api/productos/{id}` | Elimina un producto |
| GET | `/api/carros` | Lista los carros |
| GET | `/api/carros/{id}` | Busca un carro |
| POST | `/api/carros` | Crea un carro |
| PUT | `/api/carros/{id}` | Actualiza un carro |
| DELETE | `/api/carros/{id}` | Elimina un carro |

Respuestas de error: `400` si los datos no pasan la validación, `404` si el id no existe y `409` si se viola una restricción de la base (por ejemplo, un email de empleado repetido).

Cuerpo para crear o actualizar un empleado:

```json
{
  "nombre": "Luis",
  "apellido": "Torres",
  "cargo": "Tester",
  "salario": 3000000,
  "fechaIngreso": "2026-12-01",
  "email": "luis.torres@empresa.com"
}
```

Cuerpo para crear o actualizar un producto:

```json
{
  "nombre": "Impresora",
  "categoria": "Oficina",
  "precio": 480000,
  "stock": 12
}
```

### Swagger

- Interfaz: `http://<host>:8081/swagger-ui.html`
- Definición OpenAPI: `http://<host>:8081/v3/api-docs`

## Estructura en capas

```
src/main/java/com/saludo/mssaludo
├── controller   Endpoints REST
├── service      Lógica de negocio y transacciones
├── repository   Acceso a datos (Spring Data JPA)
├── model        Entidades JPA (Empleado, Producto)
├── dto          Datos de entrada con validaciones
└── exception    Excepciones y manejo global de errores
```

## Base de datos

La app usa la base `datos_prueba` de MySQL 8 con las tablas `empleado`, `producto` y `carro`. El script de `carro` con datos de prueba está en `db/carro.sql`. Las tablas deben existir: Hibernate está en `ddl-auto=none` y no crea ni modifica el esquema.

```sql
CREATE TABLE empleado (
  id int NOT NULL AUTO_INCREMENT,
  nombre varchar(50) NOT NULL,
  apellido varchar(50) NOT NULL,
  cargo varchar(50) NOT NULL,
  salario decimal(12,2) NOT NULL,
  fecha_ingreso date NOT NULL,
  email varchar(100) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY email (email)
);

CREATE TABLE producto (
  id int NOT NULL AUTO_INCREMENT,
  nombre varchar(100) NOT NULL,
  categoria varchar(50) NOT NULL,
  precio decimal(12,2) NOT NULL,
  stock int NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);
```

## Configuración

La conexión se define con variables de entorno, leídas en `src/main/resources/application.properties`:

| Variable | Obligatoria | Descripción |
|---|---|---|
| `DB_PASSWORD` | Sí | Contraseña de MySQL. No se guarda en el repositorio. |
| `DB_URL` | No | URL JDBC. Si falta, se usa la que figura por defecto en `application.properties`. |
| `DB_USER` | No | Usuario de MySQL. Por defecto `root`. |

## Ejecutar en local

Requisitos: Java 21 y acceso al servidor MySQL.

PowerShell:

```powershell
$env:DB_PASSWORD = "<contraseña>"
.\mvnw spring-boot:run
```

Bash:

```bash
DB_PASSWORD=<contraseña> ./mvnw spring-boot:run
```

La app queda en `http://localhost:8081`.

Los tests no necesitan MySQL, porque usan una base H2 en memoria:

```bash
./mvnw test
```

## Ejecutar con Docker

```bash
docker build -t ms-saludo .
docker run -d --name ms-saludo -p 8081:8081 -e DB_PASSWORD=<contraseña> ms-saludo
```

## Despliegue en EC2 con GitHub Actions

El workflow `.github/workflows/deploy-ec2.yml` se ejecuta en cada push a `main` y también a mano desde la pestaña Actions (**Run workflow**). En los pull request hacia `main` solo corre los tests, sin desplegar. Hace lo siguiente:

1. Corre los tests.
2. Construye la imagen y la sube a GitHub Container Registry (`ghcr.io/<usuario>/<repo>`).
3. Entra por SSH a la EC2, verificando la identidad del servidor con `EC2_HOST_KEY`.
4. Detiene el contenedor actual sin borrarlo y arranca el nuevo en la red Docker `red-saludo`.
5. Espera a que `/api/hello` responda. Si responde, elimina el contenedor anterior; si no, muestra los logs del nuevo, lo elimina y vuelve a arrancar el anterior.

En la EC2 la app se conecta a MySQL por el nombre del contenedor (`jdbc:mysql://mysql8:3306/datos_prueba`), sin depender de la IP pública.

Las actions de terceros están fijadas por el hash de su commit, con la versión en un comentario, para que un cambio en ellas no afecte al pipeline sin revisarlo.

### Secrets del repositorio

En Settings → Secrets and variables → Actions:

| Secret | Valor |
|---|---|
| `EC2_HOST` | IP pública o DNS de la instancia |
| `EC2_USER` | Usuario SSH (`ec2-user` en Amazon Linux, `ubuntu` en Ubuntu) |
| `EC2_SSH_KEY` | Contenido completo de la clave privada `.pem` |
| `EC2_HOST_KEY` | Clave pública SSH del servidor: la salida de `cat /etc/ssh/ssh_host_ed25519_key.pub` en la EC2 |
| `APP_ENV` | Variables de entorno de la app, una por línea (ver abajo) |

Valor de `APP_ENV` para este proyecto:

```
DB_PASSWORD=<contraseña>
DB_URL=jdbc:mysql://mysql8:3306/datos_prueba
```

Si la instancia no tiene IP elástica, su IP pública cambia al detenerla e iniciarla, y hay que actualizar `EC2_HOST`. Si se crea una instancia nueva, también cambia su clave de servidor y hay que actualizar `EC2_HOST_KEY`.

### Preparar la instancia (una sola vez)

Instalar Docker (Amazon Linux 2023):

```bash
sudo dnf install -y docker
sudo systemctl enable --now docker
```

Crear la red y arrancar MySQL en ella:

```bash
sudo docker network create red-saludo
sudo docker run -d --name mysql8 --network red-saludo \
  -e MYSQL_ROOT_PASSWORD=<contraseña> -e MYSQL_DATABASE=datos_prueba \
  -p 3306:3306 -v mysql_data:/var/lib/mysql \
  --restart unless-stopped mysql:8.4
```

Después, crear las tablas con el SQL de la sección [Base de datos](#base-de-datos).

En el Security Group, abrir los puertos de entrada 22 (SSH) y 8081 (API). El 3306 solo hace falta para conectarse a MySQL desde fuera de la instancia.

### Comandos útiles en la EC2

```bash
sudo docker ps                         # contenedores en ejecución
sudo docker logs --tail 50 ms-saludo   # últimos logs de la app
sudo docker network inspect red-saludo # contenedores conectados a la red
```
