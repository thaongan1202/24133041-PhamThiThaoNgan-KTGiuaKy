package vn.quylop.service;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.*;

@Service
public class EvidenceService_24133041 {
    private final Path directory;

    public EvidenceService_24133041(@Value("${fund.upload-dir}") String folder) throws IOException {
        directory = Files.createDirectories(Path.of(folder).toAbsolutePath().normalize());
    }

    public String save(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
            throw new IllegalArgumentException("Cần ảnh minh chứng JPG hoặc PNG tối đa 5 MB.");
        try (var input = ImageIO.createImageInputStream(file.getInputStream())) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException();
            var reader = readers.next();
            try {
                reader.setInput(input);
                if (!reader.getFormatName().matches("(?i)png|jpeg|jpg")
                    || (long) reader.getWidth(0) * reader.getHeight(0) > 16_000_000)
                    throw new IOException();
                return write(reader.read(0));
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Không đọc được ảnh. Hãy chọn JPG hoặc PNG dưới 16 triệu điểm ảnh.");
        }
    }

    public String write(BufferedImage image) throws IOException {
        String name = UUID.randomUUID() + ".png";
        Path path = directory.resolve(name);
        try {
            if (!ImageIO.write(image, "png", path.toFile())) throw new IOException();
        } catch (IOException e) {
            Files.deleteIfExists(path);
            throw e;
        }
        scheduleCleanup(path, false);
        return name;
    }

    public Path path(String name) {
        if (!name.matches("[a-f0-9-]{36}[.]png")) throw new IllegalArgumentException("Tên ảnh không hợp lệ.");
        return directory.resolve(name);
    }

    public void removeAfterCommit(String name) { scheduleCleanup(path(name), true); }

    private void scheduleCleanup(Path path, boolean onCommit) {
        if (TransactionSynchronizationManager.isSynchronizationActive())
            TransactionSynchronizationManager.registerSynchronization(new Cleanup_24133041(path, onCommit));
    }

    private record Cleanup_24133041(Path file, boolean onCommit) implements TransactionSynchronization {
        @Override public void afterCompletion(int status) {
            if (onCommit != (status == STATUS_COMMITTED)) return;
            try { Files.deleteIfExists(file); }
            catch (IOException e) { System.getLogger("quylop").log(System.Logger.Level.WARNING, "Chưa xóa được ảnh cũ", e); }
        }
    }
}
