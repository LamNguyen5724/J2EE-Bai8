package com.example.Bai6.controller;

import com.example.Bai6.model.CartItem;
import com.example.Bai6.model.Order;
import com.example.Bai6.model.OrderDetail;
import com.example.Bai6.model.Product;
import com.example.Bai6.repository.OrderRepository;
import com.example.Bai6.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @PostMapping("/add/{id}")
    public String addToCart(@PathVariable Long id,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {

        if (quantity < 1) {
            quantity = 1;
        }

        Product product = productService.getProductById(id);
        if (product == null) {
            return "redirect:/products";
        }

        Map<Long, CartItem> cart = getCart(session);

        if (cart.containsKey(id)) {
            CartItem existingItem = cart.get(id);
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            CartItem item = new CartItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setQuantity(quantity);
            item.setImage(product.getImage());
            cart.put(id, item);
        }

        session.setAttribute("cart", cart);
        return "redirect:/products";
    }

    @GetMapping
    public String viewCart(@RequestParam(required = false) String success,
                           Model model,
                           HttpSession session) {

        Map<Long, CartItem> cart = getCart(session);
        List<CartItem> cartItems = new ArrayList<>(cart.values());
        long totalAmount = cartItems.stream()
                .mapToLong(CartItem::getSubtotal)
                .sum();

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("success", success != null);
        model.addAttribute("content", "cart/list :: content");
        return "layout";
    }

    @PostMapping("/update/{id}")
    public String updateCart(@PathVariable Long id,
                             @RequestParam int quantity,
                             HttpSession session) {

        Map<Long, CartItem> cart = getCart(session);

        if (cart.containsKey(id)) {
            if (quantity <= 0) {
                cart.remove(id);
            } else {
                cart.get(id).setQuantity(quantity);
            }
        }

        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(id);
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());

        List<OrderDetail> details = new ArrayList<>();
        long totalAmount = 0;

        for (CartItem item : cart.values()) {
            Product product = productService.getProductById(item.getProductId());
            if (product == null) {
                continue;
            }

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQuantity());
            detail.setSubtotal(item.getSubtotal());

            details.add(detail);
            totalAmount += detail.getSubtotal();
        }

        if (details.isEmpty()) {
            return "redirect:/cart";
        }

        order.setOrderDetails(details);
        order.setTotalAmount(totalAmount);

        orderRepository.save(order);
        session.removeAttribute("cart");

        return "redirect:/cart?success";
    }
}