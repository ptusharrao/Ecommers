package com.demo.Service;

import com.demo.Controller.OrderController;
import com.demo.Dto.OrderRequest;
import com.demo.Dto.OrderResponse;
import com.demo.Entity.Customer;
import com.demo.Entity.Order;
import com.demo.Entity.OrderItem;
import com.demo.Entity.Product;
import com.demo.repo.CustomerRepository;
import com.demo.repo.OrderRepository;
import com.demo.repo.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ProductRepository productRepository;

    public OrderResponse placeOrder(OrderRequest orderRequest){

        logger.info("start placing the order for customer:{}",orderRequest.getCustomerId());

        // 1. Customer validate
        Customer customer = customerRepository.findById(orderRequest.getCustomerId())
                .orElseThrow(() -> {
                    logger.error("cusotmer not found: {}", orderRequest.getCustomerId());
                    return new RuntimeException("customer not found");
                });

        // 2. Order object create karo
        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus("PENDING");

        List<OrderItem> items = new ArrayList<>();

        // 3. Har ek Item process karo
        for (OrderRequest.Item item : orderRequest.getItems()) {

            // Product nikaalo
          Product product = productRepository.findById(item.getProductId()).orElseThrow(() -> {
              logger.error("Product not found: {}", item.getProductId());
              return new RuntimeException("Product not found");
          });

            //stock check

            if(product.getStock() < item.getQuantity()){
                logger.warn("Stock is not available for product", item.getQuantity(),product.getName(), product.getStock());
                throw new RuntimeException("insufficient stock"+ product.getName());
            }
            // Stock reduce karke save karo
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
            logger.info("status update for product", item.getQuantity(),product.getName(),product.getStock());
            // OrderItem banao

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setPrice(product.getPrice() * item.getQuantity());
            orderItem.setProduct(product);

            items.add(orderItem);
        }
        // 4. Order finalize karke save karo
        order.setStatus("Confirmed");
        order.setItems(items);

        Order save = orderRepository.save(order);
        logger.info("order save with order Id:{}", save.getId());

        // 5. Response banao

        List<String> collect = save.getItems().stream().map(i -> i.getProduct().getName()).collect(Collectors.toList());
            logger.info("order processing completed  for order iD: {}" , save.getId());
        return new OrderResponse( save.getId(),save.getStatus(), collect);


    }
}
