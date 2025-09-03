package com.bcs.meetroom.models;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "images")
@Data
@Getter
@Setter
public class Views {
    @Id
    private String imageId;
    private String pathname;
}
