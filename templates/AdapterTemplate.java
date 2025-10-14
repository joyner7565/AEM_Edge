package com.yourorg.watermark;

import com.example.watermark.core.PageRange;
import com.example.watermark.core.WatermarkEngine;
import com.example.watermark.core.WatermarkOptions;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * TEMPLATE: Copy this file to src/main/java with a proper package name,
 * add the correct imports from your vendor JARs, and implement the calls.
 * Then run with:
 *   ./scripts/run.sh --engine-class your.package.YourVendorAdapter ...
 */
public final class YourVendorAdapter implements WatermarkEngine {
    // Example: private final VendorPdfService service = new VendorPdfService();

    public YourVendorAdapter() {
        // Initialize vendor service/client as required
    }

    @Override
    public void applyTextWatermark(File inputPdf, File outputPdf, String text,
                                   PageRange pageRange, WatermarkOptions options) throws IOException {
        List<Integer> pages = pageRange == null || pageRange.isAll() ? List.of() : pageRange.getPages();
        try {
            // Map fields into your vendor API
            float opacity = options.getOpacity();
            float rotation = options.getRotationDegrees();
            String position = options.getPosition().name();
            float scale = options.getScale();

            // TODO: Replace with real vendor call, e.g.:
            // service.applyTextWatermark(inputPdf, outputPdf, text, pages, opacity, rotation, position, scale);
        } catch (Exception e) {
            throw new IOException("Vendor text watermark failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void applyImageWatermark(File inputPdf, File outputPdf, File imageFile,
                                    PageRange pageRange, WatermarkOptions options) throws IOException {
        List<Integer> pages = pageRange == null || pageRange.isAll() ? List.of() : pageRange.getPages();
        try {
            float opacity = options.getOpacity();
            float rotation = options.getRotationDegrees();
            String position = options.getPosition().name();
            float scale = options.getScale();

            // TODO: Replace with real vendor call, e.g.:
            // service.applyImageWatermark(inputPdf, outputPdf, imageFile, pages, opacity, rotation, position, scale);
        } catch (Exception e) {
            throw new IOException("Vendor image watermark failed: " + e.getMessage(), e);
        }
    }
}
