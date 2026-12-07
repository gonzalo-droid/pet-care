# Prueba de 10 cartillas (D57)

Mide qué tan bien lee Gemini una cartilla real antes de construir O3 y O4. Ver `docs/M3-LECTURA.md`.

## Preparar
1. Una carpeta por cartilla en `testdata/private/m3/<id>/` (fuera de git, regla 7):
   - Las fotos, de 1 a 4, en el orden de las páginas (`1.jpg`, `2.jpg`…). JPG, PNG o WebP.
   - `expected.json`: lo que leería una persona, con el esquema de `prompt.md`. Lo ilegible va con
     `"value": null`. La confianza no hace falta.
2. La clave de la Gemini API del proyecto `bestid-c931a` en `local.properties` (`gemini.apiKey=...`), nunca en el
   repositorio.

## Correr
```bash
python3 tools/m3-eval/eval.py
```
Por defecto prueba `gemini-flash-latest` y `gemini-pro-latest`. Para otros modelos y el costo:
`--models <a> <b> --price <a>=<USD entrada>/<USD salida>` (por millón de tokens, de
https://ai.google.dev/gemini-api/docs/pricing).

La consola muestra, por modelo: exactitud por campo, inventados, errores marcados como dudosos (confianza < 0,8),
tiempo, tokens y si pasa el umbral (≥ 85 % y 0 inventados). El detalle con lo leído queda en
`testdata/private/m3/results/`.

`python3 tools/m3-eval/eval.py --self-test` revisa la comparación sin llamar a la API.
