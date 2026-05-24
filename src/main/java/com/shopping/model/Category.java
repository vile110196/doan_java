package com.shopping.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(collection = "category")
public class Category implements SequencedModel {
    public static final String SEQUENCE_NAME = "category_sequence";

    @Id
    private String _id;

    @Indexed(unique = true)
    private long id;

    private String name;
    private String urlRewriteName;
    private boolean isDeleted = false;

    // Helper property to store count of products (transient, not saved in MongoDB)
    private transient int counter;

    @Override
    public String getSequenceName() {
        return SEQUENCE_NAME;
    }
}
