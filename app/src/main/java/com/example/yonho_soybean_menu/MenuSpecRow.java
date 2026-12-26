package com.example.yonho_soybean_menu;

import java.io.Serializable;

public class MenuSpecRow implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private final int type;
    private final String category;
    private final String name;
    private final int price;
    private final int imageResId;
    private int quantity;

    private MenuSpecRow(int type, String category, String name, int price, int imageResId, int quantity) {
        this.type = type;
        this.category = category;
        this.name = name;
        this.price = price;
        this.imageResId = imageResId;
        this.quantity = quantity;
    }

    public static MenuSpecRow header(String category) {
        return new MenuSpecRow(TYPE_HEADER, category, "", 0, 0, 0);
    }

    public static MenuSpecRow dish(String category, String name, int price, int imageResId) {
        return new MenuSpecRow(TYPE_ITEM, category, name, price, imageResId, 0);
    }

    public int getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getImageResId() {
        return imageResId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }
}