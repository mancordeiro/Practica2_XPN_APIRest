=====================================================================
 SGT PixelVault - Servicio REST simulado (Practica 2 XPN)
=====================================================================

REQUISITOS
- Java 17 o superior
- Maven 3.9+ (o abrir el proyecto en IntelliJ / Eclipse como proyecto Maven)
- PostgreSQL 14+ (o Docker para levantarlo con docker-compose.yml)

1) ARRANCAR LA BASE DE DATOS
  Opcion A (Docker):
      docker compose up -d
  Opcion B (PostgreSQL instalado):
      CREATE USER sgt WITH PASSWORD 'sgt';
      CREATE DATABASE sgt OWNER sgt;

  Conexion: jdbc:postgresql://localhost:5432/sgt  usuario sgt / clave sgt
  (se cambia en src/main/resources/application.properties)

2) ARRANCAR EL SERVICIO
      mvn spring-boot:run
  El servicio escucha en el puerto 8081 (el 8080 lo usa Bonita).
  En cada arranque se recrea el esquema y se cargan los datos de prueba
  (src/main/resources/data.sql). Las fechas son relativas al dia de arranque.

3) DOCUMENTACION SWAGGER
      http://localhost:8081/swagger-ui.html
      http://localhost:8081/v3/api-docs        (OpenAPI en JSON)

---------------------------------------------------------------------
 ENDPOINTS
---------------------------------------------------------------------
GET  /api/transacciones/{numero}
     200 -> {numero, usuario, emailUsuario, juegoId, tituloJuego, estudio,
             fechaCompra (yyyy-MM-dd), importePagado, horasJugadas}
     404 -> la transaccion no existe

GET  /api/usuarios/{username}/compensaciones/recuento?meses=12
     200 -> {usuario, meses, desde, numeroCompensaciones}
     404 -> el usuario no existe

GET  /api/usuarios/{username}/compensaciones
     200 -> lista de compensaciones del usuario

POST /api/compensaciones
     Body: {"numeroTransaccion":"TX-1001","usuario":"ana_gamer",
            "tipo":"Reembolso total","importe":29.99,
            "justificacion":"Reembolso automatico"}
     tipo: "Reembolso total" | "Reembolso parcial" | "Crédito en monedero"
           (tambien REEMBOLSO_TOTAL, REEMBOLSO_PARCIAL, CREDITO_MONEDERO)
     201 -> {codigo, numeroTransaccion, usuario, tipo, importe,
             justificacion, fechaConcesion}  + cabecera Location
     400 -> faltan campos / JSON mal formado
     404 -> transaccion o usuario inexistente
     422 -> importe > pagado, reembolso total != pagado, o la transaccion
            no pertenece al usuario

GET  /api/compensaciones/{codigo}

POST /api/incidencias
     Body: {"tituloJuego":"Abyss Runner",
            "descripcion":"Se cierra al cargar el nivel 3",
            "numeroTransaccion":"TX-1004"}
     201 -> {codigo, tituloJuego, estudio, descripcion,
             numeroTransaccion, fechaRegistro}  + cabecera Location
     400 -> falta tituloJuego

GET  /api/incidencias/{codigo}

Ejemplos con curl:
  curl http://localhost:8081/api/transacciones/TX-1001
  curl "http://localhost:8081/api/usuarios/luis_pro/compensaciones/recuento?meses=12"
  curl -X POST http://localhost:8081/api/compensaciones -H "Content-Type: application/json" \
       -d '{"numeroTransaccion":"TX-1001","usuario":"ana_gamer","tipo":"Reembolso total","importe":29.99}'
  curl -X POST http://localhost:8081/api/incidencias -H "Content-Type: application/json" \
       -d '{"tituloJuego":"Abyss Runner","descripcion":"Crash al iniciar"}'

---------------------------------------------------------------------
 DATOS DE PRUEBA PARA CADA RAMA DEL PROCESO
 (umbrales por defecto: 14 dias, 2 horas, 3 compensaciones en 12 meses)
---------------------------------------------------------------------
 Rama                         Usuario      Transaccion  Motivo
 ---------------------------  -----------  -----------  ----------------------
 Rechazo: no existe           ana_gamer    TX-9999      cualquiera
 Rechazo: no es del usuario   luis_pro     TX-1001      cualquiera
 Rechazo: >=3 compensaciones  luis_pro     TX-1002      cualquiera
 Reembolso automatico         ana_gamer    TX-1001      cualquiera (5 dias, 1 h)
 Automatico (2 comp. previas) pablo_fps    TX-1006      cualquiera (2 dias, 0,8 h)
 Automatico en el limite      sofia_indie  TX-1007      cualquiera (14 dias, 1,9 h)
 Incidencia tecnica           marta_rpg    TX-1004      "Problema técnico" (40 dias, 30 h)
 Excepcion (revision manual)  marta_rpg    TX-1005      "No cumple las expectativas" (60 dias)
 Excepcion: 15 dias           sofia_indie  TX-1008      "Compra accidental"
 Excepcion: 2 h exactas       sofia_indie  TX-1009      "Otro"

 Notas:
 - luis_pro tiene 3 compensaciones en los ultimos 12 meses.
 - pablo_fps tiene 3 compensaciones, pero una es de hace 14 meses, asi que
   el recuento a 12 meses es 2 (no se le rechaza).
 - Una solicitud con motivo "Problema técnico" que cumpla la regla 2
   (p. ej. ana_gamer / TX-1001) se reembolsa automaticamente, porque las
   reglas se evaluan en orden.
 - Importes pagados: TX-1001 29,99 | TX-1005 59,99 | TX-1008 29,99 |
   TX-1009 49,99 (utiles para probar los limites de la propuesta de excepcion).
 - Correo de los jugadores: <nombre>@example.com (ana@, luis@, marta@,
   pablo@, sofia@).
 - Como el esquema se recrea al arrancar, reiniciar el servicio deja los
   datos como al principio (p. ej. ana_gamer vuelve a tener 0 compensaciones).
