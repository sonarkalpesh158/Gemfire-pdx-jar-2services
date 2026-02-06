package com.gem.pdx.Gemfirewithpdxandregions.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem implements Serializable {
    private String productId;
    private String productName;
    private int quantity;
    private double price;
}
