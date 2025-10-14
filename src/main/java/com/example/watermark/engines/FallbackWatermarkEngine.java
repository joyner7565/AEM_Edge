package com.example.watermark.engines;

import com.example.watermark.core.PageRange;
import com.example.watermark.core.WatermarkEngine;
import com.example.watermark.core.WatermarkOptions;

import java.io.File;
import java.io.IOException;

public final class FallbackWatermarkEngine implements WatermarkEngine {
    private static final String MESSAGE = "No vendor watermark engine detected. Place vendor JARs in lib/ and implement an adapter.";

    @Override
    public void applyTextWatermark(File inputPdf, File outputPdf, String text, PageRange pageRange, WatermarkOptions options) throws IOException {
        throw new IOException(MESSAGE);
    }

    @Override
    public void applyImageWatermark(File inputPdf, File outputPdf, File imageFile, PageRange pageRange, WatermarkOptions options) throws IOException {
        throw new IOException(MESSAGE);
    }
}
