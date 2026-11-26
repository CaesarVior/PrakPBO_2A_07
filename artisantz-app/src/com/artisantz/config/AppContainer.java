package com.artisantz.config;

import com.artisantz.repository.MenuRepository;
import com.artisantz.repository.OrderRepository;
import com.artisantz.repository.TableRepository;
import com.artisantz.repository.postgres.PostgresMenuRepository;
import com.artisantz.repository.postgres.PostgresOrderRepository;
import com.artisantz.repository.postgres.PostgresTableRepository;
import com.artisantz.service.CartService;
import com.artisantz.service.MenuFilterService;
import com.artisantz.service.OrderService;
import com.artisantz.service.PpnTaxCalculator;
import com.artisantz.service.TaxCalculator;

public final class AppContainer {
    private final MenuRepository menuRepository;
    private final TableRepository tableRepository;
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final MenuFilterService menuFilterService;
    private final OrderService orderService;

    public AppContainer() {
        ConnectionFactory connectionFactory = new PostgresConnectionFactory(DatabaseConfig.defaultPostgres());
        this.menuRepository = new PostgresMenuRepository(connectionFactory);
        this.tableRepository = new PostgresTableRepository(connectionFactory);
        this.orderRepository = new PostgresOrderRepository(connectionFactory);
        TaxCalculator taxCalculator = new PpnTaxCalculator();
        this.cartService = new CartService(taxCalculator);
        this.menuFilterService = new MenuFilterService();
        this.orderService = new OrderService(orderRepository);
    }

    public MenuRepository getMenuRepository() {
        return menuRepository;
    }

    public TableRepository getTableRepository() {
        return tableRepository;
    }

    public CartService getCartService() {
        return cartService;
    }

    public MenuFilterService getMenuFilterService() {
        return menuFilterService;
    }

    public OrderService getOrderService() {
        return orderService;
    }
}
