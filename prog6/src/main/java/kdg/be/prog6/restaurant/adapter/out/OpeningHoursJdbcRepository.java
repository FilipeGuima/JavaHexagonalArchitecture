package kdg.be.prog6.restaurant.adapter.out;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Repository
public class OpeningHoursJdbcRepository {
    private final JdbcTemplate jdbcTemplate;

    public OpeningHoursJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<UUID> findRestaurantIdsOpenAt(DayOfWeek day, LocalTime time) {
        String sql = "select distinct restaurant_id from restaurant.restaurant_opening_hours where day = ? and open_time <= ? and close_time >= ?";
        return jdbcTemplate.query(sql, new Object[]{day.name(), Time.valueOf(time), Time.valueOf(time)}, (rs, rowNum) -> UUID.fromString(rs.getString("restaurant_id")));
    }
}

