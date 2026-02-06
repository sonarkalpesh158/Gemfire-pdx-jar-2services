package com.gem.pdx.Gemfirewithpdxandregions.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer implements Serializable {
    private String customerId;
    private String fullName;
    private String email;
}