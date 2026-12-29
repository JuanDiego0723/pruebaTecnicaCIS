# Subagente revisor-seguridad: dominio

Transcripción limpia. Qué se quitó y por qué: [README.md](README.md). Horas de Colombia.

### Encargo recibido · 22:30:44

Revisa los cambios locales sin commit del repositorio [repo] (rama main, respecto a HEAD).

Objetivo del cambio: implementar en el dominio las reglas RN-01 a RN-11 de spec/spec.md, el calendario de festivos y una prueba de paridad contra los 200 casos de golden/casos.csv. Los endpoints, los handlers de aplicación y la persistencia no forman parte de este cambio.

Archivo modificado: CLAUDE.md

Archivos nuevos (sin seguimiento en git, no salen en `git diff`; léelos directamente):
- service/src/main/java/co/com/proteccion/cis/retiros/domain/model/: CalendarioFestivos.java, CalendarioNoDisponibleException.java, CodigoResultado.java, ResultadoSimulacion.java, SimuladorRetiro.java, SolicitudRetiro.java
- service/src/main/java/co/com/proteccion/cis/retiros/domain/port/CalendarioFestivosProvider.java
- service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/: CsvCalendarioFestivosProvider.java, package-info.java
- service/src/main/resources/calendario/festivos-colombia.csv
- service/src/test/java/co/com/proteccion/cis/retiros/domain/model/: SimuladorRetiroTest.java, SolicitudRetiroTest.java
- service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProviderTest.java
- service/src/test/java/co/com/proteccion/cis/retiros/paridad/ParidadCasosDoradosTest.java
- service/src/test/resources/paridad/diferencias-esperadas.csv

Sigue tu proceso completo y entrega el informe con tu estructura.

### Herramienta: Bash · 22:30:46



```bash
git rev-parse HEAD && git status --short -uall && git diff HEAD
```

### Herramienta: Read · 22:30:46

**file_path:**

```
[repo]/CLAUDE.md
```

### Herramienta: Read · 22:30:47

**file_path:**

```
[repo]/spec/spec.md
```

### Herramienta: Read · 22:30:47

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiro.java
```

### Herramienta: Read · 22:30:48

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
```

### Herramienta: Read · 22:30:49

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/ResultadoSimulacion.java
```

### Herramienta: Read · 22:30:50

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioFestivos.java
```

### Herramienta: Read · 22:30:50

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioNoDisponibleException.java
```

### Herramienta: Read · 22:30:51

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CodigoResultado.java
```

### Herramienta: Read · 22:30:52

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/port/CalendarioFestivosProvider.java
```

### Herramienta: Read · 22:30:52

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProvider.java
```

### Herramienta: Read · 22:30:53

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/package-info.java
```

### Herramienta: Read · 22:30:54

**file_path:**

```
[repo]/service/src/main/resources/calendario/festivos-colombia.csv
```

### Herramienta: Read · 22:30:55

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiroTest.java
```

### Herramienta: Read · 22:30:55

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
```

### Herramienta: Read · 22:30:56

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProviderTest.java
```

### Herramienta: Read · 22:30:57

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/paridad/ParidadCasosDoradosTest.java
```

### Herramienta: Read · 22:30:57

**file_path:**

```
[repo]/service/src/test/resources/paridad/diferencias-esperadas.csv
```

### Resultado · 22:30:57

```text
564ba1256d5eb1ce13164583703967a933b07939
 M CLAUDE.md
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioFestivos.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioNoDisponibleException.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CodigoResultado.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/ResultadoSimulacion.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiro.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/port/CalendarioFestivosProvider.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProvider.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/package-info.java
?? service/src/main/resources/calendario/festivos-colombia.csv
?? service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiroTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProviderTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/paridad/ParidadCasosDoradosTest.java
?? service/src/test/resources/paridad/diferencias-esperadas.csv
diff --git a/CLAUDE.md b/CLAUDE.md
index 97bf7b7..4fc41e7 100644
--- a/CLAUDE.md
+++ b/CLAUDE.md
@@ -49,6 +49,7 @@ Clean Architecture bajo `co.com.proteccion.cis.retiros`. Las dependencias apunta
 | `application.query` | Consulta por id y su handler | `domain` |
 | `infrastructure.web` | Controladores, DTO y manejo de errores | `application`, `domain` |
 | `infrastructure.persistence` | Adaptadores de PostgreSQL | `domain` |
+| `infrastructure.calendar` | Festivos leídos de un recurso empaquetado, copia exacta del CSV de `docs/` | `domain` |
 
 - **Dominio sin frameworks:** nada de Spring, Jakarta, Jackson ni JDBC en `domain`.
 - **CQRS:** el comando escribe y la consulta lee, con handlers separados. Una consulta nunca modifica estado.
