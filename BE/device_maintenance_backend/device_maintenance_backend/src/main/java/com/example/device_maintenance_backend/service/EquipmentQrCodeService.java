package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.Device;
import com.example.device_maintenance_backend.repository.DeviceRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Transactional(readOnly = true)
public class EquipmentQrCodeService {
    private final DeviceRepository equipment;
    public EquipmentQrCodeService(DeviceRepository equipment) { this.equipment = equipment; }

    public byte[] png(long id, int size) {
        validateSize(size);
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid device id");
        var device = equipment.findById(id).filter(item -> !item.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found"));
        return encode(device.getCode(), size);
    }

    public byte[] batch(List<Long> ids, int size) {
        validateSize(size);
        if (ids == null || ids.isEmpty() || ids.size() > 100
                || ids.stream().anyMatch(id -> id == null || id <= 0)
                || new HashSet<>(ids).size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide 1 to 100 unique positive equipment IDs");
        }
        Map<Long, Device> devices = equipment.findByIdInAndDeletedAtIsNull(ids).stream()
                .collect(Collectors.toMap(Device::getId, Function.identity()));
        if (devices.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more devices were not found");
        }
        var output = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(output)) {
            for (Long id : ids) {
                // Numeric filenames are safe even when a device code contains path separators.
                zip.putNextEntry(new ZipEntry("equipment-" + id + ".png"));
                zip.write(encode(devices.get(id).getCode(), size));
                zip.closeEntry();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot export QR codes", exception);
        }
        return output.toByteArray();
    }

    private void validateSize(int size) {
        if (size < 128 || size > 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "QR size must be between 128 and 1024 pixels");
        }
    }

    private byte[] encode(String code, int size) {
        try {
            var matrix = new QRCodeWriter().encode(code, BarcodeFormat.QR_CODE, size, size, Map.of(
                    EncodeHintType.CHARACTER_SET, "UTF-8",
                    EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN, 4));
            var image = new BufferedImage(matrix.getWidth(), matrix.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < matrix.getHeight(); y++) {
                for (int x = 0; x < matrix.getWidth(); x++) {
                    image.setRGB(x, y, matrix.get(x, y) ? 0xff000000 : 0xffffffff);
                }
            }
            var output = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "PNG", output)) throw new IllegalStateException("PNG encoder is unavailable");
            return output.toByteArray();
        } catch (WriterException | IOException exception) {
            throw new IllegalStateException("Cannot generate device QR code", exception);
        }
    }
}
