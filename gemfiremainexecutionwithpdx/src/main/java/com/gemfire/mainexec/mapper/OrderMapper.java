package com.gemfire.mainexec.mapper;

import com.gem.pdx.Gemfirewithpdxandregions.domain.Customer;
import com.gem.pdx.Gemfirewithpdxandregions.domain.Order;
import com.gem.pdx.Gemfirewithpdxandregions.domain.OrderItem;
import com.gemfire.mainexec.entity.CustomerEmbeddable;
import com.gemfire.mainexec.entity.OrderEntity;
import com.gemfire.mainexec.entity.OrderItemEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    // Domain -> Entity (For Saving to MySQL)
    public OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setOrderId(order.getOrderId());
        entity.setTotalPrice(order.getTotalPrice());

        if (order.getCustomer() != null) {
            entity.setCustomer(new CustomerEmbeddable(
                    order.getCustomer().getCustomerId(),
                    order.getCustomer().getFullName(),
                    order.getCustomer().getEmail()
            ));
        }

        if (order.getItems() != null) {
            List<OrderItemEntity> itemEntities = order.getItems().stream().map(i -> {
                OrderItemEntity ie = new OrderItemEntity();
                ie.setProductId(i.getProductId());
                ie.setProductName(i.getProductName());
                ie.setPrice(i.getPrice());
                ie.setQuantity(i.getQuantity());
                return ie;
            }).collect(Collectors.toList());
            entity.setItems(itemEntities);
        }
        return entity;
    }

    // Entity -> Domain (For Reading from MySQL)
    public Order toDomain(OrderEntity entity) {
        Order order = new Order();
        order.setOrderId(entity.getOrderId());
        order.setTotalPrice(entity.getTotalPrice());

        if (entity.getCustomer() != null) {
            order.setCustomer(new Customer(
                    entity.getCustomer().getCustomerId(),
                    entity.getCustomer().getFullName(),
                    entity.getCustomer().getEmail()
            ));
        }

        if (entity.getItems() != null) {
            List<OrderItem> items = entity.getItems().stream().map(ie ->
                    new OrderItem(
                            ie.getProductId(),
                            ie.getProductName(),
                            ie.getQuantity(),
                            ie.getPrice()
                    )
            ).collect(Collectors.toList());
            order.setItems(items);
        }
        return order;
    }
}
