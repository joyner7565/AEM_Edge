package com.example.watermark.engines;

import com.example.watermark.core.PageRange;
import com.example.watermark.core.WatermarkEngine;
import com.example.watermark.core.WatermarkOptions;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Stub adapter that attempts to discover vendor APIs from pdfcore/pdfservices/rideau jars via reflection.
 * Replace method names and packages with the actual vendor API once available.
 */
public final class VendorWatermarkEngine implements WatermarkEngine {
    private final Object vendorService;
    private final Method applyTextMethod;
    private final Method applyImageMethod;

    public VendorWatermarkEngine() {
        try {
            // Example discovery: com.vendor.pdf.PdfService
            Class<?> serviceClass = Class.forName("com.vendor.pdf.PdfService");
            this.vendorService = serviceClass.getDeclaredConstructor().newInstance();
            this.applyTextMethod = serviceClass.getMethod(
                    "applyTextWatermark",
                    File.class, File.class, String.class, List.class, float.class, float.class, String.class, float.class
            );
            this.applyImageMethod = serviceClass.getMethod(
                    "applyImageWatermark",
                    File.class, File.class, File.class, List.class, float.class, float.class, String.class, float.class
            );
        } catch (Exception e) {
            throw new IllegalStateException("Vendor API not found. Please adjust VendorWatermarkEngine to match your JARs.", e);
        }
    }

    @Override
    public void applyTextWatermark(File inputPdf, File outputPdf, String text, PageRange pageRange, WatermarkOptions options) throws IOException {
        try {
            List<Integer> pages = pageRange == null || pageRange.isAll() ? List.of() : pageRange.getPages();
            String position = options.getPosition().name();
            applyTextMethod.invoke(vendorService, inputPdf, outputPdf, text, pages, options.getOpacity(), options.getRotationDegrees(), position, options.getScale());
        } catch (Exception e) {
            throw new IOException("Vendor text watermark failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void applyImageWatermark(File inputPdf, File outputPdf, File imageFile, PageRange pageRange, WatermarkOptions options) throws IOException {
        try {
            List<Integer> pages = pageRange == null || pageRange.isAll() ? List.of() : pageRange.getPages();
            String position = options.getPosition().name();
            applyImageMethod.invoke(vendorService, inputPdf, outputPdf, imageFile, pages, options.getOpacity(), options.getRotationDegrees(), position, options.getScale());
        } catch (Exception e) {
            throw new IOException("Vendor image watermark failed: " + e.getMessage(), e);
        }
    }
}
