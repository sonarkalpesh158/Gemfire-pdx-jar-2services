package com.gemfire.mainexec.config;

import com.gem.pdx.Gemfirewithpdxandregions.domain.Order;
import org.apache.geode.cache.GemFireCache;
import org.apache.geode.cache.Region;
import org.apache.geode.cache.client.ClientRegionShortcut;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.gemfire.GemfireTemplate; // Import this!
import org.springframework.data.gemfire.client.ClientRegionFactoryBean;
import org.springframework.data.gemfire.mapping.MappingPdxSerializer;

@Configuration
public class GemFireConfig {

    @Bean
    public MappingPdxSerializer pdxSerializer() {
        MappingPdxSerializer serializer = new MappingPdxSerializer();
        // Ensure this matches your PDX JAR package
        serializer.setIncludeTypeFilters(type -> type.toString().startsWith("com.gem.pdx.Gemfirewithpdxandregions.domain"));
        return serializer;
    }

    // --- REGION DEFINITIONS (The Connections) ---

    @Bean("Orders")
    public ClientRegionFactoryBean<String, Order> ordersRegion(GemFireCache gemfireCache) {
        var region = new ClientRegionFactoryBean<String, Order>();
        region.setCache(gemfireCache);
        region.setShortcut(ClientRegionShortcut.PROXY);
        return region;
    }

    @Bean("Customers")
    public ClientRegionFactoryBean<String, Object> customersRegion(GemFireCache gemfireCache) {
        var region = new ClientRegionFactoryBean<String, Object>();
        region.setCache(gemfireCache);
        region.setShortcut(ClientRegionShortcut.PROXY);
        return region;
    }

    @Bean("Products")
    public ClientRegionFactoryBean<String, Object> productsRegion(GemFireCache gemfireCache) {
        var region = new ClientRegionFactoryBean<String, Object>();
        region.setCache(gemfireCache);
        region.setShortcut(ClientRegionShortcut.PROXY);
        return region;
    }

    // Instead of looking up by name, we inject the beans using @Qualifier

    @Bean(name = "ordersTemplate")
    public GemfireTemplate ordersTemplate(@Qualifier("Orders") Region<String, Order> ordersRegion) {
        return new GemfireTemplate(ordersRegion);
    }

    @Bean(name = "customersTemplate")
    public GemfireTemplate customersTemplate(@Qualifier("Customers") Region<String, Object> customersRegion) {
        return new GemfireTemplate(customersRegion);
    }

    @Bean(name = "productsTemplate")
    public GemfireTemplate productsTemplate(@Qualifier("Products") Region<String, Object> productsRegion) {
        return new GemfireTemplate(productsRegion);
    }
}