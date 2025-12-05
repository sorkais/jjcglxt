package com.jjcglxt.model;

import java.time.LocalDateTime;

public class SaleRecord {
    private Integer id;
    private Integer furnitureId;
    private String furnitureName;
    private Integer userId;
    private String username;
    private int quantity;
    private LocalDateTime createdAt;

    public SaleRecord(Integer id, Integer furnitureId, String furnitureName, Integer userId, String username, int quantity, LocalDateTime createdAt) {
        this.id = id;
        this.furnitureId = furnitureId;
        this.furnitureName = furnitureName;
        this.userId = userId;
        this.username = username;
        this.quantity = quantity;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public Integer getFurnitureId() { return furnitureId; }
    public String getFurnitureName() { return furnitureName; }
    public Integer getUserId() { return userId; }
    public String getUsername() { return username; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

