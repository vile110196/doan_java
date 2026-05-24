package com.shopping.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Document(collection = "review")
public class Review implements SequencedModel {
    public static final String SEQUENCE_NAME = "review_sequence";

    @Id
    private String _id;

    @Indexed(unique = true)
    private long id;

    private long productId;
    private long userId;
    private String fullname;
    private String photo;
    private int rating;
    private String comment;
    private List<String> images = new ArrayList<>();
    private Date createdAt = new Date();

    @Override
    public String getSequenceName() {
        return SEQUENCE_NAME;
    }
}
