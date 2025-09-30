package kdg.be.prog6.restaurant.adapter.in;

import kdg.be.prog6.restaurant.domain.Cuisine;
import kdg.be.prog6.restaurant.domain.Restaurant;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantCommand;
import kdg.be.prog6.restaurant.port.in.OpenRestaurantUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
public class RestaurantController {

    private final OpenRestaurantUseCase openRestaurantUseCase;

    public RestaurantController(OpenRestaurantUseCase openRestaurantUseCase) {
        this.openRestaurantUseCase = openRestaurantUseCase;
    }

    @PostMapping("restauranst")
public ResponseEntity<Restaurant> openRestaurant(@RequestBody OpenRestaurantCommand openRestaurantCommand) {
//        TODO: reqquest
OpenRestaurantCommand command= new OpenRestaurantCommand(request.owner(),request.name());
this.openRestaurantUseCase.openRestaurant(command);

        return ResponseEntity.ok().build();
    }


}