package com.grpc.stocktrading.stocktradingserver.service;

import com.grpc.ketih.*;
import com.grpc.stocktrading.stocktradingserver.Repository.StockRepository;
import com.grpc.stocktrading.stocktradingserver.entity.Stock;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    @Override
    public StreamObserver<StockOrder> bulkStockOrder(StreamObserver<OrderSummary> responseObserver) {
        return new StreamObserver<StockOrder>()
        {
            private int totalOrder =0;
            private double totalAmount=0;
            private int successCount=0;

            @Override
            public void onNext(StockOrder stockOrder) {
                totalOrder++;
                totalAmount+= stockOrder.getPrice()* stockOrder.getQuantity();
                successCount++;
                System.out.println("Received order: " + stockOrder);
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Server unable to procces the request: " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                OrderSummary summary = OrderSummary.newBuilder()
                        .setTotalOrders(totalOrder)
                        .setTotalAmount(totalAmount)
                        .setSuccessCount(successCount)
                        .build();

                responseObserver.onNext(summary);
                responseObserver.onCompleted();
            }
        };
    }

    @Override
    public StreamObserver<StockOrder> liveTrading(StreamObserver<TradeStatus> responseObserver) {
        return new StreamObserver<StockOrder>() {

            @Override
            public void onNext(StockOrder stockOrder) {
                System.out.println("Received order: " + stockOrder);
                String status = "Executed";
                String message = "Order placed successfully";
                if(stockOrder.getQuantity()<=0){
                    status = "Failed";
                    message = "Order placed failed";
                }
                TradeStatus tradeStatus = TradeStatus.newBuilder()
                        .setOrderId(stockOrder.getOrderId())
                        .setStatus(status)
                        .setMessage(message)
                        .setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE))
                        .build();

                responseObserver.onNext(tradeStatus);
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Server unable to procces the request: " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
        };
    }
}
