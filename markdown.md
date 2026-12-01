# NodoCowork: reservas de espacios de coworking

Proyecto final (Caso A) de **Modelos de Programación**. Servicio web para gestionar las reservas de **NodoCowork**, una empresa ficticia que alquila escritorios compartidos, salas de reuniones y un auditorio por horas o por días. El dominio está hecho en Java puro, con patrones de diseño implementados a mano, y se expone como API REST con Spring Boot.

**Integrantes:**

- Mateo Enrique Urango Morales (20241020117)
- Cristian Esteban Castañeda Vargas (20241020094)
- Santiago Nicolas Triana Mariño (20241020115)

**Repositorio:** https://github.com/MateoUrango/nodocowork/tree/main

## Contenido

1. [Cómo ejecutar el proyecto](#1-cómo-ejecutar-el-proyecto)
2. [Estructura del proyecto](#2-estructura-del-proyecto)
3. [Tabla de patrones](#3-tabla-de-patrones)
4. [Tabla de rutas](#4-tabla-de-rutas)
5. [Diagrama de clases del dominio](#5-diagrama-de-clases-del-dominio)
6. [Diagrama de componentes](#6-diagrama-de-componentes)
7. [Reglas de negocio y decisiones de diseño](#7-reglas-de-negocio-y-decisiones-de-diseño)
8. [Pruebas](#8-pruebas)
9. [Reflexión](#9-reflexión)

## 1. Cómo ejecutar el proyecto

**Requisitos:** Java 25 (la versión configurada en el `pom.xml`) o superior. No hay que instalar Maven: el proyecto trae el wrapper `mvnw`.

```bash
# Linux / Mac
./mvnw spring-boot:run

# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

El servicio queda en `http://localhost:8080`. Por defecto usa una base de datos **H2** guardada en un archivo (carpeta `data/`), así que **no hay que instalar nada** y los datos se conservan al reiniciar el servidor.

| Qué | Cómo |
|---|---|
| Correr las pruebas automáticas | `.\mvnw.cmd test` |
| Probar el dominio en consola (sin Spring) | ejecutar el `main` de `src/test/java/edu/modelos/nodocowork/App.java` desde el IDE |
| Probar la API | colección de Postman en `pruebas/` (ver sección 8) |

Las tablas `reservas` y `eventos_reserva` las crea Hibernate la primera vez que arranca el servidor. Las pruebas automáticas (`mvnw test`) usan siempre una H2 en memoria, independiente de la base de la aplicación.

## 2. Estructura del proyecto

```
nodocowork/
|-- README.md
|-- .gitignore
|-- pruebas/                       Colección de Postman y capturas
|-- pom.xml
`-- src/
    |-- main/
    |   |-- java/edu/modelos/nodocowork/
    |   |   |-- NodocoworkApplication.java
    |   |   |-- dominio/        Java puro, SIN Spring ni JPA: patrones y reglas de negocio
    |   |   |-- config/         Ensamblaje y datos de ejemplo (@Configuration)
    |   |   |-- web/            Controlador, DTO y manejador de errores
    |   |   `-- persistencia/   Implementación con base de datos (JPA) de las interfaces del dominio
    |   `-- resources/
    |       `-- application.properties     Base de datos H2 y horario de atención
    `-- test/
        |-- java/edu/modelos/nodocowork/
        |   |-- App.java                    Prueba del dominio en consola
        |   |-- NodoCoworkTest.java         Pruebas JUnit del dominio
        |   `-- PersistenciaTest.java       Prueba de integración con la base de datos
        `-- resources/application.properties   H2 en memoria solo para las pruebas
```

La estructura obligatoria (`dominio`, `config`, `web`) se respeta. El paquete `persistencia` se agregó para el bonus de base de datos: el dominio define las interfaces y este paquete las implementa, de modo que el dominio no depende de JPA.

## 3. Tabla de patrones

Se aplican **8 patrones**: 2 creacionales, 3 estructurales y 3 de comportamiento. Todos están en `src/main/java/edu/modelos/nodocowork/dominio/`.

| Problema (banco) | Patrón | Clases que lo implementan | Qué pasaría sin él |
|---|---|---|---|
| P1. Una reserva tiene muchos datos y varios son opcionales | **Builder** (creacional) | `ReservaBuilder` arma `Reserva` | Un constructor con 10 parámetros, difícil de leer y de validar |
| P2. Cada tipo de espacio tiene reglas y precio propios y se agregarán más | **Factory Method** (creacional) | `FabricaEspacio` (creador); `FabricaEscritorio`, `FabricaSala`, `FabricaAuditorio`; productos `Espacio`, `Escritorio`, `SalaReuniones`, `Auditorio`; `CatalogoEspacios` las usa | Un `if/switch` por tipo de espacio cada vez que se crea uno |
| P4. Los servicios adicionales se combinan libremente y cada uno cambia precio y descripción | **Decorator** (estructural) | `Cotizacion`, `CotizacionBase`, `ServicioAdicional`, `Proyector`, `ServicioCafe`, `Grabacion`, `TecnicoApoyo` | Una clase por cada combinación posible de servicios |
| P5. El cobro lo hace una pasarela externa con otro formato de datos | **Adapter** (estructural) | `PasarelaPago` (interfaz objetivo), `AdaptadorPasarela`, `ServicioPagoExterno` (adaptado), `ResultadoPago` | El dominio quedaría atado al formato de un proveedor |
| P6. El cliente de la API no debe conocer disponibilidad, tarifa, validación, pago ni avisos | **Facade** (estructural) | `NodoCowork` | El controlador tendría que orquestar todas las clases del dominio |
| P9. La tarifa se cobra distinto según el cliente y debe poder cambiarse | **Strategy** (comportamiento) | `Tarifa`, `TarifaPorHora`, `TarifaMembresia`, `TarifaPorDia` | Un `if` por tipo de cliente dentro del cálculo del precio |
| P11. La reserva pasa por estados con transiciones permitidas distintas | **State** (comportamiento) | `EstadoReserva`, `EstadoPendiente`, `EstadoConfirmada`, `EstadoCancelada`, `EstadoFinalizada`, `EstadosReserva` (reconstruye el estado al leer de la base de datos) | `if/switch` de estados repartidos en `confirmar`, `cancelar` y `pagar` |
| P12. Varias partes deben enterarse cuando una reserva cambia | **Observer** (comportamiento) | `ObservadorReserva`, `ResumenReservas`, `CorreoSimulado`, `EventoReserva`; `NodoCowork` avisa | `NodoCowork` llamaría directamente a cada interesado y habría que editarlo para agregar uno |

**Colaboración en F2 (crear una reserva):** `NodoCowork` (Facade) busca el `Espacio` creado por su `FabricaEspacio`, elige la `Tarifa` (Strategy) según el tipo de cliente, envuelve la `CotizacionBase` con los `ServicioAdicional` pedidos (Decorator), arma la `Reserva` con `ReservaBuilder` (Builder), que nace en `EstadoPendiente` (State), y avisa a los `ObservadorReserva` (Observer). En F5 el cobro pasa por `AdaptadorPasarela` (Adapter).

**Persistencia (bonus):** `RepositorioReservas` y `RegistroEventos` son interfaces definidas **en el dominio** (puertos). Sus implementaciones con base de datos (`RepositorioReservasJpa`, `RegistroEventosJpa`) están en el paquete `persistencia`, fuera del dominio. El dominio **no importa Spring ni JPA**. Para las pruebas de consola existen las versiones en memoria `RepositorioReservasMemoria` y `RegistroEventosMemoria`.

## 4. Tabla de rutas

| Método | Ruta | Descripción | Códigos de respuesta |
|---|---|---|---|
| GET | `/api/espacios` | F1. Lista los espacios | 200 |
| GET | `/api/espacios/{id}/disponibilidad?fecha=&horaInicio=&horaFin=` | F1. Disponibilidad en una franja | 200, 400, 404 |
| POST | `/api/reservas` | F2. Crea una reserva y calcula el precio | 201, 400, 404, 409 |
| GET | `/api/reservas` | F3. Lista todas las reservas | 200 |
| GET | `/api/reservas/{id}` | F3. Consulta una reserva | 200, 400, 404 |
| POST | `/api/reservas/{id}/confirmar` | F4. Confirma una reserva | 200, 400, 404, 409 |
| POST | `/api/reservas/{id}/cancelar` | F4. Cancela una reserva | 200, 400, 404, 409 |
| POST | `/api/reservas/{id}/pago` | F5. Paga con la pasarela externa | 200, 400, 402, 404, 409 |
| GET | `/api/resumen` | F6. Resumen alimentado por el Observer | 200 |

**Significado de los códigos:**

| Código | Cuándo se devuelve |
|---|---|
| 200 / 201 | Operación correcta / reserva creada |
| 400 | Datos inválidos: capacidad excedida, fuera de horario, servicio o tipo de cliente inexistente, tarjeta vacía, JSON mal escrito, id no numérico |
| 402 | La pasarela de pago rechazó el cobro |
| 404 | El espacio o la reserva no existe |
| 409 | Franja ya reservada, o transición de estado no permitida |

Todos los errores devuelven un JSON con la forma `{"error": "mensaje"}`.

Ejemplo de cuerpo para `POST /api/reservas`:

```json
{"espacioId":"S-01","fecha":"2035-05-07","horaInicio":9,"horaFin":12,"asistentes":6,
 "cliente":"Ana","tipoCliente":"miembro","servicios":["proyector","cafe"],"notas":"Reunion"}
```

Ejemplo de cuerpo para `POST /api/reservas/{id}/pago`:

```json
{"tarjeta":"4111111111111111"}
```

## 5. Diagrama de clases del dominio

```mermaid
classDiagram
    class NodoCowork {
        <<facade>>
        +espacios() List
        +disponible(espacioId, franja) boolean
        +reservar(solicitud) Reserva
        +reserva(id) Reserva
        +confirmar(id) Reserva
        +cancelar(id) Reserva
        +pagar(id, tarjeta) ResultadoPago
        +suscribir(observador)
    }
    class SolicitudReserva {
        <<record>>
    }
    class Franja {
        <<record>>
        +horas() int
        +seSolapaCon(otra) boolean
    }
    class Horario {
        +permite(franja) boolean
        +validar(franja)
    }
    class Espacio {
        <<abstract>>
        +tipo()* String
        +capacidad()* int
        +precioHora()* int
        +horasMinimas() int
        +validarUso(asistentes, franja)
    }
    class Escritorio
    class SalaReuniones
    class Auditorio
    class FabricaEspacio {
        <<abstract>>
        #crearEspacio(id, nombre)* Espacio
        +abrir(id, nombre) Espacio
    }
    class FabricaEscritorio
    class FabricaSala
    class FabricaAuditorio
    class CatalogoEspacios {
        +agregar(tipo, id, nombre)
        +listar() List
        +obtener(id) Espacio
    }
    class Tarifa {
        <<interface>>
        +nombre() String
        +calcular(espacio, franja) int
    }
    class TarifaPorHora
    class TarifaMembresia
    class TarifaPorDia
    class Cotizacion {
        <<interface>>
        +descripcion() String
        +precio() int
    }
    class CotizacionBase
    class ServicioAdicional {
        <<abstract>>
        #envuelta : Cotizacion
        #nombre()* String
        #costo()* int
    }
    class Proyector
    class ServicioCafe
    class Grabacion
    class TecnicoApoyo
    class ReservaBuilder {
        +espacio(espacio) ReservaBuilder
        +franja(franja) ReservaBuilder
        +cotizacion(cotizacion) ReservaBuilder
        +build() Reserva
    }
    class Reserva {
        -estado : EstadoReserva
        +confirmar()
        +cancelar()
        +pagar()
        +validarPago()
    }
    class EstadoReserva {
        <<interface>>
        +nombre() String
        +ocupaEspacio() boolean
        +confirmar() EstadoReserva
        +cancelar() EstadoReserva
        +pagar() EstadoReserva
    }
    class EstadoPendiente
    class EstadoConfirmada
    class EstadoCancelada
    class EstadoFinalizada
    class EstadosReserva {
        +desde(nombre) EstadoReserva
    }
    class ObservadorReserva {
        <<interface>>
        +alOcurrir(evento, reserva)
    }
    class ResumenReservas
    class CorreoSimulado
    class RegistroEventos {
        <<interface>>
        +registrar(evento, reservaId, monto)
        +contar(evento) int
        +totalMonto(evento) int
    }
    class RegistroEventosMemoria
    class PasarelaPago {
        <<interface>>
        +cobrar(referencia, monto, tarjeta) ResultadoPago
    }
    class AdaptadorPasarela
    class ServicioPagoExterno {
        +procesar(ordenRef, montoCentavos, moneda, pan)
    }
    class ResultadoPago {
        <<record>>
    }
    class EventoReserva {
        <<enumeration>>
        CREADA
        CONFIRMADA
        CANCELADA
        PAGADA
    }
    class RepositorioReservas {
        <<interface>>
        +guardar(reserva)
        +obtener(id) Reserva
        +hayChoque(espacioId, franja) boolean
        +todas() List
    }
    class RepositorioReservasMemoria

    Espacio <|-- Escritorio
    Espacio <|-- SalaReuniones
    Espacio <|-- Auditorio
    FabricaEspacio <|-- FabricaEscritorio
    FabricaEspacio <|-- FabricaSala
    FabricaEspacio <|-- FabricaAuditorio
    FabricaEspacio ..> Espacio : crea
    CatalogoEspacios o-- FabricaEspacio : recibe
    CatalogoEspacios --> Espacio : guarda los que crea la fabrica

    Tarifa <|.. TarifaPorHora
    Tarifa <|.. TarifaMembresia
    Tarifa <|.. TarifaPorDia
    Cotizacion <|.. CotizacionBase
    Cotizacion <|.. ServicioAdicional
    ServicioAdicional o-- Cotizacion : envuelve
    ServicioAdicional <|-- Proyector
    ServicioAdicional <|-- ServicioCafe
    ServicioAdicional <|-- Grabacion
    ServicioAdicional <|-- TecnicoApoyo
    CotizacionBase o-- Tarifa : recibe
    CotizacionBase o-- Espacio : recibe

    EstadoReserva <|.. EstadoPendiente
    EstadoReserva <|.. EstadoConfirmada
    EstadoReserva <|.. EstadoCancelada
    EstadoReserva <|.. EstadoFinalizada
    Reserva *-- EstadoReserva : crea y guarda
    Reserva o-- Espacio : recibe
    Reserva o-- Franja : recibe
    ReservaBuilder ..> Reserva : construye
    ReservaBuilder ..> Cotizacion : toma descripcion y precio
    EstadosReserva ..> EstadoReserva : reconstruye

    ObservadorReserva <|.. ResumenReservas
    ObservadorReserva <|.. CorreoSimulado
    ResumenReservas o-- RegistroEventos : recibe
    ObservadorReserva ..> EventoReserva : recibe
    RegistroEventos ..> EventoReserva : registra
    RegistroEventos <|.. RegistroEventosMemoria

    PasarelaPago <|.. AdaptadorPasarela
    AdaptadorPasarela o-- ServicioPagoExterno : adapta
    AdaptadorPasarela ..> ResultadoPago : devuelve
    RepositorioReservas <|.. RepositorioReservasMemoria
    Horario ..> Franja : valida

    NodoCowork o-- CatalogoEspacios : recibe
    NodoCowork o-- RepositorioReservas : recibe
    NodoCowork o-- Horario : recibe
    NodoCowork o-- Tarifa : recibe una por tipo de cliente
    NodoCowork o-- PasarelaPago : recibe
    NodoCowork o-- ObservadorReserva : recibe con suscribir
    NodoCowork ..> CotizacionBase : crea
    NodoCowork ..> ReservaBuilder : usa
    NodoCowork ..> SolicitudReserva : recibe
    NodoCowork ..> EventoReserva : avisa con
```

**Cómo se decidió cada flecha** (siguiendo la regla del enunciado: si una clase crea a otra con `new` y la guarda es composición; si la recibe por el constructor es agregación):

| Símbolo | Nombre | Se usa cuando... | Ejemplo del diagrama |
|---|---|---|---|
| `<\|--` | Herencia | una clase extiende a otra | `Proyector` extiende `ServicioAdicional` |
| `<\|..` | Realización | una clase implementa una interfaz | `TarifaPorHora` implementa `Tarifa` |
| `*--` | Composición | la clase **crea** el objeto con `new` y lo guarda | `Reserva` crea su `EstadoPendiente` |
| `o--` | Agregación | la clase **recibe** el objeto por el constructor | `NodoCowork` recibe el repositorio, el horario, las tarifas y la pasarela |
| `-->` | Asociación | la clase guarda el objeto, pero ni lo crea con `new` ni lo recibe por el constructor | `CatalogoEspacios` guarda los espacios que crea la fábrica |
| `..>` | Dependencia | la clase solo lo usa o lo devuelve | `ReservaBuilder` construye `Reserva` |

Dos detalles del diagrama: `Reserva` **no guarda** la `Cotizacion`, solo toma su descripción y su precio por medio de `ReservaBuilder`, por eso esa relación es de dependencia; y `EventoReserva` es la enumeración con los avisos (`CREADA`, `CONFIRMADA`, `CANCELADA`, `PAGADA`) que usan el Observer y el registro de eventos.

Las implementaciones de base de datos (`RepositorioReservasJpa`, `RegistroEventosJpa`) viven en el paquete `persistencia` e implementan las interfaces `RepositorioReservas` y `RegistroEventos`. Por eso no aparecen en este diagrama del dominio, pero sí en el de componentes.

## 6. Diagrama de componentes

```mermaid
flowchart LR
    CL["Cliente HTTP<br/>(Postman, navegador)"]
    PR[("application.properties<br/>horario y base de datos")]
    DB[("Base de datos H2<br/>(archivo en data/)")]
    PAS["Pasarela de pago externa<br/>(simulada)"]
    subgraph APP["Aplicacion Spring Boot"]
        WEB["Componente web<br/>NodoCoworkController<br/>ManejadorErrores y DTO"]
        CFG["Componente de configuracion<br/>NodoCoworkConfig"]
        DOM["Componente de dominio<br/>NodoCowork y los 8 patrones<br/>(sin Spring ni JPA)"]
        PER["Componente de persistencia<br/>RepositorioReservasJpa<br/>RegistroEventosJpa"]
    end
    CL -->|"HTTP + JSON<br/>(interfaz ofrecida: API REST)"| WEB
    WEB -->|"usa: NodoCowork.reservar(), pagar()..."| DOM
    CFG -.->|"crea y conecta los objetos"| DOM
    CFG -.->|"registra los repositorios"| PER
    PER -->|"implementa: RepositorioReservas<br/>y RegistroEventos"| DOM
    PER -->|"JDBC (JPA)"| DB
    DOM -->|"usa: PasarelaPago<br/>(via AdaptadorPasarela)"| PAS
    PR -.->|"nodocowork.horario.*<br/>spring.datasource.*"| CFG
```

El **dominio no depende de Spring ni de JPA**: la configuración lo ensambla, la capa web solo lo usa y la persistencia implementa las interfaces que el dominio define. Cada flecha dice qué interfaz se ofrece o se necesita. `ServicioPagoExterno` simula la librería de un tercero.

## 7. Reglas de negocio y decisiones de diseño

- **Horario de atención:** lunes a sábado de 7:00 a 20:00 (los domingos está cerrado). Las horas se configuran en `application.properties` (`nodocowork.horario.apertura` y `nodocowork.horario.cierre`).
- **Franjas:** horas enteras dentro de un mismo día. Las reservas no pueden solaparse en el mismo espacio; una reserva **cancelada libera** el espacio.
- **Espacios de ejemplo** (creados en `NodoCoworkConfig`, no en el dominio): `E-01` y `E-02` (escritorio), `S-01` y `S-02` (sala), `A-01` (auditorio).

| Tipo | Capacidad | Precio por hora | Regla propia |
|---|---|---|---|
| Escritorio | 1 | $8.000 | |
| Sala de reuniones | 10 | $40.000 | |
| Auditorio | 100 | $150.000 | Mínimo 2 horas |

- **Tarifas (Strategy):** `ocasional` paga por hora; `miembro` paga el 75 % (25 % de descuento); `empresa` paga por día, con tope de 6 horas.
- **Servicios adicionales (Decorator):** `proyector` ($15.000), `cafe` ($20.000), `grabacion` ($50.000) y `tecnico` ($80.000). Se pueden combinar y no se pueden repetir.
- **Estados (State):** una reserva nace `pendiente`. `pendiente` pasa a `confirmada` o `cancelada`; `confirmada` pasa a `cancelada` o `finalizada`. `cancelada` y `finalizada` son estados finales: no se pueden confirmar ni pagar.
- **Pago:** solo se paga una reserva **confirmada**, y al pagar queda `finalizada` (confirmada y pagada). La pasarela simulada rechaza las tarjetas que terminan en `0000` (código 402); en ese caso el estado no cambia y no se registra el pago.
- **Concurrencia:** las operaciones que cambian datos son `synchronized` en `NodoCowork`, así que dentro de **una misma instancia** de la aplicación dos peticiones simultáneas no pueden reservar la misma franja. Limitación: si se ejecutaran varias instancias contra la misma base de datos, `synchronized` no bastaría; habría que apoyarse en la propia base (por ejemplo, un bloqueo de fila o una restricción única). Para este proyecto se ejecuta una sola instancia.
- **Persistencia:** las reservas y los eventos del Observer se guardan en la base de datos H2, así que el resumen se conserva al reiniciar. Los espacios viven en la configuración. Los precios son pesos enteros.
- **Limitación conocida:** si la base de datos fallara justo después de que la pasarela cobró, la reserva no quedaría registrada como pagada. Con el cobro simulado no tiene consecuencias; con una pasarela real habría que guardar primero la intención de pago.

## 8. Pruebas

### Pruebas automáticas

`.\mvnw.cmd test` ejecuta:

- `NodoCoworkTest` (dominio, sin Spring ni base de datos): precios con servicios y tarifas, capacidad, horario, mínimo del auditorio, solapamientos, transiciones de estado, pago rechazado, resumen y reconstrucción del estado.
- `PersistenciaTest` (integración con H2 en memoria): comprueba que la reserva, su cambio de estado y el resumen se guardan y se leen de la base de datos.
- `NodocoworkApplicationTests`: comprueba que la aplicación arranca.

### Pruebas de la API con Postman

La colección está en `pruebas/NodoCowork.postman_collection.json` (importar con **Import**). Con el servidor en marcha, se ejecuta en orden, desde la petición 01: esa petición elige una fecha al azar para que la colección se pueda repetir sin chocar con reservas ya guardadas, y las peticiones 03 y 12 guardan los ids de las reservas que las siguientes usan. Cada petición verifica su código HTTP, y varias comprueban precios y estados.

| # | Funcionalidad | Caso | Código esperado |
|---|---|---|---|
| 1 | F1 | Listar espacios | 200 |
| 2 | F1 | Disponibilidad antes de reservar | 200 |
| 3 | F2 | Reserva sala 3 h con proyector y cafe | 201 |
| 4 | F2 | Solapamiento en la misma sala | 409 |
| 5 | F2 | Capacidad excedida (escritorio, 2 personas) | 400 |
| 6 | F2 | Fuera de horario (19 a 21) | 400 |
| 7 | F2 | Espacio inexistente | 404 |
| 8 | F2 | Servicio inexistente | 400 |
| 9 | F2 | Tipo de cliente inexistente | 400 |
| 10 | F2 | JSON mal escrito | 400 |
| 11 | F2 | Auditorio por 1 hora (minimo 2) | 400 |
| 12 | F2 | Miembro, escritorio 4 h (-25%) | 201 |
| 13 | F2 | Empresa, auditorio 8 h (tope 6 h) + grabacion | 201 |
| 14 | F3 | Consultar la reserva creada | 200 |
| 15 | F3 | Listar todas las reservas | 200 |
| 16 | F3 | Reserva inexistente | 404 |
| 17 | F3 | Id no numerico | 400 |
| 18 | F5 | Pago sin tarjeta | 400 |
| 19 | F5 | Pagar sin confirmar | 409 |
| 20 | F4 | Confirmar | 200 |
| 21 | F4 | Confirmar de nuevo | 409 |
| 22 | F5 | Pago rechazado (tarjeta termina en 0000) | 402 |
| 23 | F3 | Sigue confirmada tras el pago rechazado | 200 |
| 24 | F5 | Pago aprobado | 200 |
| 25 | F4 | Cancelar una finalizada | 409 |
| 26 | F4 | Cancelar la reserva del miembro | 200 |
| 27 | F4 | Confirmar una cancelada | 409 |
| 28 | F2 | Reservar la franja liberada por la cancelacion | 201 |
| 29 | F1 | Disponibilidad ya ocupada | 200 |
| 30 | F6 | Resumen | 200 |

Los casos con código 400, 402, 404 y 409 son **errores provocados a propósito**: la prueba pasa cuando el servidor devuelve justo ese código. Las capturas de la ejecución están en `pruebas/`.

## 9. Reflexión

- **Patrones más útiles:** *Strategy* y *State*. Con Strategy, agregar una forma de cobrar es una clase más una línea en `NodoCoworkConfig`; con State, las reglas de qué se puede hacer con una reserva quedaron dentro de cada estado, sin condicionales repartidos por el código.
- **Patrones más difíciles:** *Decorator*, porque cada servicio envuelve a la cotización anterior en vez de heredar de ella; y *Observer*, porque hubo que decidir dónde guardar los avisos para que el resumen sobreviviera al reinicio (en `RegistroEventos`, una interfaz del dominio).
- **Cantidad de patrones:** usamos 8 y no 6, porque con menos quedaba sin cubrir una funcionalidad (Observer para F6, Adapter para F5) o un `if` decidiendo cómo se calcula o se crea algo.
- **Persistencia:** definir `RepositorioReservas` y `RegistroEventos` como interfaces del dominio permitió pasar de memoria a base de datos sin reescribir el dominio, y conservar las pruebas de consola con las versiones en memoria.
- **Diagramas:** seguimos la regla del enunciado para composición y agregación y verificamos cada flecha contra el código; así encontramos, por ejemplo, que `Reserva` no guarda la `Cotizacion`.
- **Si empezáramos de nuevo:** definiríamos primero el diagrama de clases y haríamos las pruebas de consola desde el primer día.
