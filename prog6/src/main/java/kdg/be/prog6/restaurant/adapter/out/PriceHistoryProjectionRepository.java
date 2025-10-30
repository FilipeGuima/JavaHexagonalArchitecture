package kdg.be.prog6.restaurant.adapter.out;

import kdg.be.prog6.restaurant.port.out.LoadPriceHistoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
public class PriceHistoryProjectionRepository implements LoadPriceHistoryPort {

    private final JdbcTemplate jdbcTemplate;

    public PriceHistoryProjectionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Entry> loadHistory(UUID restaurantId) {
        String sql = "SELECT date, average_price FROM restaurant.restaurant_price_history WHERE restaurant_id = ? ORDER BY date";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs), restaurantId);
    }

    private Entry mapRow(ResultSet rs) throws SQLException {
        LocalDate date = rs.getDate("date").toLocalDate();
        java.math.BigDecimal price = rs.getBigDecimal("average_price");
        return new Entry(date, price);
    }
}

