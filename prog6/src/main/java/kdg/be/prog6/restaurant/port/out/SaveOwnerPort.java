package kdg.be.prog6.restaurant.port.out;

import kdg.be.prog6.restaurant.domain.Owner;

public interface SaveOwnerPort {
    Owner save(Owner owner);
}