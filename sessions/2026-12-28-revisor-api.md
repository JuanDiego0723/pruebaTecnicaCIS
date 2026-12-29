# Subagente revisor-seguridad: API

Transcripción limpia. Qué se quitó y por qué: [README.md](README.md). Horas de Colombia.

### Encargo recibido · 22:39:35

Revisa los cambios locales sin commit del repositorio [repo] (rama main, respecto a HEAD).

Objetivo del cambio: exponer POST /api/v1/retiros-parciales/simulaciones y GET /api/v1/retiros-parciales/simulaciones/{id}, con persistencia en PostgreSQL, según las secciones 5 y 6 de spec/spec.md.

Archivos modificados (visibles en `git diff HEAD`):
- CLAUDE.md
- service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
- service/src/main/resources/application.yml

Archivos nuevos sin seguimiento en git (léelos directamente; obtén la lista completa con `git status --short -uall`):
- service/src/main/java/co/com/proteccion/cis/retiros/: application/command/, application/query/, domain/model/Simulacion.java, domain/model/SolicitudInvalidaException.java, domain/port/SimulacionRepository.java, domain/port/SimulacionQueryRepository.java, infrastructure/config/, infrastructure/persistence/JdbcSimulacionRepository.java, infrastructure/web/
- service/src/main/resources/db/migration/V2__simulacion.sql
- service/src/test/java/co/com/proteccion/cis/retiros/: application/SimulacionHandlersTest.java, infrastructure/web/ManejadorErroresTest.java, infrastructure/web/SimulacionesApiTest.java

Sigue tu proceso completo y entrega el informe con tu estructura.

### Herramienta: Bash · 22:39:37

Show local changes and new files

```bash
git status --short -uall && git diff HEAD && git rev-parse HEAD
```

### Herramienta: Read · 22:39:38

**file_path:**

```
[repo]/CLAUDE.md
```

### Herramienta: Read · 22:39:38

**file_path:**

```
[repo]/spec/spec.md
```

### Resultado · 22:39:38

```text
M CLAUDE.md
 M service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
 M service/src/main/resources/application.yml
?? service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroCommand.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroHandler.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/query/ConsultarSimulacionHandler.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/query/ConsultarSimulacionQuery.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/query/SimulacionNoEncontradaException.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/Simulacion.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudInvalidaException.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/port/SimulacionQueryRepository.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/port/SimulacionRepository.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/AplicacionConfig.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/package-info.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/persistence/JdbcSimulacionRepository.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErrores.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ResultadoSimulacionResponse.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionCommandController.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionQueryController.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionResponse.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimularRetiroRequest.java
?? service/src/main/resources/db/migration/V2__simulacion.sql
?? service/src/test/java/co/com/proteccion/cis/retiros/application/SimulacionHandlersTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErroresTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionesApiTest.java
diff --git a/CLAUDE.md b/CLAUDE.md
index 4fc41e7..52ef0c8 100644
--- a/CLAUDE.md
+++ b/CLAUDE.md
@@ -50,6 +50,7 @@ Clean Architecture bajo `co.com.proteccion.cis.retiros`. Las dependencias apunta
 | `infrastructure.web` | Controladores, DTO y manejo de errores | `application`, `domain` |
 | `infrastructure.persistence` | Adaptadores de PostgreSQL | `domain` |
 | `infrastructure.calendar` | Festivos leídos de un recurso empaquetado, copia exacta del CSV de `docs/` | `domain` |
+| `infrastructure.config` | Creación de beans de `application` y `domain`, que no llevan anotaciones de Spring | `application`, `domain` |
 
 - **Dominio sin frameworks:** nada de Spring, Jakarta, Jackson ni JDBC en `domain`.
 - **CQRS:** el comando escribe y la consulta lee, con handlers separados. Una consulta nunca modifica estado.
diff --git a/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java b/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
index e4ef946..2f81098 100644
--- a/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
+++ b/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
@@ -23,39 +23,53 @@ public record SolicitudRetiro(
     /** Admite ceros sobrantes, pero evita que setScale opere con exponentes enormes. */
     private static final int ESCALA_MAXIMA = 15;
     private static final int CENTAVOS = 2;
+    /** Rango del tipo fecha *ISO del legado. */
+    private static final int ANIO_MINIMO = 1;
+    private static final int ANIO_MAXIMO = 9999;
     private static final int PESOS = 0;
 
     public SolicitudRetiro {
         Objects.requireNonNull(fechaRadicacion, "fechaRadicacion es obligatoria");
+        exigirRango(fechaRadicacion, "fechaRadicacion");
         Objects.requireNonNull(motivo, "motivo es obligatorio");
         if (motivo.isEmpty() || motivo.length() > LONGITUD_MAXIMA_MOTIVO) {
-            throw new IllegalArgumentException("motivo debe tener 1 o " + LONGITUD_MAXIMA_MOTIVO + " caracteres");
+            throw new SolicitudInvalidaException("motivo debe tener 1 o " + LONGITUD_MAXIMA_MOTIVO + " caracteres");
+        }
+        if (motivo.chars().anyMatch(c -> Character.isISOControl(c) || Character.isSurrogate((char) c))) {
+            throw new SolicitudInvalidaException("motivo contiene caracteres no permitidos");
         }
         Objects.requireNonNull(fechaAfiliacion, "fechaAfiliacion es obligatoria");
+        exigirRango(fechaAfiliacion, "fechaAfiliacion");
         saldoDisponible = noNegativo(normalizar(saldoDisponible, CENTAVOS, "saldoDisponible"), "saldoDisponible");
         valorEmbargos = noNegativo(normalizar(valorEmbargos, CENTAVOS, "valorEmbargos"), "valorEmbargos");
         valorMatricula = noNegativo(normalizar(valorMatricula, PESOS, "valorMatricula"), "valorMatricula");
         montoSolicitado = normalizar(montoSolicitado, PESOS, "montoSolicitado");
     }
 
+    private static void exigirRango(LocalDate fecha, String campo) {
+        if (fecha.getYear() < ANIO_MINIMO || fecha.getYear() > ANIO_MAXIMO) {
+            throw new SolicitudInvalidaException(campo + " debe estar entre los años 0001 y 9999");
+        }
+    }
+
     private static BigDecimal normalizar(BigDecimal valor, int decimales, String campo) {
         Objects.requireNonNull(valor, () -> campo + " es obligatorio");
         if ((long) valor.precision() - valor.scale() > DIGITOS_ENTEROS) {
-            throw new IllegalArgumentException(campo + " supera " + DIGITOS_ENTEROS + " dígitos enteros");
+            throw new SolicitudInvalidaException(campo + " supera " + DIGITOS_ENTEROS + " dígitos enteros");
         }
         if (valor.scale() > ESCALA_MAXIMA) {
-            throw new IllegalArgumentException(campo + " admite máximo " + decimales + " decimales");
+            throw new SolicitudInvalidaException(campo + " admite máximo " + decimales + " decimales");
         }
         try {
             return valor.setScale(decimales, RoundingMode.UNNECESSARY);
         } catch (ArithmeticException e) {
-            throw new IllegalArgumentException(campo + " admite máximo " + decimales + " decimales", e);
+            throw new SolicitudInvalidaException(campo + " admite máximo " + decimales + " decimales");
         }
     }
 
     private static BigDecimal noNegativo(BigDecimal valor, String campo) {
         if (valor.signum() < 0) {
-            throw new IllegalArgumentException(campo + " no puede ser negativo");
+            throw new SolicitudInvalidaException(campo + " no puede ser negativo");
         }
         return valor;
     }
diff --git a/service/src/main/resources/application.yml b/service/src/main/resources/application.yml
index c7e13c9..7584770 100644
--- a/service/src/main/resources/application.yml
+++ b/service/src/main/resources/application.yml
@@ -7,6 +7,9 @@ spring:
     password: ${DB_PASSWORD}
   flyway:
     enabled: true
+  jackson:
+    mapper:
+      allow-coercion-of-scalars: false
 
 server:
   port: 8080
532bde31c631bf8595968d452155c0dc2da3c6fa
```

### Resultado · 22:39:38

````text
1	# Especificación: simulación de retiro parcial de cesantías
2	
3	Modernización del programa RPG `RETCES01` al microservicio `retiros-parciales`.
4	
5	| | |
6	| --- | --- |
7	| Estado | Borrador para revisión |
8	| Fecha | 2026-12-28 |
9	| Fuentes | `legacy/RETCES01.rpgle`, `legacy/RETCESPF.dds`, `docs/reglas-negocio.md`, `docs/festivos-colombia-2025-2027.csv`, `golden/casos.csv` |
10	
11	## 1. Resumen
12	
13	El servicio recibe una solicitud y devuelve un código de resultado, el monto aprobado y la fecha de valoración.
14	
15	El legado reproduce los 200 casos dorados, pero contradice el documento funcional en cuatro puntos. En esos cuatro puntos este servicio **sigue el documento funcional**. Por eso el resultado esperado es de **167 coincidencias y 33 diferencias**, todas identificadas en la sección 7.
16	
17	**Fuera de alcance:** activar calamidad doméstica (`CA`), radicar la solicitud formal, autenticación y migración de solicitudes históricas.
18	
19	## 2. Qué fuente manda
20	
21	1. Las decisiones de la sección 3.
22	2. `docs/reglas-negocio.md`, porque expresa la intención del negocio.
23	3. `legacy/RETCES01.rpgle`, donde el documento no dice nada: orden de validaciones, R04, R99.
24	4. `golden/casos.csv`, que muestra lo que hace hoy el legado, no necesariamente lo correcto. Este archivo no se modifica.
25	
26	## 3. Decisiones
27	
28	D1 a D3 las tomó el responsable del desarrollo. No consta que el panel las haya confirmado.
29	
30	| ID | Tema | Legado | Decisión | Motivo |
31	| --- | --- | --- | --- | --- |
32	| D1 | Embargo mayor que el saldo | `%abs` convierte la deuda en saldo positivo y puede aprobar | Rechazar con R03 | Documento, 3.4 |
33	| D2 | Redondeo del máximo | Trunca | Al peso más cercano (`HALF_UP`) | Documento, sección 4 |
34	| D3 | Antigüedad de un año | Resta meses calendario, sin mirar el día | Aniversario exacto | El documento dice "mínimo un año" sin precisar cómo contarlo |
35	| D4 | Festivos | Tabla de 2023-2024, vencida | Calendario de referencia 2025-2027 | El documento exige día hábil. Supuesto informado al responsable |
36	
37	## 4. Reglas de negocio
38	
39	Se evalúan en este orden. **El primer rechazo termina la evaluación.**
40	
41	| Regla | Definición |
42	| --- | --- |
43	| RN-01 | Si `montoSolicitado ≤ 0`, el resultado es **R04**. |
44	| RN-02 | Si el motivo no es exactamente `VI` o `ED`, el resultado es **R01**. Incluye `CA`. |
45	| RN-03 | `neto = saldoDisponible − valorEmbargos`. Si `neto ≤ 0`, el resultado es **R03**, para `VI` y `ED`. |
46	| RN-04 | `maximo = neto × 0,90`, redondeado a pesos con `HALF_UP`. |
47	| RN-05 | Para `VI`, si `fechaRadicacion < fechaAfiliacion + 1 año`, el resultado es **R02**. El día del aniversario ya cumple. |
48	| RN-06 | Para `VI`, `tope = maximo`. |
49	| RN-07 | Para `ED`, `tope = menor(maximo, valorMatricula)`. No exige antigüedad. |
50	| RN-08 | `montoAprobado = menor(montoSolicitado, tope)`. Si equivale a lo solicitado, el resultado es **A00**; si es menor, **A01**. |
51	| RN-09 | Si el día de radicación es 25 o anterior, la fecha de valoración es la de radicación, aunque no sea hábil. |
52	| RN-10 | Si el día es posterior al 25, la fecha de valoración es el primer día hábil **después** de la radicación. No son hábiles los sábados, los domingos ni los festivos. |
53	| RN-11 | En todo rechazo, `montoAprobado = 0` y no hay fecha de valoración. |
54	
55	**Afiliación un 29 de febrero:** en un año no bisiesto, el aniversario es el 28 de febrero.
56	
57	### Códigos de resultado
58	
59	| Código | Significado |
60	| --- | --- |
61	| A00 | Aprobado por el valor solicitado |
62	| A01 | Aprobado por un valor menor al solicitado |
63	| R01 | Motivo no válido |
64	| R02 | No cumple antigüedad |
65	| R03 | Sin saldo disponible |
66	| R04 | Monto inválido |
67	| R99 | La simulación consultada no existe (solo en la consulta) |
68	
69	## 5. Modelo de datos
70	
71	| Campo de la API | Campo legado | Tipo | Obligatorio |
72	| --- | --- | --- | --- |
73	| `fechaRadicacion` | `SOFECRAD` | Fecha ISO | Sí |
74	| `motivo` | `SOMOTIVO` | Texto de 1 o 2 caracteres | Sí |
75	| `fechaAfiliacion` | `SOFECAFI` | Fecha ISO | Sí |
76	| `saldoDisponible` | `SOSALDO` | Decimal (15,2), ≥ 0 | Sí |
77	| `valorEmbargos` | `SOEMBARG` | Decimal (15,2), ≥ 0 | Sí |
78	| `valorMatricula` | `SOMATRIC` | Entero de hasta 13 dígitos, ≥ 0 | Solo para `ED`; en otro caso vale 0 |
79	| `montoSolicitado` | `SOMONSOL` | Entero de hasta 13 dígitos, con signo | Sí |
80	| `id` | `SOIDSOL` | UUID generado por el servicio | Salida |
81	| `codigoResultado` | `RSCODRES` | Texto de 3 caracteres | Salida |
82	| `montoAprobado` | `RSMONAPR` | Entero de hasta 13 dígitos | Salida |
83	| `fechaValoracion` | `RSFECVAL` | Fecha ISO o `null` | Salida |
84	
85	- Los valores monetarios usan `BigDecimal`, nunca `double` ni `float`.
86	- El legado guarda `0001-01-01` como fecha en los rechazos y el CSV la deja vacía. La API devuelve `null`.
87	- Se guarda cada simulación evaluada, también las rechazadas, con su entrada y su resultado.
88	
89	## 6. Contrato de la API
90	
91	Los detalles HTTP de esta sección son una **propuesta de diseño**: ni el legado ni el README los definen.
92	
93	### Crear una simulación (comando)
94	
95	`POST /api/v1/retiros-parciales/simulaciones`
96	
97	```json
98	{
99	  "fechaRadicacion": "2025-09-24",
100	  "motivo": "VI",
101	  "fechaAfiliacion": "2009-03-28",
102	  "saldoDisponible": 150847591.79,
103	  "valorEmbargos": 41071678.71,
104	  "valorMatricula": 0,
105	  "montoSolicitado": 107668404
106	}
107	```
108	
109	Respuesta `201 Created`, con encabezado `Location`:
110	
111	```json
112	{
113	  "id": "3f0c5c1e-6a55-4a0e-9a57-0d5c3a1f7b11",
114	  "codigoResultado": "A01",
115	  "montoAprobado": 98798322,
116	  "fechaValoracion": "2025-09-24"
117	}
118	```
119	
120	### Consultar una simulación (consulta)
121	
122	`GET /api/v1/retiros-parciales/simulaciones/{id}` responde `200 OK` con los datos de entrada y el resultado.
123	
124	### Estados HTTP
125	
126	| Situación | Estado |
127	| --- | --- |
128	| Simulación evaluada, aprobada o rechazada (A00, A01, R01 a R04) | 201 |
129	| Campo obligatorio ausente, tipo o formato inválido, o valor fuera de rango | 400 |
130	| `id` con formato distinto de UUID | 400 |
131	| Simulación inexistente, con código R99 | 404 |
132	| Se necesita el calendario de un año sin festivos cargados | 422 |
133	
134	- Los errores usan `application/problem+json` y no exponen detalles internos.
135	- **Un monto ≤ 0 o un motivo desconocido no son errores 400.** Llegan al dominio y producen R04 o R01.
136	- El `POST` no es idempotente: cada llamada crea una simulación.
137	
138	### Restricciones de diseño
139	
140	- El dominio no depende de Spring, JDBC ni HTTP. El calendario y el repositorio se usan mediante puertos.
141	- El comando y la consulta tienen handlers separados.
142	
143	## 7. Diferencias esperadas frente al legado
144	
145	| Causa | Casos | Cantidad |
146	| --- | --- | --- |
147	| D1, embargos | C034, C061, C170, C188 | 4 |
148	| D2, redondeo | Los 19 de la tabla marcados con D2 | 19 |
149	| D3, antigüedad | C014, C018, C078, C132, C134 | 5 |
150	| D4, festivos | C024, C030, C080, C109, C115 | 5 |
[… 160 líneas omitidas]
````

