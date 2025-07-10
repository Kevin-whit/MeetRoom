package com.bcs.meetroom.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "images")
@Data
public class Views {
    @Id
    private String imageId;
    private String pathname;
}
