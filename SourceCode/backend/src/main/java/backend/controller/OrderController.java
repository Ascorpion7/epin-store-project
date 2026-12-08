package backend.controller;

import backend.dto.OrderRequestDTO;
import backend.entity.Order;
import backend.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order purchaseProduct(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId,
                                 @Valid @RequestBody OrderRequestDTO dto) {
        return orderService.purchaseProduct(userId, dto);
    }

    @GetMapping("/my")
    public List<Order> getMyOrders(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {
        return orderService.getUserOrders(userId);
    }
}