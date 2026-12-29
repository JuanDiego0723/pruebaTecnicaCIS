---
description: Lleva un cambio de la especificación al código probado y revisado (especificar, generar, verificar y revisar)
argument-hint: <regla, endpoint o cambio que se quiere construir>
disable-model-invocation: true
---

# Desarrollar un cambio

Cambio solicitado: **$ARGUMENTS**

Si el cambio está vacío, pregunta qué se quiere construir y detente.

Ejecuta las fases en orden y sigue `CLAUDE.md`. No pases a la siguiente fase si la actual no cumplió su condición de salida. Al comenzar cada una, di en una línea en cuál estás.

## Fase 0. Punto de partida

1. Ejecuta `git status --short`. Si hay cambios sin commit, enuméralos y no los modifiques ni los mezcles con este trabajo. Si se cruzan con los archivos que necesitas, pregunta.
2. Ejecuta `mvn -B verify` en `service/` con Java 21.

**Salida:** el build inicial está en verde. Si falla, informa y detente: no construyas sobre un build roto.

## Fase 1. Especificar

1. Busca en `spec/spec.md` las reglas `RN-xx`, el contrato y los criterios Gherkin que respaldan el cambio.
2. Según lo que encuentres:
   - **Ya está especificado:** cita las reglas y continúa sin pedir aprobación.
   - **Falta o cambia una regla, el contrato o una diferencia esperada:** propón el texto exacto para la especificación, sus criterios Gherkin y el efecto en los casos dorados. **Detente y espera aprobación** antes de editarla.
3. Presenta un plan breve: archivos por paquete, pruebas y riesgos.

**Salida:** cada comportamiento que vas a construir tiene una regla aprobada en `spec/spec.md`.

## Fase 2. Generar

1. Escribe primero las pruebas de cada regla y caso borde, y comprueba que fallan por la razón esperada.
2. Escribe el código mínimo para que pasen, en este orden: `domain`, `application`, `infrastructure`.
3. No cambies nada ajeno al cambio solicitado.

**Salida:** las pruebas nuevas pasan y ningún archivo de `domain` importa frameworks.

## Fase 3. Verificar

1. Ejecuta `mvn -B verify` completo.
2. Si el cambio toca reglas, calendario o la prueba de paridad, usa la skill `verificar-paridad`.

**Salida:** build en verde y paridad sin incumplimientos. Si la prueba de paridad aún no existe, dilo de forma explícita; no la des por cumplida.

## Fase 4. Revisar

1. Lanza el subagente `revisor-seguridad` sobre los cambios locales. Indícale los archivos de este cambio, incluidos los nuevos, y el objetivo, **sin adelantarle tu opinión**.
2. Contrasta cada hallazgo con el código:
   - **Válido:** corrígelo, agrega una prueba cuando sea posible y repite la fase 3.
   - **Falso positivo:** no lo apliques y explica por qué con evidencia.
3. Si hubo correcciones, vuelve a lanzar el revisor. Haz como máximo **2 ciclos** de corrección; si sigue rechazando, detente y presenta los hallazgos abiertos.

**Salida:** veredicto APROBAR o APROBAR CON OBSERVACIONES. No descartes por tu cuenta un hallazgo crítico o alto: lo decide la persona responsable.

## Fase 5. Entregar

1. Actualiza `AI_LOG.md` solo con lo que ocurrió: decisiones, propuestas rechazadas por la persona y hallazgos descartados.
2. Presenta este resumen:

   | Punto | Contenido |
   | --- | --- |
   | Reglas | `RN-xx` implementadas |
   | Archivos | Creados y modificados |
   | Pruebas | Total, fallos y resultado de `mvn verify` |
   | Paridad | Coincidencias, diferencias esperadas e incumplimientos |
   | Revisión | Veredicto, hallazgos corregidos y descartados |
   | Pendientes | Lo que no se hizo o no se pudo comprobar |

3. Propón un mensaje de commit con el prefijo del reto. **No hagas commit ni push** sin aprobación.

## Reglas de todo el flujo

- Si te detienes, di en qué fase, por qué y qué necesitas para continuar.
- No declares cumplida una fase sin haber ejecutado sus comprobaciones.
- No modifiques `golden/`, `legacy/` ni las pruebas existentes para que algo pase.
