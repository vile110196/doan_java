package com.shopping.controller;

import com.shopping.constants.OrderStatus;
import com.shopping.model.Order;
import com.shopping.model.User;
import com.shopping.repository.OrderRepository;
import com.shopping.repository.ProductRepository;
import com.shopping.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("")
    public String dashboard(Model model) {
        long orderCount = orderRepository.count();
        long productCount = productRepository.countByIsDeleted(false);
        long userCount = userRepository.count();

        List<Order> paidOrders = orderRepository.findByStatus(OrderStatus.PAID);
        double profit = paidOrders.stream().mapToDouble(Order::getTotal).sum();

        model.addAttribute("order", orderCount);
        model.addAttribute("product", productCount);
        model.addAttribute("user", userCount);
        model.addAttribute("profit", profit);

        return "admin/index";
    }

    @PostMapping("/getUser")
    @ResponseBody
    public ResponseEntity<?> getUser(HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        return ResponseEntity.ok(currentUser);
    }
}
