package com.shopping.controller;

import com.shopping.constants.UserRole;
import com.shopping.model.Order;
import com.shopping.model.User;
import com.shopping.repository.OrderRepository;
import com.shopping.repository.UserRepository;
import com.shopping.service.FileStorageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/dang-nhap.html")
    public String loginPage(@RequestParam(value = "returnUrl", required = false) String returnUrl, Model model) {
        String callbackUrl = "/dang-nhap.html";
        if (returnUrl != null && !returnUrl.isEmpty()) {
            callbackUrl += "?returnUrl=" + returnUrl;
        }
        model.addAttribute("callbackUrl", callbackUrl);
        return "site/login";
    }

    @PostMapping("/dang-nhap.html")
    public String postLogin(@RequestParam("email") String email,
                            @RequestParam("password") String password,
                            @RequestParam(value = "returnUrl", required = false) String returnUrl,
                            HttpSession session) {
        
        Optional<User> optUser = userRepository.findByEmail(email.trim().toLowerCase());
        
        if (optUser.isEmpty() || optUser.get().isDeleted()) {
            session.setAttribute("error", "Tài Khoản Không Đúng");
            return "redirect:/dang-nhap.html" + (returnUrl != null ? "?returnUrl=" + returnUrl : "");
        }

        User user = optUser.get();
        
        // Match password
        try {
            if (!BCrypt.checkpw(password, user.getPassword())) {
                session.setAttribute("error", "Tài Khoản Không Đúng");
                return "redirect:/dang-nhap.html" + (returnUrl != null ? "?returnUrl=" + returnUrl : "");
            }
        } catch (Exception e) {
            session.setAttribute("error", "Lỗi kiểm tra mật khẩu");
            return "redirect:/dang-nhap.html" + (returnUrl != null ? "?returnUrl=" + returnUrl : "");
        }

        // Set session
        boolean isAdminLogin = returnUrl != null && returnUrl.startsWith("/admin");
        if (isAdminLogin) {
            session.setAttribute("adminUserId", user.getId());
        } else {
            session.setAttribute("customerUserId", user.getId());
        }

        if (returnUrl == null || returnUrl.isEmpty()) {
            return "redirect:/";
        } else {
            return "redirect:" + returnUrl;
        }
    }

    @GetMapping("/dang-xuat.html")
    public String logout(@RequestParam(value = "returnUrl", required = false) String returnUrl, HttpSession session) {
        boolean isAdminLogout = returnUrl != null && returnUrl.startsWith("/admin");
        if (isAdminLogout) {
            session.removeAttribute("adminUserId");
        } else {
            session.removeAttribute("customerUserId");
        }
        return "redirect:/dang-nhap.html";
    }

    @GetMapping("/dang-ky.html")
    public String registerPage(Model model) {
        model.addAttribute("errors", null);
        return "site/register";
    }

    @PostMapping("/dang-ky.html")
    @ResponseBody
    public ResponseEntity<?> postRegister(@RequestParam("fullname") String fullname,
                                          @RequestParam("email") String email,
                                          @RequestParam("password") String password,
                                          @RequestParam("repassword") String repassword) {
        Map<String, Object> respData = new HashMap<>();
        respData.put("isSucceed", false);
        respData.put("message", "Thất bại");

        List<Map<String, String>> errors = new ArrayList<>();

        if (fullname == null || fullname.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Họ tên không được rỗng");
            errors.add(err);
        } else if (fullname.length() < 6 || fullname.length() > 30) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Họ tên từ 6 đến 30 ký tự");
            errors.add(err);
        }

        if (email == null || email.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Email không được rỗng");
            errors.add(err);
        } else if (!email.contains("@")) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Định dạng Email không hợp lệ");
            errors.add(err);
        }

        if (password == null || password.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Mật khẩu không được rỗng");
            errors.add(err);
        } else if (password.length() < 6) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Mật khẩu phải lớn hơn 6 kí tự");
            errors.add(err);
        }

        if (repassword == null || repassword.trim().isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Mật khẩu nhập lại không được rỗng");
            errors.add(err);
        }

        if (!errors.isEmpty()) {
            respData.put("errors", errors);
            return ResponseEntity.ok(respData);
        }

        if (!password.equals(repassword)) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Mật khẩu không hợp lệ");
            errors.add(Arrays.asList(err));
            respData.put("errors", Arrays.asList(err));
            return ResponseEntity.ok(respData);
        }

        String sEmail = email.trim().toLowerCase();
        List<User> list = userRepository.findByEmailAndIsDeleted(sEmail, false);
        if (!list.isEmpty()) {
            Map<String, String> err = new HashMap<>();
            err.put("msg", "Email đã tồn tại");
            respData.put("errors", Arrays.asList(err));
            return ResponseEntity.ok(respData);
        }

        // Hash password (generate standard salt)
        String hashSalt = BCrypt.gensalt(12); // Node uses 16 but standard BCrypt maxes at 31, 12 is fast and secure
        String hashPassword = BCrypt.hashpw(password, hashSalt);

        User newUser = new User();
        newUser.setFullname(fullname);
        newUser.setEmail(sEmail);
        newUser.setPassword(hashPassword);
        newUser.setRoles(Collections.singletonList(UserRole.CUSTOMER.getValue()));

        userRepository.save(newUser);

        respData.put("isSucceed", true);
        respData.put("message", "Thành công");
        return ResponseEntity.ok(respData);
    }

    @GetMapping("/profile.html")
    public String profile(HttpServletRequest request, Model model) {
        User currentUser = (User) request.getAttribute("currentUser");
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        model.addAttribute("orders", orders);
        return "site/profile";
    }

    @PostMapping("/profile.html")
    public String updateProfile(@RequestParam("fullname") String fullname,
                                @RequestParam("phone") String phone,
                                @RequestParam("address") String address,
                                @RequestParam(value = "photo", required = false) MultipartFile photo,
                                HttpServletRequest request,
                                HttpSession session) {
        User currentUser = (User) request.getAttribute("currentUser");
        
        currentUser.setFullname(fullname);
        currentUser.setPhone(phone);
        currentUser.setAddress(address);

        if (photo != null && !photo.isEmpty()) {
            String savedPhoto = fileStorageService.storeFile(photo, "avatar");
            if (savedPhoto != null) {
                currentUser.setPhoto(savedPhoto);
            }
        }

        userRepository.save(currentUser);

        session.setAttribute("response_message", "Cập nhật thông tin tài khoản thành công!");
        return "redirect:/profile.html";
    }
}
