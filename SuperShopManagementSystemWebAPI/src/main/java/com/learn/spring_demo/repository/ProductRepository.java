package com.learn.spring_demo.repository;

import com.learn.spring_demo.entity.Product;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ProductRepository {

    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public ProductRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    public void create(Product product) {
        String sql = "INSERT INTO Products" +
                "(name,available_product,unit_price) " +
                "VALUES(:name,:available_product,:unit_price)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", product.getName())
                .addValue("available_product", product.getAvailableProduct())
                .addValue("unit_price", product.getUnitPrice());
        namedParameterJdbcTemplate.update(sql,params );
    }

    public void update(int id, Product product) {
        String sql = "UPDATE Products SET " +
                "name = :name, " +
                "available_product = :availableProduct, " +
                "unit_price = :unitPrice " +
                "WHERE id = :id";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", product.getName())
                .addValue("availableProduct", product.getAvailableProduct())
                .addValue("unitPrice", product.getUnitPrice())
                .addValue("id", id);

        namedParameterJdbcTemplate.update(sql, params);
    }
}