### Resultado · 22:39:38

````text
1	# CLAUDE.md — retiros-parciales
2	
3	Microservicio Spring Boot que reemplaza al programa RPG `RETCES01`: simula el retiro parcial de cesantías. Recibe una solicitud y devuelve código de resultado, monto aprobado y fecha de valoración. Todos los datos del repositorio son sintéticos.
4	
5	**Lee `spec/spec.md` antes de tocar reglas, contrato o pruebas.** Es la fuente de verdad. Si este archivo la contradice, manda la especificación.
6	
7	## Mapa
8	
9	| Ruta | Uso |
10	| --- | --- |
11	| `spec/spec.md` | Reglas, modelo, contrato de la API, diferencias esperadas y criterios Gherkin |
12	| `docs/reglas-negocio.md` | Documento funcional original |
13	| `docs/festivos-colombia-2025-2027.csv` | Calendario de festivos vigente |
14	| `docs/adr/` | Decisiones de arquitectura |
15	| `legacy/` | RPG y DDS originales. Solo lectura |
16	| `golden/casos.csv` | 200 casos con la salida del legado. Solo lectura |
17	| `service/` | Código, pruebas y migraciones |
18	| `reports/paridad.md` | Resultado de paridad y explicación de diferencias |
19	| `AI_LOG.md` | Bitácora de decisiones, rechazos y cambios manuales |
20	
21	## Dominio: lo que más se presta a error
22	
23	- **Orden de evaluación:** R04 (monto), R01 (motivo), R03 (saldo), R02 (antigüedad). El primer rechazo termina la evaluación.
24	- **Embargos:** `neto = saldo − embargos`. Si `neto ≤ 0`, es R03. Nunca apliques valor absoluto, aunque el RPG lo haga.
25	- **Redondeo:** el máximo es `neto × 0,90` a pesos con `HALF_UP`. El RPG trunca; aquí no.
26	- **Antigüedad (solo `VI`):** aniversario exacto, `fechaAfiliacion.plusYears(1)`. El mismo día ya cumple.
27	- **Educación (`ED`):** el tope es el menor entre el máximo y la matrícula. No exige antigüedad.
28	- **Calamidad (`CA`):** está inactiva y devuelve R01. No la actives.
29	- **Fecha de valoración:** hasta el día 25, el mismo día aunque no sea hábil. Después del 25, el siguiente día hábil.
30	- **Rechazos:** monto 0 y fecha `null`.
31	- **Año sin festivos cargados:** si el cálculo lo necesita, falla de forma explícita. No supongas que no hay festivos.
32	
33	## Paridad
34	
35	- Resultado esperado: **167 coincidencias y 33 diferencias**, listadas en la sección 7 de `spec/spec.md`.
36	- La prueba compara código, monto y fecha de los 200 casos, y corre dentro de `mvn verify`.
37	- Una diferencia que no esté en la lista es un defecto: corrige el código, no la lista ni el CSV.
38	- Cambiar la lista exige cambiar antes la decisión en la especificación, con aprobación de la persona responsable.
39	
40	## Arquitectura
41	
42	Clean Architecture bajo `co.com.proteccion.cis.retiros`. Las dependencias apuntan siempre hacia el dominio.
43	
44	| Paquete | Contiene | Puede depender de |
45	| --- | --- | --- |
46	| `domain.model` | Entidades, value objects y reglas | Solo JDK |
47	| `domain.port` | Interfaces: repositorio, calendario | `domain.model` |
48	| `application.command` | Comando de simulación y su handler | `domain` |
49	| `application.query` | Consulta por id y su handler | `domain` |
50	| `infrastructure.web` | Controladores, DTO y manejo de errores | `application`, `domain` |
51	| `infrastructure.persistence` | Adaptadores de PostgreSQL | `domain` |
52	| `infrastructure.calendar` | Festivos leídos de un recurso empaquetado, copia exacta del CSV de `docs/` | `domain` |
53	| `infrastructure.config` | Creación de beans de `application` y `domain`, que no llevan anotaciones de Spring | `application`, `domain` |
54	
55	- **Dominio sin frameworks:** nada de Spring, Jakarta, Jackson ni JDBC en `domain`.
56	- **CQRS:** el comando escribe y la consulta lee, con handlers separados. Una consulta nunca modifica estado.
57	- **SOLID:** una responsabilidad por clase, dependencias por constructor y puertos pequeños.
58	- Las reglas de negocio viven en el dominio, no en controladores, DTO ni SQL.
59	- No expongas objetos del dominio en la API: usa DTO.
60	- No agregues dependencias al `pom.xml` sin justificarlo. La persistencia usa `spring-boot-starter-jdbc`, no JPA.
61	
62	## Convenciones
63	
64	- Java 21. Usa `record` para DTO, comandos y value objects inmutables.
65	- Términos del negocio en español (`montoAprobado`, `SimulacionRetiro`); sufijos técnicos en inglés (`Handler`, `Repository`, `Controller`).
66	- Dinero con `BigDecimal`, creado desde texto y comparado con `compareTo`. Nunca `double` ni `float`.
67	- Fechas con `LocalDate`. Si necesitas la fecha actual, inyecta `Clock`.
68	- **Un monto ≤ 0 o un motivo desconocido no son errores 400:** llegan al dominio y producen R04 o R01.
69	- Errores HTTP con `application/problem+json`.
70	- Migraciones nuevas como `V2__descripcion.sql` en adelante. No edites una ya publicada. Deben funcionar en PostgreSQL 16 y en H2 con modo PostgreSQL.
71	
72	## Pruebas
73	
74	- Cada regla `RN-xx` y cada caso borde de la sección 8 de la especificación tiene una prueba unitaria.
75	- Las pruebas del dominio no levantan Spring.
76	- No desactives, borres ni debilites una prueba para que pase el build.
77	
78	## Comandos
79	
80	Maven puede tomar otra versión de Java si `JAVA_HOME` no está definido. En macOS:
81	
82	```bash
83	export JAVA_HOME=$(/usr/libexec/java_home -v 21)
84	cd service
85	mvn -B verify                    # build, pruebas y cobertura
86	mvn -B test -Dtest=NombreTest    # una sola clase de prueba
87	```
88	
89	Las pruebas usan H2 y no necesitan Docker. Para levantar el servicio desde la raíz, la persona responsable exporta las variables, porque Spring Boot no lee `.env`:
90	
91	```bash
92	docker compose up -d
93	set -a; source .env; set +a
94	cd service && mvn spring-boot:run
95	```
96	
97	## Seguridad: prohibiciones
98	
99	- No leas, muestres ni versiones `.env`. Para conocer las variables, usa `.env.example`.
100	- No escribas credenciales, tokens ni claves en código, pruebas, logs o documentación.
101	- No construyas SQL concatenando valores: usa siempre parámetros.
102	- No registres en logs saldos, embargos, montos ni cuerpos de solicitudes. Registra el `id` y el código de resultado.
103	- No devuelvas trazas, SQL ni mensajes internos en las respuestas HTTP.
104	- No expongas más endpoints de Actuator que `health` e `info`.
105	- No uses datos reales de personas.
106	
107	## Forma de trabajo
108	
109	1. Identifica la regla o criterio de la especificación que respalda el cambio. Si no existe, pregunta antes de inventarlo.
110	2. Escribe o ajusta la prueba y luego el código.
111	3. Ejecuta `mvn -B verify` y reporta el resultado real, incluidos los fallos.
112	4. Registra en `AI_LOG.md` las decisiones, las propuestas rechazadas y todo cambio manual al código.
113	
114	- Commits pequeños con prefijo de reto: `R1:`, `R2:`, `R3:` o `R4:`.
115	- Un hook (`.claude/hooks/validar_commit.py`) bloquea los commits de Claude Code con secretos o con pruebas fallidas en `service/`. Si bloquea, corrige la causa; no lo eludas.
116	- Haz commit o push solo cuando te lo pidan. Nunca uses `--no-verify` ni `push --force`.
117
````

### Subagente · 22:39:40

Leo completos los archivos nuevos y los existentes relacionados.

### Herramienta: Read · 22:39:41

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroCommand.java
```

### Resultado · 22:39:41

```text
1	package co.com.proteccion.cis.retiros.application.command;
2	
3	import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
4	
5	/** Pide evaluar y guardar una simulación. */
6	public record SimularRetiroCommand(SolicitudRetiro solicitud) {
7	}
8
```

### Herramienta: Read · 22:39:42

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroHandler.java
```

### Resultado · 22:39:42

```text
1	package co.com.proteccion.cis.retiros.application.command;
2	
3	import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
4	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
5	import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
6	import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
7	import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
8	import java.util.UUID;
9	
10	/** Evalúa la solicitud y guarda el resultado, también cuando es un rechazo. */
11	public class SimularRetiroHandler {
12	
13	    private final SimuladorRetiro simulador;
14	    private final CalendarioFestivosProvider calendario;
15	    private final SimulacionRepository repositorio;
16	
17	    public SimularRetiroHandler(SimuladorRetiro simulador, CalendarioFestivosProvider calendario,
18	            SimulacionRepository repositorio) {
19	        this.simulador = simulador;
20	        this.calendario = calendario;
21	        this.repositorio = repositorio;
22	    }
23	
24	    public Simulacion handle(SimularRetiroCommand comando) {
25	        ResultadoSimulacion resultado = simulador.simular(comando.solicitud(), calendario.obtener());
26	        Simulacion simulacion = new Simulacion(UUID.randomUUID(), comando.solicitud(), resultado);
27	        repositorio.guardar(simulacion);
28	        return simulacion;
29	    }
30	}
31
```

### Herramienta: Read · 22:39:42

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/query/ConsultarSimulacionHandler.java
```

### Resultado · 22:39:42

```text
1	package co.com.proteccion.cis.retiros.application.query;
2	
3	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
4	import co.com.proteccion.cis.retiros.domain.port.SimulacionQueryRepository;
5	
6	/** Lee una simulación guardada. */
7	public class ConsultarSimulacionHandler {
8	
9	    private final SimulacionQueryRepository repositorio;
10	
11	    public ConsultarSimulacionHandler(SimulacionQueryRepository repositorio) {
12	        this.repositorio = repositorio;
13	    }
14	
15	    /** @throws SimulacionNoEncontradaException si no existe */
16	    public Simulacion handle(ConsultarSimulacionQuery consulta) {
17	        return repositorio.buscarPorId(consulta.id()).orElseThrow(SimulacionNoEncontradaException::new);
18	    }
19	}
20
```

### Herramienta: Read · 22:39:43

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/query/ConsultarSimulacionQuery.java
```

### Resultado · 22:39:43

```text
1	package co.com.proteccion.cis.retiros.application.query;
2	
3	import java.util.UUID;
4	
5	/** Pide una simulación por su identificador. */
6	public record ConsultarSimulacionQuery(UUID id) {
7	}
8
```

