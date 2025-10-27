package kdg.be.prog6.common.events.payload;

import kdg.be.prog6.common.Address;
import kdg.be.prog6.common.Coordinates;

public record AddressPayload(
        String street,
        String number,
        String postalCode,
        String city
) {
    public static AddressPayload fromDomain(Address a) {
        if (a == null) return null;
        return new AddressPayload(
                a.street(),
                a.houseNumber(),
                a.postalCode(),
                a.city()
        );
    }
}
