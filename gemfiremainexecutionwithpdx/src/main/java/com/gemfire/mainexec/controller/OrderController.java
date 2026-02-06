package com.gemfire.mainexec.controller;

import com.gem.pdx.Gemfirewithpdxandregions.domain.Order;
import com.gemfire.mainexec.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public Order create(@RequestBody Order order) {
        return orderService.saveOrder(order);
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable String id) {
        return orderService.getOrder(id);
    }

    @PostMapping("/recover")
    public String recoverData() {
        return orderService.warmUpCache();
    }
}
