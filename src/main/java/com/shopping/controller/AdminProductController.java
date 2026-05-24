package com.shopping.controller;

import com.shopping.model.Category;
import com.shopping.model.Product;
import com.shopping.repository.CategoryRepository;
import com.shopping.repository.ProductRepository;
import com.shopping.service.FileStorageService;
import com.shopping.util.CharsetUtils;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Controller
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("")
    public String index() {
        return "redirect:/admin/product/danh-sach.html";
    }

    @GetMapping("/danh-sach.html")
    public String list(Model model) {
        List<Product> list = productRepository.findByIsDeleted(false);
        model.addAttribute("data", list);
        return "admin/product/list";
    }

    @GetMapping("/them.html")
    public String addPage(Model model) {
        List<Category> categories = categoryRepository.findByIsDeleted(false);
        model.addAttribute("category", categories);
        model.addAttribute("errors", null);
        return "admin/product/create";
    }

    @PostMapping("/them.html")
    public String postAdd(@RequestParam("name") String name,
                          @RequestParam("categoryId") long categoryId,
                          @RequestParam("price") double price,
                          @RequestParam("sale") double sale,
                          @RequestParam("description") String description,
                          @RequestParam(value = "hinh", required = false) MultipartFile hinh,
                          Model model,
                          HttpSession session) {
        
        List<Category> categories = categoryRepository.findByIsDeleted(false);
        List<Map<String, String>> errors = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Tên không được rỗng");
            errors.add(err);
        }
        
        if (description == null || description.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Chi tiết không được rỗng");
            errors.add(err);
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("category", categories);
            return "admin/product/create";
        }

        Product product = new Product();
        product.setName(name);
        product.setCategoryId(categoryId);
        product.setPrice(price);
        product.setSale(sale);
        product.setDescription(description);
        product.setUrlRewriteName(CharsetUtils.removeUnicode(name));
        product.setDeleted(false);

        // Compute salePrice
        double salePrice = price - (sale * price) / 100.0;
        product.setSalePrice(salePrice);

        if (hinh != null && !hinh.isEmpty()) {
            String savedPhoto = fileStorageService.storeFile(hinh, "product");
            if (savedPhoto != null) {
                product.setPhoto(savedPhoto);
            }
        }

        productRepository.save(product);

        session.setAttribute("response_message", "Đã Thêm Thành Công");
        return "redirect:/admin/product/them.html";
    }

    @GetMapping("/sua/{id}.html")
    public String editPage(@PathVariable("id") long id, Model model) {
        Optional<Product> optProduct = productRepository.findByIdAndIsDeleted(id, false);
        if (optProduct.isEmpty()) {
            return "redirect:/admin/product/danh-sach.html";
        }

        List<Category> categories = categoryRepository.findByIsDeleted(false);
        model.addAttribute("product", optProduct.get());
        model.addAttribute("category", categories);
        model.addAttribute("errors", null);
        return "admin/product/edit";
    }

    @PostMapping("/sua/{id}.html")
    public String postEdit(@PathVariable("id") long id,
                            @RequestParam("name") String name,
                            @RequestParam("categoryId") long categoryId,
                            @RequestParam("price") double price,
                            @RequestParam("sale") double sale,
                            @RequestParam("description") String description,
                            @RequestParam(value = "hinh", required = false) MultipartFile hinh,
                            Model model,
                            HttpSession session) {
        
        Optional<Product> optProduct = productRepository.findByIdAndIsDeleted(id, false);
        if (optProduct.isEmpty()) {
            session.setAttribute("response_message", "Tham Số Đầu Vào Không Hợp Lệ");
            return "redirect:/admin/product/danh-sach.html";
        }

        Product product = optProduct.get();
        List<Category> categories = categoryRepository.findByIsDeleted(false);
        List<Map<String, String>> errors = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Tên không được rỗng");
            errors.add(err);
        }

        if (description == null || description.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Chi tiết không được rỗng");
            errors.add(err);
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("product", product);
            model.addAttribute("category", categories);
            return "admin/product/edit";
        }

        product.setName(name);
        product.setCategoryId(categoryId);
        product.setPrice(price);
        product.setSale(sale);
        product.setDescription(description);
        product.setUrlRewriteName(CharsetUtils.removeUnicode(name));

        double salePrice = price - (sale * price) / 100.0;
        product.setSalePrice(salePrice);

        if (hinh != null && !hinh.isEmpty()) {
            String savedPhoto = fileStorageService.storeFile(hinh, "product");
            if (savedPhoto != null) {
                product.setPhoto(savedPhoto);
            }
        }

        productRepository.save(product);

        session.setAttribute("response_message", "Đã Sửa Thành Công");
        return "redirect:/admin/product/sua/" + id + ".html";
    }

    @GetMapping("/xoa/{id}")
    public String delete(@PathVariable("id") long id, HttpSession session) {
        Optional<Product> optProduct = productRepository.findByIdAndIsDeleted(id, false);
        if (optProduct.isEmpty()) {
            session.setAttribute("response_message", "Tham Số Đầu Vào Không Hợp Lệ");
        } else {
            Product product = optProduct.get();
            product.setDeleted(true);
            productRepository.save(product);
            session.setAttribute("response_message", "Đã Xoá Thành Công");
        }
        return "redirect:/admin/product/danh-sach.html";
    }
}
