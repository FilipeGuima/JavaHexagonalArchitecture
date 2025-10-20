package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;

import java.math.BigDecimal;

@Embeddable
public class DishJpaEntity {
    @Embedded
    private DishId dishId;

    private String dishName;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Enumerated(EnumType.STRING)
    private FoodTag foodTag;

    private String description;
    private BigDecimal price;
    private String picture;

    @Enumerated(EnumType.STRING)
    private DishStatus status;

    public DishJpaEntity() {
    }

    public DishJpaEntity(String description, DishId dishId, String dishName, FoodTag foodTag, String picture, BigDecimal price, DishStatus status, Type type) {
        this.description = description;
        this.dishId = dishId;
        this.dishName = dishName;
        this.foodTag = foodTag;
        this.picture = picture;
        this.price = price;
        this.status = status;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DishId getDishId() {
        return dishId;
    }

    public void setDishId(DishId dishId) {
        this.dishId = dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    public FoodTag getFoodTag() {
        return foodTag;
    }

    public void setFoodTag(FoodTag foodTag) {
        this.foodTag = foodTag;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public DishStatus getStatus() {
        return status;
    }

    public void setStatus(DishStatus status) {
        this.status = status;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }
}
