# ADR 0001: seguir el documento funcional cuando contradice al legado

| | |
| --- | --- |
| Estado | Aceptada por el responsable del desarrollo. No se consultó al panel |
| Fecha | 2026-12-28 |

## Contexto

`RETCES01` reproduce los 200 casos dorados, pero se aparta en cuatro puntos de lo que el negocio describe en `docs/reglas-negocio.md`:

- aprueba retiros cuando los embargos superan el saldo;
- trunca el monto máximo en vez de redondearlo;
- cuenta la antigüedad por meses calendario, sin mirar el día;
- usa una tabla de festivos que termina en 2024.

Había que elegir entre copiar ese comportamiento y corregirlo. El README admite ambas salidas: 100 % de paridad o una explicación de cada diferencia.

## Decisión

El servicio sigue el documento funcional en esos cuatro puntos. Donde el documento no dice nada, como el orden de validación, sigue al legado.

Dos puntos son explícitos en el documento: embargos y redondeo. Los otros dos requirieron interpretarlo: "mínimo un año" se entiende como aniversario exacto, y "día hábil" exige un calendario vigente.

## Alternativas descartadas

| Alternativa | A favor | Por qué no |
| --- | --- | --- |
| Copiar el legado, con sus defectos | 200 de 200 coincidencias | Seguiría aprobando retiros sin saldo disponible |
| Hacer configurable cada regla | Permite elegir el comportamiento sin cambiar código | Duplica reglas y pruebas, y deja activable un defecto conocido |

## Consecuencias

- **La paridad es de 167 coincidencias y 33 diferencias**, todas identificadas: 4 por embargos, 19 por redondeo, 5 por antigüedad y 5 por festivos.
- **Una diferencia nueva hace fallar `mvn verify`.** La lista aceptada se transcribe de la especificación, nunca de la salida del servicio.
- **Algunos afiliados obtendrán un resultado distinto al de hoy.** En los casos dorados, 9 aprobaciones pasan a rechazo. El negocio debe saberlo antes de reemplazar el programa.
- **El calendario necesita mantenimiento.** Si falta un año, el servicio responde 422 en vez de calcular una fecha dudosa.

## Cuándo revisarla

Si el negocio confirma otra interpretación, sobre todo de la antigüedad. El cambio empieza en `spec/spec.md`, sigue en la lista de diferencias y termina en el dominio.

## Referencias

- Reglas y decisiones: [spec/spec.md](../../spec/spec.md), secciones 2 a 4 y 7
- Detalle de cada caso: [reports/paridad.md](../../reports/paridad.md)
