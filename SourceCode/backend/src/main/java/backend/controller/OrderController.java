package backend.controller;

import backend.dto.OrderRequestDTO;
import backend.entity.Order;
import backend.entity.User;
import backend.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order purchaseProduct(@AuthenticationPrincipal User currentUser,
                                 @Valid @RequestBody OrderRequestDTO dto) {
        return orderService.purchaseProduct(currentUser.getId(), dto);
    }

    @GetMapping("/my")
    public List<Order> getMyOrders(@AuthenticationPrincipal User currentUser) {
        return orderService.getUserOrders(currentUser.getId());
    }
}