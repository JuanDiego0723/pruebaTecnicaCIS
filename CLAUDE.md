# CLAUDE.md — retiros-parciales

Microservicio Spring Boot que reemplaza al programa RPG `RETCES01`: simula el retiro parcial de cesantías. Recibe una solicitud y devuelve código de resultado, monto aprobado y fecha de valoración. Todos los datos del repositorio son sintéticos.

**Lee `spec/spec.md` antes de tocar reglas, contrato o pruebas.** Es la fuente de verdad. Si este archivo la contradice, manda la especificación.

## Mapa

| Ruta | Uso |
| --- | --- |
| `spec/spec.md` | Reglas, modelo, contrato de la API, diferencias esperadas y criterios Gherkin |
| `docs/reglas-negocio.md` | Documento funcional original |
| `docs/festivos-colombia-2025-2027.csv` | Calendario de festivos vigente |
| `docs/adr/` | Decisiones de arquitectura |
| `legacy/` | RPG y DDS originales. Solo lectura |
| `golden/casos.csv` | 200 casos con la salida del legado. Solo lectura |
| `service/` | Código, pruebas y migraciones |
| `reports/paridad.md` | Resultado de paridad y explicación de diferencias |
| `AI_LOG.md` | Bitácora de decisiones, rechazos y cambios manuales |

## Dominio: lo que más se presta a error

- **Orden de evaluación:** R04 (monto), R01 (motivo), R03 (saldo), R02 (antigüedad). El primer rechazo termina la evaluación.
- **Embargos:** `neto = saldo − embargos`. Si `neto ≤ 0`, es R03. Nunca apliques valor absoluto, aunque el RPG lo haga.
- **Redondeo:** el máximo es `neto × 0,90` a pesos con `HALF_UP`. El RPG trunca; aquí no.
- **Antigüedad (solo `VI`):** aniversario exacto, `fechaAfiliacion.plusYears(1)`. El mismo día ya cumple.
- **Educación (`ED`):** el tope es el menor entre el máximo y la matrícula. No exige antigüedad.
- **Calamidad (`CA`):** está inactiva y devuelve R01. No la actives.
- **Fecha de valoración:** hasta el día 25, el mismo día aunque no sea hábil. Después del 25, el siguiente día hábil.
- **Rechazos:** monto 0 y fecha `null`.
- **Año sin festivos cargados:** si el cálculo lo necesita, falla de forma explícita. No supongas que no hay festivos.

## Paridad

- Resultado esperado: **167 coincidencias y 33 diferencias**, listadas en la sección 7 de `spec/spec.md`.
- La prueba compara código, monto y fecha de los 200 casos, y corre dentro de `mvn verify`.
- Una diferencia que no esté en la lista es un defecto: corrige el código, no la lista ni el CSV.
- Cambiar la lista exige cambiar antes la decisión en la especificación, con aprobación de la persona responsable.

## Arquitectura

Clean Architecture bajo `co.com.proteccion.cis.retiros`. Las dependencias apuntan siempre hacia el dominio.

| Paquete | Contiene | Puede depender de |
| --- | --- | --- |
| `domain.model` | Entidades, value objects y reglas | Solo JDK |
| `domain.port` | Interfaces: repositorio, calendario | `domain.model` |
| `application.command` | Comando de simulación y su handler | `domain` |
| `application.query` | Consulta por id y su handler | `domain` |
| `infrastructure.web` | Controladores, DTO y manejo de errores | `application`, `domain` |
| `infrastructure.persistence` | Adaptadores de PostgreSQL | `domain` |
| `infrastructure.calendar` | Festivos leídos de un recurso empaquetado, copia exacta del CSV de `docs/` | `domain` |
| `infrastructure.config` | Creación de beans de `application` y `domain`, que no llevan anotaciones de Spring | `application`, `domain` |

- **Dominio sin frameworks:** nada de Spring, Jakarta, Jackson ni JDBC en `domain`.
- **CQRS:** el comando escribe y la consulta lee, con handlers separados. Una consulta nunca modifica estado.
- **SOLID:** una responsabilidad por clase, dependencias por constructor y puertos pequeños.
- Las reglas de negocio viven en el dominio, no en controladores, DTO ni SQL.
- No expongas objetos del dominio en la API: usa DTO.
- No agregues dependencias al `pom.xml` sin justificarlo. La persistencia usa `spring-boot-starter-jdbc`, no JPA.

## Convenciones

- Java 21. Usa `record` para DTO, comandos y value objects inmutables.
- Términos del negocio en español (`montoAprobado`, `SimulacionRetiro`); sufijos técnicos en inglés (`Handler`, `Repository`, `Controller`).
- Dinero con `BigDecimal`, creado desde texto y comparado con `compareTo`. Nunca `double` ni `float`.
- Fechas con `LocalDate`. Si necesitas la fecha actual, inyecta `Clock`.
- **Un monto ≤ 0 o un motivo desconocido no son errores 400:** llegan al dominio y producen R04 o R01.
- Errores HTTP con `application/problem+json`.
- Migraciones nuevas como `V2__descripcion.sql` en adelante. No edites una ya publicada. Deben funcionar en PostgreSQL 16 y en H2 con modo PostgreSQL.

## Pruebas

- Cada regla `RN-xx` y cada caso borde de la sección 8 de la especificación tiene una prueba unitaria.
- Las pruebas del dominio no levantan Spring.
- No desactives, borres ni debilites una prueba para que pase el build.

## Comandos

Maven puede tomar otra versión de Java si `JAVA_HOME` no está definido. En macOS:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
cd service
mvn -B verify                    # build, pruebas y cobertura
mvn -B test -Dtest=NombreTest    # una sola clase de prueba
```

Las pruebas usan H2 y no necesitan Docker. Para levantar el servicio desde la raíz, la persona responsable exporta las variables, porque Spring Boot no lee `.env`:

```bash
docker compose up -d
set -a; source .env; set +a
cd service && mvn spring-boot:run
```

## Seguridad: prohibiciones

- No leas, muestres ni versiones `.env`. Para conocer las variables, usa `.env.example`.
- No escribas credenciales, tokens ni claves en código, pruebas, logs o documentación.
- No construyas SQL concatenando valores: usa siempre parámetros.
- No registres en logs saldos, embargos, montos ni cuerpos de solicitudes. Registra el `id` y el código de resultado.
- No devuelvas trazas, SQL ni mensajes internos en las respuestas HTTP.
- No expongas más endpoints de Actuator que `health` e `info`.
- No uses datos reales de personas.

## Forma de trabajo

1. Identifica la regla o criterio de la especificación que respalda el cambio. Si no existe, pregunta antes de inventarlo.
2. Escribe o ajusta la prueba y luego el código.
3. Ejecuta `mvn -B verify` y reporta el resultado real, incluidos los fallos.
4. Registra en `AI_LOG.md` las decisiones, las propuestas rechazadas y todo cambio manual al código.

- Commits pequeños con prefijo de reto: `R1:`, `R2:`, `R3:` o `R4:`.
- Un hook (`.claude/hooks/validar_commit.py`) bloquea los commits de Claude Code con secretos o con pruebas fallidas en `service/`. Si bloquea, corrige la causa; no lo eludas.
- Haz commit o push solo cuando te lo pidan. Nunca uses `--no-verify` ni `push --force`.
