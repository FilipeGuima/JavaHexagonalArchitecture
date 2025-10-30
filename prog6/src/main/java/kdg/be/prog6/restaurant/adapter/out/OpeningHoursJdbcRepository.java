package kdg.be.prog6.restaurant.adapter.out;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import kdg.be.prog6.restaurant.port.out.LoadOpeningHoursPort;

@Repository
public class OpeningHoursJdbcRepository implements LoadOpeningHoursPort {
    private final JdbcTemplate jdbcTemplate;

    public OpeningHoursJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<UUID> findRestaurantIdsOpenAt(DayOfWeek day, LocalTime time) {
        String sql = "select distinct restaurant_id from restaurant.restaurant_opening_hours where day = ? and open_time <= ? and close_time >= ?";
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> UUID.fromString(rs.getString("restaurant_id")),
                day.name(),
                Time.valueOf(time),
                Time.valueOf(time)
        );
    }
}
