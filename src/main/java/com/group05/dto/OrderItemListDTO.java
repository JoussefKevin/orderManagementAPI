package com.group05.dto;

import lombok.Data;

@Data
public class OrderItemListDTO {
    private Long   productId;
    private String productName;
    private Long   quantity;
    private Double price;
}