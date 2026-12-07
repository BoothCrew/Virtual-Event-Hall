package park.food;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class PhotoStorage {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path dir;

    public PhotoStorage(@Value("${app.upload-dir}") String dir) throws IOException {
        this.dir = Path.of(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.dir);
    }

    /** 写真を検証して保存し、保存ファイル名(UUID.拡張子)を返す。 */
    public String save(MultipartFile file) {
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "写真は5MB以下のものを選んでください。");
        }
        try {
            byte[] head = new byte[12];
            try (InputStream in = file.getInputStream()) {
                if (in.readNBytes(head, 0, 12) < 12) {
                    throw badType();
                }
            }
            String ext = detectExt(head); // Content-Typeは詐称できるので中身で判定する
            String name = UUID.randomUUID() + "." + ext;
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            return name;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "写真を保存できませんでした。");
        }
    }

    public void deleteQuietly(String name) {
        try {
            Files.deleteIfExists(dir.resolve(name));
        } catch (IOException ignored) {
            // 取り残しても運営が手で消せる
        }
    }

    private static String detectExt(byte[] h) {
        if ((h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (Arrays.equals(Arrays.copyOfRange(h, 0, 8),
                new byte[] {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A})) {
            return "png";
        }
        if (h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') {
            return "webp";
        }
        throw badType();
    }

    private static ApiException badType() {
        return new ApiException(HttpStatus.BAD_REQUEST, "写真はJPEG・PNG・WebPで、5MB以下のものを選んでください。");
    }
}
