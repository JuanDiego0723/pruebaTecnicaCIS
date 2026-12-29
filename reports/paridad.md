# Reporte de paridad: RETCES01 frente a retiros-parciales

| | |
| --- | --- |
| Fecha | 2026-12-28 |
| Código evaluado | El del commit que incluye este reporte, construido sobre `532bde3` |
| Alcance | Reglas RN-01 a RN-11, ejecutadas en el dominio. Los endpoints y la persistencia tienen sus propias pruebas |
| Entorno | Java 21, `mvn -B verify`: 105 pruebas, 0 fallos |

## Resultado

| Casos | Cantidad |
| --- | --- |
| Coinciden con el legado en código, monto y fecha | **167** |
| Difieren por una decisión documentada | **33** |
| Difieren sin explicación | **0** |
| Total | **200** |

No se buscó el 100 % a propósito: llegar a él exigía conservar defectos del legado que contradicen el documento funcional. Una simulación del RPG con todos sus defectos sí reproduce los 200 casos, lo que confirma que las causas están bien identificadas.

## Por qué difieren

| Causa | Casos | Legado | Servicio nuevo | Justificación |
| --- | --- | --- | --- | --- |
| D1 | 4 | `%abs` convierte en saldo positivo un embargo mayor que el saldo, y aprueba | Rechaza con R03 | `docs/reglas-negocio.md`, 3.4 |
| D2 | 19 | Trunca el máximo a pesos | Redondea al peso más cercano: $1 más | `docs/reglas-negocio.md`, sección 4 |
| D3 | 5 | Resta meses calendario sin mirar el día | Exige el aniversario exacto y rechaza con R02 | Decisión del responsable del desarrollo; el documento solo dice "mínimo un año" |
| D4 | 5 | Usa festivos de 2023-2024, ya vencidos | Usa el calendario 2025-2027 y corre la fecha al día hábil | El documento exige valorar en día hábil |

**La causa más grave es D1:** el legado aprueba retiros a afiliados sin saldo disponible.

C018 y C078 también diferirían por redondeo, pero terminan en R02 y se cuentan solo en D3.

## Detalle de las diferencias

Cada resultado se lee como codigo / monto_aprobado / fecha_valoracion.

| Caso | Causa | Legado | Nuevo servicio |
| --- | --- | --- | --- |
| C034 | D1 | A00 / 2612000 / 2025-08-08 | R03 / 0 / — |
| C061 | D1 | A00 / 6877000 / 2026-06-19 | R03 / 0 / — |
| C170 | D1 | A00 / 1420000 / 2026-02-17 | R03 / 0 / — |
| C188 | D1 | A00 / 4311000 / 2026-09-01 | R03 / 0 / — |
| C001 | D2 | A01 / 98798321 / 2025-09-24 | A01 / 98798322 / 2025-09-24 |
| C005 | D2 | A01 / 5139987 / 2025-10-09 | A01 / 5139988 / 2025-10-09 |
| C012 | D2 | A01 / 39414345 / 2026-01-22 | A01 / 39414346 / 2026-01-22 |
| C015 | D2 | A01 / 3978330 / 2025-10-11 | A01 / 3978331 / 2025-10-11 |
| C043 | D2 | A01 / 76582602 / 2026-11-14 | A01 / 76582603 / 2026-11-14 |
| C051 | D2 | A01 / 41696206 / 2025-10-05 | A01 / 41696207 / 2025-10-05 |
| C055 | D2 | A01 / 89612939 / 2026-10-12 | A01 / 89612940 / 2026-10-12 |
| C064 | D2 | A01 / 136492390 / 2026-10-09 | A01 / 136492391 / 2026-10-09 |
| C066 | D2 | A01 / 29162195 / 2026-09-17 | A01 / 29162196 / 2026-09-17 |
| C082 | D2 | A01 / 6928110 / 2026-01-02 | A01 / 6928111 / 2026-01-02 |
| C086 | D2 | A01 / 48343203 / 2026-10-07 | A01 / 48343204 / 2026-10-07 |
| C094 | D2 | A01 / 101499305 / 2026-04-23 | A01 / 101499306 / 2026-04-23 |
| C099 | D2 | A01 / 161634806 / 2026-10-06 | A01 / 161634807 / 2026-10-06 |
| C122 | D2 | A01 / 4935970 / 2026-02-10 | A01 / 4935971 / 2026-02-10 |
| C128 | D2 | A01 / 140167521 / 2025-06-10 | A01 / 140167522 / 2025-06-10 |
| C140 | D2 | A01 / 3223370 / 2025-12-05 | A01 / 3223371 / 2025-12-05 |
| C165 | D2 | A01 / 58027032 / 2025-04-21 | A01 / 58027033 / 2025-04-21 |
| C195 | D2 | A01 / 82224126 / 2026-04-01 | A01 / 82224127 / 2026-04-01 |
| C197 | D2 | A01 / 111332980 / 2025-06-25 | A01 / 111332981 / 2025-06-25 |
| C014 | D3 | A00 / 5466000 / 2026-10-17 | R02 / 0 / — |
| C018 | D3 | A01 / 13480528 / 2025-05-09 | R02 / 0 / — |
| C078 | D3 | A01 / 33013297 / 2026-10-14 | R02 / 0 / — |
| C132 | D3 | A01 / 26336675 / 2025-12-03 | R02 / 0 / — |
| C134 | D3 | A00 / 23544000 / 2026-06-15 | R02 / 0 / — |
| C024 | D4 | A01 / 7755000 / 2026-05-01 | A01 / 7755000 / 2026-05-04 |
| C030 | D4 | A00 / 31824000 / 2026-06-29 | A00 / 31824000 / 2026-06-30 |
| C080 | D4 | A01 / 17963000 / 2026-11-02 | A01 / 17963000 / 2026-11-03 |
| C109 | D4 | A00 / 48942000 / 2025-06-30 | A00 / 48942000 / 2025-07-01 |
| C115 | D4 | A01 / 2559000 / 2026-06-29 | A01 / 2559000 / 2026-06-30 |

## Lo que los casos dorados no cubren

Estas situaciones se verifican con pruebas unitarias, no contra el legado:

- embargo igual al saldo, y embargo mayor que el saldo en `ED`;
- varios errores en la misma solicitud, para comprobar el orden de validación;
- día anterior al aniversario y día exacto, incluida una afiliación el 29 de febrero;
- máximo terminado exactamente en ,50;
- `ED` con matrícula 0;
- cruce de año, y un año sin festivos cargados.

R99 (simulación inexistente) corresponde a la consulta: el `GET` responde 404 con ese código.

## Cómo reproducirlo

En macOS, desde la raíz del repositorio:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
(cd service && mvn -B verify)
python3 .claude/skills/verificar-paridad/scripts/comparar.py \
  --dorados golden/casos.csv \
  --resultados service/target/paridad/resultados.csv \
  --diferencias service/src/test/resources/paridad/diferencias-esperadas.csv
```

Las diferencias esperadas se transcribieron de la sección 7 de `spec/spec.md`, no de la salida del servicio. Cualquier diferencia no declarada hace fallar `mvn verify`.
