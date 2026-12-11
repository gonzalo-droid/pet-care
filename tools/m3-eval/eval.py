#!/usr/bin/env python3
"""Prueba de 10 cartillas (D57, docs/M3-LECTURA.md).

Manda cada cartilla de testdata/private/m3/<id>/ a uno o más modelos de Gemini con el prompt de la sección 10 y
compara la respuesta con expected.json. Solo usa la biblioteca estándar.

    python3 tools/m3-eval/eval.py                     # gemini-flash-latest y gemini-pro-latest
    python3 tools/m3-eval/eval.py --models gemini-2.5-flash --price gemini-2.5-flash=0.30/2.50
    python3 tools/m3-eval/eval.py --self-test

La clave sale de GEMINI_API_KEY o de `gemini.apiKey=` en local.properties. Nunca se imprime.
La consola solo muestra métricas; el detalle (con los datos leídos) queda en testdata/private/m3/results/.
"""
import argparse
import base64
import json
import os
import pathlib
import sys
import time
import urllib.error
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[2]
CARDS = ROOT / "testdata/private/m3"
PROMPT = (pathlib.Path(__file__).parent / "prompt.md").read_text(encoding="utf-8")
IMAGE_TYPES = {".jpg": "image/jpeg", ".jpeg": "image/jpeg", ".png": "image/png", ".webp": "image/webp"}
DOUBT = 0.8  # Sección 10: debajo de esto el campo va en durazno.
THRESHOLD = 0.85


def api_key():
    if os.environ.get("GEMINI_API_KEY"):
        return os.environ["GEMINI_API_KEY"]
    props = ROOT / "local.properties"
    if props.exists():
        for line in props.read_text().splitlines():
            if line.strip().startswith("gemini.apiKey="):
                return line.split("=", 1)[1].strip()
    sys.exit("Falta la clave: GEMINI_API_KEY o gemini.apiKey= en local.properties.")


def read_card(model, key, images):
    parts = [{"text": PROMPT}]
    for img in images:
        data = base64.b64encode(img.read_bytes()).decode()
        parts.append({"inline_data": {"mime_type": IMAGE_TYPES[img.suffix.lower()], "data": data}})
    body = {
        "contents": [{"role": "user", "parts": parts}],
        "generationConfig": {"temperature": 0, "responseMimeType": "application/json"},
    }
    req = urllib.request.Request(
        f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent",
        data=json.dumps(body).encode(),
        headers={"Content-Type": "application/json", "x-goog-api-key": key},
    )
    start = time.monotonic()
    try:
        with urllib.request.urlopen(req, timeout=180) as resp:
            out = json.load(resp)
    except urllib.error.HTTPError as e:
        return None, time.monotonic() - start, {}, f"HTTP {e.code}: {e.read().decode()[:300]}"
    seconds = time.monotonic() - start
    usage = out.get("usageMetadata", {})
    try:
        text = out["candidates"][0]["content"]["parts"][0]["text"]
        return json.loads(text), seconds, usage, None
    except (KeyError, IndexError, json.JSONDecodeError) as e:
        return None, seconds, usage, f"respuesta no válida: {e}"


def field(node):
    """{"value": x, "confidence": c} -> (x, c). Un valor suelto no trae confianza."""
    if isinstance(node, dict) and "value" in node:
        return node.get("value"), node.get("confidence")
    return node, None


def type_key(t):
    return f"custom:{norm(t.get('label'))}" if t.get("id") == "custom" else t.get("id")


def flatten(doc):
    """Respuesta o resultado correcto -> {ruta: (valor, confianza)}."""
    flat = {}
    pet = (doc or {}).get("pet") or {}
    for name in ("name", "species", "sex", "ownerName"):
        flat[f"pet.{name}"] = field(pet.get(name))
    # shortcut: empareja registros por orden (página, fecha); si el modelo se salta uno, los siguientes cuentan
    # como errores. Basta para comparar modelos entre sí; afinar si la prueba sale cerca del umbral.
    records = sorted((doc or {}).get("records") or [],
                     key=lambda r: (r.get("page") or 0, field(r.get("applicationDate"))[0] or ""))
    for i, r in enumerate(records):
        p = f"records[{i}]"
        for name in ("applicationDate", "nextDate", "nextDateLabel", "signed"):
            flat[f"{p}.{name}"] = field(r.get(name))
        checked = [t for t in r.get("types") or [] if t.get("checked", True)]
        confs = [t.get("confidence") for t in checked if t.get("confidence") is not None]
        flat[f"{p}.types"] = (sorted(type_key(t) for t in checked) or None, min(confs) if confs else None)
        flat[f"{p}.typesToConfirm"] = (sorted(type_key(t) for t in r.get("typesToConfirm") or []) or None, None)
        vet = r.get("vet") or {}
        flat[f"{p}.vet.name"] = field(vet.get("name"))
        flat[f"{p}.vet.contact"] = field(vet.get("contact"))
        for j, item in enumerate(r.get("items") or []):
            for name in ("productName", "lot", "manufactureDate", "expiryDate"):
                flat[f"{p}.items[{j}].{name}"] = field(item.get(name))
    return flat


def norm(v):
    if isinstance(v, str):
        v = " ".join(v.split()).casefold()
        return v or None
    return v


