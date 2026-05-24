package com.shopping.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "product")
public class Product implements SequencedModel {
    public static final String SEQUENCE_NAME = "product_sequence";

    @Id
    private String _id;

    @Indexed(unique = true)
    private long id;

    private long categoryId;
    private String name;
    private String urlRewriteName;
    private String photo;
    private String description;
    private double price;
    private double sale = 0.0;
    private double sale1 = 0.0;
    private double salePrice;
    private boolean isDeleted = false;

    @Transient
    private double avgRating;
    
    @Transient
    private int reviewCount;

    @Override
    public String getSequenceName() {
        return SEQUENCE_NAME;
    }
}
