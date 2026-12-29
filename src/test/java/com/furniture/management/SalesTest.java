package com.furniture.management;

import com.furniture.management.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("demo")
class SalesTest {
    static final String input = java.util.UUID.randomUUID().toString();
    @DynamicPropertySource
    static void setup(DynamicPropertyRegistry properties) {
        properties.add("FURNITURE_ADMIN_PASSWORD", () -> input);
    }
    @Autowired OrderService orders;
    @Autowired CacheManager cache;
    @Autowired PasswordEncoder encoder;
    @Autowired UserDetailsService users;

    @Autowired com.furniture.management.service.DashboardService dashboard;

    @Test void orderTotalIncludesAllStatuses() {
        cache.getCache("dashboard").clear();
        var summary = dashboard.getSummary();
        assertEquals(3, summary.get("totalOrders"));
        assertEquals(new java.math.BigDecimal("6390.00"), summary.get("orderTotal"));
    }

    @Test void loginAndRoles() {
        var user = users.loadUserByUsername("demo");
        assertNotEquals(input, user.getPassword());
        assertTrue(encoder.matches(input, user.getPassword()));
        assertTrue(user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("order:manage")));
    }
    @Test void searchOrders() {
        assertEquals(3, orders.getAll().size());
        assertEquals(1, orders.searchOrders("DEMO-002").size());
        assertTrue(orders.searchOrders("unknown").isEmpty());
    }
    @Test void statusClearsBothCaches() {
        var before = orders.getById(1L);
        assertNotNull(before);
        assertNotNull(cache.getCache("order").get("id:1"));
        cache.getCache("dashboard").put("summary", "old");
        assertTrue(orders.updateStatus(1L, 2));
        assertNull(cache.getCache("order").get("id:1"));
        assertNull(cache.getCache("dashboard").get("summary"));
        assertEquals(2, orders.getById(1L).getOrderStatus());
        assertEquals(before.getConsignee(), orders.getById(1L).getConsignee());
    }
}
