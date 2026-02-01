package com.pizza.service;

import com.pizza.dto.OrderRequest;
import com.pizza.entity.MenuItem;
import com.pizza.entity.Order;
import com.pizza.entity.OrderItem;
import com.pizza.entity.User;
import com.pizza.repository.MenuItemRepository;
import com.pizza.repository.OrderRepository;
import com.pizza.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // ✅ Place order
    public Order placeOrder(Order order) {

        double totalPrice = 0;

        for (OrderItem item : order.getItems()) {
            MenuItem menuItem = menuItemRepository
                    .findById(item.getMenuItem().getId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            totalPrice += menuItem.getPrice() * item.getQuantity();

            item.setOrder(order);
            item.setMenuItem(menuItem);
        }

        order.setTotalPrice(totalPrice);
        order.setStatus("PENDING");

        return orderRepository.save(order);
    }

    // ✅ Get all orders (Admin)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ✅ Get orders by user
    public List<Order> getOrdersByUser(Long userId) {
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByCustomer(user);
    }

    // ✅ Update order status
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        return orderRepository.save(order);
    }

    // ✅ Delete order
    public void deleteOrder(Long orderId) {
        orderRepository.deleteById(orderId);
    }
    
    public Order placeOrder(OrderRequest request) {
        User customer = userRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus("PENDING");

        List<OrderItem> orderItems = new ArrayList<>();
        double totalPrice = 0;

        for (OrderRequest.ItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("MenuItem not found: " + itemReq.getMenuItemId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemReq.getQuantity());

            orderItems.add(orderItem);

            totalPrice += menuItem.getPrice() * itemReq.getQuantity();
        }

        order.setTotalPrice(totalPrice);
        order.setItems(orderItems);

        // CascadeType.ALL ensures OrderItems are saved automatically
        return orderRepository.save(order);
    }
    
}
