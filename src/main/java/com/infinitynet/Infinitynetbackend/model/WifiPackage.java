package com.infinitynet.Infinitynetbackend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data                 // Generates getters, setters, toString(), equals(), hashCode()
@NoArgsConstructor    // Generates empty constructor
@AllArgsConstructor   // Generates constructor with all fields
@Builder              // Generates builder pattern
@Document(collection = "package")
public class WifiPackage {
    @Id
    private String id;
    private String title;
    private String price;
    private List<String> description;

    // Add this constructor explicitly
    public WifiPackage(String title, String price, List<String> description) {
        this.title = title;
        this.price = price;
        this.description = description;
    }

}
