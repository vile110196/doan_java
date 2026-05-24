package com.shopping.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Document(collection = "order")
public class Order implements SequencedModel {
    public static final String SEQUENCE_NAME = "order_sequence";

    @Id
    private String _id;

    @Indexed(unique = true)
    private long id;

    private String name;
    private String email;
    private String phone;
    private String msg;
    private List<OrderDetail> details;
    private double total;
    private int status;
    private String payment;
    private String ship;
    private boolean isDeleted = false;
    private long userId;
    private Date createdAt;

    @Override
    public String getSequenceName() {
        return SEQUENCE_NAME;
    }

    @Getter
    @Setter
    public static class OrderDetail {
        private Product item;
        private int quantity;
        private double price;
    }
}
