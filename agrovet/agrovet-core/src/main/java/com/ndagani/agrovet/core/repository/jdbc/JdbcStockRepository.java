package com.ndagani.agrovet.core.repository.jdbc;

import com.ndagani.agrovet.core.repository.StockRepository;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcStockRepository implements StockRepository {
    // Atomic decrement: UPDATE ... WHERE qty >= ?
}
