DROP SCHEMA IF EXISTS platform CASCADE;
DROP SCHEMA IF EXISTS ordering CASCADE;
DROP SCHEMA IF EXISTS restaurant CASCADE;


CREATE SCHEMA IF NOT EXISTS restaurant;
CREATE SCHEMA IF NOT EXISTS ordering;
CREATE SCHEMA IF NOT EXISTS platform;

CREATE TABLE IF NOT EXISTS restaurant.restaurant (
                                                     id UUID PRIMARY KEY,
                                                     owner_id UUID,
                                                     name VARCHAR(255),
                                                     street VARCHAR(255),
                                                     house_number VARCHAR(50),
                                                     postal_code VARCHAR(50),
                                                     city VARCHAR(100),
                                                     country VARCHAR(100),
                                                     latitude DOUBLE PRECISION, -- added
                                                     longitude DOUBLE PRECISION, -- added
                                                     url VARCHAR(255),
                                                     contact_email VARCHAR(255),
                                                     cuisine VARCHAR(50),
                                                     default_preparation_time BIGINT, -- Converted from Duration to minutes
                                                     open BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS restaurant.restaurant_menu (
                                                          restaurant_id UUID NOT NULL REFERENCES restaurant.restaurant(id) ON DELETE CASCADE,
                                                          dish_id UUID NOT NULL,
                                                          dish_name VARCHAR(255),
                                                          type VARCHAR(50),
                                                          food_tag VARCHAR(1000), -- Converted from List<FoodTag>
                                                          description VARCHAR(2000),
                                                          price NUMERIC(19, 2),
                                                          picture VARCHAR(1000),
                                                          status VARCHAR(50),
                                                          PRIMARY KEY (restaurant_id, dish_id)
);

CREATE TABLE IF NOT EXISTS restaurant.restaurant_opening_hours (
                                                                   restaurant_id UUID NOT NULL REFERENCES restaurant.restaurant(id) ON DELETE CASCADE,
                                                                   day VARCHAR(20) NOT NULL,
                                                                   open_time TIME,
                                                                   close_time TIME,
                                                                   PRIMARY KEY (restaurant_id, day)
);

CREATE TABLE IF NOT EXISTS restaurant.scheduled_change_batch (
                                                                 id UUID PRIMARY KEY,
                                                                 restaurant_id UUID NOT NULL,
                                                                 scheduled_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                                                 status VARCHAR(50) NOT NULL,
                                                                 error_message VARCHAR(2000),
                                                                 applied_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS restaurant.scheduled_change_item (
                                                                id UUID PRIMARY KEY,
                                                                batch_id UUID NOT NULL REFERENCES restaurant.scheduled_change_batch(id) ON DELETE CASCADE,
                                                                dish_id UUID NOT NULL,
                                                                action VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS restaurant.restaurant_price_history (
                                                                   id UUID PRIMARY KEY,
                                                                   restaurant_id UUID NOT NULL,
                                                                   date DATE NOT NULL,
                                                                   average_price NUMERIC(19, 2)
);

CREATE TABLE IF NOT EXISTS restaurant.price_criteria_history (
                                                                 occurred_at TIMESTAMP WITH TIME ZONE PRIMARY KEY,
                                                                 effective_as_of TIMESTAMP WITH TIME ZONE,
                                                                 definitions_json JSONB
);

CREATE TABLE IF NOT EXISTS ordering.orders (
                                               id UUID PRIMARY KEY,
                                               restaurant_id UUID NOT NULL,
                                               customer_name VARCHAR(255) NOT NULL,
                                               customer_email VARCHAR(255) NOT NULL,
                                               pickup_street VARCHAR(255),
                                               pickup_house_number VARCHAR(50),
                                               pickup_postal_code VARCHAR(50),
                                               pickup_city VARCHAR(100),
                                               pickup_country VARCHAR(100),
                                               pickup_lat DOUBLE PRECISION NOT NULL,
                                               pickup_lng DOUBLE PRECISION NOT NULL,
                                               dropoff_street VARCHAR(255),
                                               dropoff_house_number VARCHAR(50),
                                               dropoff_postal_code VARCHAR(50),
                                               dropoff_city VARCHAR(100),
                                               dropoff_country VARCHAR(100),
                                               dropoff_lat DOUBLE PRECISION NOT NULL,
                                               dropoff_lng DOUBLE PRECISION NOT NULL,
                                               courier_lat DOUBLE PRECISION,
                                               courier_lng DOUBLE PRECISION,
                                               status VARCHAR(50),
                                               created_at TIMESTAMP WITH TIME ZONE,
                                               updated_at TIMESTAMP WITH TIME ZONE,
                                               rejection_reason VARCHAR(2000)
);

CREATE TABLE IF NOT EXISTS ordering.order_items (
                                                    order_id UUID NOT NULL REFERENCES ordering.orders(id) ON DELETE CASCADE,
                                                    dish_id UUID NOT NULL,
                                                    dish_name VARCHAR(255) NOT NULL,
                                                    quantity INT NOT NULL,
                                                    price_at_purchase NUMERIC(19, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS ordering.restaurant_info_projection (
                                                                   restaurant_id UUID PRIMARY KEY,
                                                                   owner_id UUID NOT NULL,
                                                                   default_prep_minutes INT NOT NULL,
                                                                   open BOOLEAN NOT NULL,
                                                                   address VARCHAR(1000)
);

CREATE TABLE IF NOT EXISTS ordering.dish_availability_projection (
                                                                     restaurant_id UUID NOT NULL,
                                                                     dish_id UUID NOT NULL,
                                                                     status VARCHAR(50) NOT NULL,
                                                                     PRIMARY KEY (restaurant_id, dish_id)
);

CREATE TABLE IF NOT EXISTS ordering.dish_info_projection (
                                                             restaurant_id UUID NOT NULL,
                                                             dish_id UUID NOT NULL,
                                                             dish_name VARCHAR(255) NOT NULL,
                                                             price NUMERIC(19, 2) NOT NULL,
                                                             PRIMARY KEY (restaurant_id, dish_id)
);


CREATE TABLE IF NOT EXISTS platform.platform_events (
                                                        occurred_at TIMESTAMP WITH TIME ZONE PRIMARY KEY,
                                                        effective_as_of TIMESTAMP WITH TIME ZONE,
                                                        definitions_json JSONB
);

CREATE TABLE IF NOT EXISTS platform.platform_snapshots (
                                                           occurred_at TIMESTAMP WITH TIME ZONE PRIMARY KEY,
                                                           effective_as_of TIMESTAMP WITH TIME ZONE,
                                                           definitions_json JSONB
);

CREATE TABLE ordering.restaurant_info_opening_hours (
                                                        restaurant_id UUID NOT NULL,
                                                        day VARCHAR(255),
                                                        open_time TIME,
                                                        close_time TIME,
                                                        CONSTRAINT fk_restaurant_info_projection
                                                            FOREIGN KEY (restaurant_id)
                                                                REFERENCES ordering.restaurant_info_projection(restaurant_id)
);