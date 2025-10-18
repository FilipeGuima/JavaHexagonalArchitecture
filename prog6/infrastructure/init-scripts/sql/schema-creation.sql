\c postgres user;
CREATE SCHEMA IF NOT EXISTS restaurant;

CREATE TABLE IF NOT EXISTS restaurant.restaurant (
                                                     id UUID PRIMARY KEY,
                                                     name VARCHAR(255) NOT NULL,
                                                     address VARCHAR(255),
                                                     url VARCHAR(255),
                                                     cuisine VARCHAR(255),
                                                     default_preparation_time INTERVAL
);

CREATE TABLE IF NOT EXISTS restaurant.restaurant_opening_hours (
                                                                   restaurant_id UUID NOT NULL,
                                                                   opening_hours_key VARCHAR(255) NOT NULL,
                                                                   open TIME,
                                                                   close TIME,
                                                                   PRIMARY KEY (restaurant_id, opening_hours_key),
                                                                   FOREIGN KEY (restaurant_id) REFERENCES restaurant.restaurant(id)
);