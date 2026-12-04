import sys
import json
import math
import os
import re
from datetime import datetime
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt


GRAFICOS_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "graficos"))


def asegurar_carpeta_graficos():
    os.makedirs(GRAFICOS_DIR, exist_ok=True)


def evaluar_expresion(exp: str, x_val: float) -> float:
    permitidos = {
        "x": x_val,
        "sin": math.sin,
        "cos": math.cos,
        "tan": math.tan,
        "sqrt": math.sqrt,
        "log": math.log,
        "log10": math.log10,
        "exp": math.exp,
        "abs": abs,
        "pi": math.pi,
        "e": math.e,
        "pow": pow,
    }
    exp_limpia = exp.replace("^", "**")
    if re.search(r"__|import|exec|eval|open|os\.|sys\.|subprocess", exp_limpia):
        raise ValueError("Expresión no permitida")
    return float(eval(exp_limpia, {"__builtins__": {}}, permitidos))


def manejar_trig(func: str, a_str: str):
    try:
        a = float(a_str)
    except ValueError:
        print("ERROR_JAVA:El parámetro debe ser numérico")
        return

    if math.isnan(a) or math.isinf(a):
        print("ERROR_DOMINIO:Valor no finito en dominio trigonométrico")
        return

    try:
        if func == "seno":
            res = math.sin(a)
        elif func == "coseno":
            res = math.cos(a)
        elif func == "tangente":
            if abs(math.cos(a)) < 1e-12:
                print("ERROR_DOMINIO:Tangente indefinida en asíntota (cos(x) = 0)")
                return
            res = math.tan(a)
            if abs(res) > 1e12:
                print("ERROR_DOMINIO:Valor de tangente fuera de dominio válido")
                return
        else:
            print(f"ERROR_JAVA:Función trigonométrica desconocida: {func}")
            return

        if math.isnan(res) or math.isinf(res):
            print("ERROR_DOMINIO:Resultado fuera del dominio real")
            return

        print(f"OK:{res}")
    except Exception as exc:
        print(f"ERROR_DOMINIO:{str(exc)}")


def manejar_graficar_expresion(exp: str, min_str: str, max_str: str):
    try:
        x_min = float(min_str)
        x_max = float(max_str)
    except ValueError:
        print("ERROR_JAVA:Los límites min y max deben ser numéricos")
        return

    if x_min >= x_max:
        print("ERROR_DOMINIO:El valor mínimo debe ser menor que el máximo")
        return

    try:
        asegurar_carpeta_graficos()
        pasos = 400
        dx = (x_max - x_min) / pasos
        xs = []
        ys = []
        for i in range(pasos + 1):
            x = x_min + i * dx
            try:
                y = evaluar_expresion(exp, x)
                if math.isnan(y) or math.isinf(y) or abs(y) > 1e6:
                    ys.append(float("nan"))
                else:
                    ys.append(y)
                xs.append(x)
            except Exception:
                xs.append(x)
                ys.append(float("nan"))

        if all(math.isnan(v) for v in ys):
            print("ERROR_DOMINIO:No hay puntos válidos para graficar en el intervalo")
            return

        nombre_archivo = f"grafico_exp_{datetime.now().strftime('%Y%m%d_%H%M%S_%f')}.png"
        ruta_completa = os.path.join(GRAFICOS_DIR, nombre_archivo)

        plt.figure(figsize=(7, 4.5))
        plt.plot(xs, ys, label=f"y = {exp}", color="#1f77b4", linewidth=2)
        plt.axhline(0, color="#888888", linewidth=0.8)
        plt.axvline(0, color="#888888", linewidth=0.8)
        plt.title(f"Gráfico de {exp}")
        plt.xlabel("X")
        plt.ylabel("Y")
        plt.grid(True, linestyle="--", alpha=0.5)
        plt.legend()
        plt.tight_layout()
        plt.savefig(ruta_completa, dpi=150)
        plt.close()

        print(f"OK_IMG:{ruta_completa}")
    except Exception as exc:
        print(f"ERROR_PYTHON:{str(exc)}")


def manejar_graficar_puntos(payload_json: str):
    try:
        data = json.loads(payload_json)
        puntos = data.get("puntos", [])
        if not isinstance(puntos, list) or len(puntos) < 2:
            print("ERROR_PYTHON:Se requieren al menos 2 puntos válidos para graficar")
            return

        xs = []
        ys = []
        for p in puntos:
            x = float(p["x"])
            y = float(p["y"])
            if math.isnan(x) or math.isnan(y) or math.isinf(x) or math.isinf(y):
                print("ERROR_PYTHON:Coordenadas contienen valores NaN o Infinito")
                return
            xs.append(x)
            ys.append(y)

        asegurar_carpeta_graficos()
        nombre_archivo = f"serie_puntos_{datetime.now().strftime('%Y%m%d_%H%M%S_%f')}.png"
        ruta_completa = os.path.join(GRAFICOS_DIR, nombre_archivo)

        plt.figure(figsize=(7, 4.5))
        plt.plot(xs, ys, marker="o", linestyle="-", color="#d62728", linewidth=2, markersize=6, label="Serie de puntos")
        for i, (px, py) in enumerate(zip(xs, ys)):
            plt.annotate(f"P{i+1}({px:g},{py:g})", (px, py), textcoords="offset points", xytext=(0, 8), ha="center", fontsize=8)
        plt.title("Gráfico de Serie de Puntos (X, Y)")
        plt.xlabel("Eje X")
        plt.ylabel("Eje Y")
        plt.grid(True, linestyle="--", alpha=0.5)
        plt.legend()
        plt.tight_layout()
        plt.savefig(ruta_completa, dpi=150)
        plt.close()

        print(f"OK_IMG:{ruta_completa}")
    except json.JSONDecodeError:
        print("ERROR_PYTHON:JSON de serie de puntos malformado")
    except Exception as exc:
        print(f"ERROR_PYTHON:{str(exc)}")


def main():
    if len(sys.argv) < 2:
        print("ERROR_JAVA:Faltan argumentos de comando")
        sys.exit(1)

    comando = sys.argv[1].lower()
    if comando in ("seno", "coseno", "tangente") and len(sys.argv) >= 3:
        manejar_trig(comando, sys.argv[2])
    elif comando == "graficar" and len(sys.argv) >= 5:
        manejar_graficar_expresion(sys.argv[2], sys.argv[3], sys.argv[4])
    elif comando == "graficar_puntos" and len(sys.argv) >= 3:
        manejar_graficar_puntos(sys.argv[2])
    else:
        print("ERROR_JAVA:Comando o número de argumentos inválido")


if __name__ == "__main__":
    main()