### Herramienta: Read · 22:39:44

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/query/SimulacionNoEncontradaException.java
```

### Resultado · 22:39:44

```text
1	package co.com.proteccion.cis.retiros.application.query;
2	
3	/** La simulación consultada no existe. Equivale al código R99 del legado. */
4	public class SimulacionNoEncontradaException extends RuntimeException {
5	
6	    public static final String CODIGO = "R99";
7	
8	    public SimulacionNoEncontradaException() {
9	        super("La simulación no existe");
10	    }
11	}
12
```

### Herramienta: Read · 22:39:44

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/Simulacion.java
```

### Resultado · 22:39:44

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import java.util.UUID;
4	
5	/** Simulación evaluada, aprobada o rechazada, con su entrada y su resultado. */
6	public record Simulacion(UUID id, SolicitudRetiro solicitud, ResultadoSimulacion resultado) {
7	}
8
```

### Herramienta: Read · 22:39:45

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudInvalidaException.java
```

### Resultado · 22:39:45

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	/** Un dato de entrada no cumple el modelo. El mensaje nombra el campo y nunca incluye su valor. */
4	public class SolicitudInvalidaException extends IllegalArgumentException {
5	
6	    public SolicitudInvalidaException(String mensaje) {
7	        super(mensaje);
8	    }
9	}
10
```

### Herramienta: Read · 22:39:46

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
```

### Resultado · 22:39:46

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import java.math.BigDecimal;
4	import java.math.RoundingMode;
5	import java.time.LocalDate;
6	import java.util.Objects;
7	
8	/**
9	 * Datos de entrada de una simulación. Un monto solicitado no positivo o un motivo desconocido
10	 * son válidos aquí: los rechaza {@link SimuladorRetiro} con su código de resultado.
11	 */
12	public record SolicitudRetiro(
13	        LocalDate fechaRadicacion,
14	        String motivo,
15	        LocalDate fechaAfiliacion,
16	        BigDecimal saldoDisponible,
17	        BigDecimal valorEmbargos,
18	        BigDecimal valorMatricula,
19	        BigDecimal montoSolicitado) {
20	
21	    private static final int LONGITUD_MAXIMA_MOTIVO = 2;
22	    private static final int DIGITOS_ENTEROS = 13;
23	    /** Admite ceros sobrantes, pero evita que setScale opere con exponentes enormes. */
24	    private static final int ESCALA_MAXIMA = 15;
25	    private static final int CENTAVOS = 2;
26	    /** Rango del tipo fecha *ISO del legado. */
27	    private static final int ANIO_MINIMO = 1;
28	    private static final int ANIO_MAXIMO = 9999;
29	    private static final int PESOS = 0;
30	
31	    public SolicitudRetiro {
32	        Objects.requireNonNull(fechaRadicacion, "fechaRadicacion es obligatoria");
33	        exigirRango(fechaRadicacion, "fechaRadicacion");
34	        Objects.requireNonNull(motivo, "motivo es obligatorio");
35	        if (motivo.isEmpty() || motivo.length() > LONGITUD_MAXIMA_MOTIVO) {
36	            throw new SolicitudInvalidaException("motivo debe tener 1 o " + LONGITUD_MAXIMA_MOTIVO + " caracteres");
37	        }
38	        if (motivo.chars().anyMatch(c -> Character.isISOControl(c) || Character.isSurrogate((char) c))) {
39	            throw new SolicitudInvalidaException("motivo contiene caracteres no permitidos");
40	        }
41	        Objects.requireNonNull(fechaAfiliacion, "fechaAfiliacion es obligatoria");
42	        exigirRango(fechaAfiliacion, "fechaAfiliacion");
43	        saldoDisponible = noNegativo(normalizar(saldoDisponible, CENTAVOS, "saldoDisponible"), "saldoDisponible");
44	        valorEmbargos = noNegativo(normalizar(valorEmbargos, CENTAVOS, "valorEmbargos"), "valorEmbargos");
45	        valorMatricula = noNegativo(normalizar(valorMatricula, PESOS, "valorMatricula"), "valorMatricula");
46	        montoSolicitado = normalizar(montoSolicitado, PESOS, "montoSolicitado");
47	    }
48	
49	    private static void exigirRango(LocalDate fecha, String campo) {
50	        if (fecha.getYear() < ANIO_MINIMO || fecha.getYear() > ANIO_MAXIMO) {
51	            throw new SolicitudInvalidaException(campo + " debe estar entre los años 0001 y 9999");
52	        }
53	    }
54	
55	    private static BigDecimal normalizar(BigDecimal valor, int decimales, String campo) {
56	        Objects.requireNonNull(valor, () -> campo + " es obligatorio");
57	        if ((long) valor.precision() - valor.scale() > DIGITOS_ENTEROS) {
58	            throw new SolicitudInvalidaException(campo + " supera " + DIGITOS_ENTEROS + " dígitos enteros");
59	        }
60	        if (valor.scale() > ESCALA_MAXIMA) {
61	            throw new SolicitudInvalidaException(campo + " admite máximo " + decimales + " decimales");
62	        }
63	        try {
64	            return valor.setScale(decimales, RoundingMode.UNNECESSARY);
65	        } catch (ArithmeticException e) {
66	            throw new SolicitudInvalidaException(campo + " admite máximo " + decimales + " decimales");
67	        }
68	    }
69	
70	    private static BigDecimal noNegativo(BigDecimal valor, String campo) {
71	        if (valor.signum() < 0) {
72	            throw new SolicitudInvalidaException(campo + " no puede ser negativo");
73	        }
74	        return valor;
75	    }
76	}
77
```

### Herramienta: Read · 22:39:47

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/port/SimulacionQueryRepository.java
```

### Resultado · 22:39:47

```text
1	package co.com.proteccion.cis.retiros.domain.port;
2	
3	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
4	import java.util.Optional;
5	import java.util.UUID;
6	
7	/** Lado de lectura: busca simulaciones. */
8	public interface SimulacionQueryRepository {
9	
10	    Optional<Simulacion> buscarPorId(UUID id);
11	}
12
```

### Herramienta: Read · 22:39:47

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/port/SimulacionRepository.java
```

### Resultado · 22:39:47

```text
1	package co.com.proteccion.cis.retiros.domain.port;
2	
3	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
4	
5	/** Lado de escritura: guarda simulaciones. */
6	public interface SimulacionRepository {
7	
8	    void guardar(Simulacion simulacion);
9	}
10
```

### Herramienta: Read · 22:39:48

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/AplicacionConfig.java
```

### Resultado · 22:39:48

```text
1	package co.com.proteccion.cis.retiros.infrastructure.config;
2	
3	import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
4	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
5	import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
6	import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
7	import co.com.proteccion.cis.retiros.domain.port.SimulacionQueryRepository;
8	import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
9	import org.springframework.context.annotation.Bean;
10	import org.springframework.context.annotation.Configuration;
11	
12	@Configuration
13	public class AplicacionConfig {
14	
15	    @Bean
16	    SimularRetiroHandler simularRetiroHandler(CalendarioFestivosProvider calendario, SimulacionRepository repositorio) {
17	        return new SimularRetiroHandler(new SimuladorRetiro(), calendario, repositorio);
18	    }
19	
20	    @Bean
21	    ConsultarSimulacionHandler consultarSimulacionHandler(SimulacionQueryRepository repositorio) {
22	        return new ConsultarSimulacionHandler(repositorio);
23	    }
24	}
25
```

### Herramienta: Read · 22:39:49

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/package-info.java
```

### Resultado · 22:39:49

```text
1	/**
2	 * Creación de los beans de aplicación y dominio, que no llevan anotaciones de Spring.
3	 */
4	package co.com.proteccion.cis.retiros.infrastructure.config;
5
```

### Herramienta: Read · 22:39:49

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/persistence/JdbcSimulacionRepository.java
```

### Resultado · 22:39:50

```text
1	package co.com.proteccion.cis.retiros.infrastructure.persistence;
2	
3	import co.com.proteccion.cis.retiros.domain.model.CodigoResultado;
4	import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
5	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
6	import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
7	import co.com.proteccion.cis.retiros.domain.port.SimulacionQueryRepository;
8	import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
9	import java.sql.ResultSet;
10	import java.sql.SQLException;
11	import java.sql.Types;
12	import java.time.LocalDate;
13	import java.util.Optional;
14	import java.util.UUID;
15	import org.springframework.jdbc.core.simple.JdbcClient;
16	import org.springframework.stereotype.Repository;
17	
18	@Repository
19	public class JdbcSimulacionRepository implements SimulacionRepository, SimulacionQueryRepository {
20	
21	    private static final String INSERTAR = """
22	            INSERT INTO simulacion (id, fecha_radicacion, motivo, fecha_afiliacion, saldo_disponible, valor_embargos,
23	                                    valor_matricula, monto_solicitado, codigo_resultado, monto_aprobado,
24	                                    fecha_valoracion)
25	            VALUES (:id, :fechaRadicacion, :motivo, :fechaAfiliacion, :saldoDisponible, :valorEmbargos,
26	                    :valorMatricula, :montoSolicitado, :codigoResultado, :montoAprobado, :fechaValoracion)
27	            """;
28	    private static final String BUSCAR = """
29	            SELECT id, fecha_radicacion, motivo, fecha_afiliacion, saldo_disponible, valor_embargos,
30	                   valor_matricula, monto_solicitado, codigo_resultado, monto_aprobado, fecha_valoracion
31	            FROM simulacion
32	            WHERE id = :id
33	            """;
34	
35	    private final JdbcClient jdbc;
36	
37	    public JdbcSimulacionRepository(JdbcClient jdbc) {
38	        this.jdbc = jdbc;
39	    }
40	
41	    @Override
42	    public void guardar(Simulacion simulacion) {
43	        SolicitudRetiro solicitud = simulacion.solicitud();
44	        ResultadoSimulacion resultado = simulacion.resultado();
45	        jdbc.sql(INSERTAR)
46	                .param("id", simulacion.id())
47	                .param("fechaRadicacion", solicitud.fechaRadicacion())
48	                .param("motivo", solicitud.motivo())
49	                .param("fechaAfiliacion", solicitud.fechaAfiliacion())
50	                .param("saldoDisponible", solicitud.saldoDisponible())
51	                .param("valorEmbargos", solicitud.valorEmbargos())
52	                .param("valorMatricula", solicitud.valorMatricula())
53	                .param("montoSolicitado", solicitud.montoSolicitado())
54	                .param("codigoResultado", resultado.codigo().name())
55	                .param("montoAprobado", resultado.montoAprobado())
56	                .param("fechaValoracion", resultado.fechaValoracion(), Types.DATE)
57	                .update();
58	    }
59	
60	    @Override
61	    public Optional<Simulacion> buscarPorId(UUID id) {
62	        return jdbc.sql(BUSCAR).param("id", id).query(JdbcSimulacionRepository::mapear).optional();
63	    }
64	
65	    private static Simulacion mapear(ResultSet fila, int numero) throws SQLException {
66	        return new Simulacion(
67	                fila.getObject("id", UUID.class),
68	                new SolicitudRetiro(
69	                        fila.getObject("fecha_radicacion", LocalDate.class),
70	                        fila.getString("motivo"),
71	                        fila.getObject("fecha_afiliacion", LocalDate.class),
72	                        fila.getBigDecimal("saldo_disponible"),
73	                        fila.getBigDecimal("valor_embargos"),
74	                        fila.getBigDecimal("valor_matricula"),
75	                        fila.getBigDecimal("monto_solicitado")),
76	                new ResultadoSimulacion(
77	                        CodigoResultado.valueOf(fila.getString("codigo_resultado")),
78	                        fila.getBigDecimal("monto_aprobado"),
79	                        fila.getObject("fecha_valoracion", LocalDate.class)));
80	    }
81	}
82
```

### Herramienta: Read · 22:39:50

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErrores.java
```

### Resultado · 22:39:50

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.application.query.SimulacionNoEncontradaException;
4	import co.com.proteccion.cis.retiros.domain.model.CalendarioNoDisponibleException;
5	import co.com.proteccion.cis.retiros.domain.model.SolicitudInvalidaException;
6	import java.util.UUID;
7	import java.util.stream.Collectors;
8	import org.slf4j.Logger;
9	import org.slf4j.LoggerFactory;
10	import org.springframework.http.HttpHeaders;
11	import org.springframework.http.HttpStatus;
12	import org.springframework.http.HttpStatusCode;
13	import org.springframework.http.ProblemDetail;
14	import org.springframework.http.ResponseEntity;
15	import org.springframework.validation.FieldError;
16	import org.springframework.web.bind.MethodArgumentNotValidException;
17	import org.springframework.web.bind.annotation.ExceptionHandler;
18	import org.springframework.web.bind.annotation.RestControllerAdvice;
19	import org.springframework.web.context.request.WebRequest;
20	import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
21	
22	/** Convierte los errores en application/problem+json sin exponer detalles internos. */
23	@RestControllerAdvice
24	class ManejadorErrores extends ResponseEntityExceptionHandler {
25	
26	    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);
27	
28	    @ExceptionHandler
29	    ProblemDetail solicitudInvalida(SolicitudInvalidaException e) {
30	        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
31	    }
32	
33	    @ExceptionHandler
34	    ProblemDetail calendarioNoDisponible(CalendarioNoDisponibleException e) {
35	        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
36	    }
37	
38	    @ExceptionHandler
39	    ProblemDetail simulacionNoEncontrada(SimulacionNoEncontradaException e) {
40	        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
41	        problema.setProperty("codigoResultado", SimulacionNoEncontradaException.CODIGO);
42	        return problema;
43	    }
44	
45	    /**
46	     * El mensaje de la excepción no se registra: PostgreSQL incluye en él la fila rechazada, con los montos.
47	     * El identificador del incidente permite relacionar la respuesta con el log.
48	     */
49	    @ExceptionHandler
50	    ProblemDetail errorInesperado(Exception e) {
51	        UUID incidente = UUID.randomUUID();
52	        Throwable causa = e;
53	        while (causa.getCause() != null && causa.getCause() != causa) {
54	            causa = causa.getCause();
55	        }
56	        StackTraceElement[] traza = causa.getStackTrace();
57	        LOG.error("Error inesperado incidente={} tipo={} causa={} en={}", incidente, e.getClass().getName(),
58	                causa.getClass().getName(), traza.length == 0 ? "desconocido" : traza[0]);
59	        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
60	                "No se pudo procesar la solicitud");
61	        problema.setProperty("incidente", incidente);
62	        return problema;
63	    }
64	
65	    @Override
66	    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
67	            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
68	        String campos = e.getBindingResult().getFieldErrors().stream()
69	                .map(FieldError::getField).distinct().sorted().collect(Collectors.joining(", "));
70	        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Campos obligatorios ausentes: " + campos);
71	        return handleExceptionInternal(e, problema, headers, status, request);
72	    }
73	}
74
```

