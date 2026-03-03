package com.grpc.grpc;

import com.keith.Employee;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GrpcApplication {

    public static void main(String[] args) {
//        Employee.newBuilder().setId(101).setName("keith");
        SpringApplication.run(GrpcApplication.class, args);
    }

}
