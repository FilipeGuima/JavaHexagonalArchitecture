package kdg.be.prog6.restaurant.domain;

import java.math.BigDecimal;
import java.util.List;


public class Dish {

    private DishId dishId;

    private String dishName;

    private Type type;

    private List<FoodTag> foodTags;

    private String description;
    private BigDecimal price;
    private String picture;

    private DishStatus status;

    protected Dish() {}

    public Dish(DishId dishId, String dishName, Type type, List<FoodTag> foodTags, String description, BigDecimal price, String picture, DishStatus status) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.type = type;
        this.foodTags = foodTags;
        this.description = description;
        this.price = price;
        this.picture = picture;
        this.status = status;
    }

    public static Dish createDraft(String dishName, Type type, List<FoodTag> foodTags, String description, BigDecimal price, String picture) {
        return new Dish(
                DishId.create(),
                dishName,
                type,
                foodTags,
                description,
                price,
                picture,
                DishStatus.DRAFT
        );
    }

    public DishId getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public Type getType() { return type; }
    public List<FoodTag> getFoodTags() { return foodTags; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getPicture() { return picture; }
    public DishStatus getStatus() { return status; }

    public void setStatus(DishStatus status) {
        this.status = status;
    }
}