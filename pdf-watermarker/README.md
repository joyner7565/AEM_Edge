# PDF Watermarker

A small CLI to add a diagonal, semi-transparent text watermark to all pages of a PDF using Apache PDFBox.

## Build

Requires JDK 17+ and Maven.

```bash
cd /workspace/pdf-watermarker
mvn -DskipTests package
```

The shaded jar will be at `target/pdf-watermarker-0.1.0.jar`.

## Usage

```bash
java -jar target/pdf-watermarker-0.1.0.jar \
  --input /path/to/input.pdf \
  --output /path/to/output.pdf \
  --text "CONFIDENTIAL" \
  --opacity 0.2 \
  --font-size 72 \
  --angle 45 \
  --color "#B00000" \
  --font HELVETICA_BOLD
```

- `--opacity`: 0.0–1.0 (default 0.2)
- `--font-size`: in points (default 72)
- `--angle`: degrees (default 45)
- `--color`: hex `#RRGGBB` (default `#B00000`)
- `--font`: one of `HELVETICA`, `HELVETICA_BOLD`, `TIMES_ROMAN`, `TIMES_BOLD`, `COURIER`, `COURIER_BOLD`

## Notes

- The watermark is centered and rotated by the given angle on each page.
- Opacity is applied via extended graphics state so content remains visible under the watermark.

