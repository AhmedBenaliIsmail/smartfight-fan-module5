package tn.smartfight.services;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Utility class for generating QR codes as JavaFX Images
 * Used for event booking tickets and other purposes
 */
public class QRCodeUtil {

    /**
     * Generates a QR code image from data string
     * @param data The data to encode in QR code
     * @param size The size of the QR code (width and height in pixels)
     * @return JavaFX Image containing the QR code
     * @throws Exception if QR code generation fails
     */
    public static Image generateQRImage(String data, int size) throws Exception {
        try {
            // Create QR code
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, size, size);

            // Convert to BufferedImage
            BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

            // Convert BufferedImage to JavaFX WritableImage
            WritableImage fxImage = new WritableImage(bufferedImage.getWidth(), bufferedImage.getHeight());
            int[] rgbArray = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
            bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), rgbArray, 0, bufferedImage.getWidth());

            for (int y = 0; y < bufferedImage.getHeight(); y++) {
                for (int x = 0; x < bufferedImage.getWidth(); x++) {
                    int rgb = rgbArray[y * bufferedImage.getWidth() + x];
                    fxImage.getPixelWriter().setArgb(x, y, rgb);
                }
            }

            return fxImage;
        } catch (Exception e) {
            System.err.println("[QRCodeUtil] Error generating QR code: " + e.getMessage());
            throw new Exception("Failed to generate QR code", e);
        }
    }

    /**
     * Generates formatted QR data string for event ticket
     * Format: FIGHTSPHERE|EVENT:eventId|FAN:fanName|EMAIL:email|REF:bookingId
     */
    public static String generateTicketQRData(int eventId, String fanName, String fanEmail, int bookingId) {
        return String.format("FIGHTSPHERE|EVENT:%d|FAN:%s|EMAIL:%s|REF:%d",
                eventId, fanName, fanEmail, bookingId);
    }
}

