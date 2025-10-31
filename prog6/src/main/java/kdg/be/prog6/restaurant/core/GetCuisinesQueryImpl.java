package kdg.be.prog6.restaurant.core;

import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.port.in.GetCuisinesQuery;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class GetCuisinesQueryImpl implements GetCuisinesQuery {
    @Override
    public List<String> getAll() {
        return Arrays.stream(Cuisine.values()).map(Enum::name).toList();
    }
}

