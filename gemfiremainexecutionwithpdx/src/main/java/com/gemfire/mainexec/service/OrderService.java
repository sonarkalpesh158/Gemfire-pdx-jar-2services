package com.gemfire.mainexec.service;

import com.gem.pdx.Gemfirewithpdxandregions.domain.Order;
import com.gem.pdx.Gemfirewithpdxandregions.domain.OrderItem;
import com.gemfire.mainexec.entity.OrderEntity;
import com.gemfire.mainexec.exception.ResourceNotFoundException;
import com.gemfire.mainexec.mapper.OrderMapper;
import com.gemfire.mainexec.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.gemfire.GemfireTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    // --- GemFire Templates for Specific Regions ---
    @Qualifier("ordersTemplate")
    private final GemfireTemplate ordersTemplate;

    @Qualifier("customersTemplate")
    private final GemfireTemplate customersTemplate;

    @Qualifier("productsTemplate")
    private final GemfireTemplate productsTemplate;

    // --- JPA Repository & Mapper ---
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    /**
     * SAVE Operation (Write-Through Pattern)
     * 1. Saves to MySQL (Single Source of Truth)
     * 2. Immediately updates ALL 3 GemFire Regions
     */
    @Transactional
    public Order saveOrder(Order order) {
        // 1. MySQL Storage
        log.info("1. Mapping and Saving to MySQL...");
        OrderEntity entity = orderMapper.toEntity(order);
        orderRepository.save(entity);

        // 2. GemFire Storage (Fan-out to all regions)
        log.info("2. Saving to GemFire Cache (Fan-out)...");

        // A. Save entire order to /Orders
        ordersTemplate.put(order.getOrderId(), order);
        log.info("   -> Saved Order: {} to /Orders", order.getOrderId());

        // B. Save Customer to /Customers
        if (order.getCustomer() != null) {
            customersTemplate.put(order.getCustomer().getCustomerId(), order.getCustomer());
            log.info("   -> Saved Customer: {} to /Customers", order.getCustomer().getCustomerId());
        }

        // C. Save Items to /Products
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                productsTemplate.put(item.getProductId(), item);
                log.info("   -> Saved Product: {} to /Products", item.getProductId());
            }
        }

        return order;
    }

    /**
     * GET Operation (Read-Through with Full Cache Restoration)
     * 1. Checks Cache first.
     * 2. If missing, fetches from DB.
     * 3. RESTORES data to ALL 3 regions to keep cache warm and consistent.
     */
    public Order getOrder(String id) {
        // 1. Try Cache
        Order cachedOrder = ordersTemplate.get(id);
        if (cachedOrder != null) {
            log.info("Cache HIT: Returning from GemFire");
            return cachedOrder;
        }

        // 2. Try DB (Cache Miss)
        log.warn("Cache MISS: Fetching from MySQL...");
        OrderEntity entity = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        // 3. Convert back to Domain
        Order dbOrder = orderMapper.toDomain(entity);

        // 4. Update Cache (Read-Through) - Restore ALL regions
        log.info("3. Restoring Cache for ID: {}", id);

        // A. Restore /Orders
        ordersTemplate.put(id, dbOrder);

        // B. Restore /Customers
        if (dbOrder.getCustomer() != null) {
            customersTemplate.put(dbOrder.getCustomer().getCustomerId(), dbOrder.getCustomer());
            log.info("   -> Restored Customer: {} to /Customers", dbOrder.getCustomer().getCustomerId());
        }

        // C. Restore /Products (MISSING PART FIXED)
        if (dbOrder.getItems() != null) {
            for (OrderItem item : dbOrder.getItems()) {
                productsTemplate.put(item.getProductId(), item);
                log.info("   -> Restored Product: {} to /Products", item.getProductId());
            }
        }

        return dbOrder;
    }

    /**
     * CACHE WARM-UP: Loads everything from MySQL into GemFire.
     * Useful if Cache was wiped or starting fresh with existing DB data.
     */
    public String warmUpCache() {
        log.info("--- Starting Cache Warm-up from MySQL ---");

        // 1. Fetch ALL data from MySQL
        List<OrderEntity> allEntities = orderRepository.findAll();
        int count = 0;

        for (OrderEntity entity : allEntities) {
            // 2. Convert to Domain
            Order order = orderMapper.toDomain(entity);

            // 3. Put into /Orders Region
            ordersTemplate.put(order.getOrderId(), order);

            // 4. Put into /Customers Region
            if (order.getCustomer() != null) {
                customersTemplate.put(order.getCustomer().getCustomerId(), order.getCustomer());
            }

            // 5. Put into /Products Region
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    productsTemplate.put(item.getProductId(), item);
                }
            }
            count++;
        }

        log.info("--- Cache Warm-up Complete. Loaded {} orders. ---", count);
        return "Successfully loaded " + count + " orders from MySQL to GemFire.";
    }
}
