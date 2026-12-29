# AI_LOG — bitácora de trabajo con IA

Registra aquí, a medida que avanzas, cómo trabajaste con los agentes. Breve y honesto: se valora más un rechazo bien explicado que una lista larga.

## Decisiones clave

| Reto | Decisión | Por qué |
| --- | --- | --- |
| R1 | Si los embargos igualan o superan el saldo, se rechaza con R03 | Está explícito en `docs/reglas-negocio.md` (3.4). El legado usa `%abs` y aprueba 4 casos sin saldo |
| R1 | El máximo se redondea al peso más cercano | Está explícito en `docs/reglas-negocio.md` (sección 4). El legado trunca |
| R1 | Un año de antigüedad se cuenta por aniversario exacto | El documento dice "mínimo un año" sin precisar cómo contarlo. Es una decisión propia; el legado resta meses sin mirar el día |
| R1 | Se usa el calendario de festivos 2025-2027 | Supuesto propuesto por la IA, incluido en la especificación: la tabla del legado solo cubre 2023-2024 |
| R1 | Se aceptan 33 diferencias frente a `golden/casos.csv`, todas identificadas | Son consecuencia de las cuatro decisiones anteriores. Detalle en `spec/spec.md`, sección 7 |

## Salidas de la IA que rechacé

| Reto | Qué propuso la IA | Por qué la rechacé | Cómo lo verifiqué |
| --- | --- | --- | --- |
| R1 | Que mandaran los casos dorados y se conservaran los defectos del legado para lograr la paridad | El documento funcional ya definía los embargos y el redondeo | La IA simuló las reglas nuevas contra los 200 casos: 167 coinciden y 33 cambian por causas conocidas |

## Correcciones manuales al código

| Archivo | Qué cambié a mano | Por qué no lo hizo el agente |
| --- | --- | --- |
| | | |

## Prompts o patrones que funcionaron

- **R1, leer antes de construir:** pedir primero un recorrido de solo lectura con mapa, reglas y conflictos permitió decidir antes de escribir la especificación.
- **R1, contrastar con datos:** simular el RPG contra los casos dorados (200 de 200) mostró qué casos cambia cada contradicción.
