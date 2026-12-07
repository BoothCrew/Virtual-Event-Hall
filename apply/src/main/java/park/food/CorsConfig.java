package park.food;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] origins;

    public CorsConfig(@Value("${app.allowed-origins}") String origins) {
        this.origins = origins.isBlank() ? new String[0] : origins.split("\\s*,\\s*");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (origins.length == 0) {
            return; // 同一オリジン配信なら不要
        }
        registry.addMapping("/api/**")
                .allowedOrigins(origins)
                .allowedMethods("POST", "OPTIONS");
    }
}
