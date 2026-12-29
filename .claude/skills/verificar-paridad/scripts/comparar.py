#!/usr/bin/env python3
"""Compara los resultados del servicio nuevo con los casos dorados del legado.

Solo lee archivos. Salida: 0 paridad controlada, 1 incumplimientos, 2 entrada inválida.
"""
import argparse
import csv
import sys
from collections import Counter


class EntradaInvalida(Exception):
    pass


def leer(ruta, clave, requeridas=()):
    """Devuelve (columnas, {clave: fila}) y rechaza archivos incompletos o con duplicados."""
    try:
        with open(ruta, encoding="utf-8-sig", newline="") as archivo:
            lector = csv.DictReader(archivo)
            columnas = lector.fieldnames or []
            faltan = [c for c in (clave, *requeridas) if c not in columnas]
            if faltan:
                raise EntradaInvalida(f"{ruta}: faltan columnas: {', '.join(faltan)}")
            filas = {}
            for fila in lector:
                if None in fila or None in fila.values():
                    raise EntradaInvalida(f"{ruta}, línea {lector.line_num}: número de campos incorrecto")
                caso = fila[clave].strip()
                if not caso or caso in filas:
                    raise EntradaInvalida(f"{ruta}, línea {lector.line_num}: clave vacía o repetida '{caso}'")
                filas[caso] = {c: v.strip() for c, v in fila.items()}
            return columnas, filas
    except (OSError, UnicodeDecodeError, csv.Error) as error:
        raise EntradaInvalida(f"{ruta}: {error}") from error


def comparar(args):
    columnas, dorados = leer(args.dorados, args.clave)
    salidas = [c[len(args.prefijo):] for c in columnas if c.startswith(args.prefijo)]
    if not salidas or not dorados:
        raise EntradaInvalida(f"{args.dorados}: sin casos o sin columnas '{args.prefijo}*'")
    _, resultados = leer(args.resultados, args.clave, salidas)
    declaradas = {}
    if args.diferencias:
        _, declaradas = leer(args.diferencias, args.clave, ["causa", *salidas])

    def texto(valores):
        return " / ".join(v or "—" for v in valores)

    coinciden, causas, detalle, fallos = 0, Counter(), [], []
    for caso, dorado in dorados.items():
        legado = tuple(dorado[args.prefijo + s] for s in salidas)
        declarada = declaradas.get(caso)
        if declarada:
            nuevo = tuple(declarada[s] for s in salidas)
            if not declarada["causa"]:
                fallos.append(f"{caso}: diferencia declarada sin causa")
                continue
            if nuevo == legado:
                fallos.append(f"{caso}: declarado como diferencia, pero es igual al legado")
                continue
        else:
            nuevo = legado
        if caso not in resultados:
            fallos.append(f"{caso}: sin resultado del servicio")
            continue
        obtenido = tuple(resultados[caso][s] for s in salidas)
        if obtenido != nuevo:
            tipo = "declarado" if declarada else "legado"
            fallos.append(f"{caso}: {tipo} {texto(nuevo)}; obtenido {texto(obtenido)}")
        elif declarada:
            causas[declarada["causa"]] += 1
            detalle.append((declarada["causa"], caso, texto(legado), texto(obtenido)))
        else:
            coinciden += 1
    fallos += [f"{c}: resultado de un caso que no existe en los dorados" for c in resultados if c not in dorados]
    fallos += [f"{c}: diferencia declarada para un caso inexistente" for c in declaradas if c not in dorados]

    print(f"Casos dorados: {len(dorados)}")
    print(f"Coinciden con el legado: {coinciden}")
    print(f"Diferencias esperadas: {sum(causas.values())}")
    for causa, cantidad in sorted(causas.items()):
        print(f"  {causa}: {cantidad}")
    print(f"Incumplimientos: {len(fallos)}")
    for fallo in fallos:
        print(f"  {fallo}")
    if args.detalle and detalle:
        print(f"\nCada resultado se lee como {' / '.join(salidas)}.\n")
        print("| Caso | Causa | Legado | Nuevo servicio |\n| --- | --- | --- | --- |")
        for causa, caso, legado, obtenido in sorted(detalle):
            print(f"| {caso} | {causa} | {legado} | {obtenido} |")
    return 1 if fallos else 0


def main():
    parser = argparse.ArgumentParser(description="Compara resultados contra casos dorados.")
    parser.add_argument("--dorados", required=True)
    parser.add_argument("--resultados", required=True)
    parser.add_argument("--diferencias", help="CSV de diferencias esperadas; sin él se exige paridad total")
    parser.add_argument("--clave", default="caso_id")
    parser.add_argument("--prefijo", default="esperado_")
    parser.add_argument("--detalle", action="store_true", help="agrega la tabla de diferencias en Markdown")
    try:
        return comparar(parser.parse_args())
    except EntradaInvalida as error:
        print(f"Entrada inválida: {error}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