```

### Resultado · 22:30:58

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
53	
54	- **Dominio sin frameworks:** nada de Spring, Jakarta, Jackson ni JDBC en `domain`.
55	- **CQRS:** el comando escribe y la consulta lee, con handlers separados. Una consulta nunca modifica estado.
56	- **SOLID:** una responsabilidad por clase, dependencias por constructor y puertos pequeños.
57	- Las reglas de negocio viven en el dominio, no en controladores, DTO ni SQL.
58	- No expongas objetos del dominio en la API: usa DTO.
59	- No agregues dependencias al `pom.xml` sin justificarlo. La persistencia usa `spring-boot-starter-jdbc`, no JPA.
60	
61	## Convenciones
62	
63	- Java 21. Usa `record` para DTO, comandos y value objects inmutables.
64	- Términos del negocio en español (`montoAprobado`, `SimulacionRetiro`); sufijos técnicos en inglés (`Handler`, `Repository`, `Controller`).
65	- Dinero con `BigDecimal`, creado desde texto y comparado con `compareTo`. Nunca `double` ni `float`.
66	- Fechas con `LocalDate`. Si necesitas la fecha actual, inyecta `Clock`.
67	- **Un monto ≤ 0 o un motivo desconocido no son errores 400:** llegan al dominio y producen R04 o R01.
68	- Errores HTTP con `application/problem+json`.
69	- Migraciones nuevas como `V2__descripcion.sql` en adelante. No edites una ya publicada. Deben funcionar en PostgreSQL 16 y en H2 con modo PostgreSQL.
70	
71	## Pruebas
72	
73	- Cada regla `RN-xx` y cada caso borde de la sección 8 de la especificación tiene una prueba unitaria.
74	- Las pruebas del dominio no levantan Spring.
75	- No desactives, borres ni debilites una prueba para que pase el build.
76	
77	## Comandos
78	
79	Maven puede tomar otra versión de Java si `JAVA_HOME` no está definido. En macOS:
80	
81	```bash
82	export JAVA_HOME=$(/usr/libexec/java_home -v 21)
83	cd service
84	mvn -B verify                    # build, pruebas y cobertura
85	mvn -B test -Dtest=NombreTest    # una sola clase de prueba
86	```
87	
88	Las pruebas usan H2 y no necesitan Docker. Para levantar el servicio desde la raíz, la persona responsable exporta las variables, porque Spring Boot no lee `.env`:
89	
90	```bash
91	docker compose up -d
92	set -a; source .env; set +a
93	cd service && mvn spring-boot:run
94	```
95	
96	## Seguridad: prohibiciones
97	
98	- No leas, muestres ni versiones `.env`. Para conocer las variables, usa `.env.example`.
99	- No escribas credenciales, tokens ni claves en código, pruebas, logs o documentación.
100	- No construyas SQL concatenando valores: usa siempre parámetros.
101	- No registres en logs saldos, embargos, montos ni cuerpos de solicitudes. Registra el `id` y el código de resultado.
102	- No devuelvas trazas, SQL ni mensajes internos en las respuestas HTTP.
103	- No expongas más endpoints de Actuator que `health` e `info`.
104	- No uses datos reales de personas.
105	
106	## Forma de trabajo
107	
108	1. Identifica la regla o criterio de la especificación que respalda el cambio. Si no existe, pregunta antes de inventarlo.
109	2. Escribe o ajusta la prueba y luego el código.
110	3. Ejecuta `mvn -B verify` y reporta el resultado real, incluidos los fallos.
111	4. Registra en `AI_LOG.md` las decisiones, las propuestas rechazadas y todo cambio manual al código.
112	
113	- Commits pequeños con prefijo de reto: `R1:`, `R2:`, `R3:` o `R4:`.
114	- Un hook (`.claude/hooks/validar_commit.py`) bloquea los commits de Claude Code con secretos o con pruebas fallidas en `service/`. Si bloquea, corrige la causa; no lo eludas.
115	- Haz commit o push solo cuando te lo pidan. Nunca uses `--no-verify` ni `push --force`.
116
````

### Resultado · 22:30:58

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

### Resultado · 22:30:58

```text
1	caso_id,causa,codigo,monto_aprobado,fecha_valoracion
2	C034,D1,R03,0,
3	C061,D1,R03,0,
4	C170,D1,R03,0,
5	C188,D1,R03,0,
6	C001,D2,A01,98798322,2025-09-24
7	C005,D2,A01,5139988,2025-10-09
8	C012,D2,A01,39414346,2026-01-22
9	C015,D2,A01,3978331,2025-10-11
10	C043,D2,A01,76582603,2026-11-14
11	C051,D2,A01,41696207,2025-10-05
12	C055,D2,A01,89612940,2026-10-12
13	C064,D2,A01,136492391,2026-10-09
14	C066,D2,A01,29162196,2026-09-17
15	C082,D2,A01,6928111,2026-01-02
16	C086,D2,A01,48343204,2026-10-07
17	C094,D2,A01,101499306,2026-04-23
18	C099,D2,A01,161634807,2026-10-06
19	C122,D2,A01,4935971,2026-02-10
20	C128,D2,A01,140167522,2025-06-10
21	C140,D2,A01,3223371,2025-12-05
22	C165,D2,A01,58027033,2025-04-21
23	C195,D2,A01,82224127,2026-04-01
24	C197,D2,A01,111332981,2025-06-25
25	C014,D3,R02,0,
26	C018,D3,R02,0,
27	C078,D3,R02,0,
28	C132,D3,R02,0,
29	C134,D3,R02,0,
30	C024,D4,A01,7755000,2026-05-04
31	C030,D4,A00,31824000,2026-06-30
32	C080,D4,A01,17963000,2026-11-03
33	C109,D4,A00,48942000,2025-07-01
34	C115,D4,A01,2559000,2026-06-30
35
```

### Resultado · 22:30:58

```text
1	fecha,nombre
2	2025-01-01,Año Nuevo
3	2025-01-06,Reyes Magos
4	2025-03-24,San José
5	2025-04-17,Jueves Santo
6	2025-04-18,Viernes Santo
7	2025-05-01,Día del Trabajo
8	2025-06-02,Ascensión del Señor
9	2025-06-23,Corpus Christi
10	2025-06-30,Sagrado Corazón / San Pedro y San Pablo
11	2025-07-20,Independencia
12	2025-08-07,Batalla de Boyacá
13	2025-08-18,Asunción de la Virgen
14	2025-10-13,Día de la Raza
15	2025-11-03,Todos los Santos
16	2025-11-17,Independencia de Cartagena
17	2025-12-08,Inmaculada Concepción
18	2025-12-25,Navidad
19	2026-01-01,Año Nuevo
20	2026-01-12,Reyes Magos
21	2026-03-23,San José
22	2026-04-02,Jueves Santo
23	2026-04-03,Viernes Santo
24	2026-05-01,Día del Trabajo
25	2026-05-18,Ascensión del Señor
26	2026-06-08,Corpus Christi
27	2026-06-15,Sagrado Corazón
28	2026-06-29,San Pedro y San Pablo
29	2026-07-20,Independencia
30	2026-08-07,Batalla de Boyacá
31	2026-08-17,Asunción de la Virgen
32	2026-10-12,Día de la Raza
33	2026-11-02,Todos los Santos
34	2026-11-16,Independencia de Cartagena
35	2026-12-08,Inmaculada Concepción
36	2026-12-25,Navidad
37	2027-01-01,Año Nuevo
38	2027-01-11,Reyes Magos
39	2027-03-22,San José
40	2027-03-25,Jueves Santo
41	2027-03-26,Viernes Santo
42	2027-05-01,Día del Trabajo
43	2027-05-10,Ascensión del Señor
44	2027-05-31,Corpus Christi
45	2027-06-07,Sagrado Corazón
46	2027-07-05,San Pedro y San Pablo
47	2027-07-20,Independencia
48	2027-08-07,Batalla de Boyacá
49	2027-08-16,Asunción de la Virgen
50	2027-10-18,Día de la Raza
51	2027-11-01,Todos los Santos
52	2027-11-15,Independencia de Cartagena
53	2027-12-08,Inmaculada Concepción
54	2027-12-25,Navidad
55
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	/** Códigos de resultado de una simulación, heredados de RETCES01. */
4	public enum CodigoResultado {
5	    /** Aprobado por el valor solicitado. */
6	    A00,
7	    /** Aprobado por un valor menor al solicitado. */
8	    A01,
9	    /** Motivo no válido. */
10	    R01,
11	    /** No cumple antigüedad. */
12	    R02,
13	    /** Sin saldo disponible. */
14	    R03,
15	    /** Monto inválido. */
16	    R04
17	}
18
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import java.time.DayOfWeek;
4	import java.time.LocalDate;
5	import java.util.Collection;
6	import java.util.Set;
7	import java.util.stream.Collectors;
8	
9	/** Festivos conocidos. Un año se considera cargado si tiene al menos un festivo. */
10	public final class CalendarioFestivos {
11	
12	    private final Set<LocalDate> festivos;
13	    private final Set<Integer> aniosCargados;
14	
15	    public CalendarioFestivos(Collection<LocalDate> festivos) {
16	        this.festivos = Set.copyOf(festivos);
17	        this.aniosCargados = this.festivos.stream().map(LocalDate::getYear).collect(Collectors.toUnmodifiableSet());
18	    }
19	
20	    /**
21	     * Primer día hábil estrictamente posterior a la fecha.
22	     *
23	     * @throws CalendarioNoDisponibleException si el cálculo llega a un año sin festivos cargados
24	     */
25	    public LocalDate siguienteDiaHabil(LocalDate fecha) {
26	        LocalDate candidata = fecha.plusDays(1);
27	        while (!esHabil(candidata)) {
28	            candidata = candidata.plusDays(1);
29	        }
30	        return candidata;
31	    }
32	
33	    private boolean esHabil(LocalDate fecha) {
34	        DayOfWeek dia = fecha.getDayOfWeek();
35	        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
36	            return false;
37	        }
38	        if (!aniosCargados.contains(fecha.getYear())) {
39	            throw new CalendarioNoDisponibleException(fecha.getYear());
40	        }
41	        return !festivos.contains(fecha);
42	    }
43	}
44
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.infrastructure.calendar;
2	
3	import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
4	import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
5	import java.io.IOException;
6	import java.io.UncheckedIOException;
7	import java.nio.charset.StandardCharsets;
8	import java.time.LocalDate;
9	import java.util.List;
10	import org.springframework.core.io.ClassPathResource;
11	import org.springframework.stereotype.Component;
12	
13	/** Lee los festivos una sola vez, al arrancar. Un archivo ausente o inválido impide el arranque. */
14	@Component
15	public class CsvCalendarioFestivosProvider implements CalendarioFestivosProvider {
16	
17	    static final String RECURSO = "calendario/festivos-colombia.csv";
18	
19	    private final CalendarioFestivos calendario = new CalendarioFestivos(leer());
20	
21	    @Override
22	    public CalendarioFestivos obtener() {
23	        return calendario;
24	    }
25	
26	    private static List<LocalDate> leer() {
27	        try {
28	            return new ClassPathResource(RECURSO).getContentAsString(StandardCharsets.UTF_8)
29	                    .lines()
30	                    .skip(1)
31	                    .filter(linea -> !linea.isBlank())
32	                    .map(linea -> LocalDate.parse(linea.split(",", 2)[0].strip()))
33	                    .toList();
34	        } catch (IOException e) {
35	            throw new UncheckedIOException("No se pudo leer " + RECURSO, e);
36	        }
37	    }
38	}
39
```

### Resultado · 22:30:58

```text
1	/**
2	 * Adaptador de salida: calendario de festivos cargado desde un recurso del servicio.
3	 */
4	package co.com.proteccion.cis.retiros.infrastructure.calendar;
5
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.port;
2	
3	import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
4	
5	/** Entrega el calendario de festivos vigente. */
6	public interface CalendarioFestivosProvider {
7	
8	    CalendarioFestivos obtener();
9	}
10
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import java.math.BigDecimal;
4	import java.time.LocalDate;
5	
6	/** Resultado de una simulación. {@code fechaValoracion} es {@code null} en los rechazos (RN-11). */
7	public record ResultadoSimulacion(CodigoResultado codigo, BigDecimal montoAprobado, LocalDate fechaValoracion) {
8	
9	    static ResultadoSimulacion rechazado(CodigoResultado codigo) {
10	        return new ResultadoSimulacion(codigo, BigDecimal.ZERO, null);
11	    }
12	}
13
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import java.math.BigDecimal;
4	import java.math.RoundingMode;
5	import java.time.LocalDate;
6	
7	/** Reglas RN-01 a RN-11 de spec/spec.md. El primer rechazo termina la evaluación. */
8	public final class SimuladorRetiro {
9	
10	    private static final String VIVIENDA = "VI";
11	    private static final String EDUCACION = "ED";
12	    private static final BigDecimal PORCENTAJE_MAXIMO = new BigDecimal("0.90");
13	    private static final int ANIOS_MINIMOS_VIVIENDA = 1;
14	    private static final int DIA_CORTE = 25;
15	
16	    /**
17	     * @throws CalendarioNoDisponibleException si la valoración necesita un año sin festivos cargados
18	     */
19	    public ResultadoSimulacion simular(SolicitudRetiro solicitud, CalendarioFestivos calendario) {
20	        if (solicitud.montoSolicitado().signum() <= 0) {
21	            return ResultadoSimulacion.rechazado(CodigoResultado.R04);
22	        }
23	        boolean esVivienda = VIVIENDA.equals(solicitud.motivo());
24	        if (!esVivienda && !EDUCACION.equals(solicitud.motivo())) {
25	            return ResultadoSimulacion.rechazado(CodigoResultado.R01);
26	        }
27	        BigDecimal neto = solicitud.saldoDisponible().subtract(solicitud.valorEmbargos());
28	        if (neto.signum() <= 0) {
29	            return ResultadoSimulacion.rechazado(CodigoResultado.R03);
30	        }
31	        if (esVivienda && !cumpleAntiguedad(solicitud)) {
32	            return ResultadoSimulacion.rechazado(CodigoResultado.R02);
33	        }
34	
35	        BigDecimal maximo = neto.multiply(PORCENTAJE_MAXIMO).setScale(0, RoundingMode.HALF_UP);
36	        BigDecimal tope = esVivienda ? maximo : maximo.min(solicitud.valorMatricula());
37	        BigDecimal aprobado = solicitud.montoSolicitado().min(tope);
38	        CodigoResultado codigo = aprobado.compareTo(solicitud.montoSolicitado()) == 0
39	                ? CodigoResultado.A00
40	                : CodigoResultado.A01;
41	        return new ResultadoSimulacion(codigo, aprobado, fechaValoracion(solicitud.fechaRadicacion(), calendario));
42	    }
43	
44	    private static boolean cumpleAntiguedad(SolicitudRetiro solicitud) {
45	        LocalDate aniversario = solicitud.fechaAfiliacion().plusYears(ANIOS_MINIMOS_VIVIENDA);
46	        return !solicitud.fechaRadicacion().isBefore(aniversario);
47	    }
48	
49	    private static LocalDate fechaValoracion(LocalDate radicacion, CalendarioFestivos calendario) {
50	        return radicacion.getDayOfMonth() > DIA_CORTE ? calendario.siguienteDiaHabil(radicacion) : radicacion;
51	    }
52	}
53
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	/** Se necesita saber si un día es hábil en un año sin festivos cargados. */
4	public class CalendarioNoDisponibleException extends RuntimeException {
5	
6	    public CalendarioNoDisponibleException(int anio) {
7	        super("No hay festivos cargados para el año " + anio);
8	    }
9	}
10
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.assertj.core.api.Assertions.assertThatThrownBy;
5	
6	import java.math.BigDecimal;
7	import java.time.LocalDate;
8	import java.util.List;
9	import org.junit.jupiter.api.DisplayName;
10	import org.junit.jupiter.api.Test;
11	import org.junit.jupiter.params.ParameterizedTest;
12	import org.junit.jupiter.params.provider.CsvSource;
13	import org.junit.jupiter.params.provider.ValueSource;
14	
15	class SimuladorRetiroTest {
16	
17	    private static final CalendarioFestivos CALENDARIO = new CalendarioFestivos(List.of(
18	            LocalDate.parse("2025-01-01"),
19	            LocalDate.parse("2026-05-01"),
20	            LocalDate.parse("2026-06-29"),
21	            LocalDate.parse("2027-01-01")));
22	
23	    private final SimuladorRetiro simulador = new SimuladorRetiro();
24	
25	    @ParameterizedTest
26	    @ValueSource(strings = {"0", "-1", "-50000"})
27	    @DisplayName("RN-01 y RN-11: monto no positivo se rechaza con R04")
28	    void montoNoPositivo(String monto) {
29	        assertRechazo(simular("VI", "1000", "0", "0", monto), CodigoResultado.R04);
30	    }
31	
32	    @ParameterizedTest
33	    @ValueSource(strings = {"CA", "XX", "vi", "ed", "VI ", ""})
34	    @DisplayName("RN-02: motivo distinto de VI o ED se rechaza con R01")
35	    void motivoNoValido(String motivo) {
36	        assertRechazo(simular(motivo, "1000", "0", "0", "100"), CodigoResultado.R01);
37	    }
38	
39	    @ParameterizedTest
40	    @CsvSource({"VI,1000.00,1000.00", "ED,1000.00,1000.00", "VI,1000.00,1000.01", "ED,1000.00,5000.00", "VI,0,0"})
41	    @DisplayName("RN-03: sin saldo neto positivo se rechaza con R03")
42	    void sinSaldoNeto(String motivo, String saldo, String embargos) {
43	        assertRechazo(simular(motivo, saldo, embargos, "500", "100"), CodigoResultado.R03);
44	    }
45	
46	    @Test
47	    @DisplayName("Orden: el monto se valida antes que el motivo")
48	    void montoAntesQueMotivo() {
49	        assertRechazo(simular("XX", "0", "0", "0", "0"), CodigoResultado.R04);
50	    }
51	
52	    @Test
53	    @DisplayName("Orden: el motivo se valida antes que el saldo")
54	    void motivoAntesQueSaldo() {
55	        assertRechazo(simular("XX", "0", "0", "0", "100"), CodigoResultado.R01);
56	    }
57	
58	    @Test
59	    @DisplayName("Orden: el saldo se valida antes que la antigüedad")
60	    void saldoAntesQueAntiguedad() {
61	        assertRechazo(simular("2025-09-24", "2025-09-01", "VI", "100", "100", "0", "100"), CodigoResultado.R03);
62	    }
63	
64	    @ParameterizedTest
65	    @CsvSource({
66	        "5.00,5",   // 4,50 sube
67	        "4.99,4",   // 4,491 baja
68	        "15.00,14", // 13,50 sube
69	        "0.55,0"    // 0,495 baja a cero
70	    })
71	    @DisplayName("RN-04 y RN-06: el máximo es el 90 % del neto con HALF_UP")
72	    void redondeoDelMaximo(String saldo, String maximo) {
73	        assertResultado(simular("VI", saldo, "0", "0", "1000"), CodigoResultado.A01, maximo);
74	    }
75	
76	    @ParameterizedTest
77	    @CsvSource({
78	        "2024-12-10,2025-12-09,R02",
79	        "2024-12-10,2025-12-10,A00",
80	        "2024-02-29,2025-02-27,R02",
81	        "2024-02-29,2025-02-28,A00"
82	    })
83	    @DisplayName("RN-05: vivienda exige un año por aniversario exacto")
84	    void antiguedadPorAniversario(String afiliacion, String radicacion, CodigoResultado esperado) {
85	        ResultadoSimulacion resultado = simular(radicacion, afiliacion, "VI", "10000000", "0", "0", "1000000");
86	
87	        assertThat(resultado.codigo()).isEqualTo(esperado);
88	    }
89	
90	    @Test
91	    @DisplayName("RN-07: educación no exige antigüedad")
92	    void educacionSinAntiguedad() {
93	        assertResultado(simular("2025-09-24", "2025-09-23", "ED", "1000", "0", "500", "400"),
94	                CodigoResultado.A00, "400");
95	    }
96	
97	    @ParameterizedTest
98	    @CsvSource({
99	        "500,A01,500",  // limita la matrícula
100	        "2000,A01,900", // limita el máximo
101	        "0,A01,0"       // caso borde P1
102	    })
103	    @DisplayName("RN-07: el tope de educación es el menor entre máximo y matrícula")
104	    void topeDeEducacion(String matricula, CodigoResultado codigo, String aprobado) {
105	        assertResultado(simular("ED", "1000", "0", matricula, "1000"), codigo, aprobado);
106	    }
107	
108	    @Test
109	    @DisplayName("RN-06: vivienda ignora la matrícula")
110	    void viviendaIgnoraMatricula() {
111	        assertResultado(simular("VI", "1000", "0", "1", "800"), CodigoResultado.A00, "800");
112	    }
113	
114	    @ParameterizedTest
115	    @CsvSource({"899,A00,899", "900,A00,900", "901,A01,900"})
116	    @DisplayName("RN-08: aprobación total hasta el tope y parcial por encima")
117	    void aprobacionTotalOParcial(String solicitado, CodigoResultado codigo, String aprobado) {
118	        assertResultado(simular("VI", "1000", "0", "0", solicitado), codigo, aprobado);
119	    }
120	
121	    @ParameterizedTest
122	    @CsvSource({
123	        "2026-07-25,2026-07-25", // sábado, día de corte
124	        "2026-05-01,2026-05-01", // festivo antes del corte
125	        "2026-07-26,2026-07-27", // primer día después del corte
126	        "2026-06-26,2026-06-30", // fin de semana y festivo
127	        "2026-04-30,2026-05-04", // festivo y fin de semana
128	        "2026-12-31,2027-01-04"  // cruce de año
129	    })
130	    @DisplayName("RN-09 y RN-10: fecha de valoración según el día de corte")
131	    void fechaDeValoracion(String radicacion, LocalDate valoracion) {
132	        ResultadoSimulacion resultado = simular(radicacion, "2010-01-01", "VI", "1000", "0", "0", "100");
133	
134	        assertThat(resultado.fechaValoracion()).isEqualTo(valoracion);
135	    }
136	
137	    @Test
138	    @DisplayName("RN-10: un año sin festivos cargados falla de forma explícita")
139	    void anioSinFestivos() {
140	        assertThatThrownBy(() -> simular("2027-12-31", "2010-01-01", "VI", "1000", "0", "0", "100"))
141	                .isInstanceOf(CalendarioNoDisponibleException.class)
142	                .hasMessageContaining("2028");
143	    }
144	
145	    @Test
146	    @DisplayName("Un rechazo no necesita calendario")
147	    void rechazoSinCalendario() {
148	        assertRechazo(simular("2027-12-31", "2010-01-01", "XX", "1000", "0", "0", "100"), CodigoResultado.R01);
149	    }
150	
[… 22 líneas omitidas]
```

### Resultado · 22:30:58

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
21	    private static final int DIGITOS_ENTEROS = 13;
22	    private static final int CENTAVOS = 2;
23	    private static final int PESOS = 0;
24	
25	    public SolicitudRetiro {
26	        Objects.requireNonNull(fechaRadicacion, "fechaRadicacion es obligatoria");
27	        Objects.requireNonNull(motivo, "motivo es obligatorio");
28	        Objects.requireNonNull(fechaAfiliacion, "fechaAfiliacion es obligatoria");
29	        saldoDisponible = noNegativo(normalizar(saldoDisponible, CENTAVOS, "saldoDisponible"), "saldoDisponible");
30	        valorEmbargos = noNegativo(normalizar(valorEmbargos, CENTAVOS, "valorEmbargos"), "valorEmbargos");
31	        valorMatricula = noNegativo(normalizar(valorMatricula, PESOS, "valorMatricula"), "valorMatricula");
32	        montoSolicitado = normalizar(montoSolicitado, PESOS, "montoSolicitado");
33	    }
34	
35	    private static BigDecimal normalizar(BigDecimal valor, int decimales, String campo) {
36	        Objects.requireNonNull(valor, () -> campo + " es obligatorio");
37	        if ((long) valor.precision() - valor.scale() > DIGITOS_ENTEROS) {
38	            throw new IllegalArgumentException(campo + " supera " + DIGITOS_ENTEROS + " dígitos enteros");
39	        }
40	        try {
41	            return valor.setScale(decimales, RoundingMode.UNNECESSARY);
42	        } catch (ArithmeticException e) {
43	            throw new IllegalArgumentException(campo + " admite máximo " + decimales + " decimales", e);
44	        }
45	    }
46	
47	    private static BigDecimal noNegativo(BigDecimal valor, String campo) {
48	        if (valor.signum() < 0) {
49	            throw new IllegalArgumentException(campo + " no puede ser negativo");
50	        }
51	        return valor;
52	    }
53	}
54
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.assertj.core.api.Assertions.assertThatThrownBy;
5	
6	import java.math.BigDecimal;
7	import java.time.LocalDate;
8	import org.junit.jupiter.api.DisplayName;
9	import org.junit.jupiter.api.Test;
10	import org.junit.jupiter.params.ParameterizedTest;
11	import org.junit.jupiter.params.provider.CsvSource;
12	
13	class SolicitudRetiroTest {
14	
15	    @ParameterizedTest
16	    @CsvSource({
17	        "-0.01,0,0,1,saldoDisponible",
18	        "0,-0.01,0,1,valorEmbargos",
19	        "0,0,-1,1,valorMatricula",
20	        "1.001,0,0,1,saldoDisponible",
21	        "0,0,0.5,1,valorMatricula",
22	        "0,0,0,1.5,montoSolicitado",
23	        "10000000000000,0,0,1,saldoDisponible",
24	        "0,0,0,1E+1000000000,montoSolicitado"
25	    })
26	    @DisplayName("Rechaza valores fuera del modelo de datos sin revelar el valor")
27	    void valoresFueraDeRango(String saldo, String embargos, String matricula, String monto, String campo) {
28	        assertThatThrownBy(() -> solicitud(saldo, embargos, matricula, monto))
29	                .isInstanceOf(IllegalArgumentException.class)
30	                .hasMessageStartingWith(campo);
31	    }
32	
33	    @Test
34	    @DisplayName("Acepta los límites del modelo y normaliza la escala")
35	    void limitesValidos() {
36	        SolicitudRetiro solicitud = solicitud("9999999999999.99", "0", "9999999999999", "-9999999999999.00");
37	
38	        assertThat(solicitud.valorEmbargos()).isEqualTo(new BigDecimal("0.00"));
39	        assertThat(solicitud.montoSolicitado()).isEqualTo(new BigDecimal("-9999999999999"));
40	    }
41	
42	    @Test
43	    @DisplayName("Exige los campos obligatorios")
44	    void camposObligatorios() {
45	        LocalDate fecha = LocalDate.parse("2025-01-02");
46	        BigDecimal uno = BigDecimal.ONE;
47	
48	        assertThatThrownBy(() -> new SolicitudRetiro(null, "VI", fecha, uno, uno, uno, uno))
49	                .isInstanceOf(NullPointerException.class).hasMessageContaining("fechaRadicacion");
50	        assertThatThrownBy(() -> new SolicitudRetiro(fecha, "VI", fecha, uno, uno, uno, null))
51	                .isInstanceOf(NullPointerException.class).hasMessageContaining("montoSolicitado");
52	    }
53	
54	    private static SolicitudRetiro solicitud(String saldo, String embargos, String matricula, String monto) {
55	        LocalDate fecha = LocalDate.parse("2025-01-02");
56	        return new SolicitudRetiro(fecha, "VI", fecha, new BigDecimal(saldo), new BigDecimal(embargos),
57	                new BigDecimal(matricula), new BigDecimal(monto));
58	    }
59	}
60
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.paridad;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	
5	import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
6	import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
7	import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
8	import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
9	import co.com.proteccion.cis.retiros.infrastructure.calendar.CsvCalendarioFestivosProvider;
10	import java.io.IOException;
11	import java.math.BigDecimal;
12	import java.nio.file.Files;
13	import java.nio.file.Path;
14	import java.time.LocalDate;
15	import java.util.ArrayList;
16	import java.util.LinkedHashMap;
17	import java.util.List;
18	import java.util.Map;
19	import org.junit.jupiter.api.DisplayName;
20	import org.junit.jupiter.api.Test;
21	
22	/**
23	 * Paridad controlada: cada caso dorado debe dar el resultado del legado o, si está declarado en
24	 * diferencias-esperadas.csv, el resultado nuevo aprobado en la sección 7 de spec/spec.md.
25	 */
26	class ParidadCasosDoradosTest {
27	
28	    private static final Path DORADOS = Path.of("../golden/casos.csv");
29	    private static final Path DIFERENCIAS = Path.of("src/test/resources/paridad/diferencias-esperadas.csv");
30	    private static final Path RESULTADOS = Path.of("target/paridad/resultados.csv");
31	
32	    private final SimuladorRetiro simulador = new SimuladorRetiro();
33	    private final CalendarioFestivos calendario = new CsvCalendarioFestivosProvider().obtener();
34	
35	    @Test
36	    @DisplayName("Los 200 casos dorados coinciden o tienen una diferencia declarada")
37	    void paridadControlada() throws IOException {
38	        Files.deleteIfExists(RESULTADOS);
39	        Map<String, String> legado = new LinkedHashMap<>();
40	        Map<String, String> obtenido = new LinkedHashMap<>();
41	        for (String[] caso : leer(DORADOS, 11)) {
42	            legado.put(caso[0], String.join(",", caso[8], caso[9], caso[10]));
43	            obtenido.put(caso[0], simular(caso));
44	        }
45	        escribir(obtenido);
46	
47	        Map<String, String> declaradas = new LinkedHashMap<>();
48	        for (String[] fila : leer(DIFERENCIAS, 5)) {
49	            declaradas.put(fila[0], String.join(",", fila[2], fila[3], fila[4]));
50	        }
51	        assertThat(legado).hasSize(200);
52	        assertThat(declaradas).hasSize(33);
53	        assertThat(legado.keySet()).containsAll(declaradas.keySet());
54	        declaradas.forEach((caso, nuevo) -> assertThat(nuevo)
55	                .as("%s está declarado como diferencia", caso).isNotEqualTo(legado.get(caso)));
56	
57	        Map<String, String> esperado = new LinkedHashMap<>(legado);
58	        esperado.putAll(declaradas);
59	        assertThat(obtenido).containsExactlyEntriesOf(esperado);
60	    }
61	
62	    private String simular(String[] caso) {
63	        ResultadoSimulacion resultado = simulador.simular(new SolicitudRetiro(
64	                LocalDate.parse(caso[1]), caso[2], LocalDate.parse(caso[3]), new BigDecimal(caso[4]),
65	                new BigDecimal(caso[5]), new BigDecimal(caso[6]), new BigDecimal(caso[7])), calendario);
66	        String fecha = resultado.fechaValoracion() == null ? "" : resultado.fechaValoracion().toString();
67	        return String.join(",", resultado.codigo().name(), resultado.montoAprobado().toPlainString(), fecha);
68	    }
69	
70	    private static List<String[]> leer(Path archivo, int columnas) throws IOException {
71	        List<String[]> filas = new ArrayList<>();
72	        for (String linea : Files.readAllLines(archivo).stream().skip(1).toList()) {
73	            String[] campos = linea.split(",", -1);
74	            assertThat(campos).as("%s: %s", archivo, linea).hasSize(columnas);
75	            filas.add(campos);
76	        }
77	        return filas;
78	    }
79	
80	    private static void escribir(Map<String, String> resultados) throws IOException {
81	        List<String> lineas = new ArrayList<>(List.of("caso_id,codigo,monto_aprobado,fecha_valoracion"));
82	        resultados.forEach((caso, resultado) -> lineas.add(caso + "," + resultado));
83	        Files.createDirectories(RESULTADOS.getParent());
84	        Files.write(RESULTADOS, lineas);
85	    }
86	}
87
```

### Resultado · 22:30:58

```text
1	package co.com.proteccion.cis.retiros.infrastructure.calendar;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	
5	import java.io.IOException;
6	import java.nio.charset.StandardCharsets;
7	import java.nio.file.Files;
8	import java.nio.file.Path;
9	import java.time.LocalDate;
10	import org.junit.jupiter.api.DisplayName;
11	import org.junit.jupiter.api.Test;
12	import org.springframework.core.io.ClassPathResource;
13	
14	class CsvCalendarioFestivosProviderTest {
15	
16	    @Test
17	    @DisplayName("Carga los festivos del recurso empaquetado")
18	    void cargaFestivos() {
19	        LocalDate valoracion = new CsvCalendarioFestivosProvider().obtener()
20	                .siguienteDiaHabil(LocalDate.parse("2025-06-27"));
21	
22	        assertThat(valoracion).isEqualTo("2025-07-01");
23	    }
24	
25	    @Test
26	    @DisplayName("El recurso empaquetado es igual al calendario de referencia de docs/")
27	    void igualAlCalendarioDeReferencia() throws IOException {
28	        String empaquetado = new ClassPathResource(CsvCalendarioFestivosProvider.RECURSO)
29	                .getContentAsString(StandardCharsets.UTF_8);
30	
31	        assertThat(empaquetado.lines())
32	                .containsExactlyElementsOf(Files.readAllLines(Path.of("../docs/festivos-colombia-2025-2027.csv")));
33	    }
34	}
35
```

### Herramienta: Bash · 22:31:15



```bash
git diff --no-index --stat docs/festivos-colombia-2025-2027.csv service/src/main/resources/calendario/festivos-colombia.csv; echo "csv exit $?"; git log --stat --oneline --format='%h %s' -- service .github .gitignore .gitleaks.toml golden legacy
```

### Herramienta: Bash · 22:31:16



```bash
git show HEAD:service/pom.xml; git show HEAD:.gitignore; git show HEAD:golden/casos.csv | git diff --no-index --stat - golden/casos.csv
```

### Resultado · 22:31:16

```text
csv exit 0
f0f36ee Kit inicial prueba técnica RETCES01

 .github/workflows/ci.yml                           |  43 ++++
 .gitignore                                         |   8 +
 golden/casos.csv                                   | 201 ++++++++++++++++++
 legacy/RETCES01.rpgle                              | 224 +++++++++++++++++++++
 legacy/RETCESPF.dds                                |  25 +++
 service/pom.xml                                    |  90 +++++++++
 .../cis/retiros/RetirosParcialesApplication.java   |  15 ++
 .../retiros/application/command/package-info.java  |   4 +
 .../retiros/application/query/package-info.java    |   4 +
 .../cis/retiros/domain/model/package-info.java     |   4 +
 .../cis/retiros/domain/port/package-info.java      |   4 +
 .../infrastructure/persistence/package-info.java   |   4 +
 .../retiros/infrastructure/web/package-info.java   |   4 +
 service/src/main/resources/application.yml         |  18 ++
 .../resources/db/migration/V1__esquema_inicial.sql |   2 +
 .../retiros/RetirosParcialesApplicationTests.java  |  15 ++
 service/src/test/resources/application-test.yml    |   7 +
 17 files changed, 672 insertions(+)
```

### Resultado · 22:31:16

```text
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
        <relativePath/>
    </parent>

    <groupId>co.com.proteccion.cis</groupId>
    <artifactId>retiros-parciales</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <name>retiros-parciales</name>
    <description>Simulación de retiro parcial de cesantías (modernización RETCES01) — prueba técnica CIS</description>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-jdbc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
            <plugin>
                <groupId>org.jacoco</groupId>
                <artifactId>jacoco-maven-plugin</artifactId>
                <version>0.8.12</version>
                <executions>
                    <execution>
                        <goals><goal>prepare-agent</goal></goals>
                    </execution>
                    <execution>
                        <id>report</id>
                        <phase>verify</phase>
                        <goals><goal>report</goal></goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
.env
target/
*.class
*.log
.idea/
.vscode/
*.iml
.DS_Store
```

### Herramienta: SubagentHandback · 22:31:37

**message:**

````
**Veredicto:** APROBAR CON OBSERVACIONES
**Criterios incumplidos:** ninguno
**Alcance:** cambios locales sin commit sobre `564ba12` (main). Leí completos `CLAUDE.md` y los 15 archivos nuevos que muestra `git status`. Como contexto leí `spec/spec.md`, `service/pom.xml` y `.gitignore`. La revisión fue solo lectura: no ejecuté pruebas ni código.

### Hallazgos

#### 1. [Media] Un decimal con exponente muy negativo puede agotar CPU y memoria en la validación
- **Ubicación:** [repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java:41 (guarda incompleta en la línea 37)
- **OWASP:** A06
- **Evidencia:**
  ```java
  if ((long) valor.precision() - valor.scale() > DIGITOS_ENTEROS) { ... }
  return valor.setScale(decimales, RoundingMode.UNNECESSARY);
  ```
- **Escenario:** la línea 37 frena exponentes positivos enormes (`1E+1000000000`, ya probado), pero no los negativos.
  - Con `saldoDisponible = 1E-100000000`, la resta da un número muy negativo y pasa la guarda.
  - Para reducir la escala, `setScale` construye internamente `10^99999998`, un entero de unos 40 MB, y luego divide. Un texto de 12 caracteres provoca así un costo desproporcionado, y varias solicitudes simultáneas podrían degradar el servicio.
  - Afecta a los cuatro campos monetarios.
- **Por qué Media:** hoy ningún endpoint llega a este código. Pasaría a ser explotable de forma remota si el futuro `POST` entrega el `BigDecimal` del JSON al dominio sin acotar antes la escala. Conviene resolverlo antes de publicar ese endpoint.
- **Corrección:** acotar la escala antes de `setScale`, por ejemplo rechazando `valor.scale()` por encima de un límite pequeño y holgado. Si se prefiere no aceptar ceros sobrantes, basta con rechazar `valor.scale() > decimales`. Agregar a `SolicitudRetiroTest` un caso como `1E-100000000`, con límite de tiempo. Validar también en el DTO.
- **Confianza:** la guarda incompleta está confirmada en el código. El costo es probable: se deduce del comportamiento conocido de `BigDecimal.setScale` y falta medirlo.

#### 2. [Baja] `motivo` no tiene límite de longitud
- **Ubicación:** [repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java:27
- **OWASP:** A06
- **Evidencia:** `Objects.requireNonNull(motivo, "motivo es obligatorio");` es la única comprobación. La sección 5 de la especificación define un texto de 1 o 2 caracteres.
- **Escenario:** un motivo muy largo se evalúa como R01 en lugar de rechazarse por formato. Como la especificación pide guardar también los rechazos, el texto llegaría a la futura persistencia. Hoy no es explotable.
- **Corrección:** limitar la longitud a 1 o 2 caracteres en el DTO o en el record, y conservar R01 para motivos desconocidos de esa longitud. Si se aplica en el record, hay que decidir qué pasa con los casos `""` y `"VI "` de `SimuladorRetiroTest:33`, que hoy esperan R01.
- **Confianza:** confirmado en el código.

### Descartados
- **Fallo que termine en aprobación (R-6):** un año sin festivos lanza `CalendarioNoDisponibleException`. Un CSV ausente o con fechas inválidas lanza una excepción al construir el componente. No hay excepciones silenciadas.
- **Embargos negativos que inflen el saldo:** `SolicitudRetiro` rechaza negativos en saldo, embargos y matrícula.
- **Datos financieros en logs o mensajes (R-3):** el cambio no escribe logs, y los mensajes de error propios nombran el campo sin incluir el valor.
- **Lectura de archivos controlada por el usuario:** la ruta del calendario es una constante del classpath. Las rutas de las pruebas también son fijas.
- **Bucle sin fin en `siguienteDiaHabil`:** termina al encontrar un día hábil o al llegar a un año sin festivos cargados.
- **Calendario alterado:** `git diff --no-index` no muestra diferencias entre el CSV empaquetado y el de `docs/`.
- **Pruebas o datos dorados debilitados (R-5):** `golden/`, `legacy/`, `pom.xml` y el CI no tienen cambios. Las 33 diferencias declaradas corresponden a la sección 7 de la especificación.
- **Secretos, SQL, dependencias nuevas o instrucciones dirigidas al revisor:** no encontré ninguno en el cambio.

### Fuera de foco
- Sin defectos de negocio o arquitectura que reportar.

### Sin verificar
- **Resultado de `mvn verify` y de la prueba de paridad:** no los ejecuté.
- **Manejo HTTP de las excepciones del dominio:** aún no existe. Al crear los endpoints, comprobar que `NullPointerException`, `IllegalArgumentException`, `CalendarioNoDisponibleException` y `DateTimeException` (posible con fechas extremas en `plusYears` o `plusDays`) no expongan detalles internos.
- **Logs futuros:** el `toString()` generado de `SolicitudRetiro` y `ResultadoSimulacion` incluye saldos, embargos y montos. Los handlers no deben registrar esos objetos.
- **Riesgo conocido:** la autenticación está fuera del alcance de la especificación. Este cambio no amplía la exposición.
````

### Resultado · 22:31:37

```text
{"success":true,"message":"Report delivered to your caller."}
```

### Encargo recibido · 22:32:10

The coordinator sent a message while you were working:
Segunda revisión: hubo cambios después de tu informe.

Archivos modificados desde entonces, todavía sin commit ni seguimiento en git, bajo service/src/:
- main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
- test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
- test/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiroTest.java

Vuelve a leerlos completos, comprueba el estado de tus dos hallazgos en el código actual y busca problemas nuevos introducidos por estos cambios. Mantén tus límites de solo lectura y entrega el informe completo con tu estructura y un veredicto sobre el cambio entero.

Address this before completing your current task.

### Herramienta: Bash · 22:32:12



```bash
git rev-parse HEAD && git status --short -uall && git diff HEAD --stat
```

### Herramienta: Read · 22:32:13

**file_path:**

```
[repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
```

### Herramienta: Read · 22:32:14

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
```

### Herramienta: Read · 22:32:14

**file_path:**

```
[repo]/service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiroTest.java
```

### Resultado · 22:32:14

```text
564ba1256d5eb1ce13164583703967a933b07939
 M CLAUDE.md
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioFestivos.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CalendarioNoDisponibleException.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/CodigoResultado.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/ResultadoSimulacion.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiro.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java
?? service/src/main/java/co/com/proteccion/cis/retiros/domain/port/CalendarioFestivosProvider.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProvider.java
?? service/src/main/java/co/com/proteccion/cis/retiros/infrastructure/calendar/package-info.java
?? service/src/main/resources/calendario/festivos-colombia.csv
?? service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SimuladorRetiroTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiroTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/infrastructure/calendar/CsvCalendarioFestivosProviderTest.java
?? service/src/test/java/co/com/proteccion/cis/retiros/paridad/ParidadCasosDoradosTest.java
?? service/src/test/resources/paridad/diferencias-esperadas.csv
 CLAUDE.md | 1 +
 1 file changed, 1 insertion(+)
```

### Resultado · 22:32:14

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
26	    private static final int PESOS = 0;
27	
28	    public SolicitudRetiro {
29	        Objects.requireNonNull(fechaRadicacion, "fechaRadicacion es obligatoria");
30	        Objects.requireNonNull(motivo, "motivo es obligatorio");
31	        if (motivo.isEmpty() || motivo.length() > LONGITUD_MAXIMA_MOTIVO) {
32	            throw new IllegalArgumentException("motivo debe tener 1 o " + LONGITUD_MAXIMA_MOTIVO + " caracteres");
33	        }
34	        Objects.requireNonNull(fechaAfiliacion, "fechaAfiliacion es obligatoria");
35	        saldoDisponible = noNegativo(normalizar(saldoDisponible, CENTAVOS, "saldoDisponible"), "saldoDisponible");
36	        valorEmbargos = noNegativo(normalizar(valorEmbargos, CENTAVOS, "valorEmbargos"), "valorEmbargos");
37	        valorMatricula = noNegativo(normalizar(valorMatricula, PESOS, "valorMatricula"), "valorMatricula");
38	        montoSolicitado = normalizar(montoSolicitado, PESOS, "montoSolicitado");
39	    }
40	
41	    private static BigDecimal normalizar(BigDecimal valor, int decimales, String campo) {
42	        Objects.requireNonNull(valor, () -> campo + " es obligatorio");
43	        if ((long) valor.precision() - valor.scale() > DIGITOS_ENTEROS) {
44	            throw new IllegalArgumentException(campo + " supera " + DIGITOS_ENTEROS + " dígitos enteros");
45	        }
46	        if (valor.scale() > ESCALA_MAXIMA) {
47	            throw new IllegalArgumentException(campo + " admite máximo " + decimales + " decimales");
48	        }
49	        try {
50	            return valor.setScale(decimales, RoundingMode.UNNECESSARY);
51	        } catch (ArithmeticException e) {
52	            throw new IllegalArgumentException(campo + " admite máximo " + decimales + " decimales", e);
53	        }
54	    }
55	
56	    private static BigDecimal noNegativo(BigDecimal valor, String campo) {
57	        if (valor.signum() < 0) {
58	            throw new IllegalArgumentException(campo + " no puede ser negativo");
59	        }
60	        return valor;
61	    }
62	}
63
```

### Resultado · 22:32:14

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.assertj.core.api.Assertions.assertThatThrownBy;
5	
6	import java.math.BigDecimal;
7	import java.time.LocalDate;
8	import java.util.List;
9	import org.junit.jupiter.api.DisplayName;
10	import org.junit.jupiter.api.Test;
11	import org.junit.jupiter.params.ParameterizedTest;
12	import org.junit.jupiter.params.provider.CsvSource;
13	import org.junit.jupiter.params.provider.ValueSource;
14	
15	class SimuladorRetiroTest {
16	
17	    private static final CalendarioFestivos CALENDARIO = new CalendarioFestivos(List.of(
18	            LocalDate.parse("2025-01-01"),
19	            LocalDate.parse("2026-05-01"),
20	            LocalDate.parse("2026-06-29"),
21	            LocalDate.parse("2027-01-01")));
22	
23	    private final SimuladorRetiro simulador = new SimuladorRetiro();
24	
25	    @ParameterizedTest
26	    @ValueSource(strings = {"0", "-1", "-50000"})
27	    @DisplayName("RN-01 y RN-11: monto no positivo se rechaza con R04")
28	    void montoNoPositivo(String monto) {
29	        assertRechazo(simular("VI", "1000", "0", "0", monto), CodigoResultado.R04);
30	    }
31	
32	    @ParameterizedTest
33	    @ValueSource(strings = {"CA", "XX", "vi", "ed", "V"})
34	    @DisplayName("RN-02: motivo distinto de VI o ED se rechaza con R01")
35	    void motivoNoValido(String motivo) {
36	        assertRechazo(simular(motivo, "1000", "0", "0", "100"), CodigoResultado.R01);
37	    }
38	
39	    @ParameterizedTest
40	    @CsvSource({"VI,1000.00,1000.00", "ED,1000.00,1000.00", "VI,1000.00,1000.01", "ED,1000.00,5000.00", "VI,0,0"})
41	    @DisplayName("RN-03: sin saldo neto positivo se rechaza con R03")
42	    void sinSaldoNeto(String motivo, String saldo, String embargos) {
43	        assertRechazo(simular(motivo, saldo, embargos, "500", "100"), CodigoResultado.R03);
44	    }
45	
46	    @Test
47	    @DisplayName("Orden: el monto se valida antes que el motivo")
48	    void montoAntesQueMotivo() {
49	        assertRechazo(simular("XX", "0", "0", "0", "0"), CodigoResultado.R04);
50	    }
51	
52	    @Test
53	    @DisplayName("Orden: el motivo se valida antes que el saldo")
54	    void motivoAntesQueSaldo() {
55	        assertRechazo(simular("XX", "0", "0", "0", "100"), CodigoResultado.R01);
56	    }
57	
58	    @Test
59	    @DisplayName("Orden: el saldo se valida antes que la antigüedad")
60	    void saldoAntesQueAntiguedad() {
61	        assertRechazo(simular("2025-09-24", "2025-09-01", "VI", "100", "100", "0", "100"), CodigoResultado.R03);
62	    }
63	
64	    @ParameterizedTest
65	    @CsvSource({
66	        "5.00,5",   // 4,50 sube
67	        "4.99,4",   // 4,491 baja
68	        "15.00,14", // 13,50 sube
69	        "0.55,0"    // 0,495 baja a cero
70	    })
71	    @DisplayName("RN-04 y RN-06: el máximo es el 90 % del neto con HALF_UP")
72	    void redondeoDelMaximo(String saldo, String maximo) {
73	        assertResultado(simular("VI", saldo, "0", "0", "1000"), CodigoResultado.A01, maximo);
74	    }
75	
76	    @ParameterizedTest
77	    @CsvSource({
78	        "2024-12-10,2025-12-09,R02",
79	        "2024-12-10,2025-12-10,A00",
80	        "2024-02-29,2025-02-27,R02",
81	        "2024-02-29,2025-02-28,A00"
82	    })
83	    @DisplayName("RN-05: vivienda exige un año por aniversario exacto")
84	    void antiguedadPorAniversario(String afiliacion, String radicacion, CodigoResultado esperado) {
85	        ResultadoSimulacion resultado = simular(radicacion, afiliacion, "VI", "10000000", "0", "0", "1000000");
86	
87	        assertThat(resultado.codigo()).isEqualTo(esperado);
88	    }
89	
90	    @Test
91	    @DisplayName("RN-07: educación no exige antigüedad")
92	    void educacionSinAntiguedad() {
93	        assertResultado(simular("2025-09-24", "2025-09-23", "ED", "1000", "0", "500", "400"),
94	                CodigoResultado.A00, "400");
95	    }
96	
97	    @ParameterizedTest
98	    @CsvSource({
99	        "500,A01,500",  // limita la matrícula
100	        "2000,A01,900", // limita el máximo
101	        "0,A01,0"       // caso borde P1
102	    })
103	    @DisplayName("RN-07: el tope de educación es el menor entre máximo y matrícula")
104	    void topeDeEducacion(String matricula, CodigoResultado codigo, String aprobado) {
105	        assertResultado(simular("ED", "1000", "0", matricula, "1000"), codigo, aprobado);
106	    }
107	
108	    @Test
109	    @DisplayName("RN-06: vivienda ignora la matrícula")
110	    void viviendaIgnoraMatricula() {
111	        assertResultado(simular("VI", "1000", "0", "1", "800"), CodigoResultado.A00, "800");
112	    }
113	
114	    @ParameterizedTest
115	    @CsvSource({"899,A00,899", "900,A00,900", "901,A01,900"})
116	    @DisplayName("RN-08: aprobación total hasta el tope y parcial por encima")
117	    void aprobacionTotalOParcial(String solicitado, CodigoResultado codigo, String aprobado) {
118	        assertResultado(simular("VI", "1000", "0", "0", solicitado), codigo, aprobado);
119	    }
120	
121	    @ParameterizedTest
122	    @CsvSource({
123	        "2026-07-25,2026-07-25", // sábado, día de corte
124	        "2026-05-01,2026-05-01", // festivo antes del corte
125	        "2026-07-26,2026-07-27", // primer día después del corte
126	        "2026-06-26,2026-06-30", // fin de semana y festivo
127	        "2026-04-30,2026-05-04", // festivo y fin de semana
128	        "2026-12-31,2027-01-04"  // cruce de año
129	    })
130	    @DisplayName("RN-09 y RN-10: fecha de valoración según el día de corte")
131	    void fechaDeValoracion(String radicacion, LocalDate valoracion) {
132	        ResultadoSimulacion resultado = simular(radicacion, "2010-01-01", "VI", "1000", "0", "0", "100");
133	
134	        assertThat(resultado.fechaValoracion()).isEqualTo(valoracion);
135	    }
136	
137	    @Test
138	    @DisplayName("RN-10: un año sin festivos cargados falla de forma explícita")
139	    void anioSinFestivos() {
140	        assertThatThrownBy(() -> simular("2027-12-31", "2010-01-01", "VI", "1000", "0", "0", "100"))
141	                .isInstanceOf(CalendarioNoDisponibleException.class)
142	                .hasMessageContaining("2028");
143	    }
144	
145	    @Test
146	    @DisplayName("Un rechazo no necesita calendario")
147	    void rechazoSinCalendario() {
148	        assertRechazo(simular("2027-12-31", "2010-01-01", "XX", "1000", "0", "0", "100"), CodigoResultado.R01);
149	    }
150	
[… 22 líneas omitidas]
```

### Resultado · 22:32:14

```text
1	package co.com.proteccion.cis.retiros.domain.model;
2	
3	import static org.assertj.core.api.Assertions.assertThat;
4	import static org.assertj.core.api.Assertions.assertThatThrownBy;
5	import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
6	
7	import java.math.BigDecimal;
8	import java.time.Duration;
9	import java.time.LocalDate;
10	import org.junit.jupiter.api.DisplayName;
11	import org.junit.jupiter.api.Test;
12	import org.junit.jupiter.params.ParameterizedTest;
13	import org.junit.jupiter.params.provider.CsvSource;
14	import org.junit.jupiter.params.provider.ValueSource;
15	
16	class SolicitudRetiroTest {
17	
18	    @ParameterizedTest
19	    @CsvSource({
20	        "-0.01,0,0,1,saldoDisponible",
21	        "0,-0.01,0,1,valorEmbargos",
22	        "0,0,-1,1,valorMatricula",
23	        "1.001,0,0,1,saldoDisponible",
24	        "0,0,0.5,1,valorMatricula",
25	        "0,0,0,1.5,montoSolicitado",
26	        "10000000000000,0,0,1,saldoDisponible",
27	        "0,0,0,1E+1000000000,montoSolicitado"
28	    })
29	    @DisplayName("Rechaza valores fuera del modelo de datos sin revelar el valor")
30	    void valoresFueraDeRango(String saldo, String embargos, String matricula, String monto, String campo) {
31	        assertThatThrownBy(() -> solicitud(saldo, embargos, matricula, monto))
32	                .isInstanceOf(IllegalArgumentException.class)
33	                .hasMessageStartingWith(campo);
34	    }
35	
36	    @Test
37	    @DisplayName("Rechaza un exponente negativo enorme sin gastar CPU ni memoria")
38	    void exponenteNegativoEnorme() {
39	        assertTimeoutPreemptively(Duration.ofMillis(500), () ->
40	                assertThatThrownBy(() -> solicitud("1E-20000000", "0", "0", "1"))
41	                        .isInstanceOf(IllegalArgumentException.class)
42	                        .hasMessageStartingWith("saldoDisponible"));
43	    }
44	
45	    @ParameterizedTest
46	    @ValueSource(strings = {"", "VI ", "VIVIENDA"})
47	    @DisplayName("Rechaza un motivo que no tenga 1 o 2 caracteres")
48	    void motivoConLongitudInvalida(String motivo) {
49	        LocalDate fecha = LocalDate.parse("2025-01-02");
50	        BigDecimal uno = BigDecimal.ONE;
51	
52	        assertThatThrownBy(() -> new SolicitudRetiro(fecha, motivo, fecha, uno, uno, uno, uno))
53	                .isInstanceOf(IllegalArgumentException.class)
54	                .hasMessageStartingWith("motivo");
55	    }
56	
57	    @Test
58	    @DisplayName("Acepta los límites del modelo y normaliza la escala")
59	    void limitesValidos() {
60	        SolicitudRetiro solicitud = solicitud("9999999999999.99", "0", "9999999999999", "-9999999999999.00");
61	
62	        assertThat(solicitud.valorEmbargos()).isEqualTo(new BigDecimal("0.00"));
63	        assertThat(solicitud.montoSolicitado()).isEqualTo(new BigDecimal("-9999999999999"));
64	    }
65	
66	    @Test
67	    @DisplayName("Exige los campos obligatorios")
68	    void camposObligatorios() {
69	        LocalDate fecha = LocalDate.parse("2025-01-02");
70	        BigDecimal uno = BigDecimal.ONE;
71	
72	        assertThatThrownBy(() -> new SolicitudRetiro(null, "VI", fecha, uno, uno, uno, uno))
73	                .isInstanceOf(NullPointerException.class).hasMessageContaining("fechaRadicacion");
74	        assertThatThrownBy(() -> new SolicitudRetiro(fecha, "VI", fecha, uno, uno, uno, null))
75	                .isInstanceOf(NullPointerException.class).hasMessageContaining("montoSolicitado");
76	    }
77	
78	    private static SolicitudRetiro solicitud(String saldo, String embargos, String matricula, String monto) {
79	        LocalDate fecha = LocalDate.parse("2025-01-02");
80	        return new SolicitudRetiro(fecha, "VI", fecha, new BigDecimal(saldo), new BigDecimal(embargos),
81	                new BigDecimal(matricula), new BigDecimal(monto));
82	    }
83	}
84
```

### Herramienta: SubagentHandback · 22:32:32

**message:**

```
**Veredicto:** APROBAR
**Criterios incumplidos:** ninguno
**Alcance:** segunda revisión de los cambios locales sin commit sobre `564ba12` (main).
- **Releídos completos:** `SolicitudRetiro.java`, `SolicitudRetiroTest.java` y `SimuladorRetiroTest.java`.
- **Resto del cambio:** `CLAUDE.md` y los otros 12 archivos nuevos los leí completos en la primera revisión y no los releí. `git status` muestra el mismo conjunto de archivos, pero no permite saber si cambió el contenido de los que no tienen seguimiento. Para esos 12 me apoyo en tu lista de modificados.
- Solo lectura: no ejecuté pruebas ni código.

### Hallazgos
Ninguno abierto. Estado de los dos anteriores:

| Hallazgo anterior | Estado | Evidencia en el código actual |
| --- | --- | --- |
| 1. [Media] Exponente negativo enorme agota CPU y memoria | Resuelto | `SolicitudRetiro.java:46` rechaza `valor.scale() > 15` antes de `setScale` (línea 50) |
| 2. [Baja] `motivo` sin límite de longitud | Resuelto | `SolicitudRetiro.java:31` exige 1 o 2 caracteres, como la sección 5 de la especificación |

Ruta completa: [repo]/service/src/main/java/co/com/proteccion/cis/retiros/domain/model/SolicitudRetiro.java

En el hallazgo 1, las dos guardas juntas cierran ambos extremos: la escala que llega a `setScale` queda entre -12 y 15, y la precisión no pasa de 28 dígitos. Se aplican a los cuatro campos monetarios.

### Descartados
- **Evasión con cero y exponente enorme:** `0E+1000000000` cae en la guarda de la línea 43 y `0E-1000000000` en la de la línea 46.
- **Desbordamiento en la resta de la línea 43:** se calcula en `long`.
- **Datos sensibles en los errores nuevos:** los mensajes indican el campo y el límite, no el valor recibido.
- **Pruebas debilitadas (R-5):** `""` y `"VI "` salieron de la prueba de R01 en `SimuladorRetiroTest`, pero ahora se verifican como entrada inválida en `SolicitudRetiroTest:46`. Es coherente con la especificación: un motivo desconocido de 1 o 2 caracteres sigue dando R01.
- **De la primera revisión, sin cambios:** no encontré fallos que terminen en aprobación, datos financieros en logs, secretos, SQL, dependencias nuevas ni instrucciones dirigidas al revisor.

### Fuera de foco
- `SolicitudRetiroTest:39` usa un límite de 500 ms de reloj, que podría fallar de forma intermitente en un CI lento.

### Sin verificar
- **Resultado de `mvn verify` y de la paridad** después de estos cambios.
- **Eficacia de la prueba de regresión:** no medí si `1E-20000000` superaba 500 ms con el código anterior. Si no los superaba, la prueba pasaría también sin la guarda, porque el tipo y el inicio del mensaje de error son iguales. La corrección no depende de esto.
- **Manejo HTTP futuro:** al crear los endpoints, comprobar que `NullPointerException`, `IllegalArgumentException`, `CalendarioNoDisponibleException` y `DateTimeException` (posible con fechas extremas) no expongan detalles internos.
- **Persistencia y logs futuros:** `motivo` admite caracteres de control dentro de sus 2 posiciones. PostgreSQL no acepta `U+0000` en texto, y un salto de línea no debe llegar sin escapar a los logs. Además, el `toString()` de `SolicitudRetiro` y `ResultadoSimulacion` incluye montos, así que no deben registrarse.
- **Riesgo conocido:** la autenticación está fuera del alcance de la especificación. Este cambio no amplía la exposición.
```

### Resultado · 22:32:32

```text
{"success":true,"message":"Report delivered to your caller."}
```
