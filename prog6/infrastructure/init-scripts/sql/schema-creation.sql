\c postgres user;
CREATE SCHEMA IF NOT EXISTS restaurant;

CREATE TABLE IF NOT EXISTS restaurant.restaurant (
                                                     id UUID PRIMARY KEY,
                                                     name VARCHAR(255) NOT NULL,
                                                     address VARCHAR(255),
                                                     url VARCHAR(255),
                                                     cuisine VARCHAR(255),
                                                     default_preparation_time BIGINT
);

CREATE TABLE IF NOT EXISTS restaurant.restaurant_opening_hours (
                                                                   restaurant_id UUID NOT NULL,
                                                                   day VARCHAR(50) NOT NULL,
                                                                   open_time TIME,
                                                                   close_time TIME,
                                                                   PRIMARY KEY (restaurant_id, day),
                                                                   FOREIGN KEY (restaurant_id) REFERENCES restaurant.restaurant(id)
);

CREATE TABLE IF NOT EXISTS restaurant.restaurant_menu (
                                                          restaurant_id UUID NOT NULL,
                                                          dish_id UUID,
                                                          dish_name VARCHAR(255),
                                                          type VARCHAR(255),
                                                          food_tag VARCHAR(255),
                                                          description VARCHAR(255),
                                                          price DECIMAL(19, 2),
                                                          picture VARCHAR(255),
                                                          status VARCHAR(255),
                                                          FOREIGN KEY (restaurant_id) REFERENCES restaurant.restaurant(id)
);

ALTER TABLE restaurant.restaurant_menu
    ADD COLUMN dish_id UUID;

ALTER TABLE restaurant.restaurant_menu
    DROP COLUMN dish_id;