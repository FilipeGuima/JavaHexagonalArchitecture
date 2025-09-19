package kdg.be.prog6.restaurant.domain;

import java.math.BigDecimal;

public class Dish {
    private String dishName;
    private Type type;
    private FoodTag foodTag;
    private String description;
    private BigDecimal price;
    private String picture;

    public Dish(String description, String dishName, FoodTag foodTag, String picture, BigDecimal price, Type type) {
        this.description = description;
        this.dishName = dishName;
        this.foodTag = foodTag;
        this.picture = picture;
        this.price = price;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public String getDishName() {
        return dishName;
    }

    public FoodTag getFoodTag() {
        return foodTag;
    }

    public String getPicture() {
        return picture;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Type getType() {
        return type;
    }



    @Override
    public String toString() {
        return "Dish{" +
                "description='" + getDescription() + '\'' +
                ", dishName='" + getDishName() + '\'' +
                ", type=" + getType() +
                ", foodTag=" + getFoodTag() +
                ", price=" + getPrice() +
                ", picture='" + getPicture() + '\'' +
                '}';
    }
}
