package com.demo.Controller;

import com.demo.Dto.OrderRequest;
import com.demo.Dto.OrderResponse;
import com.demo.Entity.Order;
import com.demo.Service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.extern.slf4j.Slf4j;


@RestController
@RequestMapping("/order")
public class OrderController {

    private static Logger logger = LoggerFactory.getLogger(OrderController.class);
    @Autowired
    private OrderService orderService;

    @PostMapping
    public OrderResponse placeORder(@RequestBody OrderRequest orderRequest){
        logger.info("order recieved request customerId : {}",orderRequest.getCustomerId());


       try{
           OrderResponse orderResponse = orderService.placeOrder(orderRequest);
           logger.info("order place succesfully with order Id: {}",orderResponse.getOrderId());
           return orderResponse;
       }catch (Exception ex){
          logger.error("error while placing the orderId: {}",  ex.getMessage() );
           throw ex;
       }
    }
}
