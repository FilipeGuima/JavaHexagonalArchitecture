package kdg.be.prog6.restaurant.adapter.out;

import jakarta.persistence.*;
import kdg.be.prog6.restaurant.domain.DishId;
import kdg.be.prog6.restaurant.domain.DishStatus;
import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.domain.Type;

import java.math.BigDecimal;
import java.util.List;

@Embeddable
public class DishJpaEntity {
    @Embedded
    @AttributeOverride(name = "uuid", column = @Column(name = "dish_id"))
    private DishId dishId;

    private String dishName;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Convert(converter = FoodTagListConverter.class)
    @Column(name = "food_tag")
    private List<FoodTag> foodTags;

    private String description;
    private BigDecimal price;
    private String picture;

    @Enumerated(EnumType.STRING)
    private DishStatus status;

    public DishJpaEntity() {
    }

    public DishJpaEntity(String description, DishId dishId, String dishName, List<FoodTag> foodTags, String picture, BigDecimal price, DishStatus status, Type type) {
        this.description = description;
        this.dishId = dishId;
        this.dishName = dishName;
        this.foodTags = foodTags;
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

    public List<FoodTag> getFoodTags() {
        return foodTags;
    }

    public void setFoodTags(List<FoodTag> foodTags) {
        this.foodTags = foodTags;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DishJpaEntity that = (DishJpaEntity) o;
        return java.util.Objects.equals(dishId, that.dishId);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(dishId);
    }

}
