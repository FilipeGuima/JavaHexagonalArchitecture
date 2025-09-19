package kdg.be.prog6.restaurant.domain;

public class Owner {
    private int phoneNumber;
    private String emai;
    private Restaurant restaurant;

    public Owner(String emai, int phoneNumber, Restaurant restaurant) {
        this.emai = emai;
        this.phoneNumber = phoneNumber;
        this.restaurant = restaurant;
    }

    public String getEmai() {
        return emai;
    }

    public int getPhoneNumber() {
        return phoneNumber;
    }

    public void openRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
//TODO create even for opening restaurant
        //        this.domainEvents.add(new (
    }

    @Override
    public String toString() {
        return "Owner{" +
                "emai='" + getEmai() + '\'' +
                ", phoneNumber=" + getPhoneNumber() +
                '}';
    }
}