package com.shopping.controller;

import com.shopping.constants.UserRole;
import com.shopping.model.User;
import com.shopping.repository.UserRepository;
import com.shopping.service.FileStorageService;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Controller
@RequestMapping("/admin/user")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("")
    public String index() {
        return "redirect:/admin/user/danh-sach.html";
    }

    @GetMapping("/danh-sach.html")
    public String list(Model model) {
        List<User> list = userRepository.findAll();
        model.addAttribute("data", list);
        return "admin/user/list";
    }

    @GetMapping("/sua/{id}.html")
    public String editPage(@PathVariable("id") long id, Model model) {
        Optional<User> optUser = userRepository.findById(id);
        if (optUser.isEmpty()) {
            return "redirect:/admin/user/danh-sach.html";
        }

        User user = optUser.get();
        user.setPassword(""); // Reset password for display

        List<String> allRoles = new ArrayList<>();
        for (UserRole role : UserRole.values()) {
            allRoles.add(role.getValue());
        }

        model.addAttribute("user", user);
        model.addAttribute("roles", allRoles);
        model.addAttribute("errors", null);
        return "admin/user/edit";
    }

    @PostMapping("/sua/{id}.html")
    public String postEdit(@PathVariable("id") long id,
                           @RequestParam("fullname") String fullname,
                           @RequestParam("email") String email,
                           @RequestParam(value = "password", required = false) String password,
                           @RequestParam(value = "role", required = false) String roleStr,
                           @RequestParam(value = "hinh", required = false) MultipartFile hinh,
                           Model model,
                           HttpSession session) {
        
        Optional<User> optUser = userRepository.findById(id);
        if (optUser.isEmpty()) {
            session.setAttribute("response_message", "Tham Số Đầu Vào Không Hợp Lệ");
            return "redirect:/admin/user/danh-sach.html";
        }

        User user = optUser.get();
        List<String> allRoles = new ArrayList<>();
        for (UserRole r : UserRole.values()) {
            allRoles.add(r.getValue());
        }

        List<Map<String, String>> errors = new ArrayList<>();
        if (fullname == null || fullname.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Họ tên không được rỗng");
            errors.add(err);
        } else if (fullname.length() < 5 || fullname.length() > 32) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Họ tên từ 5 đến 32 ký tự");
            errors.add(err);
        }

        if (email == null || email.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Email không được rỗng");
            errors.add(err);
        } else if (!email.contains("@")) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Định dạng email không hợp lệ");
            errors.add(err);
        }

        if (!errors.isEmpty()) {
            user.setPassword("");
            model.addAttribute("errors", errors);
            model.addAttribute("user", user);
            model.addAttribute("roles", allRoles);
            return "admin/user/edit";
        }

        String sEmail = email.trim().toLowerCase();
        if (!sEmail.equalsIgnoreCase(user.getEmail())) {
            List<User> list = userRepository.findByEmailAndIsDeleted(sEmail, false);
            if (!list.isEmpty()) {
                Map<String, String> err = new HashMap<>();
                err.put("msg", "Email đã tồn tại");
                errors.add(err);
                
                user.setPassword("");
                model.addAttribute("errors", errors);
                model.addAttribute("user", user);
                model.addAttribute("roles", allRoles);
                return "admin/user/edit";
            }
        }

        user.setFullname(fullname);
        user.setEmail(sEmail);

        if (password != null && !password.trim().isEmpty()) {
            String hashSalt = BCrypt.gensalt(12);
            user.setPassword(BCrypt.hashpw(password, hashSalt));
        }

        if (hinh != null && !hinh.isEmpty()) {
            String savedPhoto = fileStorageService.storeFile(hinh, "avatar");
            if (savedPhoto != null) {
                user.setPhoto(savedPhoto);
            }
        }

        if (roleStr != null && !roleStr.isEmpty()) {
            List<String> roles = new ArrayList<>();
            for (String r : roleStr.split("\\|")) {
                if (r != null && !r.trim().isEmpty()) {
                    roles.add(r.trim());
                }
            }
            user.setRoles(roles);
        }

        userRepository.save(user);

        session.setAttribute("response_message", "Đã Sửa Thành Công");
        return "redirect:/admin/user/sua/" + id + ".html";
    }
}
