package park.food;

import java.sql.Timestamp;
import java.time.Instant;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ApplicationRepository {

    private final JdbcTemplate jdbc;

    public ApplicationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(String storeName, String menuType, String representativeName, String contact,
                       Instant plannedAt, String description, String storeColor, String photoPath) {
        return jdbc.queryForObject("""
                insert into public.applications
                  (store_name, menu_type, representative_name, contact,
                   planned_at, description, store_color, photo_path, agreed, status)
                values (?, ?, ?, ?, ?, ?, ?, ?, true, 'pending')
                returning id
                """,
                Long.class,
                storeName, menuType, representativeName, contact,
                Timestamp.from(plannedAt), description, storeColor, photoPath);
    }
}
