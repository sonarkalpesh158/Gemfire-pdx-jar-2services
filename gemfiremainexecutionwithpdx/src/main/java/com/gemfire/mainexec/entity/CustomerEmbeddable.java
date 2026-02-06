package com.gemfire.mainexec.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.persistence.Embeddable;

@Embeddable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerEmbeddable {
    private String customerId;
    private String fullName;
    private String email;
}