### Herramienta: Read · 22:39:51

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ResultadoSimulacionResponse.java
```

### Resultado · 22:39:51

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
4	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
5	import java.math.BigDecimal;
6	import java.time.LocalDate;
7	import java.util.UUID;
8	
9	/** Respuesta del POST. */
10	record ResultadoSimulacionResponse(
11	        UUID id,
12	        String codigoResultado,
13	        BigDecimal montoAprobado,
14	        LocalDate fechaValoracion) {
15	
16	    static ResultadoSimulacionResponse de(Simulacion simulacion) {
17	        ResultadoSimulacion resultado = simulacion.resultado();
18	        return new ResultadoSimulacionResponse(simulacion.id(), resultado.codigo().name(), resultado.montoAprobado(),
19	                resultado.fechaValoracion());
20	    }
21	}
22
```

### Herramienta: Read · 22:39:52

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionCommandController.java
```

### Resultado · 22:39:52

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.application.command.SimularRetiroCommand;
4	import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
5	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
6	import jakarta.validation.Valid;
7	import java.net.URI;
8	import org.springframework.http.ResponseEntity;
9	import org.springframework.web.bind.annotation.PostMapping;
10	import org.springframework.web.bind.annotation.RequestBody;
11	import org.springframework.web.bind.annotation.RestController;
12	
13	@RestController
14	class SimulacionCommandController {
15	
16	    static final String RUTA = "/api/v1/retiros-parciales/simulaciones";
17	
18	    private final SimularRetiroHandler handler;
19	
20	    SimulacionCommandController(SimularRetiroHandler handler) {
21	        this.handler = handler;
22	    }
23	
24	    @PostMapping(RUTA)
25	    ResponseEntity<ResultadoSimulacionResponse> simular(@Valid @RequestBody SimularRetiroRequest request) {
26	        Simulacion simulacion = handler.handle(new SimularRetiroCommand(request.aDominio()));
27	        return ResponseEntity.created(URI.create(RUTA + "/" + simulacion.id()))
28	                .body(ResultadoSimulacionResponse.de(simulacion));
29	    }
30	}
31
```

### Herramienta: Read · 22:39:52

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionQueryController.java
```

### Resultado · 22:39:52

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
4	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionQuery;
5	import co.com.proteccion.cis.retiros.domain.model.SolicitudInvalidaException;
6	import java.util.UUID;
7	import org.springframework.web.bind.annotation.GetMapping;
8	import org.springframework.web.bind.annotation.PathVariable;
9	import org.springframework.web.bind.annotation.RestController;
10	
11	@RestController
12	class SimulacionQueryController {
13	
14	    private final ConsultarSimulacionHandler handler;
15	
16	    SimulacionQueryController(ConsultarSimulacionHandler handler) {
17	        this.handler = handler;
18	    }
19	
20	    @GetMapping(SimulacionCommandController.RUTA + "/{id}")
21	    SimulacionResponse consultar(@PathVariable String id) {
22	        return SimulacionResponse.de(handler.handle(new ConsultarSimulacionQuery(aUuid(id))));
23	    }
24	
25	    /** UUID.fromString acepta formas abreviadas como 1-1-1-1-1; aquí se exige la forma completa. */
26	    private static UUID aUuid(String id) {
27	        try {
28	            UUID uuid = UUID.fromString(id);
29	            if (uuid.toString().equalsIgnoreCase(id)) {
30	                return uuid;
31	            }
32	        } catch (IllegalArgumentException e) {
33	            // Se informa abajo, igual que la forma abreviada.
34	        }
35	        throw new SolicitudInvalidaException("id debe ser un UUID");
36	    }
37	}
38
```

### Herramienta: Read · 22:39:53

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionResponse.java
```

### Resultado · 22:39:53

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
4	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
5	import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
6	import java.math.BigDecimal;
7	import java.time.LocalDate;
8	import java.util.UUID;
9	
10	/** Respuesta del GET: datos de entrada y resultado. */
11	record SimulacionResponse(
12	        UUID id,
13	        LocalDate fechaRadicacion,
14	        String motivo,
15	        LocalDate fechaAfiliacion,
16	        BigDecimal saldoDisponible,
17	        BigDecimal valorEmbargos,
18	        BigDecimal valorMatricula,
19	        BigDecimal montoSolicitado,
20	        String codigoResultado,
21	        BigDecimal montoAprobado,
22	        LocalDate fechaValoracion) {
23	
24	    static SimulacionResponse de(Simulacion simulacion) {
25	        SolicitudRetiro solicitud = simulacion.solicitud();
26	        ResultadoSimulacion resultado = simulacion.resultado();
27	        return new SimulacionResponse(simulacion.id(), solicitud.fechaRadicacion(), solicitud.motivo(),
28	                solicitud.fechaAfiliacion(), solicitud.saldoDisponible(), solicitud.valorEmbargos(),
29	                solicitud.valorMatricula(), solicitud.montoSolicitado(), resultado.codigo().name(),
30	                resultado.montoAprobado(), resultado.fechaValoracion());
31	    }
32	}
33
```

### Herramienta: Read · 22:39:54

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimularRetiroRequest.java
```

### Resultado · 22:39:54

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.domain.model.SolicitudInvalidaException;
4	import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
5	import com.fasterxml.jackson.annotation.JsonFormat;
6	import com.fasterxml.jackson.annotation.OptBoolean;
7	import jakarta.validation.constraints.NotNull;
8	import java.math.BigDecimal;
9	import java.time.LocalDate;
10	
11	/** Cuerpo del POST. Aquí se exige la presencia de los campos; los rangos los valida el dominio. */
12	record SimularRetiroRequest(
13	        @NotNull @JsonFormat(pattern = FECHA_ISO, lenient = OptBoolean.FALSE) LocalDate fechaRadicacion,
14	        @NotNull String motivo,
15	        @NotNull @JsonFormat(pattern = FECHA_ISO, lenient = OptBoolean.FALSE) LocalDate fechaAfiliacion,
16	        @NotNull BigDecimal saldoDisponible,
17	        @NotNull BigDecimal valorEmbargos,
18	        BigDecimal valorMatricula,
19	        @NotNull BigDecimal montoSolicitado) {
20	
21	    private static final String FECHA_ISO = "uuuu-MM-dd";
22	    private static final String EDUCACION = "ED";
23	
24	    SolicitudRetiro aDominio() {
25	        if (valorMatricula == null && EDUCACION.equals(motivo)) {
26	            throw new SolicitudInvalidaException("valorMatricula es obligatorio para el motivo ED");
27	        }
28	        return new SolicitudRetiro(fechaRadicacion, motivo, fechaAfiliacion, saldoDisponible, valorEmbargos,
29	                valorMatricula == null ? BigDecimal.ZERO : valorMatricula, montoSolicitado);
30	    }
31	}
32
```

### Herramienta: Read · 22:39:55

**file_path:**

```
[repo]/service/src/main/resources/db/migration/V2__simulacion.sql
```

### Resultado · 22:39:55

```text
1	-- Simulaciones evaluadas, aprobadas o rechazadas (secciones 5 y 6 de spec/spec.md).
2	CREATE TABLE simulacion (
3	    id               UUID          PRIMARY KEY,
4	    fecha_radicacion DATE          NOT NULL,
5	    motivo           VARCHAR(2)    NOT NULL,
6	    fecha_afiliacion DATE          NOT NULL,
7	    saldo_disponible NUMERIC(15,2) NOT NULL CHECK (saldo_disponible >= 0),
8	    valor_embargos   NUMERIC(15,2) NOT NULL CHECK (valor_embargos >= 0),
9	    valor_matricula  NUMERIC(13,0) NOT NULL CHECK (valor_matricula >= 0),
10	    monto_solicitado NUMERIC(13,0) NOT NULL,
11	    codigo_resultado VARCHAR(3)    NOT NULL,
12	    monto_aprobado   NUMERIC(13,0) NOT NULL CHECK (monto_aprobado >= 0),
13	    fecha_valoracion DATE
14	);
15
```

### Herramienta: Read · 22:39:55

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/application/SimulacionHandlersTest.java
```

### Resultado · 22:39:55

```text
1	package co.com.proteccion.cis.retiros.application;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.assertj.core.api.Assertions.assertThatThrownBy;
5	
6	import co.com.proteccion.cis.retiros.application.command.SimularRetiroCommand;
7	import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
8	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
9	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionQuery;
10	import co.com.proteccion.cis.retiros.application.query.SimulacionNoEncontradaException;
11	import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
12	import co.com.proteccion.cis.retiros.domain.model.CalendarioNoDisponibleException;
13	import co.com.proteccion.cis.retiros.domain.model.CodigoResultado;
14	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
15	import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
16	import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
17	import java.math.BigDecimal;
18	import java.time.LocalDate;
19	import java.util.HashMap;
20	import java.util.List;
21	import java.util.Map;
22	import java.util.Optional;
23	import java.util.UUID;
24	import org.junit.jupiter.api.DisplayName;
25	import org.junit.jupiter.api.Test;
26	
27	class SimulacionHandlersTest {
28	
29	    private final Map<UUID, Simulacion> guardadas = new HashMap<>();
30	    private final CalendarioFestivos calendario = new CalendarioFestivos(List.of(LocalDate.parse("2025-01-01")));
31	    private final SimularRetiroHandler comando = new SimularRetiroHandler(
32	            new SimuladorRetiro(), () -> calendario, s -> guardadas.put(s.id(), s));
33	    private final ConsultarSimulacionHandler consulta =
34	            new ConsultarSimulacionHandler(id -> Optional.ofNullable(guardadas.get(id)));
35	
36	    @Test
37	    @DisplayName("Guarda la simulación aprobada y la consulta la devuelve igual")
38	    void guardaYConsulta() {
39	        Simulacion simulacion = comando.handle(new SimularRetiroCommand(solicitud("2025-09-24", "VI")));
40	
41	        assertThat(simulacion.resultado().codigo()).isEqualTo(CodigoResultado.A00);
42	        assertThat(consulta.handle(new ConsultarSimulacionQuery(simulacion.id()))).isEqualTo(simulacion);
43	    }
44	
45	    @Test
46	    @DisplayName("También guarda los rechazos")
47	    void guardaRechazos() {
48	        Simulacion simulacion = comando.handle(new SimularRetiroCommand(solicitud("2025-09-24", "CA")));
49	
50	        assertThat(guardadas).containsEntry(simulacion.id(), simulacion);
51	        assertThat(simulacion.resultado().codigo()).isEqualTo(CodigoResultado.R01);
52	    }
53	
54	    @Test
55	    @DisplayName("Cada llamada crea una simulación distinta")
56	    void noEsIdempotente() {
57	        SimularRetiroCommand mismo = new SimularRetiroCommand(solicitud("2025-09-24", "VI"));
58	        comando.handle(mismo);
59	        comando.handle(mismo);
60	
61	        assertThat(guardadas).hasSize(2);
62	    }
63	
64	    @Test
65	    @DisplayName("Si falta el calendario no guarda nada")
66	    void sinCalendarioNoGuarda() {
67	        SimularRetiroCommand sinFestivos = new SimularRetiroCommand(solicitud("2030-07-30", "VI"));
68	
69	        assertThatThrownBy(() -> comando.handle(sinFestivos)).isInstanceOf(CalendarioNoDisponibleException.class);
70	        assertThat(guardadas).isEmpty();
71	    }
72	
73	    @Test
74	    @DisplayName("Consultar un id inexistente falla de forma explícita")
75	    void inexistente() {
76	        ConsultarSimulacionQuery inexistente = new ConsultarSimulacionQuery(UUID.randomUUID());
77	
78	        assertThatThrownBy(() -> consulta.handle(inexistente)).isInstanceOf(SimulacionNoEncontradaException.class);
79	    }
80	
81	    private static SolicitudRetiro solicitud(String radicacion, String motivo) {
82	        return new SolicitudRetiro(LocalDate.parse(radicacion), motivo, LocalDate.parse("2010-01-01"),
83	                new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("100"));
84	    }
85	}
86
```

### Herramienta: Read · 22:39:56

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErroresTest.java
```

