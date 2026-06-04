package admin;

import java.util.Arrays;
import restaurant.Restaurant;

public class RestAdmin extends Admin {
	private Restaurant[] managedRestaurants;
	private int restaurantCount;

	public RestAdmin(String firstName, String username, String password) {
		super(firstName, username, password);
		this.managedRestaurants = new Restaurant[0];
		this.restaurantCount = 0;
	}

	public Restaurant[] getManagedRestaurants() {
		return managedRestaurants;
	}

	public int getRestaurantCount() {
		return restaurantCount;
	}

	public boolean addManagedRestaurant(Restaurant restaurant) {
		if (restaurant == null) {
			System.out.println("Restaurant cannot be null.");
			return false;
		}
		for (int i = 0; i < managedRestaurants.length; i++) {
			if (managedRestaurants[i] != null && managedRestaurants[i].getCode().equals(restaurant.getCode())) {
				System.out.println("Restaurant with code " + restaurant.getCode() + " is already managed by this admin.");
				return false;
			}
		}
		managedRestaurants = Arrays.copyOf(managedRestaurants, managedRestaurants.length + 1);
		managedRestaurants[managedRestaurants.length - 1] = restaurant;
		restaurantCount++;
		return true;
	}

	public boolean isResponsibleForRestaurant(String restaurantCode) {
		if (restaurantCode == null)
			return false;
		for (int i = 0; i < managedRestaurants.length; i++) {
			if (managedRestaurants[i] != null && restaurantCode.equals(managedRestaurants[i].getCode())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return "RestAdmin [managedRestaurants=" + restaurantCount + ", " + super.toString() + "]";
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		RestAdmin other = (RestAdmin) obj;
		return this.getUsername().equals(other.getUsername());
	}
}
