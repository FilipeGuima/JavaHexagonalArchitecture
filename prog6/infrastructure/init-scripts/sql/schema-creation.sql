CREATE SCHEMA IF NOT EXISTS restaurant;

CREATE TABLE restaurant.owners (
                                   id UUID PRIMARY KEY,
                                   phone_number INT NOT NULL,
                                   email VARCHAR(255) NOT NULL,
                                   restaurant_id UUID UNIQUE
);

CREATE TABLE restaurant.restaurants (
                                        id UUID PRIMARY KEY,
                                        name VARCHAR(255) NOT NULL,
                                        address VARCHAR(255) NOT NULL,
                                        url VARCHAR(255),
                                        cuisine VARCHAR(255) NOT NULL,
                                        default_preparation_time VARCHAR(255) NOT NULL
);

ALTER TABLE restaurant.owners
    ADD CONSTRAINT fk_restaurant
        FOREIGN KEY (restaurant_id)
            REFERENCES restaurant.restaurants(id);

CREATE TABLE restaurant.restaurant_opening_hours (
                                                     restaurant_jpa_entity_id UUID NOT NULL,
                                                     opening_hours_key VARCHAR(255) NOT NULL,
                                                     opening_hours VARCHAR(255) NOT NULL,
                                                     CONSTRAINT fk_restaurant_hours
                                                         FOREIGN KEY(restaurant_jpa_entity_id)
                                                             REFERENCES restaurant.restaurants(id)
);