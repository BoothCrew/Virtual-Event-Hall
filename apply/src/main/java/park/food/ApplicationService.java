package park.food;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ApplicationService {

    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private final ApplicationRepository repo;
    private final PhotoStorage photos;

    public ApplicationService(ApplicationRepository repo, PhotoStorage photos) {
        this.repo = repo;
        this.photos = photos;
    }

    /** 検証 → 写真保存 → DB登録。DB登録に失敗したら写真も消す。 */
    public long submit(ApplicationForm f, MultipartFile photo) {
        String storeName = required(f.storeName(), 1, 60, "店名");
        String menuType = required(f.menuType(), 1, 40, "メニュー種別");
        String rep = required(f.representativeName(), 1, 60, "代表者名");
        String contact = required(f.contact(), 3, 120, "連絡先");
        Instant plannedAt = parseDate(f.plannedAt());
        String description = optional(f.description(), 500, "紹介文");
        String color = blankToNull(f.storeColor());
        if (color != null && !COLOR.matcher(color).matches()) {
            throw bad("店の色の形式が正しくありません。");
        }
        if (!f.agreed()) {
            throw bad("ルールへの同意にチェックを入れてください。");
        }

        String photoPath = null;
        if (photo != null && !photo.isEmpty()) {
            photoPath = photos.save(photo);
        }
        try {
            return repo.insert(storeName, menuType, rep, contact, plannedAt, description, color, photoPath);
        } catch (RuntimeException e) {
            if (photoPath != null) {
                photos.deleteQuietly(photoPath);
            }
            throw e;
        }
    }

    private static String required(String v, int min, int max, String label) {
        String s = v == null ? "" : v.trim();
        if (s.length() < min || s.length() > max) {
            throw bad(label + "は" + min + "〜" + max + "文字で入力してください。");
        }
        return s;
    }

    private static String optional(String v, int max, String label) {
        String s = blankToNull(v);
        if (s != null && s.length() > max) {
            throw bad(label + "は" + max + "文字以内で入力してください。");
        }
        return s;
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    private static Instant parseDate(String v) {
        try {
            return OffsetDateTime.parse(v == null ? "" : v.trim()).toInstant();
        } catch (DateTimeParseException e) {
            throw bad("営業予定日時の形式が正しくありません。");
        }
    }

    private static ApiException bad(String msg) {
        return new ApiException(HttpStatus.BAD_REQUEST, msg);
    }
}
