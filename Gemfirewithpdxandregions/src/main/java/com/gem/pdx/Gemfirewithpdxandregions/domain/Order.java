package com.gem.pdx.Gemfirewithpdxandregions.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order implements Serializable {
    private String orderId;
    private Customer customer;       // Nested Object
    private List<OrderItem> items;   // Nested List
    private Double totalPrice;
}