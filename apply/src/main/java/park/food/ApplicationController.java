package park.food;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService service;
    private final RateLimiter limiter;

    public ApplicationController(ApplicationService service, RateLimiter limiter) {
        this.service = service;
        this.limiter = limiter;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> create(
            @RequestParam(name = "store_name", required = false) String storeName,
            @RequestParam(name = "menu_type", required = false) String menuType,
            @RequestParam(name = "representative_name", required = false) String representativeName,
            @RequestParam(name = "contact", required = false) String contact,
            @RequestParam(name = "planned_at", required = false) String plannedAt,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "store_color", required = false) String storeColor,
            @RequestParam(name = "agreed", defaultValue = "false") boolean agreed,
            @RequestParam(name = "website", required = false) String website,
            @RequestParam(name = "photo", required = false) MultipartFile photo,
            HttpServletRequest request) {

        // ボット対策の隠し欄に値があれば、成功したふりをして何も保存しない
        if (website != null && !website.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "ok"));
        }
        if (!limiter.tryAcquire(request.getRemoteAddr())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "申込が多すぎます。しばらくしてからもう一度お試しください。");
        }

        long id = service.submit(new ApplicationForm(storeName, menuType, representativeName,
                contact, plannedAt, description, storeColor, agreed, website), photo);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id, "message", "ok"));
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> onApi(ApiException e) {
        return ResponseEntity.status(e.status()).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> onTooLarge() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "写真は5MB以下のものを選んでください。"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> onOther(Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "送信できませんでした。しばらくしてからもう一度お試しください。"));
    }
}
