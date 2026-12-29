#!/usr/bin/env python3
"""Hook PreToolUse: bloquea `git commit` si hay secretos o si las pruebas fallan.

Revisa todo lo pendiente (preparado, sin preparar y archivos nuevos), porque un
mismo comando puede hacer `git add` y `git commit`, y el hook corre antes de ambos.
Ante cualquier error propio también bloquea. Salida: 0 permite, 2 bloquea.
"""
import json
import os
import re
import subprocess
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
LIMITE_MAVEN = 540  # segundos; menor que el timeout del hook en settings.json

ES_COMMIT = re.compile(r"\bgit\b[^\n;&|]*\scommit\b")
AGREGA_PROHIBIDO = re.compile(r"\bgit\b[^\n;&|]*\sadd\b[^\n;&|]*(\s-\w*f\w*\b|\s--force\b|\.env\b(?!\.example))")

SECRETOS = [
    ("clave privada", re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----")),
    ("clave de AWS", re.compile(r"\b(AKIA|ASIA)[0-9A-Z]{16}\b")),
    ("token de GitHub", re.compile(r"\b(gh[pousr]_[A-Za-z0-9]{36,}|github_pat_[A-Za-z0-9_]{50,})")),
    ("clave de Anthropic", re.compile(r"\bsk-ant-[A-Za-z0-9_-]{20,}")),
    ("token de Slack", re.compile(r"\bxox[abprs]-[A-Za-z0-9-]{10,}")),
    ("credenciales en una URL", re.compile(r"\b[a-z][a-z0-9+.-]*://[^\s:/@${}<>]+:[^\s/@${}<>]+@")),
]
NOMBRE = r"(?i)[\w.-]*(password|passwd|contrasena|secret|token|api[_-]?key)[\w.-]*[\"']?\s*[:=]\s*"
LITERAL = re.compile(NOMBRE + r"[\"'](?!\$\{)[^\"'\s]{6,}[\"']")
SIN_COMILLAS = re.compile(NOMBRE + r"(?![\"'<]|\$\{)[^\s#]{6,}")
CONFIGURACION = {".yml", ".yaml", ".properties", ".env", ".example"}


def git(*args):
    r = subprocess.run(["git", "-C", str(RAIZ), *args], capture_output=True, check=True)
    return r.stdout.decode("utf-8", errors="replace")


def lista(*args):
    return {ruta for ruta in git(*args).split("\0") if ruta}


def lineas_agregadas(ruta, *opciones):
    diff = git("diff", "--no-color", "--no-ext-diff", "-U0", *opciones, "--", ruta)
    en_bloque = False
    for linea in diff.splitlines():
        if linea.startswith("@@"):
            en_bloque = True
        elif en_bloque and linea.startswith("+"):
            yield linea[1:]


def es_env(ruta):
    nombre = Path(ruta).name
    return nombre.startswith(".env") and nombre != ".env.example"


def buscar_secretos(ruta, lineas):
    patrones = [*SECRETOS, ("credencial escrita en el archivo", LITERAL)]
    if Path(ruta).suffix in CONFIGURACION:
        patrones.append(("credencial en configuración", SIN_COMILLAS))
    texto = list(lineas)
    return {f"{ruta}: {tipo}" for tipo, patron in patrones if any(patron.search(l) for l in texto)}


def ejecutar_pruebas():
    """Devuelve None si pasan, o el motivo del fallo."""
    entorno = dict(os.environ)
    selector = Path("/usr/libexec/java_home")
    if selector.exists():
        java = subprocess.run([str(selector), "-v", "21"], capture_output=True, text=True)
        if java.returncode == 0:
            entorno["JAVA_HOME"] = java.stdout.strip()
    try:
        r = subprocess.run(["mvn", "-B", "verify"], cwd=RAIZ / "service", env=entorno,
                           capture_output=True, text=True, errors="replace", timeout=LIMITE_MAVEN)
    except subprocess.TimeoutExpired:
        return f"mvn verify superó {LIMITE_MAVEN} segundos."
    if r.returncode == 0:
        return None
    errores = [l for l in r.stdout.splitlines() if l.startswith("[ERROR]")][:15]
    return "mvn verify falló:\n" + "\n".join(errores or r.stdout.splitlines()[-15:])


def bloquear(mensaje):
    print(f"Commit bloqueado. {mensaje}", file=sys.stderr)
    return 2


def main():
    comando = json.load(sys.stdin).get("tool_input", {}).get("command", "")
    if AGREGA_PROHIBIDO.search(comando):
        return bloquear("No se permite `git add --force` ni agregar archivos .env.")
    if not ES_COMMIT.search(comando):
        return 0

    preparados = lista("diff", "--cached", "--name-only", "-z")
    modificados = lista("diff", "--name-only", "-z")
    nuevos = lista("ls-files", "--others", "--exclude-standard", "-z")
    pendientes = preparados | modificados | nuevos

    hallazgos = {f"{r}: archivo de entorno" for r in pendientes if es_env(r)}
    for ruta in preparados:
        hallazgos |= buscar_secretos(ruta, lineas_agregadas(ruta, "--cached"))
    for ruta in modificados:
        hallazgos |= buscar_secretos(ruta, lineas_agregadas(ruta))
    for ruta in nuevos:
        archivo = RAIZ / ruta
        if archivo.is_file() and not es_env(ruta):
            hallazgos |= buscar_secretos(ruta, archivo.read_text("utf-8", errors="replace").splitlines())
    if hallazgos:
        return bloquear("Posibles secretos (no se muestra el valor):\n- " + "\n- ".join(sorted(hallazgos))
                        + "\nUsa variables de entorno y retira el valor antes de reintentar.")

    if any(r.startswith("service/") for r in pendientes):
        fallo = ejecutar_pruebas()
        if fallo:
            return bloquear(fallo + "\nCorrige el código; no desactives las pruebas.")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except Exception as error:  # fallar cerrado: otro código de salida no bloquearía
        sys.exit(bloquear(f"El hook no pudo validar: {type(error).__name__}: {error}"))
