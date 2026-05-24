package com.shopping.controller;

import com.shopping.constants.OrderStatus;
import com.shopping.model.Order;
import com.shopping.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("")
    public String index() {
        return "redirect:/admin/order/danh-sach.html";
    }

    @GetMapping("/danh-sach.html")
    public String list(Model model) {
        List<Order> list = orderRepository.findAll();
        model.addAttribute("data", list);
        return "admin/order/list";
    }

    @GetMapping("/chi-tiet/{id}.html")
    public String detail(@PathVariable("id") long id, Model model) {
        Optional<Order> optOrder = orderRepository.findById(id);
        if (optOrder.isEmpty()) {
            return "redirect:/admin/order/danh-sach.html";
        }
        model.addAttribute("order", optOrder.get());
        return "admin/order/detail";
    }

    @GetMapping("/thanh-toan/{id}")
    public String markPaid(@PathVariable("id") long id, HttpSession session) {
        Optional<Order> optOrder = orderRepository.findById(id);
        if (optOrder.isEmpty() || optOrder.get().getStatus() != OrderStatus.SUBMIT) {
            session.setAttribute("response_message", "Tham Số Đầu Vào Không Hợp Lệ");
        } else {
            Order order = optOrder.get();
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);
            session.setAttribute("response_message", "Cập Nhật Thành Công");
        }
        return "redirect:/admin/order/chi-tiet/" + id + ".html";
    }
}
