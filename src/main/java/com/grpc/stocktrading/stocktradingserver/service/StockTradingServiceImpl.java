package com.grpc.stocktrading.stocktradingserver.service;

import com.grpc.ketih.StockRequest;
import com.grpc.ketih.StockResponse;
import com.grpc.ketih.StockTradingServiceGrpc;
import com.grpc.stocktrading.stocktradingserver.Repository.StockRepository;
import com.grpc.stocktrading.stocktradingserver.entity.Stock;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@GrpcService
public class StockTradingServiceImpl extends  StockTradingServiceGrpc.StockTradingServiceImplBase{

    private StockRepository stockRepository;
    public StockTradingServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void getStockPrice(StockRequest request , StreamObserver<StockResponse> responseObserver)
    {
        super.getStockPrice(request, responseObserver);

        //Stockname -> db -> map response -> return
        String stockSymbol = request.getStockSybmol();
        Stock stockEntity= stockRepository.findByStockSymbol(stockSymbol);


        StockResponse stockResponse = StockResponse.newBuilder()
                .setStockSybmol(stockEntity.getStockSymbol())
                .setPrice(stockEntity.getPrice())
                .setTimestamp(stockEntity.getLastUpdated().toString())
                .build();

        responseObserver.onNext(stockResponse);
        responseObserver.onCompleted();

    }

    @Override
    public void subscribeStockPrice(StockRequest request, StreamObserver<StockResponse> responseObserver) {
        String symbol = request.getStockSybmol();

        try {
            for (int i = 0; i <= 10; i++) {
                StockResponse stockResponse = StockResponse.newBuilder()
                        .setStockSybmol(symbol)
                        .setPrice(new Random().nextDouble(200))
                        .setTimestamp(Instant.now().toString())
                        .build();
                responseObserver.onNext(stockResponse);
                TimeUnit.SECONDS.sleep(1);
            }
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}