### Resultado · 22:39:56

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
5	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
6	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
7	
8	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
9	import java.sql.SQLException;
10	import org.junit.jupiter.api.DisplayName;
11	import org.junit.jupiter.api.Test;
12	import org.junit.jupiter.api.extension.ExtendWith;
13	import org.springframework.boot.test.system.CapturedOutput;
14	import org.springframework.boot.test.system.OutputCaptureExtension;
15	import org.springframework.dao.DataIntegrityViolationException;
16	import org.springframework.test.web.servlet.MockMvc;
17	import org.springframework.test.web.servlet.setup.MockMvcBuilders;
18	
19	@ExtendWith(OutputCaptureExtension.class)
20	class ManejadorErroresTest {
21	
22	    @Test
23	    @DisplayName("Un error de base de datos no expone montos ni SQL en la respuesta ni en los logs")
24	    void errorInesperadoSinDetalles(CapturedOutput salida) throws Exception {
25	        ConsultarSimulacionHandler falla = new ConsultarSimulacionHandler(id -> {
26	            throw new DataIntegrityViolationException("INSERT INTO simulacion",
27	                    new SQLException("Failing row contains (VI, 150847591.79)"));
28	        });
29	        MockMvc mvc = MockMvcBuilders.standaloneSetup(new SimulacionQueryController(falla))
30	                .setControllerAdvice(new ManejadorErrores())
31	                .build();
32	
33	        String cuerpo = mvc.perform(get(SimulacionCommandController.RUTA + "/00000000-0000-4000-8000-000000000000"))
34	                .andExpect(status().isInternalServerError())
35	                .andExpect(jsonPath("$.incidente").exists())
36	                .andReturn().getResponse().getContentAsString();
37	
38	        assertThat(cuerpo).doesNotContain("INSERT", "150847591.79", "Exception");
39	        assertThat(salida.getAll())
40	                .contains("Error inesperado", "java.sql.SQLException")
41	                .doesNotContain("INSERT INTO", "150847591.79");
42	    }
43	}
44
```

### Herramienta: Read · 22:39:57

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionesApiTest.java
```

### Resultado · 22:39:57

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.hamcrest.Matchers.containsString;
5	import static org.hamcrest.Matchers.nullValue;
6	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
7	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
8	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
9	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
10	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
11	
12	import com.fasterxml.jackson.databind.JsonNode;
13	import com.fasterxml.jackson.databind.ObjectMapper;
14	import com.fasterxml.jackson.databind.node.ObjectNode;
15	import org.junit.jupiter.api.DisplayName;
16	import org.junit.jupiter.api.Test;
17	import org.junit.jupiter.params.ParameterizedTest;
18	import org.junit.jupiter.params.provider.CsvSource;
19	import org.junit.jupiter.params.provider.ValueSource;
20	import org.springframework.beans.factory.annotation.Autowired;
21	import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
22	import org.springframework.boot.test.context.SpringBootTest;
23	import org.springframework.http.MediaType;
24	import org.springframework.jdbc.core.simple.JdbcClient;
25	import org.springframework.test.context.ActiveProfiles;
26	import org.springframework.test.web.servlet.MockMvc;
27	import org.springframework.test.web.servlet.MvcResult;
28	import org.springframework.test.web.servlet.ResultActions;
29	
30	/** Contrato HTTP de la sección 6 de spec/spec.md, con base de datos real. */
31	@SpringBootTest
32	@AutoConfigureMockMvc
33	@ActiveProfiles("test")
34	class SimulacionesApiTest {
35	
36	    private static final String RUTA = "/api/v1/retiros-parciales/simulaciones";
37	    private static final String C001 = """
38	            {"fechaRadicacion": "2025-09-24", "motivo": "VI", "fechaAfiliacion": "2009-03-28",
39	             "saldoDisponible": 150847591.79, "valorEmbargos": 41071678.71, "valorMatricula": 0,
40	             "montoSolicitado": 107668404}""";
41	
42	    @Autowired
43	    private MockMvc mvc;
44	    @Autowired
45	    private ObjectMapper json;
46	    @Autowired
47	    private JdbcClient jdbc;
48	
49	    @Test
50	    @DisplayName("POST crea la simulación y GET devuelve la entrada y el resultado")
51	    void creaYConsulta() throws Exception {
52	        MvcResult creada = crear(C001)
53	                .andExpect(status().isCreated())
54	                .andExpect(jsonPath("$.codigoResultado").value("A01"))
55	                .andExpect(jsonPath("$.montoAprobado").value(98798322))
56	                .andExpect(jsonPath("$.fechaValoracion").value("2025-09-24"))
57	                .andReturn();
58	        String id = json.readTree(creada.getResponse().getContentAsString()).get("id").asText();
59	        String location = creada.getResponse().getHeader("Location");
60	        assertThat(location).isEqualTo(RUTA + "/" + id);
61	
62	        MvcResult consultada = mvc.perform(get(location)).andExpect(status().isOk()).andReturn();
63	
64	        ObjectNode esperado = (ObjectNode) json.readTree(C001);
65	        esperado.put("id", id).put("codigoResultado", "A01").put("montoAprobado", 98798322)
66	                .put("fechaValoracion", "2025-09-24");
67	        JsonNode obtenido = json.readTree(consultada.getResponse().getContentAsString());
68	        assertThat(obtenido).isEqualTo(esperado);
69	    }
70	
71	    @Test
72	    @DisplayName("Un rechazo también se guarda, con monto 0 y sin fecha")
73	    void guardaRechazos() throws Exception {
74	        MvcResult creada = crear(con("motivo", "\"CA\""))
75	                .andExpect(status().isCreated())
76	                .andExpect(jsonPath("$.codigoResultado").value("R01"))
77	                .andExpect(jsonPath("$.montoAprobado").value(0))
78	                .andExpect(jsonPath("$.fechaValoracion").value(nullValue()))
79	                .andReturn();
80	
81	        mvc.perform(get(creada.getResponse().getHeader("Location")))
82	                .andExpect(status().isOk())
83	                .andExpect(jsonPath("$.motivo").value("CA"))
84	                .andExpect(jsonPath("$.codigoResultado").value("R01"))
85	                .andExpect(jsonPath("$.fechaValoracion").value(nullValue()));
86	    }
87	
88	    @ParameterizedTest
89	    @CsvSource({"VI,0,R04", "VI,-50000,R04", "CA,1000000,R01", "XX,0,R04"})
90	    @DisplayName("Los rechazos de negocio responden 201, no 400")
91	    void rechazosDeNegocio(String motivo, String monto, String codigo) throws Exception {
92	        ObjectNode cuerpo = (ObjectNode) json.readTree(con("montoSolicitado", monto));
93	        crear(cuerpo.put("motivo", motivo).toString())
94	                .andExpect(status().isCreated())
95	                .andExpect(jsonPath("$.codigoResultado").value(codigo))
96	                .andExpect(jsonPath("$.montoAprobado").value(0));
97	    }
98	
99	    @ParameterizedTest
100	    @ValueSource(strings = {"fechaRadicacion", "motivo", "fechaAfiliacion", "saldoDisponible", "valorEmbargos",
101	        "montoSolicitado"})
102	    @DisplayName("Un campo obligatorio ausente responde 400 y lo identifica")
103	    void campoObligatorioAusente(String campo) throws Exception {
104	        esperarError400(crear(sin(C001, campo))).andExpect(content().string(containsString(campo)));
105	    }
106	
107	    @Test
108	    @DisplayName("La matrícula solo es obligatoria para ED")
109	    void matriculaObligatoriaSoloEnEducacion() throws Exception {
110	        crear(sin(C001, "valorMatricula")).andExpect(status().isCreated());
111	        esperarError400(crear(sin(con("motivo", "\"ED\""), "valorMatricula")))
112	                .andExpect(content().string(containsString("valorMatricula")));
113	    }
114	
115	    @ParameterizedTest
116	    @CsvSource(delimiter = '|', value = {
117	        "saldoDisponible | -1",
118	        "saldoDisponible | 1.001",
119	        "saldoDisponible | 10000000000000",
120	        "saldoDisponible | 1E-100000000",
121	        "saldoDisponible | 1E+2147483647",
122	        "saldoDisponible | \"1000\"",
123	        "valorEmbargos   | \"abc\"",
124	        "montoSolicitado | 1.5",
125	        "motivo          | \"VIVIENDA\"",
126	        "motivo          | \"\"",
127	        "motivo          | \"\\u0000\"",
128	        "motivo          | \"\\uD800\"",
129	        "fechaRadicacion | \"2025-02-30\"",
130	        "fechaRadicacion | \"24/09/2025\"",
131	        "fechaRadicacion | 20000",
132	        "fechaRadicacion | \"+999999999-12-31\"",
133	        "fechaAfiliacion | \"0000-01-01\""
134	    })
135	    @DisplayName("Un formato inválido o un valor fuera de rango responde 400")
136	    void valorInvalido(String campo, String valor) throws Exception {
137	        esperarError400(crear(con(campo, valor)));
138	    }
139	
140	    @ParameterizedTest
141	    @ValueSource(strings = {"", "{", "[]", "null"})
142	    @DisplayName("Un cuerpo que no es una solicitud responde 400")
143	    void cuerpoInvalido(String cuerpo) throws Exception {
144	        esperarError400(crear(cuerpo));
145	    }
146	
147	    @Test
148	    @DisplayName("Un año sin festivos cargados responde 422 y no guarda nada")
149	    void calendarioNoDisponible() throws Exception {
150	        long antes = contar();
[… 54 líneas omitidas]
```

### Herramienta: Read · 22:39:57

**file_path:**

```
[repo]/service/src/main/resources/application.yml
```

### Resultado · 22:39:57

```text
1	spring:
2	  application:
3	    name: retiros-parciales
4	  datasource:
5	    url: ${DB_URL:jdbc:postgresql://localhost:5432/retiros}
6	    username: ${DB_USER}
7	    password: ${DB_PASSWORD}
8	  flyway:
9	    enabled: true
10	  jackson:
11	    mapper:
12	      allow-coercion-of-scalars: false
13	
14	server:
15	  port: 8080
16	
17	management:
18	  endpoints:
19	    web:
20	      exposure:
21	        include: health,info
22
```

### Herramienta: Read · 22:39:58

**file_path:**

```
[repo]/service/pom.xml
```

### Resultado · 22:39:58

```text
1	<?xml version="1.0" encoding="UTF-8"?>
2	<project xmlns="http://maven.apache.org/POM/4.0.0"
3	         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
4	         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
5	    <modelVersion>4.0.0</modelVersion>
6	
7	    <parent>
8	        <groupId>org.springframework.boot</groupId>
9	        <artifactId>spring-boot-starter-parent</artifactId>
10	        <version>3.3.5</version>
11	        <relativePath/>
12	    </parent>
13	
14	    <groupId>co.com.proteccion.cis</groupId>
15	    <artifactId>retiros-parciales</artifactId>
16	    <version>0.1.0-SNAPSHOT</version>
17	    <name>retiros-parciales</name>
18	    <description>Simulación de retiro parcial de cesantías (modernización RETCES01) — prueba técnica CIS</description>
19	
20	    <properties>
21	        <java.version>21</java.version>
22	    </properties>
23	
24	    <dependencies>
25	        <dependency>
26	            <groupId>org.springframework.boot</groupId>
27	            <artifactId>spring-boot-starter-web</artifactId>
28	        </dependency>
29	        <dependency>
30	            <groupId>org.springframework.boot</groupId>
31	            <artifactId>spring-boot-starter-validation</artifactId>
32	        </dependency>
33	        <dependency>
34	            <groupId>org.springframework.boot</groupId>
35	            <artifactId>spring-boot-starter-jdbc</artifactId>
36	        </dependency>
37	        <dependency>
38	            <groupId>org.springframework.boot</groupId>
39	            <artifactId>spring-boot-starter-actuator</artifactId>
40	        </dependency>
41	        <dependency>
42	            <groupId>org.flywaydb</groupId>
43	            <artifactId>flyway-core</artifactId>
44	        </dependency>
45	        <dependency>
46	            <groupId>org.flywaydb</groupId>
47	            <artifactId>flyway-database-postgresql</artifactId>
48	        </dependency>
49	        <dependency>
50	            <groupId>org.postgresql</groupId>
51	            <artifactId>postgresql</artifactId>
52	            <scope>runtime</scope>
53	        </dependency>
54	
55	        <dependency>
56	            <groupId>org.springframework.boot</groupId>
57	            <artifactId>spring-boot-starter-test</artifactId>
58	            <scope>test</scope>
59	        </dependency>
60	        <dependency>
61	            <groupId>com.h2database</groupId>
62	            <artifactId>h2</artifactId>
63	            <scope>test</scope>
64	        </dependency>
65	    </dependencies>
66	
67	    <build>
68	        <plugins>
69	            <plugin>
70	                <groupId>org.springframework.boot</groupId>
71	                <artifactId>spring-boot-maven-plugin</artifactId>
72	            </plugin>
73	            <plugin>
74	                <groupId>org.jacoco</groupId>
75	                <artifactId>jacoco-maven-plugin</artifactId>
76	                <version>0.8.12</version>
77	                <executions>
78	                    <execution>
79	                        <goals><goal>prepare-agent</goal></goals>
80	                    </execution>
81	                    <execution>
82	                        <id>report</id>
83	                        <phase>verify</phase>
84	                        <goals><goal>report</goal></goals>
85	                    </execution>
86	                </executions>
87	            </plugin>
88	        </plugins>
89	    </build>
90	</project>
91
```

### Herramienta: Bash · 22:39:59

List versioned service files

```bash
git show --stat --format=%H HEAD && for f in $(git diff --name-only 4b825dc642cb6eb9a060e54bf8d69288fbee4904 HEAD -- service/src | grep -v -e '\.csv$'); do echo "=== $f"; done
```

### Resultado · 22:39:59

```text
532bde31c631bf8595968d452155c0dc2da3c6fa

 AI_LOG.md                                          |   4 +
 CLAUDE.md                                          |   1 +
 reports/paridad.md                                 | 100 ++++++++++++
 .../retiros/domain/model/CalendarioFestivos.java   |  43 ++++++
 .../model/CalendarioNoDisponibleException.java     |   9 ++
 .../cis/retiros/domain/model/CodigoResultado.java  |  17 ++
 .../retiros/domain/model/ResultadoSimulacion.java  |  12 ++
 .../cis/retiros/domain/model/SimuladorRetiro.java  |  52 +++++++
 .../cis/retiros/domain/model/SolicitudRetiro.java  |  62 ++++++++
 .../domain/port/CalendarioFestivosProvider.java    |   9 ++
 .../calendar/CsvCalendarioFestivosProvider.java    |  38 +++++
 .../infrastructure/calendar/package-info.java      |   4 +
 .../resources/calendario/festivos-colombia.csv     |  54 +++++++
 .../retiros/domain/model/SimuladorRetiroTest.java  | 171 +++++++++++++++++++++
 .../retiros/domain/model/SolicitudRetiroTest.java  |  83 ++++++++++
 .../CsvCalendarioFestivosProviderTest.java         |  34 ++++
 .../retiros/paridad/ParidadCasosDoradosTest.java   |  86 +++++++++++
 .../resources/paridad/diferencias-esperadas.csv    |  34 ++++
 18 files changed, 813 insertions(+)
=== service/src/main/java/co/com/proteccion/cis/retiros/RetirosParcialesApplication.java
=== service/src/main/java/co/com/proteccion/cis/retiros/application/command/package-info.java
=== service/src/main/java/co/com/proteccion/cis/retiros/application/query/package-info.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioFestivos.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioNoDisponibleException.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CodigoResultado.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/ResultadoSimulacion.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiro.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/model/package-info.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/port/CalendarioFestivosProvider.java
=== service/src/main/java/co/com/proteccion/cis/retiros/domain/port/package-info.java
=== service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProvider.java
=== service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/package-info.java
=== service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/persistence/package-info.java
=== service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/package-info.java
=== service/src/main/resources/application.yml
=== service/src/main/resources/db/migration/V1__esquema_inicial.sql
=== service/src/test/java/co/com/proteccion/cis/retiros/RetirosParcialesApplicationTests.java
=== service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiroTest.java
=== service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
=== service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProviderTest.java
=== service/src/test/java/co/com/proteccion/cis/retiros/paridad/ParidadCasosDoradosTest.java
=== service/src/test/resources/application-test.yml
```

### Herramienta: Bash · 22:40:04

Show committed domain and config dependencies

```bash
B=service/src/main/java/co/com/proteccion/cis/retiros; for f in domain/model/SimuladorRetiro.java domain/model/CalendarioFestivos.java domain/model/CalendarioNoDisponibleException.java domain/model/ResultadoSimulacion.java infrastructure/calendar/CsvCalendarioFestivosProvider.java; do echo "== $f"; git show HEAD:$B/$f; done; echo == V1; git show HEAD:service/src/main/resources/db/migration/V1__esquema_inicial.sql; echo == testyml; git show HEAD:service/src/test/resources/application-test.yml; git show HEAD:service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
```

### Resultado · 22:40:04

```text
== domain/model/SimuladorRetiro.java
package co.com.proteccion.cis.retiros.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Reglas RN-01 a RN-11 de spec/spec.md. El primer rechazo termina la evaluación. */
public final class SimuladorRetiro {

    private static final String VIVIENDA = "VI";
    private static final String EDUCACION = "ED";
    private static final BigDecimal PORCENTAJE_MAXIMO = new BigDecimal("0.90");
    private static final int ANIOS_MINIMOS_VIVIENDA = 1;
    private static final int DIA_CORTE = 25;

    /**
     * @throws CalendarioNoDisponibleException si la valoración necesita un año sin festivos cargados
     */
    public ResultadoSimulacion simular(SolicitudRetiro solicitud, CalendarioFestivos calendario) {
        if (solicitud.montoSolicitado().signum() <= 0) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R04);
        }
        boolean esVivienda = VIVIENDA.equals(solicitud.motivo());
        if (!esVivienda && !EDUCACION.equals(solicitud.motivo())) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R01);
        }
        BigDecimal neto = solicitud.saldoDisponible().subtract(solicitud.valorEmbargos());
        if (neto.signum() <= 0) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R03);
        }
        if (esVivienda && !cumpleAntiguedad(solicitud)) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R02);
        }

        BigDecimal maximo = neto.multiply(PORCENTAJE_MAXIMO).setScale(0, RoundingMode.HALF_UP);
        BigDecimal tope = esVivienda ? maximo : maximo.min(solicitud.valorMatricula());
        BigDecimal aprobado = solicitud.montoSolicitado().min(tope);
        CodigoResultado codigo = aprobado.compareTo(solicitud.montoSolicitado()) == 0
                ? CodigoResultado.A00
                : CodigoResultado.A01;
        return new ResultadoSimulacion(codigo, aprobado, fechaValoracion(solicitud.fechaRadicacion(), calendario));
    }

    private static boolean cumpleAntiguedad(SolicitudRetiro solicitud) {
        LocalDate aniversario = solicitud.fechaAfiliacion().plusYears(ANIOS_MINIMOS_VIVIENDA);
        return !solicitud.fechaRadicacion().isBefore(aniversario);
    }

    private static LocalDate fechaValoracion(LocalDate radicacion, CalendarioFestivos calendario) {
        return radicacion.getDayOfMonth() > DIA_CORTE ? calendario.siguienteDiaHabil(radicacion) : radicacion;
    }
}
== domain/model/CalendarioFestivos.java
package co.com.proteccion.cis.retiros.domain.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/** Festivos conocidos. Un año se considera cargado si tiene al menos un festivo. */
public final class CalendarioFestivos {

