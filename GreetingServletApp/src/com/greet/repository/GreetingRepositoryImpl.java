package com.greet.repository;

import com.greet.model.Greeting;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Spring JDBC implementation of {@link GreetingRepository}.
 *
 * <p>Read queries LEFT JOIN the {@code users} table so each greeting carries
 * the author's username ({@code createdByName}). A LEFT JOIN is used so that
 * greetings whose author was deleted (FK set to NULL) still appear.</p>
 */
@Repository
public class GreetingRepositoryImpl implements GreetingRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public GreetingRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Maps a row (greeting joined with author username) to a {@link Greeting}. */
    private static final RowMapper<Greeting> GREETING_ROW_MAPPER = new RowMapper<Greeting>() {
        @Override
        public Greeting mapRow(ResultSet rs, int rowNum) throws SQLException {
            Greeting g = new Greeting();
            g.setId(rs.getInt("id"));
            g.setMessage(rs.getString("message"));
            g.setImagePath(rs.getString("image_path"));

            int createdBy = rs.getInt("created_by");
            g.setCreatedById(rs.wasNull() ? null : createdBy);

            g.setCreatedByName(rs.getString("created_by_name"));

            Timestamp ts = rs.getTimestamp("created_at");
            if (ts != null) {
                g.setCreatedAt(ts.toLocalDateTime());
            }
            return g;
        }
    };

    private static final String SELECT_BASE =
            "SELECT g.id, g.message, g.image_path, g.created_by, "
          + "       u.username AS created_by_name, g.created_at "
          + "FROM greetings g "
          + "LEFT JOIN users u ON g.created_by = u.id ";

    @Override
    public List<Greeting> findAll() {
        String sql = SELECT_BASE + "ORDER BY g.created_at DESC, g.id DESC";
        return jdbcTemplate.query(sql, GREETING_ROW_MAPPER);
    }

    @Override
    public Greeting findById(int id) {
        String sql = SELECT_BASE + "WHERE g.id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, GREETING_ROW_MAPPER, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public int save(Greeting greeting) {
        String sql = "INSERT INTO greetings (message, image_path, created_by) "
                   + "VALUES (?, ?, ?)";
        return jdbcTemplate.update(sql,
                greeting.getMessage(),
                greeting.getImagePath(),
                greeting.getCreatedById());
    }

    @Override
    public int update(Greeting greeting) {
        String sql = "UPDATE greetings SET message = ?, image_path = ? WHERE id = ?";
        return jdbcTemplate.update(sql,
                greeting.getMessage(),
                greeting.getImagePath(),
                greeting.getId());
    }

    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM greetings WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
