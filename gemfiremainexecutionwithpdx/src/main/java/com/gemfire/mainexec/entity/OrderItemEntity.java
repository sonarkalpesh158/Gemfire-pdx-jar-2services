package com.gemfire.mainexec.entity;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "order_items_sql")
@Data
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // SQL needs a Primary Key
    private String productId;
    private String productName;
    private int quantity;
    private double price;
}
