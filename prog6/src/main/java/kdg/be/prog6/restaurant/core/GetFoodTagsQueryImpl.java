package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.FoodTag;
import kdg.be.prog6.restaurant.port.in.GetFoodTagsQuery;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class GetFoodTagsQueryImpl implements GetFoodTagsQuery {
    @Override
    public List<String> getAll() {
        return Arrays.stream(FoodTag.values()).map(Enum::name).toList();
    }
}