def compare(expected, got):
    exp, out = flatten(expected), flatten(got)
    r = {"fields": len(exp), "correct": 0, "invented": [], "wrong": [], "doubt_flagged": 0}
    for path in sorted(set(exp) | set(out)):
        e, _ = exp.get(path, (None, None))
        g, conf = out.get(path, (None, None))
        e, g = norm(e), norm(g)
        if path in exp and e == g:
            r["correct"] += 1
        elif e is None and g is not None:
            r["invented"].append(path)
        elif path in exp:
            r["wrong"].append(path)
            if conf is not None and conf < DOUBT:
                r["doubt_flagged"] += 1
    return r


def self_test():
    expected = {"pet": {"name": {"value": "Lilith"}, "species": {"value": "CAT"}, "sex": {"value": None}},
                "records": [{"page": 1, "applicationDate": {"value": "2025-12-21"}, "nextDate": {"value": None},
                             "types": [{"id": "calicivirus"}, {"id": "custom", "label": "Triple  Felina"}]}]}
    got = {"pet": {"name": {"value": " lilith ", "confidence": 0.9}, "species": {"value": "DOG", "confidence": 0.5},
                   "sex": {"value": "FEMALE", "confidence": 0.9}},
           "records": [{"page": 1, "applicationDate": {"value": "2025-12-21", "confidence": 0.9},
                        "nextDate": {"value": None, "confidence": 0.2},
                        "types": [{"id": "custom", "label": "triple felina", "checked": True, "confidence": 0.9},
                                  {"id": "calicivirus", "checked": True, "confidence": 0.95},
                                  {"id": "rabia", "checked": False, "confidence": 0.3}]}]}
    r = compare(expected, got)
    assert r["invented"] == ["pet.sex"], r
    assert r["wrong"] == ["pet.species"] and r["doubt_flagged"] == 1, r
    assert "records[0].types" not in r["wrong"], r  # sin la casilla sin marcar, en otro orden y otra caja
    assert compare(expected, None)["invented"] == [], r  # una respuesta vacía no inventa nada
    print("self-test ok")


def parse_prices(items):
    prices = {}
    for item in items or []:
        model, pair = item.split("=")
        p_in, p_out = pair.split("/")
        prices[model] = (float(p_in), float(p_out))
    return prices


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--models", nargs="+", default=["gemini-flash-latest", "gemini-pro-latest"])
    ap.add_argument("--price", nargs="*", help="modelo=USD_entrada/USD_salida por millón de tokens")
    ap.add_argument("--self-test", action="store_true")
    args = ap.parse_args()
    if args.self_test:
        return self_test()

    cards = sorted(d for d in CARDS.iterdir() if d.is_dir() and (d / "expected.json").exists()) \
        if CARDS.exists() else []
    if not cards:
        sys.exit(f"No hay cartillas en {CARDS.relative_to(ROOT)}/<id>/ con fotos y expected.json.")
    key, prices = api_key(), parse_prices(args.price)
    detail, results_dir = {}, CARDS / "results"
    results_dir.mkdir(exist_ok=True)

    for model in args.models:
        tot = {"fields": 0, "correct": 0, "invented": 0, "wrong": 0, "doubt_flagged": 0,
               "seconds": 0.0, "in": 0, "out": 0, "errors": 0}
        for card in cards:
            images = sorted(p for p in card.iterdir() if p.suffix.lower() in IMAGE_TYPES)[:4]
            expected = json.loads((card / "expected.json").read_text(encoding="utf-8"))
            got, seconds, usage, error = read_card(model, key, images)
            r = compare(expected, got)
            detail.setdefault(model, {})[card.name] = {"error": error, "response": got, **r}
            tot["errors"] += bool(error)
            for k in ("fields", "correct", "doubt_flagged"):
                tot[k] += r[k]
            tot["invented"] += len(r["invented"])
            tot["wrong"] += len(r["wrong"])
            tot["seconds"] += seconds
            tot["in"] += usage.get("promptTokenCount", 0)
            tot["out"] += usage.get("candidatesTokenCount", 0) + usage.get("thoughtsTokenCount", 0)
            print(f"  {model} · {card.name}: {r['correct']}/{r['fields']}, inventados {len(r['invented'])}"
                  + (f" · {error}" if error else ""), flush=True)

        n = len(cards)
        acc = tot["correct"] / tot["fields"] if tot["fields"] else 0
        ok = acc >= THRESHOLD and tot["invented"] == 0 and not tot["errors"]
        print(f"\n{model}")
        print(f"  Exactitud por campo: {acc:.1%} ({tot['correct']}/{tot['fields']})")
        print(f"  Inventados: {tot['invented']} (tiene que ser 0)")
        print(f"  Errores marcados como dudosos: {tot['doubt_flagged']}/{tot['wrong']}")
        print(f"  Tiempo por cartilla: {tot['seconds'] / n:.1f} s · tokens por cartilla: "
              f"{tot['in'] // n} de entrada, {tot['out'] // n} de salida")
        if model in prices:
            p_in, p_out = prices[model]
            print(f"  Costo por cartilla: USD {(tot['in'] * p_in + tot['out'] * p_out) / n / 1e6:.5f}")
        print(f"  Umbral (≥ {THRESHOLD:.0%} y 0 inventados): {'PASA' if ok else 'NO PASA'}\n")

    out = results_dir / f"{time.strftime('%Y%m%d-%H%M%S')}.json"
    out.write_text(json.dumps(detail, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Detalle en {out.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
