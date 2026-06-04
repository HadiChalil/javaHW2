package model;

import admin.Admin;
import admin.RestAdmin;
import java.util.Arrays;
import restaurant.Restaurant;
import utils.ConsoleUI;

public class DeliverySystem {
	private Customer[] customers;
	private Admin[] admins;
	private Restaurant[] restaurants;
	private Rider[] riders;
	private Order[] orders;

	private int customerCount;
	private int adminCount;
	private int restaurantCount;
	private int riderCount;
	private int orderCount;

	public DeliverySystem() {
		customers = new Customer[0];
		admins = new Admin[0];
		restaurants = new Restaurant[0];
		riders = new Rider[0];
		orders = new Order[0];
	}

	public Customer[] getCustomers() {
		return customers;
	}

	public Admin[] getAdmins() {
		return admins;
	}

	public Restaurant[] getRestaurants() {
		return restaurants;
	}

	public Rider[] getRiders() {
		return riders;
	}

	public Order[] getOrders() {
		return orders;
	}

	public int getCustomerCount() {
		return customerCount;
	}

	public int getAdminCount() {
		return adminCount;
	}

	public int getRestaurantCount() {
		return restaurantCount;
	}

	public int getRiderCount() {
		return riderCount;
	}

	public int getOrderCount() {
		return orderCount;
	}
	
	/**
	 * Adds a customer to the system if it is not null and does not already exist.
	 * 
	 * @param customer
	 * @return
	 */
	public boolean addCustomer(Customer customer) {
		if (customer == null || findCustomerByCode(customer.getCode()) != null) {
			return false;
		}
		customers = Arrays.copyOf(customers, customers.length + 1);
		customers[customers.length - 1] = customer;
		customerCount++;
		return true;
	}

	/**
	 * Adds an admin to the system if it is not null and does not already exist.
	 * @param admin
	 * @return
	 */
	public boolean addAdmin(Admin admin) {
		if (admin == null || findAdminByCode(admin.getCode()) != null) {
			return false;
		}
		admins = Arrays.copyOf(admins, admins.length + 1);
		admins[admins.length - 1] = admin;
		adminCount++;
		return true;
	}
	
	/**
	 * Adds a restaurant to the system if it is not null and does not already exist.
	 *
	 * @param restaurant The restaurant to be added.
	 * @return true if the restaurant was added successfully, false otherwise.
	 */
	public boolean addRestaurant(Restaurant restaurant) {
		if (restaurant == null || findRestaurantByCode(restaurant.getCode()) != null) {
			ConsoleUI.error("Restaurant cannot be null or already exists.");
			return false;
		}
		restaurants = Arrays.copyOf(restaurants, restaurants.length + 1);
		restaurants[restaurants.length - 1] = restaurant;
		restaurantCount++;
		return true;
	}
	
	/**
	 * Adds a rider to the system if it is not null and does not already exist.
	 *
	 * @param rider The rider to be added.
	 * @return true if the rider was added successfully, false otherwise.
	 */
	public boolean addRider(Rider rider) {
		if (rider == null || findRiderById(rider.getId()) != null) {
			ConsoleUI.error("Rider cannot be null or already exists.");
			return false;
		}
		riders = Arrays.copyOf(riders, riders.length + 1);
		riders[riders.length - 1] = rider;
		riderCount++;
		return true;
	}

	/**
	 * Adds an order to the system if it is not null and does not already exist.
	 *
	 * @param order The order to be added.
	 * @return true if the order was added successfully, false otherwise.
	 */
	public boolean addOrder(Order order) {
		if (order == null || findOrderByCode(order.getCode()) != null) {
			ConsoleUI.error("Order cannot be null or already exists.");
			return false;
		}
		
		
		orders = Arrays.copyOf(orders, orders.length + 1);
		orders[orders.length - 1] = order;
		orderCount++;
		return true;
	}

	public Customer findCustomerByCode(String code) {
		if (code == null) {
			return null;
		}
		for (Customer customer : customers) {
			if (customer != null && code.equals(customer.getCode())) {
				return customer;
			}
		}
		return null;
	}

	public Admin findAdminByUsername(String username) {
		if (username == null) {
			return null;
		}
		for (Admin admin : admins) {
			if (admin != null && username.equals(admin.getUsername())) {
				return admin;
			}
		}
		return null;
	}
	
	public Admin findAdminByCode(String code) {
		if (code == null) {
			return null;
		}
		for (Admin admin : admins) {
			if (admin != null && code.equals(admin.getCode())) {
				return admin;
			}
		}
		return null;
	}

	public Restaurant findRestaurantByCode(String code) {
		if (code == null) {
			return null;
		}
		for (Restaurant restaurant : restaurants) {
			if (restaurant != null && code.equals(restaurant.getCode())) {
				return restaurant;
			}
		}
		return null;
	}

	public Rider findRiderById(String id) {
		if (id == null) {
			return null;
		}
		for (Rider rider : riders) {
			if (rider != null && id.equals(rider.getId())) {
				return rider;
			}
		}
		return null;
	}

	public Order findOrderByCode(String code) {
		if (code == null) {
			return null;
		}
		for (Order order : orders) {
			if (order != null && code.equals(order.getCode())) {
				return order;
			}
		}
		return null;
	}

	public boolean assignRiderToOrder(String riderId, String orderCode) {
		Rider rider = findRiderById(riderId);
		Order order = findOrderByCode(orderCode);

		if (rider == null) {
			ConsoleUI.error("Rider with id " + riderId + " not found.");
			return false;
		}

		if (order == null) {
			ConsoleUI.error("Order with code " + orderCode + " not found.");
			return false;
		}

		if (!rider.isAvailable()) {
			ConsoleUI.error("Rider " + riderId + " is not available.");
			return false;
		}
		
		if (order.getRiderCode() != null) {
			ConsoleUI.error("Order " + orderCode + " is already assigned to a rider.");
			return false;
		}

		order.setRiderCode(riderId);
		rider.addAssignedOrder(order);
		order.setStatus("delivering");
		return true;
	}

	public boolean assignRestaurantToRestAdmin(String adminCode, String restaurantCode) {
		Admin admin = findAdminByCode(adminCode);
		Restaurant restaurant = findRestaurantByCode(restaurantCode);

		if (!(admin instanceof RestAdmin) || restaurant == null) {
			return false;
		}

		return ((RestAdmin) admin).addManagedRestaurant(restaurant);
	}

	public Order[] getOrdersByCustomerCode(String customerCode) {
		if (customerCode == null) {
			return new Order[0];
		}

		Order[] result = new Order[0];
		for (Order order : orders) {
			if (order != null && customerCode.equals(order.getCustomerCode())) {
				result = Arrays.copyOf(result, result.length + 1);
				result[result.length - 1] = order;
			}
		}
		return result;
	}

	public Order[] getOrdersByRiderId(String riderId) {
		if (riderId == null) {
			return new Order[0];
		}

		Order[] result = new Order[0];
		for (Order order : orders) {
			if (order != null && riderId.equals(order.getRiderCode())) {
				result = Arrays.copyOf(result, result.length + 1);
				result[result.length - 1] = order;
			}
		}
		return result;
	}
}
