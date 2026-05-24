package com.shopping.controller;

import com.shopping.constants.OrderStatus;
import com.shopping.model.*;
import com.shopping.repository.*;
import com.shopping.service.FileStorageService;
import com.shopping.service.ShoppingCart;
import com.shopping.util.CharsetUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Limit;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Controller
public class HomeController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private FileStorageService fileStorageService;

    private ShoppingCart getOrCreateCart(HttpSession session) {
        ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");
        if (cart == null) {
            cart = new ShoppingCart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    private List<Product> attachRatingsToProducts(List<Product> products) {
        if (products == null || products.isEmpty()) return products;
        for (Product pro : products) {
            List<Review> reviews = reviewRepository.findByProductId(pro.getId());
            double avg = 0.0;
            if (!reviews.isEmpty()) {
                double sum = reviews.stream().mapToDouble(Review::getRating).sum();
                avg = sum / reviews.size();
                // Format to 1 decimal place
                avg = Math.round(avg * 10.0) / 10.0;
            }
            pro.setAvgRating(avg);
            pro.setReviewCount(reviews.size());
        }
        return products;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Category> categories = categoryRepository.findByIsDeleted(false);
        List<Product> rawProducts = productRepository.findByIsDeleted(false);
        List<Product> products = attachRatingsToProducts(rawProducts);

        if (categories != null && products != null) {
            for (Category cat : categories) {
                int count = 0;
                for (Product prod : products) {
                    if (prod.getCategoryId() == cat.getId()) {
                        count++;
                    }
                }
                cat.setCounter(count);
            }
        }

        model.addAttribute("categories", categories);
        model.addAttribute("products", products);
        return "site/index";
    }

    @GetMapping("/huong-dan.html")
    public String huongDan() {
        return "site/huongdan";
    }

    @GetMapping("/Payment.html")
    public String payment() {
        return "site/Payment";
    }

    @GetMapping("/security.html")
    public String security() {
        return "site/security";
    }

    @GetMapping("/dangki.html")
    public String dangkiHtml() {
        return "redirect:/dang-ky.html";
    }

    @GetMapping("/danh-muc/{name}.{id}.html")
    public String categoryProducts(@PathVariable("name") String name, @PathVariable("id") long id, Model model) {
        List<Category> categories = categoryRepository.findByIsDeleted(false);
        List<Product> rawProducts = productRepository.findByCategoryIdAndIsDeleted(id, false);
        List<Product> products = attachRatingsToProducts(rawProducts);

        model.addAttribute("categories", categories);
        model.addAttribute("products", products);
        model.addAttribute("categoryId", id);
        return "site/category";
    }

    @GetMapping("/san-pham/{name}.{productId}.{categoryId}.html")
    public String productDetails(@PathVariable("name") String name,
                                 @PathVariable("productId") long productId,
                                 @PathVariable("categoryId") long categoryId,
                                 Model model,
                                 HttpServletRequest request) {
        Optional<Product> optProduct = productRepository.findByIdAndIsDeleted(productId, false);
        if (optProduct.isEmpty()) {
            return "redirect:/";
        }

        Product product = optProduct.get();
        List<Product> relatedRaw = productRepository.findByCategoryIdAndIsDeletedAndIdNot(categoryId, false, productId, Limit.of(10));
        List<Product> relatedProducts = attachRatingsToProducts(relatedRaw);

        Optional<Category> optCategory = categoryRepository.findByIdAndIsDeleted(categoryId, false);
        Category category = optCategory.orElse(null);

        // Fetch reviews
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        double avgRating = 0.0;
        if (!reviews.isEmpty()) {
            double totalRating = reviews.stream().mapToDouble(Review::getRating).sum();
            avgRating = Math.round((totalRating / reviews.size()) * 10.0) / 10.0;
        }

        // Verify if user purchased this product
        boolean hasPurchased = false;
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser != null) {
            long count = orderRepository.countPurchasedProduct(currentUser.getId(), false, productId);
            if (count > 0) {
                hasPurchased = true;
            }
        }

        model.addAttribute("data", product);
        model.addAttribute("products", relatedProducts);
        model.addAttribute("category", category);
        model.addAttribute("reviews", reviews);
        model.addAttribute("avgRating", avgRating);
        model.addAttribute("hasPurchased", hasPurchased);

        return "site/product";
    }

    @PostMapping("/san-pham/{productId}/review")
    public String postReview(@PathVariable("productId") long productId,
                             @RequestParam("rating") int rating,
                             @RequestParam("comment") String comment,
                             @RequestParam(value = "images", required = false) MultipartFile[] images,
                             HttpServletRequest request,
                             HttpSession session) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser == null) {
            session.setAttribute("error_msg", "Bạn cần đăng nhập để đánh giá!");
            return "redirect:/dang-nhap.html";
        }

        // Verify purchase
        long count = orderRepository.countPurchasedProduct(currentUser.getId(), false, productId);
        if (count == 0) {
            session.setAttribute("error_msg", "Bạn chỉ có thể đánh giá những sản phẩm đã đặt mua!");
            return "redirect:/san-pham/detail." + productId + ".html"; // redirect back to detail or fallback path
        }

        List<String> imageNames = new ArrayList<>();
        if (images != null) {
            for (MultipartFile img : images) {
                if (img != null && !img.isEmpty()) {
                    String savedName = fileStorageService.storeFile(img, "review");
                    if (savedName != null) {
                        imageNames.add(savedName);
                    }
                }
            }
        }

        Review review = new Review();
        review.setProductId(productId);
        review.setUserId(currentUser.getId());
        review.setFullname(currentUser.getFullname());
        review.setPhoto(currentUser.getPhoto() != null ? currentUser.getPhoto() : "");
        review.setRating(rating);
        review.setComment(comment != null ? comment : "");
        review.setImages(imageNames);
        review.setCreatedAt(new Date());

        reviewRepository.save(review);

        session.setAttribute("response_message", "Cập nhật đánh giá sản phẩm thành công!");
        
        // Dynamic redirect back using Referer header
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }

    @GetMapping("/gio-hang.html")
    public String cart(HttpSession session, Model model) {
        ShoppingCart cart = getOrCreateCart(session);
        List<Product> activeProducts = productRepository.findByIsDeleted(false);

        double total = cart.getItemList().stream().mapToDouble(ShoppingCart.CartItem::getPrice).sum();

        model.addAttribute("data", cart.getItemList());
        model.addAttribute("products", activeProducts);
        model.addAttribute("total", total);
        return "site/cart";
    }

    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable("id") long id, HttpSession session) {
        Optional<Product> optProduct = productRepository.findByIdAndIsDeleted(id, false);
        if (optProduct.isPresent()) {
            ShoppingCart cart = getOrCreateCart(session);
            cart.addItem(id, optProduct.get());
            session.setAttribute("cart", cart);
        }
        return "redirect:/gio-hang.html";
    }

    @PostMapping("/cart/delete")
    @ResponseBody
    public ResponseEntity<?> deleteFromCart(@RequestBody Map<String, Long> payload, HttpSession session) {
        long id = payload.get("id");
        ShoppingCart cart = getOrCreateCart(session);
        cart.delete(id);
        session.setAttribute("cart", cart);
        
        Map<String, Object> resp = new HashMap<>();
        resp.put("isSucceed", true);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/cart/update")
    @ResponseBody
    public ResponseEntity<?> updateCart(@RequestBody Map<String, Object> payload, HttpSession session) {
        long id = Long.parseLong(payload.get("id").toString());
        int quantity = Integer.parseInt(payload.get("quantity").toString());
        
        ShoppingCart cart = getOrCreateCart(session);
        cart.updateQuantity(id, quantity);
        session.setAttribute("cart", cart);

        Map<String, Object> resp = new HashMap<>();
        resp.put("isSucceed", true);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/dat-hang.html")
    public String checkout(HttpSession session, Model model) {
        ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return "redirect:/";
        }
        model.addAttribute("errors", null);
        return "site/checkout";
    }

    @PostMapping("/dat-hang.html")
    public String postCheckout(@RequestParam("name") String name,
                               @RequestParam("email") String email,
                               @RequestParam("phone") String phone,
                               @RequestParam(value = "message", required = false) String message,
                               @RequestParam("payment") String payment,
                               @RequestParam("ship") String ship,
                               HttpSession session,
                               HttpServletRequest request) {
        ShoppingCart cart = (ShoppingCart) session.getAttribute("cart");
        if (cart == null || cart.getItems().isEmpty()) {
            return "redirect:/";
        }

        User currentUser = (User) request.getAttribute("currentUser");

        Order order = new Order();
        order.setName(name);
        order.setEmail(email);
        order.setPhone(phone);
        order.setMsg(message != null ? message : "");
        order.setPayment(payment);
        order.setShip(ship);
        order.setUserId(currentUser != null ? currentUser.getId() : 0);
        order.setCreatedAt(new Date());

        List<Order.OrderDetail> orderDetails = new ArrayList<>();
        double total = 0.0;

        for (ShoppingCart.CartItem cartItem : cart.getItemList()) {
            Order.OrderDetail detail = new Order.OrderDetail();
            detail.setItem(cartItem.getItem());
            detail.setQuantity(cartItem.getQuantity());
            detail.setPrice(cartItem.getPrice());
            
            orderDetails.add(detail);
            total += cartItem.getPrice();
        }

        order.setDetails(orderDetails);
        order.setTotal(total);
        
        int status = "ATM".equalsIgnoreCase(payment) ? OrderStatus.PAID : OrderStatus.SUBMIT;
        order.setStatus(status);

        orderRepository.save(order);

        // Clear cart
        session.removeAttribute("cart");
        session.setAttribute("response_message", "Đặt hàng thành công!");

        return "redirect:/";
    }

    @PostMapping("/menu")
    @ResponseBody
    public List<Category> getMenu() {
        return categoryRepository.findByIsDeleted(false);
    }

    @GetMapping("/tim-kiem.html")
    public String search(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Product> rawProducts;
        if (keyword != null && !keyword.trim().isEmpty()) {
            rawProducts = productRepository.findByNameRegexAndIsDeleted(keyword.trim(), false);
        } else {
            rawProducts = productRepository.findByIsDeleted(false);
        }

        List<Product> products = attachRatingsToProducts(rawProducts);
        List<Category> categories = categoryRepository.findByIsDeleted(false);

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);

        return "site/tim-kiem";
    }

    @PostMapping("/updateCart")
    @ResponseBody
    public ResponseEntity<?> updateCartLegacy(@RequestParam("id") long id, @RequestParam("soluong") int quantity, HttpSession session) {
        ShoppingCart cart = getOrCreateCart(session);
        cart.updateQuantity(id, quantity);
        session.setAttribute("cart", cart);

        Map<String, Object> resp = new HashMap<>();
        resp.put("st", 1);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/delCart")
    @ResponseBody
    public ResponseEntity<?> deleteFromCartLegacy(@RequestParam("id") long id, HttpSession session) {
        ShoppingCart cart = getOrCreateCart(session);
        cart.delete(id);
        session.setAttribute("cart", cart);

        Map<String, Object> resp = new HashMap<>();
        resp.put("st", 1);
        return ResponseEntity.ok(resp);
    }
}
