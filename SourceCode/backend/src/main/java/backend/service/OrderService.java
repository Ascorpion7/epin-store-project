package backend.service;

import backend.dto.OrderRequestDTO;
import backend.entity.Order;
import backend.entity.Product;
import backend.entity.User;
import backend.exception.BadRequestException;
import backend.exception.ResourceNotFoundException;
import backend.repository.OrderRepository;
import backend.repository.ProductRepository;
import backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Order purchaseProduct(Long userId, OrderRequestDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanici bulunamadi: " + userId));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi: " + dto.getProductId()));

        if (product.getStockQuantity() < dto.getQuantity()) {
            throw new BadRequestException("Yetersiz stok! Mevcut stok: " + product.getStockQuantity());
        }

        // Stogu dusur ve guncelle
        product.setStockQuantity(product.getStockQuantity() - dto.getQuantity());
        productRepository.save(product);

        // Siparisi ve benzersiz E-Pin kodunu olustur
        Order order = new Order();
        order.setUser(user);
        order.setProduct(product);
        order.setQuantity(dto.getQuantity());
        order.setTotalPrice(product.getPrice() * dto.getQuantity());
        order.setEpinCode(generateEpinCode());
        order.setPurchaseDate(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByPurchaseDateDesc(userId);
    }

    private String generateEpinCode() {
        String raw = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return "EPIN-" + raw.substring(0, 4) + "-" + raw.substring(4, 8) + "-" + raw.substring(8, 12);
    }
}