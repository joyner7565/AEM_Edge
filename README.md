# Watermark CLI (Java)

A simple Java CLI to apply text or image watermarks to PDF files. It is designed to load vendor JARs from `lib/` such as `pdfcore.jar`, `pdfservices.jar`, and `rideau.jar`.

## Quick start
- Place your vendor JARs into `lib/`.
- Build the tool:
  - `./scripts/build.sh`
- Run examples:
  - Text watermark: `./scripts/run.sh -i input.pdf -o out.pdf --text "CONFIDENTIAL" --opacity 0.15 --position center --rotation 45`
  - Image watermark: `./scripts/run.sh -i input.pdf -o out.pdf --image logo.png --opacity 0.15 --position bottom-right`

Note: The default engine is a placeholder and will throw until an adapter to the vendor JARs is implemented.
