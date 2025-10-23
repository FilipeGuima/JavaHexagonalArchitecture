package kdg.be.prog6.common;

public record Address(
        String street,
        String houseNumber,
        String postalCode,
        String city,
        String country
) {

    }