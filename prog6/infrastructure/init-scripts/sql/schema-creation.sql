\c postgres user;
CREATE SCHEMA IF NOT EXISTS restaurant;

CREATE TABLE IF NOT EXISTS restaurant.restaurant (
                                                     id UUID PRIMARY KEY,
                                                     name VARCHAR(255) NOT NULL,
                                                     address VARCHAR(255),
                                                     url VARCHAR(255),
                                                     cuisine VARCHAR(255),
                                                     default_preparation_time BIGINT,
                                                     open BOOLEAN DEFAULT true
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
                                                          uuid UUID,
                                                          dish_name VARCHAR(255),
                                                          type VARCHAR(255),
                                                          food_tag VARCHAR(255),
                                                          description VARCHAR(255),
                                                          price DECIMAL(19, 2),
                                                          picture VARCHAR(255),
                                                          status VARCHAR(255),
                                                          FOREIGN KEY (restaurant_id) REFERENCES restaurant.restaurant(id)
);

CREATE TABLE IF NOT EXISTS  restaurant.scheduled_change_batch (
                                                   id UUID PRIMARY KEY,
                                                   restaurant_id UUID NOT NULL,
                                                   scheduled_at TIMESTAMPTZ NOT NULL,
                                                   status VARCHAR(255) NOT NULL,
                                                   applied_at TIMESTAMP,
                                                   error_message VARCHAR(2000)
);

CREATE TABLE IF NOT EXISTS restaurant.scheduled_change_item (
                                                  id UUID PRIMARY KEY,
                                                  batch_id UUID NOT NULL,
                                                  dish_id UUID NOT NULL,
                                                  action VARCHAR(255) NOT NULL,
                                                  CONSTRAINT fk_batch
                                                      FOREIGN KEY(batch_id)
                                                          REFERENCES restaurant.scheduled_change_batch(id)
);

CREATE SCHEMA IF NOT EXISTS ordering;

CREATE TABLE IF NOT EXISTS ordering.orders (
    id UUID PRIMARY KEY,
    restaurant_id UUID NOT NULL,
    pickup_street VARCHAR(255),
    pickup_house_number VARCHAR(50),
    pickup_postal_code VARCHAR(20),
    pickup_city VARCHAR(255),
    pickup_country VARCHAR(100),
    pickup_lat DOUBLE PRECISION NOT NULL,
    pickup_lng DOUBLE PRECISION NOT NULL,
    dropoff_street VARCHAR(255),
    dropoff_house_number VARCHAR(50),
    dropoff_postal_code VARCHAR(20),
    dropoff_city VARCHAR(255),
    dropoff_country VARCHAR(100),
    dropoff_lat DOUBLE PRECISION NOT NULL,
    dropoff_lng DOUBLE PRECISION NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_orders_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurant.restaurant(id)
);


ALTER TABLE IF EXISTS ordering.orders
    ADD COLUMN IF NOT EXISTS courier_lat DOUBLE PRECISION,
    ADD COLUMN IF NOT EXISTS courier_lng DOUBLE PRECISION;

CREATE TABLE IF NOT EXISTS ordering.dish_availability_projection (
    restaurant_id UUID NOT NULL,
    dish_id UUID NOT NULL,
    available BOOLEAN NOT NULL,
    PRIMARY KEY (restaurant_id, dish_id)
);