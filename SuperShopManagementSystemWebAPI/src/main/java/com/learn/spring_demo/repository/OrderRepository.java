package com.learn.spring_demo.repository;

import com.learn.spring_demo.entity.Order;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public OrderRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate)
    {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }
    public void create(Order order) {
        String sql = "INSERT INTO Orders " +
                "(customer_name, location, total_price, status, product_id) " +
                "VALUES (:customerName, :location, :totalPrice, :status, :productId)";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("customerName", order.getCustomerName())
                .addValue("location", order.getLocation())
                .addValue("totalPrice", order.getTotalPrice())
                .addValue("status", order.getStatus())
                .addValue("productId", order.getProductId());

        namedParameterJdbcTemplate.update(sql, params);
    }

    // Get Order Status by ID
    public String getOrderStatus(int id) {
        String sql = "SELECT status FROM Orders WHERE id = :id";
        return namedParameterJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource().addValue("id", id),
                String.class
        );
    }

    // Get Order Status by Customer Name
    public String getOrderStatus(String customerName) {
        String sql = "SELECT status FROM Orders WHERE customer_name = :customerName";
        return namedParameterJdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource().addValue("customerName", customerName),
                String.class
        );
    }
    public void updateOrderStatus(int id, String status) {
        String sql = "UPDATE Orders SET status = :status WHERE id = :id";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("status", status)
                .addValue("id", id);

        namedParameterJdbcTemplate.update(sql, params);
    }

}