    private final Set<LocalDate> festivos;
    private final Set<Integer> aniosCargados;

    public CalendarioFestivos(Collection<LocalDate> festivos) {
        this.festivos = Set.copyOf(festivos);
        this.aniosCargados = this.festivos.stream().map(LocalDate::getYear).collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Primer día hábil estrictamente posterior a la fecha.
     *
     * @throws CalendarioNoDisponibleException si el cálculo llega a un año sin festivos cargados
     */
    public LocalDate siguienteDiaHabil(LocalDate fecha) {
        LocalDate candidata = fecha.plusDays(1);
        while (!esHabil(candidata)) {
            candidata = candidata.plusDays(1);
        }
        return candidata;
    }

    private boolean esHabil(LocalDate fecha) {
        DayOfWeek dia = fecha.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            return false;
        }
        if (!aniosCargados.contains(fecha.getYear())) {
            throw new CalendarioNoDisponibleException(fecha.getYear());
        }
        return !festivos.contains(fecha);
    }
}
== domain/model/CalendarioNoDisponibleException.java
package co.com.proteccion.cis.retiros.domain.model;

/** Se necesita saber si un día es hábil en un año sin festivos cargados. */
public class CalendarioNoDisponibleException extends RuntimeException {

    public CalendarioNoDisponibleException(int anio) {
        super("No hay festivos cargados para el año " + anio);
    }
}
== domain/model/ResultadoSimulacion.java
package co.com.proteccion.cis.retiros.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Resultado de una simulación. {@code fechaValoracion} es {@code null} en los rechazos (RN-11). */
public record ResultadoSimulacion(CodigoResultado codigo, BigDecimal montoAprobado, LocalDate fechaValoracion) {

    static ResultadoSimulacion rechazado(CodigoResultado codigo) {
        return new ResultadoSimulacion(codigo, BigDecimal.ZERO, null);
    }
}
== infrastructure/calendar/CsvCalendarioFestivosProvider.java
package co.com.proteccion.cis.retiros.infrastructure.calendar;

import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Lee los festivos una sola vez, al arrancar. Un archivo ausente o inválido impide el arranque. */
@Component
public class CsvCalendarioFestivosProvider implements CalendarioFestivosProvider {

    static final String RECURSO = "calendario/festivos-colombia.csv";

    private final CalendarioFestivos calendario = new CalendarioFestivos(leer());

    @Override
    public CalendarioFestivos obtener() {
        return calendario;
    }

