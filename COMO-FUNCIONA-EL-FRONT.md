# CineFlow: front con Thymeleaf + HTMX unido al backend

El proyecto ahora tiene **las dos cosas**:

- La **API REST** que ya tenían (`/api/...`, devuelve JSON, se ve en Swagger).
- Las **páginas web** con Thymeleaf + HTMX (`/`, `/cartelera`, `/candy`...).

Las dos usan **los mismos services**, así que la lógica (validar butacas,
cobrar, descontar stock) está escrita una sola vez.

---

## 1. Cómo levantarlo

1. Prender MySQL (la base `cineflow`, igual que antes).
2. Correr `GestorcineApplication`.
3. Entrar a **http://localhost:8080/** (las páginas) o a
   **http://localhost:8080/swagger-ui.html** (la API, como siempre).

`spring.jpa.hibernate.ddl-auto=update` agrega solo las columnas nuevas
(`imagen` en `peliculas` y en `productos`). No hace falta tocar la base a mano.

---

## 2. Cómo quedaron las carpetas

```
src/main/java/com/proyecto/gestorcine/
├── controller/
│   ├── api/        ← @RestController: devuelven JSON (los que ya tenían, sin cambios)
│   │   ├── ApiExceptionHandler.java
│   │   ├── CarteleraController.java   (/api/cartelera)
│   │   ├── PeliculaController.java    (/api/peliculas)
│   │   ├── ProductoController.java    (/api/productos)
│   │   ├── SalaController.java        (/api/salas)
│   │   ├── UsuarioController.java     (/api/usuarios)
│   │   └── VentaController.java       (/api/ventas)
│   └── web/        ← @Controller: devuelven páginas Thymeleaf (NUEVOS)
│       ├── InicioWebController.java     (/)
│       ├── CarteleraWebController.java  (/cartelera, /cartelera/peliculas, /peliculas/{id})
│       ├── CandyWebController.java      (/candy, /carrito/...)
│       ├── CompraWebController.java     (/compra, /compra/resumen, /compra/pagar)
│       ├── CuentaWebController.java     (/cuenta, login, registro, salir, cancelar reserva)
│       ├── ContactoWebController.java   (/contacto)
│       ├── DatosComunesWeb.java         (@ControllerAdvice: datos del header en todas las páginas)
│       ├── CarritoWeb.java              (el carrito del candy, guardado en la sesión)
│       ├── LineaResumen.java            (una línea del resumen de compra)
│       └── SesionWeb.java               (nombres de lo que se guarda en la sesión)
├── service/ repository/ entity/ dto/   ← los mismos de siempre (con agregados chicos, ver punto 4)

src/main/resources/
├── templates/      ← páginas Thymeleaf
│   ├── index.html, cartelera.html, pelicula.html, candy.html,
│   ├── compra.html, cuenta.html, contacto.html, error.html
│   └── fragments/  ← partes reutilizables y respuestas de HTMX
└── static/         ← CSS, imágenes y htmx.min.js
```

**Por qué los nuevos se llaman `...WebController`:** Spring registra cada
controller con el nombre de su clase. Si hubiera dos `CarteleraController`
(uno en `api` y otro en `web`), Spring no arrancaría.

---

## 3. Diferencia entre `api/` y `web/`

| | `controller/api` | `controller/web` |
|---|---|---|
| Anotación | `@RestController` | `@Controller` |
| Devuelve | JSON | El nombre de una plantilla: `return "cartelera";` |
| Recibe | `@RequestBody` (JSON) | `@RequestParam` (datos de formulario) |
| Errores | `ApiExceptionHandler` → JSON | `DatosComunesWeb` → página `error.html` |
| Usa | Los services | **Los mismos** services |

`ApiExceptionHandler` ahora tiene `basePackages = "...controller.api"`. Antes
atrapaba los errores de **todos** los controllers, y habría respondido JSON
también a las páginas web.

---

## 4. Qué se agregó al backend (y por qué)

Nada de lo que ya funcionaba cambió de comportamiento. Solo se sumó esto:

| Archivo | Agregado | Para qué |
|---|---|---|
| `entity/Genero.java` | `getEtiqueta()` | Mostrar "Ciencia ficción" en vez de `CIENCIA_FICCION`. En la base y en el JSON se sigue guardando `CIENCIA_FICCION`. |
| `entity/Pelicula.java` | campo `imagen` | Nombre del archivo del afiche en `static/img/` |
| `entity/Producto.java` | campo `imagen` | Foto del producto en el candy |
| `repository/ReservaRepository.java` | `findByClienteUsuarioOrderByFechaCompraDesc` | "Mis compras" de cada cliente |
| `service/VentaService.java` | `PRECIO_ENTRADA` pasó a `public` + `reservasDeCliente()` | El resumen de compra muestra el mismo precio que cobra el service |
| `service/CarteleraService.java` | `proximasFunciones()`, `funcionesDePelicula()` | Inicio y detalle de película |
| `service/PeliculaService.java` | `buscar(texto, genero)` | Filtro de la cartelera |
| `application.properties` | `spring.thymeleaf.cache=false`, `spring.jpa.open-in-view=true` | Ver cambios de HTML sin reiniciar, y que las plantillas puedan leer relaciones LAZY |

