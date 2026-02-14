package com.example.inventoryapp.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import java.util.Random;

public class BarcodeUtils {

    public static Bitmap generateBarcodeBitmap(String barcodeText, int width, int height) {
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            return barcodeEncoder.encodeBitmap(barcodeText, BarcodeFormat.CODE_128, width, height);
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Bitmap generateQRCodeBitmap(String text, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }

            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String generateRandomBarcode() {
        // Generate a random 13-digit barcode (EAN-13 format)
        Random random = new Random();
        StringBuilder barcode = new StringBuilder();

        // Start with a valid EAN-13 prefix (usually 0-9)
        barcode.append(random.nextInt(10));

        // Add remaining 12 digits
        for (int i = 0; i < 12; i++) {
            barcode.append(random.nextInt(10));
        }

        return barcode.toString();
    }

    public static boolean isValidBarcode(String barcode) {
        if (barcode == null || barcode.length() < 8 || barcode.length() > 13) {
            return false;
        }

        // Check if all characters are digits
        for (char c : barcode.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }

        return true;
    }

    public static String formatBarcode(String barcode) {
        if (barcode == null) return "";

        // Format based on length
        if (barcode.length() == 13) {
            // EAN-13 format: XXX-XXXXXX-XXXXX
            return barcode.substring(0, 3) + "-" +
                    barcode.substring(3, 9) + "-" +
                    barcode.substring(9);
        } else if (barcode.length() == 12) {
            // UPC-A format: X-XXXXX-XXXXX-X
            return barcode.charAt(0) + "-" +
                    barcode.substring(1, 6) + "-" +
                    barcode.substring(6, 11) + "-" +
                    barcode.charAt(11);
        } else {
            return barcode;
        }
    }
}