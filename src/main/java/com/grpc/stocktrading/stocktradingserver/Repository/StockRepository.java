package com.grpc.stocktrading.stocktradingserver.Repository;

import com.grpc.stocktrading.stocktradingserver.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock,Long> {

    Stock findByStockSymbol(String stockSymbol);
}
