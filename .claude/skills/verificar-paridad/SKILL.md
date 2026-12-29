---
name: verificar-paridad
description: Verifica la paridad funcional entre un programa legado RPG y su reemplazo en Java comparando los resultados contra casos dorados en CSV. Úsala al migrar un programa RPG, después de cambiar reglas de negocio, cuando falle la prueba de paridad o para generar reports/paridad.md.
---

# Verificar paridad RPG → Java

Demuestra que el servicio nuevo produce lo mismo que el legado, o que cada diferencia fue decidida y está documentada. **Una diferencia bien explicada vale más que una coincidencia forzada.**

## Entradas

| Entrada | En este repositorio | En otra migración |
| --- | --- | --- |
| Programa legado | `legacy/RETCES01.rpgle` | Fuente RPG y su DDS |
| Especificación | `spec/spec.md` | Reglas y decisiones aprobadas |
| Casos dorados | `golden/casos.csv` | CSV con una columna clave y salidas con prefijo `esperado_` |
| Diferencias esperadas | `service/src/test/resources/paridad/diferencias-esperadas.csv` | Mismo formato |
| Resultados del servicio | `service/target/paridad/resultados.csv` | Los escribe la prueba de paridad |

Si falta la especificación o los casos dorados, detente y pídelos. Si faltan los otros dos archivos, créalos en los pasos 2 y 3.

## Formato de los archivos

Las columnas de salida se llaman igual que en los casos dorados, sin el prefijo `esperado_`.

`resultados.csv`, con una fila por caso dorado:

```csv
caso_id,codigo,monto_aprobado,fecha_valoracion
C001,A01,98798322,2025-09-24
```

`diferencias-esperadas.csv`, solo con los casos que cambian y su **resultado nuevo**:

```csv
caso_id,causa,codigo,monto_aprobado,fecha_valoracion
C001,D2,A01,98798322,2025-09-24
```

- `causa` es el identificador de una decisión de la especificación.
- La comparación es de texto exacto: `100` y `100.00` son distintos. Una fecha ausente va vacía.

## Pasos

### 1. Revisar los puntos donde RPG y Java suelen divergir

Busca cada uno en el fuente legado y confirma qué decidió la especificación:

- **Redondeo:** asignar a un `packed` con menos decimales trunca, salvo con `eval(h)`.
- **`%abs` y campos sin signo:** pueden ocultar valores negativos.
- **Fechas:** `%subdt` compara partes de la fecha; `%diff` cuenta periodos completos.
- **Valores por defecto:** `*blanks`, `0` y `0001-01-01` suelen equivaler a `null`.
- **Tablas `CTDATA`:** pueden estar vencidas.
- **Orden de validaciones:** define qué código gana cuando hay varios errores.
- **Subrutinas sin llamar:** no las migres como reglas activas.
- **Textos de longitud fija:** cuidado con los espacios a la derecha.

Si aparece una contradicción que la especificación no resuelve, pregunta a la persona responsable. No la resuelvas por tu cuenta.

### 2. Preparar las diferencias esperadas

Transcríbelas de la especificación (en este repositorio, sección 7). **No las generes a partir de lo que devuelve el servicio:** eso convertiría cualquier defecto en una diferencia aceptada.

### 3. Ejecutar la prueba de paridad

La prueba en Java debe:

- leer todos los casos dorados y ejecutar el dominio, sin levantar Spring;
- escribir `resultados.csv` **antes** de hacer las aserciones, para poder analizar los fallos;
- fallar ante una diferencia no declarada o una declarada que no se cumple;
- correr dentro de `mvn verify`.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
(cd service && mvn -B verify)
```

Comprueba que `resultados.csv` sea de esta ejecución y no de una anterior.

### 4. Comparar

Desde la raíz del repositorio:

```bash
python3 .claude/skills/verificar-paridad/scripts/comparar.py \
  --dorados golden/casos.csv \
  --resultados service/target/paridad/resultados.csv \
  --diferencias service/src/test/resources/paridad/diferencias-esperadas.csv
```

Agrega `--detalle` para obtener la tabla de diferencias en Markdown. El script no modifica archivos.

| Salida | Significado |
| --- | --- |
| 0 | Paridad controlada: todo coincide o está declarado |
| 1 | Hay casos que no cumplen |
| 2 | Archivo ausente o con formato inválido |

### 5. Investigar los incumplimientos

Agrúpalos por patrón antes de corregir: diferencias de $1 apuntan a redondeo; fechas corridas, al calendario; códigos distintos, al orden de validaciones. Luego:

- si el código contradice la especificación, corrige el código;
- si la especificación no cubre el caso, pregunta;
- si la decisión cambió, actualiza primero la especificación y después la lista.

### 6. Reportar

Escribe `reports/paridad.md` con la fecha, el commit evaluado, los totales, las causas con su justificación, la tabla de diferencias y las ramas que los casos dorados no cubren. Usa solo cifras de la ejecución real.

## Prohibido

- Modificar los casos dorados o el fuente legado.
- Agregar una diferencia a la lista solo para que pase la prueba.
- Escribir condiciones por `caso_id` en el código de producción.
- Declarar paridad sin haber ejecutado los pasos 3 y 4.
