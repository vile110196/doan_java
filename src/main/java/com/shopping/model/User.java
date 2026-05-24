package com.shopping.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Document(collection = "user")
public class User implements SequencedModel {
    public static final String SEQUENCE_NAME = "user_sequence";

    @Id
    private String _id;

    @Indexed(unique = true)
    private long id;

    private String fullname;
    
    @Indexed(unique = true)
    private String email;
    
    private String password;
    private String photo;
    private String phone;
    private String address;
    private List<String> roles = new ArrayList<>();
    private boolean isDeleted = false;

    @Override
    public String getSequenceName() {
        return SEQUENCE_NAME;
    }
}
