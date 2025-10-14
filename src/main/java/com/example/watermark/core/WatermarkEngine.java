package com.example.watermark.core;

import java.io.File;
import java.io.IOException;

public interface WatermarkEngine {
    void applyTextWatermark(File inputPdf, File outputPdf, String text, PageRange pageRange, WatermarkOptions options) throws IOException;
    void applyImageWatermark(File inputPdf, File outputPdf, File imageFile, PageRange pageRange, WatermarkOptions options) throws IOException;
}
