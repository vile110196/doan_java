package com.shopping.service;

import com.shopping.model.Product;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class ShoppingCart implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, CartItem> items = new HashMap<>();

    @Getter
    @Setter
    public static class CartItem implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Product item;
        private int quantity;
        private double price;
    }

    public void addItem(long id, Product product) {
        String key = String.valueOf(id);
        CartItem cartItem = items.get(key);
        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setItem(product);
            cartItem.setQuantity(0);
            cartItem.setPrice(0.0);
        }
        cartItem.setQuantity(cartItem.getQuantity() + 1);
        
        double unitPrice = product.getSale() > 0 ? product.getSalePrice() : product.getPrice();
        cartItem.setPrice(cartItem.getQuantity() * unitPrice);
        
        items.put(key, cartItem);
    }

    public void updateQuantity(long id, int quantity) {
        String key = String.valueOf(id);
        CartItem cartItem = items.get(key);
        if (cartItem != null) {
            cartItem.setQuantity(quantity);
            Product product = cartItem.getItem();
            double unitPrice = product.getSale() > 0 ? product.getSalePrice() : product.getPrice();
            cartItem.setPrice(quantity * unitPrice);
        }
    }

    public void delete(long id) {
        items.remove(String.valueOf(id));
    }

    public List<CartItem> getItemList() {
        return new ArrayList<>(items.values());
    }
}
