package com.pizzahome.ipos;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ReportService {

    private final JdbcTemplate jdbc;

    ReportService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> summary(LocalDate from, LocalDate to) {
        String sql = """
                SELECT COUNT(*) AS orders_count, COALESCE(SUM(paid_amount), 0) AS revenue
                FROM sales_orders
                WHERE stage = 'COMPLETED' AND paid_at >= ? AND paid_at < ?
                """;
        return jdbc.queryForMap(sql, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    public List<Map<String, Object>> bestSellers(LocalDate from, LocalDate to) {
        String sql = """
                SELECT i.product_name, SUM(i.quantity) AS units,
                       SUM(i.quantity * i.unit_price) AS revenue
                FROM order_items i
                JOIN sales_orders o ON o.id = i.order_id
                WHERE o.stage = 'COMPLETED' AND o.paid_at >= ? AND o.paid_at < ?
                GROUP BY i.product_name
                ORDER BY units DESC
                """;
        return jdbc.queryForList(sql, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }
}
