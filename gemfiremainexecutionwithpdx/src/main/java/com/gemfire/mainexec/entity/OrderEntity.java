package com.gemfire.mainexec.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders_sql")
@Data
public class OrderEntity {

    @Id
    private String orderId;

    private Double totalPrice;

    // 1. Store Customer data in the same table (Flattening the 1:1 relationship)
    @Embedded
    private CustomerEmbeddable customer;

    // 2. Store Items in a separate connected table (1:N relationship)
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id") // Creates a foreign key in the items table
    private List<OrderItemEntity> items = new ArrayList<>();
}