### Cargar las imágenes

Las películas y los productos que ya tienen en la base van a tener `imagen`
vacío, y se ve un degradé de color en su lugar. Para ponerles foto, cargá el
nombre del archivo, por ejemplo con el archivo `imagenes.sql` (ajustá los
nombres a los de tu base) o con la API (`PUT /api/peliculas/{id}` con
`"imagen": "soul.jpeg"`).

---

## 5. Recorrido de cada página

| Página | Controller | Qué hace HTMX |
|---|---|---|
| `/` | `InicioWebController` | Nada: Thymeleaf arma todo |
| `/cartelera` | `CarteleraWebController` | Buscador (`keyup changed delay:500ms`) y géneros → `GET /cartelera/peliculas` devuelve solo la lista |
| `/peliculas/{id}` | `CarteleraWebController` | Nada |
| `/candy` | `CandyWebController` | `+` y `−` → `POST /carrito/{id}/sumar` devuelve la tarjeta + el contador del header (`hx-swap-oob`) + header `HX-Trigger` |
| `/compra?funcion=5` | `CompraWebController` | Al tildar butacas → `POST /compra/resumen` (total calculado en el servidor). Pagar → `POST /compra/pagar` usa `VentaService.save` |
| `/cuenta` | `CuentaWebController` | Cancelar reserva → `DELETE /cuenta/reservas/{id}` con `hx-confirm`; la tarjeta desaparece |
| `/contacto` | `ContactoWebController` | Enviar → `POST /contacto` devuelve el "gracias" sin recargar |

**Login y registro** son formularios comunes (sin HTMX). Usan
`UsuarioService.iniciarSesion` y `registrarCliente`, guardan el usuario en la
**sesión** y redirigen. Los administradores pueden iniciar sesión, pero no
comprar, porque `VentaService` pide un `Cliente`.

**El carrito del candy** se guarda en la sesión del servidor
(`Map<codigoProducto, cantidad>`). Al pagar, se convierte en los
`DetalleProducto` de la reserva y se vacía.

---

## 6. Cómo armamos la compra con tu `VentaService`

`CompraWebController.pagar` arma la misma `Reserva` que mandaría el front por
`POST /api/ventas`:

```java
Reserva reserva = new Reserva(null, cliente, LocalDateTime.now());
// un Ticket por butaca (con funcion y butaca solo con el id)
// un DetalleProducto por cada producto del carrito
Reserva guardada = ventaService.save(reserva, tarjeta);
```

Si el service tira `IllegalArgumentException` ("Pago rechazado", "La butaca
C-4 ya esta ocupada"...), se muestra ese mensaje en la página. Se responde
con **código 200**, porque HTMX no inserta respuestas con código de error.

---

## 7. Algo para revisar en el backend

El `estado` (ocupada/libre) está guardado en la **butaca de la sala**, no en
la función. Por eso, si alguien compra la butaca C-4 para la función de las
18 hs, la C-4 aparece ocupada en **todas** las funciones de esa sala. Para
corregirlo, la butaca ocupada debería calcularse a partir de los `Ticket` de
esa función. No lo cambié porque modifica cómo funciona `VentaService` (y la
API).

---

## 8. Si algo no anda

- **En la consola aparece `alter table butacas add column id ... Incorrect table definition`:**
  la base se creó con `schema.sql`, que está desactualizado (ahí `butacas` tiene
  como clave `fila + numero`, pero la entidad `Butaca` usa `id` y `sala_id`).
  Para datos de prueba, lo más simple es borrar la base y dejar que Hibernate
  la cree igual que las entidades:
  ```sql
  DROP DATABASE cineflow;
  CREATE DATABASE cineflow;
  ```
  Después reiniciá Spring y cargá los datos con Swagger. No vuelvas a usar
  `schema.sql`, porque no coincide con las entidades.

- **Error al arrancar por la columna `imagen`:** verificá que
  `ddl-auto=update` siga en `application.properties`.
- **Página con error 500:** mirá la consola de Spring; casi siempre dice qué
  atributo o campo falta.
- **Ver qué responde HTMX:** F12 → Red (Network) → filtro Fetch/XHR.
- **El HTML no se actualiza al recargar:** confirmá `spring.thymeleaf.cache=false`.