    private static List<LocalDate> leer() {
        try {
            return new ClassPathResource(RECURSO).getContentAsString(StandardCharsets.UTF_8)
                    .lines()
[… 103 líneas omitidas]
```

### Herramienta: SubagentHandback · 22:40:55

**message:**

```
**Veredicto:** APROBAR CON OBSERVACIONES
**Criterios incumplidos:** ninguno
**Alcance:** cambios locales sin commit sobre `532bde31c631bf8595968d452155c0dc2da3c6fa` (rama main). Leí completos los 3 archivos modificados y los 22 nuevos que lista `git status --short -uall` (19 de `src/main`, 3 de `src/test`). Como contexto leí también `spec/spec.md`, `pom.xml`, `V1__esquema_inicial.sql`, `application-test.yml`, `SolicitudRetiroTest` y las clases ya versionadas de dominio y calendario que usa el cambio. Fue solo lectura: no ejecuté código ni pruebas.

### Hallazgos

#### 1. [Media] El POST no limita el tamaño del cuerpo ni la tasa de creación
- **Ubicación:** `[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionCommandController.java:25`
- **OWASP:** A06
- **Evidencia:** `simular(@Valid @RequestBody SimularRetiroRequest request)`. No hay filtro de tamaño, ni restricciones de lectura de Jackson en `application.yml`, ni control de tasa. `motivo` solo lleva `@NotNull`; su longitud se comprueba después, en `SolicitudRetiro.java:35`, con el texto ya cargado en memoria.
- **Escenario:**
  - Memoria: un cliente sin autenticar envía muchas solicitudes simultáneas con un `motivo` de casi 20 millones de caracteres, el máximo por cadena que Jackson 2.17 admite por defecto. Cada una reserva decenas de MB antes de recibir el 400, y varias a la vez pueden agotar el heap.
  - Almacenamiento: cada POST válido, incluso rechazado por negocio, inserta una fila. Un bucle hace crecer la tabla sin límite.
- **Corrección:** rechazar con 413 los cuerpos mayores de unos pocos KB, contando los bytes leídos y no solo `Content-Length` (puede faltar con `chunked`). Como alternativa o complemento, bajar `StreamReadConstraints.maxStringLength`. Poner el límite de tasa en el gateway. Un `@Size` en `motivo` no basta, porque se evalúa después de deserializar.
- **Confianza:** la ausencia de límites en la aplicación está confirmada en el código. El agotamiento de memoria es probable: depende del heap y de si hay un proxy con límite delante.

#### 2. [Baja] Queda poco rastro para auditar simulaciones y diagnosticar fallos
- **Ubicación:** `[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroHandler.java:27`, `[repo]/service/src/main/resources/db/migration/V2__simulacion.sql:13` y `[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErrores.java:57`
- **OWASP:** A09
- **Evidencia:**
  - Tras `repositorio.guardar(simulacion)` no se registra el `id` ni el código de resultado, que es lo que `CLAUDE.md` indica registrar.
  - La tabla no guarda el momento de creación. `fecha_radicacion` la envía el cliente y no lo sustituye.
  - El log de errores conserva las clases de excepción y un solo marco de la traza.
- **Escenario:** ante una ráfaga abusiva o una simulación cuestionada, no se puede saber cuándo se creó cada fila. Ante un 500 de base de datos, el log puede no distinguir una restricción violada de otro error SQL.
- **Corrección:** registrar `id` y código tras guardar. Añadir `creado_en TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP` a V2 antes de publicarla, si la persona responsable lo aprueba, porque la especificación no define ese campo. Agregar el `SQLState` al log, que no contiene datos de la fila. Mantener fuera el mensaje de la excepción.
- **Confianza:** confirmado en el código.

**Riesgo conocido, no bloquea:** no hay autenticación, según la sección 1 de la especificación. Quien tenga el UUID de una simulación puede leer su saldo y embargos. El cambio no añade listados ni búsquedas.

### Descartados
- **Inyección SQL:** las dos sentencias de `JdbcSimulacionRepository` son constantes con parámetros nombrados.
- **Enumeración de simulaciones:** el `id` sale de `UUID.randomUUID()` (aleatoriedad criptográfica) y el GET exige la forma completa.
- **Datos financieros en logs:** el único log nuevo no incluye el mensaje de la excepción, que en PostgreSQL puede llevar la fila rechazada. `ManejadorErroresTest` cubre ese caso.
- **Detalles internos en respuestas:** el 500 devuelve texto genérico y un identificador de incidente. Los mensajes de validación nombran el campo, no su valor.
- **Consumo de CPU por exponentes enormes:** `SolicitudRetiro.normalizar` valida precisión y escala antes de `setScale`.
- **Caracteres nulos o sustitutos en `motivo` y fechas extremas:** se rechazan con 400 antes de llegar a la base.
- **Fallo que termine en aprobación:** la respuesta 201 se construye después de guardar. Si el INSERT falla, la excepción llega al manejador y responde 500. Es una sola sentencia, así que no queda una transacción a medias. Sin calendario responde 422 y no guarda.
- **Excepción silenciada en `SimulacionQueryController:32`:** termina en un 400 explícito.
- **CORS, SSRF y Actuator:** no se habilita CORS, `Location` usa una ruta fija más el UUID, y Actuator sigue en `health,info`.
- **Migración publicada editada, dependencias o secretos:** V1 y `pom.xml` no cambian, y no encontré secretos en los archivos del cambio.
- **Instrucciones dirigidas al revisor:** no encontré ninguna en el contenido revisado.

### Fuera de foco
- `SimulacionesApiTest.java:30` dice "con base de datos real", pero el perfil `test` usa H2 en modo PostgreSQL.
- `AI_LOG.md` no figura entre los cambios, y `CLAUDE.md` pide registrar allí las decisiones.
- `pom.xml` (sin cambios) usa Spring Boot 3.3.5, de una línea que ya no recibe soporte abierto; conviene planificar la actualización.

### Sin verificar
- El resultado de `mvn -B verify`: no ejecuté el build ni las pruebas.
- El comportamiento contra PostgreSQL 16 real, incluidos los tipos `UUID` y `DATE`.
- El heap, el proxy o gateway y los límites de red del despliegue, que determinan el impacto del hallazgo 1.
- Las vulnerabilidades publicadas de las dependencias transitivas: no ejecuté un escáner.
- Los permisos del usuario de base de datos sobre `simulacion` (si puede modificar o borrar filas).
```

### Resultado · 22:40:56

```text
{"success":true,"message":"Report delivered to your caller."}
```

### Encargo recibido · 22:41:47

The coordinator sent a message while you were working:
Segunda revisión: hubo cambios después de tu informe.

Archivos creados o modificados desde entonces, todavía sin commit, bajo service/src/ (paquete co/com/proteccion/cis/retiros/infrastructure/):
- main: config/JsonConfig.java (nuevo), web/ManejadorErrores.java, web/SimulacionCommandController.java
- test: web/SimulacionesApiTest.java, web/ManejadorErroresTest.java

La columna de fecha de creación no se agregó: no está en la especificación y la decide la persona responsable. El límite de tasa tampoco se implementó en la aplicación.

Vuelve a leer completos esos archivos, comprueba el estado de tus hallazgos en el código actual y busca problemas nuevos. Mantén tus límites de solo lectura y entrega el informe completo con tu estructura y un veredicto sobre el cambio entero.

Address this before completing your current task.

### Herramienta: Bash · 22:41:49

Show current state of local changes

```bash
git status --short -uall && git rev-parse HEAD && git diff HEAD --stat && git diff HEAD -- service/src/main/resources service/pom.xml
```

### Herramienta: Read · 22:41:50

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/JsonConfig.java
```

### Herramienta: Read · 22:41:51

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErrores.java
```

### Herramienta: Read · 22:41:51

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionCommandController.java
```

### Herramienta: Read · 22:41:52

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionesApiTest.java
```

### Herramienta: Read · 22:41:53

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErroresTest.java
```

### Herramienta: Read · 22:41:53

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroHandler.java
```

### Herramienta: Read · 22:41:54

**file_path:**

```
[repo]/service/src/main/resources/db/migration/V2__simulacion.sql
```

### Resultado · 22:41:54

```text
M CLAUDE.md
 M service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
 M service/src/main/resources/application.yml
?? service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroCommand.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/command/SimularRetiroHandler.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/query/ConsultarSimulacionHandler.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/query/ConsultarSimulacionQuery.java
?? service/src/main/java/co/com/proteccion/cis/retiros/application/query/SimulacionNoEncontradaException.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/Simulacion.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudInvalidaException.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/port/SimulacionQueryRepository.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/port/SimulacionRepository.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/AplicacionConfig.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/JsonConfig.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/config/package-info.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/persistence/JdbcSimulacionRepository.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErrores.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/ResultadoSimulacionResponse.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionCommandController.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionQueryController.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionResponse.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimularRetiroRequest.java
?? service/src/main/resources/db/migration/V2__simulacion.sql
?? service/src/test/java/co/com/proteccion/cis/retiros/application/SimulacionHandlersTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/ManejadorErroresTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionesApiTest.java
532bde31c631bf8595968d452155c0dc2da3c6fa
 CLAUDE.md                                          |  1 +
 .../cis/retiros/domain/model/SolicitudRetiro.java  | 24 +++++++++++++++++-----
 service/src/main/resources/application.yml         |  3 +++
 3 files changed, 23 insertions(+), 5 deletions(-)
diff --git a/service/src/main/resources/application.yml b/service/src/main/resources/application.yml
index c7e13c9..7584770 100644
--- a/service/src/main/resources/application.yml
+++ b/service/src/main/resources/application.yml
@@ -7,6 +7,9 @@ spring:
     password: ${DB_PASSWORD}
   flyway:
     enabled: true
+  jackson:
+    mapper:
+      allow-coercion-of-scalars: false
 
 server:
   port: 8080
```

### Resultado · 22:41:54

```text
1	-- Simulaciones evaluadas, aprobadas o rechazadas (secciones 5 y 6 de spec/spec.md).
2	CREATE TABLE simulacion (
3	    id               UUID          PRIMARY KEY,
4	    fecha_radicacion DATE          NOT NULL,
5	    motivo           VARCHAR(2)    NOT NULL,
6	    fecha_afiliacion DATE          NOT NULL,
7	    saldo_disponible NUMERIC(15,2) NOT NULL CHECK (saldo_disponible >= 0),
8	    valor_embargos   NUMERIC(15,2) NOT NULL CHECK (valor_embargos >= 0),
9	    valor_matricula  NUMERIC(13,0) NOT NULL CHECK (valor_matricula >= 0),
10	    monto_solicitado NUMERIC(13,0) NOT NULL,
11	    codigo_resultado VARCHAR(3)    NOT NULL,
12	    monto_aprobado   NUMERIC(13,0) NOT NULL CHECK (monto_aprobado >= 0),
13	    fecha_valoracion DATE
14	);
15
```

### Resultado · 22:41:54

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.application.query.SimulacionNoEncontradaException;
4	import co.com.proteccion.cis.retiros.domain.model.CalendarioNoDisponibleException;
5	import co.com.proteccion.cis.retiros.domain.model.SolicitudInvalidaException;
6	import java.sql.SQLException;
7	import java.util.UUID;
8	import java.util.stream.Collectors;
9	import org.slf4j.Logger;
10	import org.slf4j.LoggerFactory;
11	import org.springframework.http.HttpHeaders;
12	import org.springframework.http.HttpStatus;
13	import org.springframework.http.HttpStatusCode;
14	import org.springframework.http.ProblemDetail;
15	import org.springframework.http.ResponseEntity;
16	import org.springframework.validation.FieldError;
17	import org.springframework.web.bind.MethodArgumentNotValidException;
18	import org.springframework.web.bind.annotation.ExceptionHandler;
19	import org.springframework.web.bind.annotation.RestControllerAdvice;
20	import org.springframework.web.context.request.WebRequest;
21	import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
22	
23	/** Convierte los errores en application/problem+json sin exponer detalles internos. */
24	@RestControllerAdvice
25	class ManejadorErrores extends ResponseEntityExceptionHandler {
26	
27	    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);
28	
29	    @ExceptionHandler
30	    ProblemDetail solicitudInvalida(SolicitudInvalidaException e) {
31	        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
32	    }
33	
34	    @ExceptionHandler
35	    ProblemDetail calendarioNoDisponible(CalendarioNoDisponibleException e) {
36	        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
37	    }
38	
39	    @ExceptionHandler
40	    ProblemDetail simulacionNoEncontrada(SimulacionNoEncontradaException e) {
41	        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
42	        problema.setProperty("codigoResultado", SimulacionNoEncontradaException.CODIGO);
43	        return problema;
44	    }
45	
46	    /**
47	     * El mensaje de la excepción no se registra: PostgreSQL incluye en él la fila rechazada, con los montos.
48	     * El identificador del incidente permite relacionar la respuesta con el log.
49	     */
50	    @ExceptionHandler
51	    ProblemDetail errorInesperado(Exception e) {
52	        UUID incidente = UUID.randomUUID();
53	        Throwable causa = e;
54	        while (causa.getCause() != null && causa.getCause() != causa) {
55	            causa = causa.getCause();
56	        }
57	        StackTraceElement[] traza = causa.getStackTrace();
58	        LOG.error("Error inesperado incidente={} tipo={} causa={} sqlState={} en={}", incidente, e.getClass().getName(),
59	                causa.getClass().getName(),
60	                causa instanceof SQLException sql ? sql.getSQLState() : "no aplica",
61	                traza.length == 0 ? "desconocido" : traza[0]);
62	        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
63	                "No se pudo procesar la solicitud");
64	        problema.setProperty("incidente", incidente);
65	        return problema;
66	    }
67	
68	    @Override
69	    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
70	            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
71	        String campos = e.getBindingResult().getFieldErrors().stream()
72	                .map(FieldError::getField).distinct().sorted().collect(Collectors.joining(", "));
73	        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Campos obligatorios ausentes: " + campos);
74	        return handleExceptionInternal(e, problema, headers, status, request);
75	    }
76	}
77
```

### Resultado · 22:41:54

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import co.com.proteccion.cis.retiros.application.command.SimularRetiroCommand;
4	import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
5	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
6	import jakarta.validation.Valid;
7	import java.net.URI;
8	import org.slf4j.Logger;
9	import org.slf4j.LoggerFactory;
10	import org.springframework.http.ResponseEntity;
11	import org.springframework.web.bind.annotation.PostMapping;
12	import org.springframework.web.bind.annotation.RequestBody;
13	import org.springframework.web.bind.annotation.RestController;
14	
15	@RestController
16	class SimulacionCommandController {
17	
18	    static final String RUTA = "/api/v1/retiros-parciales/simulaciones";
19	
20	    private static final Logger LOG = LoggerFactory.getLogger(SimulacionCommandController.class);
21	
22	    private final SimularRetiroHandler handler;
23	
24	    SimulacionCommandController(SimularRetiroHandler handler) {
25	        this.handler = handler;
26	    }
27	
28	    @PostMapping(RUTA)
29	    ResponseEntity<ResultadoSimulacionResponse> simular(@Valid @RequestBody SimularRetiroRequest request) {
30	        Simulacion simulacion = handler.handle(new SimularRetiroCommand(request.aDominio()));
31	        LOG.info("Simulación creada id={} codigo={}", simulacion.id(), simulacion.resultado().codigo());
32	        return ResponseEntity.created(URI.create(RUTA + "/" + simulacion.id()))
33	                .body(ResultadoSimulacionResponse.de(simulacion));
34	    }
35	}
36
```

### Resultado · 22:41:54

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
5	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
6	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
7	
8	import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
9	import java.sql.SQLException;
10	import org.junit.jupiter.api.DisplayName;
11	import org.junit.jupiter.api.Test;
12	import org.junit.jupiter.api.extension.ExtendWith;
13	import org.springframework.boot.test.system.CapturedOutput;
14	import org.springframework.boot.test.system.OutputCaptureExtension;
15	import org.springframework.dao.DataIntegrityViolationException;
16	import org.springframework.test.web.servlet.MockMvc;
17	import org.springframework.test.web.servlet.setup.MockMvcBuilders;
18	
19	@ExtendWith(OutputCaptureExtension.class)
20	class ManejadorErroresTest {
21	
22	    @Test
23	    @DisplayName("Un error de base de datos no expone montos ni SQL en la respuesta ni en los logs")
24	    void errorInesperadoSinDetalles(CapturedOutput salida) throws Exception {
25	        ConsultarSimulacionHandler falla = new ConsultarSimulacionHandler(id -> {
26	            throw new DataIntegrityViolationException("INSERT INTO simulacion",
27	                    new SQLException("Failing row contains (VI, 150847591.79)", "23514"));
28	        });
29	        MockMvc mvc = MockMvcBuilders.standaloneSetup(new SimulacionQueryController(falla))
30	                .setControllerAdvice(new ManejadorErrores())
31	                .build();
32	
33	        String cuerpo = mvc.perform(get(SimulacionCommandController.RUTA + "/00000000-0000-4000-8000-000000000000"))
34	                .andExpect(status().isInternalServerError())
35	                .andExpect(jsonPath("$.incidente").exists())
36	                .andReturn().getResponse().getContentAsString();
37	
38	        assertThat(cuerpo).doesNotContain("INSERT", "150847591.79", "Exception");
39	        assertThat(salida.getAll())
40	                .contains("Error inesperado", "java.sql.SQLException", "sqlState=23514")
41	                .doesNotContain("INSERT INTO", "150847591.79");
42	    }
43	}
44
```

### Resultado · 22:41:54

```text
1	package co.com.proteccion.cis.retiros.application.command;
2	
3	import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
4	import co.com.proteccion.cis.retiros.domain.model.Simulacion;
5	import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
6	import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
7	import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
8	import java.util.UUID;
9	
10	/** Evalúa la solicitud y guarda el resultado, también cuando es un rechazo. */
11	public class SimularRetiroHandler {
12	
13	    private final SimuladorRetiro simulador;
14	    private final CalendarioFestivosProvider calendario;
15	    private final SimulacionRepository repositorio;
16	
17	    public SimularRetiroHandler(SimuladorRetiro simulador, CalendarioFestivosProvider calendario,
18	            SimulacionRepository repositorio) {
19	        this.simulador = simulador;
20	        this.calendario = calendario;
21	        this.repositorio = repositorio;
22	    }
23	
24	    public Simulacion handle(SimularRetiroCommand comando) {
25	        ResultadoSimulacion resultado = simulador.simular(comando.solicitud(), calendario.obtener());
26	        Simulacion simulacion = new Simulacion(UUID.randomUUID(), comando.solicitud(), resultado);
27	        repositorio.guardar(simulacion);
28	        return simulacion;
29	    }
30	}
31
```

### Resultado · 22:41:54

```text
1	package co.com.proteccion.cis.retiros.infrastructure.web;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.hamcrest.Matchers.containsString;
5	import static org.hamcrest.Matchers.nullValue;
6	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
7	import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
8	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
9	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
10	import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
11	
12	import com.fasterxml.jackson.databind.JsonNode;
13	import com.fasterxml.jackson.databind.ObjectMapper;
14	import com.fasterxml.jackson.databind.node.ObjectNode;
15	import org.junit.jupiter.api.DisplayName;
16	import org.junit.jupiter.api.Test;
17	import org.junit.jupiter.api.extension.ExtendWith;
18	import org.junit.jupiter.params.ParameterizedTest;
19	import org.junit.jupiter.params.provider.CsvSource;
20	import org.junit.jupiter.params.provider.ValueSource;
21	import org.springframework.beans.factory.annotation.Autowired;
22	import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
23	import org.springframework.boot.test.context.SpringBootTest;
24	import org.springframework.boot.test.system.CapturedOutput;
25	import org.springframework.boot.test.system.OutputCaptureExtension;
26	import org.springframework.http.MediaType;
27	import org.springframework.jdbc.core.simple.JdbcClient;
28	import org.springframework.test.context.ActiveProfiles;
29	import org.springframework.test.web.servlet.MockMvc;
30	import org.springframework.test.web.servlet.MvcResult;
31	import org.springframework.test.web.servlet.ResultActions;
32	
33	/** Contrato HTTP de la sección 6 de spec/spec.md, con el contexto completo y la base de datos de pruebas. */
34	@SpringBootTest
35	@AutoConfigureMockMvc
36	@ActiveProfiles("test")
37	@ExtendWith(OutputCaptureExtension.class)
38	class SimulacionesApiTest {
39	
40	    private static final String RUTA = "/api/v1/retiros-parciales/simulaciones";
41	    private static final String C001 = """
42	            {"fechaRadicacion": "2025-09-24", "motivo": "VI", "fechaAfiliacion": "2009-03-28",
43	             "saldoDisponible": 150847591.79, "valorEmbargos": 41071678.71, "valorMatricula": 0,
44	             "montoSolicitado": 107668404}""";
45	
46	    @Autowired
47	    private MockMvc mvc;
48	    @Autowired
49	    private ObjectMapper json;
50	    @Autowired
51	    private JdbcClient jdbc;
52	
53	    @Test
54	    @DisplayName("POST crea la simulación y GET devuelve la entrada y el resultado")
55	    void creaYConsulta() throws Exception {
56	        MvcResult creada = crear(C001)
57	                .andExpect(status().isCreated())
58	                .andExpect(jsonPath("$.codigoResultado").value("A01"))
59	                .andExpect(jsonPath("$.montoAprobado").value(98798322))
60	                .andExpect(jsonPath("$.fechaValoracion").value("2025-09-24"))
61	                .andReturn();
62	        String id = json.readTree(creada.getResponse().getContentAsString()).get("id").asText();
63	        String location = creada.getResponse().getHeader("Location");
64	        assertThat(location).isEqualTo(RUTA + "/" + id);
65	
66	        MvcResult consultada = mvc.perform(get(location)).andExpect(status().isOk()).andReturn();
67	
68	        ObjectNode esperado = (ObjectNode) json.readTree(C001);
69	        esperado.put("id", id).put("codigoResultado", "A01").put("montoAprobado", 98798322)
70	                .put("fechaValoracion", "2025-09-24");
71	        JsonNode obtenido = json.readTree(consultada.getResponse().getContentAsString());
72	        assertThat(obtenido).isEqualTo(esperado);
73	    }
74	
75	    @Test
76	    @DisplayName("Un rechazo también se guarda, con monto 0 y sin fecha")
77	    void guardaRechazos() throws Exception {
78	        MvcResult creada = crear(con("motivo", "\"CA\""))
79	                .andExpect(status().isCreated())
80	                .andExpect(jsonPath("$.codigoResultado").value("R01"))
81	                .andExpect(jsonPath("$.montoAprobado").value(0))
82	                .andExpect(jsonPath("$.fechaValoracion").value(nullValue()))
83	                .andReturn();
84	
85	        mvc.perform(get(creada.getResponse().getHeader("Location")))
86	                .andExpect(status().isOk())
87	                .andExpect(jsonPath("$.motivo").value("CA"))
88	                .andExpect(jsonPath("$.codigoResultado").value("R01"))
89	                .andExpect(jsonPath("$.fechaValoracion").value(nullValue()));
90	    }
91	
92	    @ParameterizedTest
93	    @CsvSource({"VI,0,R04", "VI,-50000,R04", "CA,1000000,R01", "XX,0,R04"})
94	    @DisplayName("Los rechazos de negocio responden 201, no 400")
95	    void rechazosDeNegocio(String motivo, String monto, String codigo) throws Exception {
96	        ObjectNode cuerpo = (ObjectNode) json.readTree(con("montoSolicitado", monto));
97	        crear(cuerpo.put("motivo", motivo).toString())
98	                .andExpect(status().isCreated())
99	                .andExpect(jsonPath("$.codigoResultado").value(codigo))
100	                .andExpect(jsonPath("$.montoAprobado").value(0));
101	    }
102	
103	    @ParameterizedTest
104	    @ValueSource(strings = {"fechaRadicacion", "motivo", "fechaAfiliacion", "saldoDisponible", "valorEmbargos",
105	        "montoSolicitado"})
106	    @DisplayName("Un campo obligatorio ausente responde 400 y lo identifica")
107	    void campoObligatorioAusente(String campo) throws Exception {
108	        esperarError400(crear(sin(C001, campo))).andExpect(content().string(containsString(campo)));
109	    }
110	
111	    @Test
112	    @DisplayName("La matrícula solo es obligatoria para ED")
113	    void matriculaObligatoriaSoloEnEducacion() throws Exception {
114	        crear(sin(C001, "valorMatricula")).andExpect(status().isCreated());
115	        esperarError400(crear(sin(con("motivo", "\"ED\""), "valorMatricula")))
116	                .andExpect(content().string(containsString("valorMatricula")));
117	    }
118	
119	    @ParameterizedTest
120	    @CsvSource(delimiter = '|', value = {
121	        "saldoDisponible | -1",
122	        "saldoDisponible | 1.001",
123	        "saldoDisponible | 10000000000000",
124	        "saldoDisponible | 1E-100000000",
125	        "saldoDisponible | 1E+2147483647",
126	        "saldoDisponible | \"1000\"",
127	        "valorEmbargos   | \"abc\"",
128	        "montoSolicitado | 1.5",
129	        "motivo          | \"VIVIENDA\"",
130	        "motivo          | \"\"",
131	        "motivo          | \"\\u0000\"",
132	        "motivo          | \"\\uD800\"",
133	        "fechaRadicacion | \"2025-02-30\"",
134	        "fechaRadicacion | \"24/09/2025\"",
135	        "fechaRadicacion | 20000",
136	        "fechaRadicacion | \"+999999999-12-31\"",
137	        "fechaAfiliacion | \"0000-01-01\""
138	    })
139	    @DisplayName("Un formato inválido o un valor fuera de rango responde 400")
140	    void valorInvalido(String campo, String valor) throws Exception {
141	        esperarError400(crear(con(campo, valor)));
142	    }
143	
144	    @ParameterizedTest
145	    @ValueSource(strings = {"", "{", "[]", "null"})
146	    @DisplayName("Un cuerpo que no es una solicitud responde 400")
147	    void cuerpoInvalido(String cuerpo) throws Exception {
148	        esperarError400(crear(cuerpo));
149	    }
150	
[… 76 líneas omitidas]
```

### Resultado · 22:41:54

```text
1	package co.com.proteccion.cis.retiros.infrastructure.config;
2	
3	import com.fasterxml.jackson.core.StreamReadConstraints;
4	import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
5	import org.springframework.context.annotation.Bean;
6	import org.springframework.context.annotation.Configuration;
7	
8	/** Límites de lectura JSON: una solicitud ocupa unos 300 bytes. */
9	@Configuration
10	public class JsonConfig {
11	
12	    /** Jackson lo comprueba por bloques, así que el corte real ocurre pocos KB después. */
13	    private static final int LONGITUD_MAXIMA = 8_192;
14	
15	    @Bean
16	    Jackson2ObjectMapperBuilderCustomizer limitesDeLectura() {
17	        return builder -> builder.postConfigurer(mapper -> mapper.getFactory().setStreamReadConstraints(
18	                StreamReadConstraints.builder()
19	                        .maxDocumentLength(LONGITUD_MAXIMA)
20	                        .maxStringLength(LONGITUD_MAXIMA)
21	                        .build()));
22	    }
23	}
24
```

### Herramienta: SubagentHandback · 22:42:24

**message:**

```
**Veredicto:** APROBAR CON OBSERVACIONES
**Criterios incumplidos:** ninguno
**Alcance:** cambio completo sin commit sobre `532bde31c631bf8595968d452155c0dc2da3c6fa` (rama main): 3 archivos modificados y 23 nuevos (20 en `src/main`, 3 en `src/test`).
- **Releídos completos en esta segunda revisión:** los cinco archivos que indicaste, más `SimularRetiroHandler.java` y `V2__simulacion.sql`. También volví a ver el diff de `application.yml` y `pom.xml` (este último sin cambios).
- **Leídos completos en la primera revisión:** el resto. Para ellos me baso en tu lista de cambios: son casi todos archivos sin seguimiento y git no permite comprobar si variaron desde entonces.

Fue solo lectura: no ejecuté código ni pruebas.

**Estado de los hallazgos anteriores**

| Hallazgo anterior | Estado |
| --- | --- |
| 1. Tamaño del cuerpo | Corregido en el código: `JsonConfig.java:17-21` limita documento y cadenas a 8.192 |
| 1. Tasa de creación | Pendiente. Pasa a ser el hallazgo 1, con severidad Baja |
| 2. Registro de `id` y código | Corregido en `SimulacionCommandController.java:31` |
| 2. `SQLState` en el log de errores | Corregido en `ManejadorErrores.java:58-61` |
| 2. Momento de creación en la tabla | Pendiente de decisión. Pasa a ser el hallazgo 2 |

### Hallazgos

#### 1. [Baja] El POST no limita la tasa de creación
- **Ubicación:** `[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/web/SimulacionCommandController.java:28`
- **OWASP:** A06
- **Evidencia:** `@PostMapping(RUTA)` inserta una fila por cada solicitud válida, sin cuota ni control de tasa en la aplicación.
- **Escenario:** un cliente sin autenticar repite un POST válido en bucle. La tabla crece sin límite y se ocupan conexiones de base de datos.
- **Corrección:** aplicar el límite en el gateway y dejarlo documentado como requisito de despliegue. No hace falta implementarlo dentro del servicio.
- **Confianza:** la ausencia en la aplicación está confirmada en el código. Falta comprobar si el gateway ya lo cubre.
- **Por qué baja de Media a Baja:** la severidad anterior se debía sobre todo al agotamiento de memoria, que ya está acotado. Cada fila es pequeña, así que llenar el almacenamiento exige un volumen sostenido.

#### 2. [Baja] La tabla no guarda cuándo se creó cada simulación
- **Ubicación:** `[repo]/service/src/main/resources/db/migration/V2__simulacion.sql:13`
- **OWASP:** A09
- **Evidencia:** la única fecha cercana es `fecha_radicacion`, que envía el cliente.
- **Escenario:** el log de creación ya permite relacionar un `id` con su hora. Cuando esos logs se roten o se pierdan, no quedará forma de saber cuándo se creó una fila cuestionada.
- **Corrección:** decisión de la persona responsable. Si la aprueba, conviene actualizar antes la especificación y añadir `creado_en TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP` a V2 antes de publicarla; después haría falta una V3. No agregarla sin esa decisión es coherente con `CLAUDE.md`.
- **Confianza:** confirmado en el código.

**Riesgo conocido, no bloquea:** no hay autenticación, según la sección 1 de la especificación. Quien tenga el UUID de una simulación puede leer su saldo y embargos. El cambio no añade listados ni búsquedas.

### Descartados

**Sobre los cambios nuevos**
- **Eludir el límite con un campo desconocido:** `maxDocumentLength` cuenta todo el documento, también lo que se ignora. `cuerpoDemasiadoGrande` prueba ese caso con 1 MB.
- **Eludir el límite con `chunked`:** el control cuenta lo leído por Jackson y no depende de `Content-Length`.
- **Corte inexacto en 8.192:** Jackson comprueba por bloques, como dice el comentario del código. El exceso es de pocos KB y no cambia la protección.
- **Error 500 o fuga al superar el límite:** la excepción de Jackson es de lectura JSON y Spring la convierte en 400 con un detalle genérico.
- **Datos financieros en el log nuevo:** solo escribe el UUID generado y el código, que es un enum. `registraSinMontos` lo comprueba.
- **Inyección en logs:** ningún valor que escriba el cliente llega a los dos mensajes de log.
- **Fuga por `SQLState`:** es un código de error, no incluye la fila ni el SQL. Solo va al log, no a la respuesta.

**Sobre el resto del cambio**
- **Inyección SQL:** sentencias constantes con parámetros nombrados.
- **Enumeración:** identificadores de `UUID.randomUUID()` y forma completa exigida en el GET.
- **Consumo de CPU por exponentes enormes:** precisión y escala se validan antes de `setScale`.
- **Fallo que termine en aprobación o se pierda:** el 201 y el log de creación ocurren después de guardar. Un fallo del INSERT responde 500, y la falta de calendario responde 422 sin guardar.
- **CORS, SSRF y Actuator:** sin CORS habilitado, `Location` con ruta fija más UUID, y Actuator en `health,info`.
- **Migración publicada, dependencias y secretos:** V1 y `pom.xml` no cambian, y no encontré secretos.
- **Instrucciones dirigidas al revisor:** no encontré ninguna en el contenido revisado.

### Fuera de foco
- `AI_LOG.md` sigue sin figurar entre los cambios, y `CLAUDE.md` pide registrar allí las decisiones.
- `pom.xml` (sin cambios) usa Spring Boot 3.3.5, de una línea que ya no recibe soporte abierto; conviene planificar la actualización.
- La observación anterior sobre "base de datos real" en `SimulacionesApiTest` quedó corregida.

### Sin verificar
- El resultado de `mvn -B verify`, incluidas las pruebas nuevas.
- El comportamiento contra PostgreSQL 16 real; las pruebas usan H2.
- El gateway o proxy del despliegue y sus límites de tasa.
- Las vulnerabilidades publicadas de las dependencias transitivas: no ejecuté un escáner.
- Los permisos del usuario de base de datos sobre `simulacion` (si puede modificar o borrar filas).
```

### Resultado · 22:42:24

```text
{"success":true,"message":"Report delivered to your caller."}
```
