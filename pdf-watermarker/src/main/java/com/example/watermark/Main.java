package com.example.watermark;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.pdfbox.util.Matrix;

public class Main {
	public static void main(String[] args) {
		if (args.length == 0) {
			printUsage();
			return;
		}

		Map<String, String> options = parseArgs(args);

		String inputPath = options.getOrDefault("--input", options.get("-i"));
		String outputPath = options.getOrDefault("--output", options.get("-o"));
		String text = options.getOrDefault("--text", options.get("-t"));

		if (inputPath == null || outputPath == null || text == null) {
			System.err.println("Missing required arguments.");
			printUsage();
			System.exit(2);
		}

		float opacity = parseFloat(options.getOrDefault("--opacity", "0.2"), 0.2f);
		float fontSize = parseFloat(options.getOrDefault("--font-size", "72"), 72f);
		float angleDegrees = parseFloat(options.getOrDefault("--angle", "45"), 45f);
		Color color = parseColor(options.getOrDefault("--color", "#B00000"));
		String fontName = options.getOrDefault("--font", "HELVETICA_BOLD");
		PDFont font = chooseFont(fontName);

		try (PDDocument document = Loader.loadPDF(new File(inputPath))) {
			for (PDPage page : document.getPages()) {
				addWatermarkToPage(document, page, text, font, fontSize, opacity, angleDegrees, color);
			}
			document.save(outputPath);
			System.out.println("Watermarked PDF saved to: " + outputPath);
		} catch (IOException e) {
			System.err.println("Failed to process PDF: " + e.getMessage());
			System.exit(1);
		}
	}

	private static void addWatermarkToPage(PDDocument doc, PDPage page, String text, PDFont font, float fontSize, float opacity, float angleDegrees, Color color) throws IOException {
		PDRectangle mediaBox = page.getMediaBox();
		float pageWidth = mediaBox.getWidth();
		float pageHeight = mediaBox.getHeight();

		float textWidth = font.getStringWidth(text) / 1000f * fontSize;

		try (PDPageContentStream contentStream = new PDPageContentStream(doc, page, AppendMode.APPEND, true, true)) {
			PDExtendedGraphicsState gs = new PDExtendedGraphicsState();
			gs.setNonStrokingAlphaConstant(opacity);
			contentStream.setGraphicsStateParameters(gs);

			contentStream.setNonStrokingColor(color);

			float radians = (float) Math.toRadians(angleDegrees);
			float centerX = pageWidth / 2f;
			float centerY = pageHeight / 2f;

			contentStream.saveGraphicsState();
			contentStream.transform(Matrix.getRotateInstance(radians, centerX, centerY));

			contentStream.beginText();
			contentStream.setFont(font, fontSize);
			contentStream.newLineAtOffset(-textWidth / 2f, -fontSize / 3f);
			contentStream.showText(text);
			contentStream.endText();

			contentStream.restoreGraphicsState();
		}
	}

	private static PDFont chooseFont(String name) {
		Standard14Fonts.FontName fontNameEnum = switch (name.toUpperCase()) {
			case "HELVETICA" -> Standard14Fonts.FontName.HELVETICA;
			case "HELVETICA_BOLD" -> Standard14Fonts.FontName.HELVETICA_BOLD;
			case "TIMES_ROMAN" -> Standard14Fonts.FontName.TIMES_ROMAN;
			case "TIMES_BOLD" -> Standard14Fonts.FontName.TIMES_BOLD;
			case "COURIER" -> Standard14Fonts.FontName.COURIER;
			case "COURIER_BOLD" -> Standard14Fonts.FontName.COURIER_BOLD;
			default -> Standard14Fonts.FontName.HELVETICA_BOLD;
		};
		return new PDType1Font(fontNameEnum);
	}

	private static float parseFloat(String value, float fallback) {
		try {
			return Float.parseFloat(value);
		} catch (Exception e) {
			return fallback;
		}
	}

	private static Color parseColor(String hex) {
		String s = hex.trim();
		if (s.startsWith("#")) s = s.substring(1);
		if (s.length() == 6) {
			int r = Integer.parseInt(s.substring(0, 2), 16);
			int g = Integer.parseInt(s.substring(2, 4), 16);
			int b = Integer.parseInt(s.substring(4, 6), 16);
			return new Color(r, g, b);
		}
		return new Color(176, 0, 0);
	}

	private static Map<String, String> parseArgs(String[] args) {
		Map<String, String> map = new HashMap<>();
		for (int i = 0; i < args.length; i++) {
			String a = args[i];
			if (a.startsWith("--") || a.startsWith("-")) {
				String val = (i + 1 < args.length && !args[i + 1].startsWith("-")) ? args[++i] : "true";
				map.put(a, val);
			}
		}
		return map;
	}

	private static void printUsage() {
		System.out.println("PDF Watermarker CLI\n" +
			"Usage: java -jar pdf-watermarker.jar --input in.pdf --output out.pdf --text \"CONFIDENTIAL\" [options]\n" +
			"Options:\n" +
			"  --opacity <0.0-1.0>   Default 0.2\n" +
			"  --font-size <pts>      Default 72\n" +
			"  --angle <degrees>      Default 45\n" +
			"  --color <#RRGGBB>      Default #B00000\n" +
			"  --font <name>          One of HELVETICA, HELVETICA_BOLD, TIMES_ROMAN, TIMES_BOLD, COURIER, COURIER_BOLD\n");
	}
}
