package com.example.watermark.cli;

import com.example.watermark.core.PageRange;
import com.example.watermark.core.WatermarkEngine;
import com.example.watermark.core.WatermarkOptions;
import com.example.watermark.engines.EngineFactory;

import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class WatermarkApp {
    public static void main(String[] args) {
        if (args.length == 0 || hasFlag(args, "-h", "--help")) {
            printHelp();
            return;
        }
        try {
            Arguments a = Arguments.parse(args);
            WatermarkEngine engine = EngineFactory.create(a.engineClassName);

            WatermarkOptions options = WatermarkOptions.builder()
                    .opacity(a.opacity)
                    .rotationDegrees(a.rotation)
                    .position(a.position)
                    .scale(a.scale)
                    .color(a.color)
                    .build();

            PageRange pageRange = a.pages.isEmpty() ? PageRange.all() : PageRange.of(a.pages);

            if (a.text != null) {
                engine.applyTextWatermark(a.input, a.output, a.text, pageRange, options);
            } else if (a.image != null) {
                engine.applyImageWatermark(a.input, a.output, a.image, pageRange, options);
            } else {
                throw new IllegalArgumentException("Either --text or --image must be provided");
            }
            System.out.println("Watermark applied to: " + a.output.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static boolean hasFlag(String[] args, String... flags) {
        List<String> list = Arrays.asList(args);
        for (String f : flags) {
            if (list.contains(f)) return true;
        }
        return false;
    }

    private static void printHelp() {
        System.out.println("Usage: watermark -i INPUT -o OUTPUT [--text TEXT | --image IMG] [options]\n" +
                "\nOptions:\n" +
                "  -i, --input <file>         Input PDF\n" +
                "  -o, --output <file>        Output PDF\n" +
                "  --text <string>            Text watermark\n" +
                "  --image <file>             Image watermark (PNG/JPEG)\n" +
                "  --opacity <0..1>           Opacity (default 0.15)\n" +
                "  --rotation <degrees>       Rotation in degrees (default 0)\n" +
                "  --position <pos>           top-left|top-center|top-right|center-left|center|center-right|bottom-left|bottom-center|bottom-right\n" +
                "  --scale <factor>           Scale factor (default 1.0)\n" +
                "  --color <#RRGGBB>          Text color (default #000000)\n" +
                "  --pages <list>             Pages like 1,3,5-8 (default all)\n" +
                "  --engine-class <FQN>       Fully-qualified class of WatermarkEngine implementation\n" +
                "  -h, --help                 Show help\n");
    }

    private static final class Arguments {
        File input;
        File output;
        String text;
        File image;
        float opacity = 0.15f;
        float rotation = 0f;
        WatermarkOptions.Position position = WatermarkOptions.Position.CENTER;
        float scale = 1.0f;
        Color color = new Color(0, 0, 0);
        List<Integer> pages = new ArrayList<>();
        String engineClassName;

        static Arguments parse(String[] args) {
            Arguments a = new Arguments();
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                switch (arg) {
                    case "-i":
                    case "--input":
                        a.input = requireFile(next(args, ++i), true);
                        break;
                    case "-o":
                    case "--output":
                        a.output = new File(next(args, ++i));
                        break;
                    case "--text":
                        a.text = next(args, ++i);
                        break;
                    case "--image":
                        a.image = requireFile(next(args, ++i), true);
                        break;
                    case "--opacity":
                        a.opacity = Float.parseFloat(next(args, ++i));
                        break;
                    case "--rotation":
                        a.rotation = Float.parseFloat(next(args, ++i));
                        break;
                    case "--position":
                        a.position = parsePosition(next(args, ++i));
                        break;
                    case "--scale":
                        a.scale = Float.parseFloat(next(args, ++i));
                        break;
                    case "--color":
                        a.color = parseColor(next(args, ++i));
                        break;
                    case "--pages":
                        a.pages = parsePages(next(args, ++i));
                        break;
                    case "--engine-class":
                        a.engineClassName = next(args, ++i);
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown option: " + arg);
                }
            }
            if (a.input == null) throw new IllegalArgumentException("Missing --input");
            if (a.output == null) throw new IllegalArgumentException("Missing --output");
            if ((a.text == null) == (a.image == null)) throw new IllegalArgumentException("Provide exactly one of --text or --image");
            return a;
        }

        private static File requireFile(String path, boolean mustExist) {
            File f = new File(path);
            if (mustExist && !f.isFile()) throw new IllegalArgumentException("File not found: " + path);
            return f;
        }

        private static String next(String[] args, int idx) {
            if (idx >= args.length) throw new IllegalArgumentException("Missing value after option");
            return args[idx];
        }

        private static WatermarkOptions.Position parsePosition(String s) {
            String k = s.toLowerCase(Locale.ROOT).replace('-', '_');
            return switch (k) {
                case "top_left" -> WatermarkOptions.Position.TOP_LEFT;
                case "top_center" -> WatermarkOptions.Position.TOP_CENTER;
                case "top_right" -> WatermarkOptions.Position.TOP_RIGHT;
                case "center_left" -> WatermarkOptions.Position.CENTER_LEFT;
                case "center" -> WatermarkOptions.Position.CENTER;
                case "center_right" -> WatermarkOptions.Position.CENTER_RIGHT;
                case "bottom_left" -> WatermarkOptions.Position.BOTTOM_LEFT;
                case "bottom_center" -> WatermarkOptions.Position.BOTTOM_CENTER;
                case "bottom_right" -> WatermarkOptions.Position.BOTTOM_RIGHT;
                default -> throw new IllegalArgumentException("Invalid position: " + s);
            };
        }

        private static Color parseColor(String hex) {
            if (!hex.startsWith("#") || (hex.length() != 7)) throw new IllegalArgumentException("Color must be #RRGGBB");
            int r = Integer.parseInt(hex.substring(1, 3), 16);
            int g = Integer.parseInt(hex.substring(3, 5), 16);
            int b = Integer.parseInt(hex.substring(5, 7), 16);
            return new Color(r, g, b);
        }

        private static List<Integer> parsePages(String spec) {
            List<Integer> list = new ArrayList<>();
            for (String part : spec.split(",")) {
                part = part.trim();
                if (part.isEmpty()) continue;
                if (part.contains("-")) {
                    String[] lr = part.split("-", 2);
                    int start = Integer.parseInt(lr[0].trim());
                    int end = Integer.parseInt(lr[1].trim());
                    if (start <= 0 || end < start) throw new IllegalArgumentException("Invalid page range: " + part);
                    for (int i = start; i <= end; i++) list.add(i);
                } else {
                    int p = Integer.parseInt(part);
                    if (p <= 0) throw new IllegalArgumentException("Invalid page: " + part);
                    list.add(p);
                }
            }
            return list;
        }
    }
}
