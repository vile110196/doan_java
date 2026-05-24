package com.shopping.controller;

import com.shopping.model.Category;
import com.shopping.repository.CategoryRepository;
import com.shopping.util.CharsetUtils;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/admin/category")
public class AdminCategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("")
    public String index() {
        return "redirect:/admin/category/danh-sach.html";
    }

    @GetMapping("/danh-sach.html")
    public String list(Model model) {
        List<Category> list = categoryRepository.findByIsDeleted(false);
        model.addAttribute("data", list);
        return "admin/category/list";
    }

    @GetMapping("/them.html")
    public String addPage(Model model) {
        model.addAttribute("errors", null);
        return "admin/category/create";
    }

    @PostMapping("/them.html")
    public String postAdd(@RequestParam("name") String name, Model model, HttpSession session) {
        List<Map<String, String>> errors = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Giá Trị không được rỗng");
            errors.add(err);
        } else if (name.length() < 1 || name.length() > 32) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Name từ 1 đến 32 ký tự");
            errors.add(err);
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            return "admin/category/create";
        }

        Category category = new Category();
        category.setName(name);
        category.setUrlRewriteName(CharsetUtils.removeUnicode(name));
        category.setDeleted(false);

        categoryRepository.save(category);

        session.setAttribute("response_message", "Đã Thêm Thành Công");
        return "redirect:/admin/category/them.html";
    }

    @GetMapping("/sua/{id}.html")
    public String editPage(@PathVariable("id") long id, Model model) {
        Optional<Category> optCategory = categoryRepository.findByIdAndIsDeleted(id, false);
        if (optCategory.isEmpty()) {
            return "redirect:/admin/category/danh-sach.html";
        }
        model.addAttribute("errors", null);
        model.addAttribute("data", optCategory.get());
        return "admin/category/edit";
    }

    @PostMapping("/sua/{id}.html")
    public String postEdit(@PathVariable("id") long id, @RequestParam("name") String name, Model model, HttpSession session) {
        Optional<Category> optCategory = categoryRepository.findByIdAndIsDeleted(id, false);
        if (optCategory.isEmpty()) {
            return "redirect:/admin/category/danh-sach.html";
        }

        Category category = optCategory.get();

        List<Map<String, String>> errors = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Giá Trị không được rỗng");
            errors.add(err);
        } else if (name.length() < 5 || name.length() > 32) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Name từ 5 đến 32 ký tự");
            errors.add(err);
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("data", category);
            return "admin/category/edit";
        }

        category.setName(name);
        category.setUrlRewriteName(CharsetUtils.removeUnicode(name));
        categoryRepository.save(category);

        session.setAttribute("response_message", "Đã Sửa Thành Công");
        return "redirect:/admin/category/sua/" + id + ".html";
    }

    @GetMapping("/xoa/{id}")
    public String delete(@PathVariable("id") long id, HttpSession session) {
        Optional<Category> optCategory = categoryRepository.findByIdAndIsDeleted(id, false);
        if (optCategory.isEmpty()) {
            session.setAttribute("response_message", "Tham Số Đầu Vào Không Hợp Lệ");
        } else {
            Category category = optCategory.get();
            category.setDeleted(true);
            categoryRepository.save(category);
            session.setAttribute("response_message", "Đã Xoá Thành Công");
        }
        return "redirect:/admin/category/danh-sach.html";
    }
}
