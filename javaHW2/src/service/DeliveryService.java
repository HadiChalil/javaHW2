package service;

import admin.Admin;
import admin.RestAdmin;

import java.util.Scanner;
import model.Customer;
import model.DeliverySystem;
import model.Order;
import model.Rider;
import restaurant.FastFoodRestaurant;
import restaurant.PremiumRestaurant;
import restaurant.Restaurant;
import utils.ConsoleColors;
import utils.ConsoleUI;
import utils.ScannerUtils;
import utils.StringValidationUtils;

public class DeliveryService {
	private DeliverySystem system;
	private Scanner scanner;

	public DeliveryService() {
		this.system = new DeliverySystem();
		this.scanner = new Scanner(System.in);
		initData();
	}

	public void start() {
		ConsoleUI.printWelcomeMessage();

		boolean running = true;
		while (running) {
			ConsoleUI.printMenu("Main Menu", new String[] { "1. System admin login", "2. Restaurant admin login",
					"3. Rider login", "4. Customer login", "0. Exit" });

			int choice = ScannerUtils.readInt(scanner, "Choose option: ");
			switch (choice) {
			case 1:
				systemAdminLogin();
				break;
			case 2:
				restaurantAdminLogin();
				break;
			case 3:
				riderLogin();
				break;
			case 4:
				customerLogin();
				break;
			case 0:
				running = false;
				break;
			default:
				ConsoleUI.invalidChoice();
			}
		}
		ConsoleUI.printExitMessage();
	}

	private void systemAdminLogin() {
		String username = ScannerUtils.readNonEmptyString(scanner, "Username: ");
		String password = ScannerUtils.readNonEmptyString(scanner, "Password: ");
		Admin admin = system.findAdminByUsername(username);
		if (admin == null || !admin.getPassword().equals(password)) {
			ConsoleUI.error("Invalid login.");
			return;
		}

		ConsoleUI.success("Login successful. Welcome, " + admin.getFirstName() + "!");

		systemAdminMenu();
	}

	private void systemAdminMenu() {
		boolean back = false;
		while (!back) {
			ConsoleUI.printMenu("System Admin Menu",
					new String[] { "1. Add customer", "2. Add restaurant admin",
							"3. Assign restaurant admin to restaurant", "4. Add restaurant", "5. Add rider",
							"6. Assign rider to order", "0. Back" });

			int choice = ScannerUtils.readInt(scanner, "Choose option: ");
			switch (choice) {
			case 1:
				addCustomerFlow();
				break;
			case 2:
				addRestAdminFlow();
				break;
			case 3:
				assignRestaurantAdminFlow();
				break;
			case 4:
				addRestaurantFlow();
				break;
			case 5:
				addRiderFlow();
				break;
			case 6:
				assignRiderToOrderFlow();
				break;
			case 0:
				back = true;
				break;
			default:
				ConsoleUI.invalidChoice();
			}
		}
	}

	private void restaurantAdminLogin() {
		String username = ScannerUtils.readNonEmptyString(scanner, "Username: ");
		String password = ScannerUtils.readNonEmptyString(scanner, "Password: ");
		Admin admin = system.findAdminByUsername(username);
		if (!(admin instanceof RestAdmin) || !admin.getPassword().equals(password)) {
			ConsoleUI.error("Invalid login.");
			return;
		}

		ConsoleUI.success("Login successful. Welcome, " + admin.getFirstName() + "!");

		restaurantAdminMenu((RestAdmin) admin);
	}

	private void restaurantAdminMenu(RestAdmin restAdmin) {
		boolean back = false;
		while (!back) {
			ConsoleUI.printMenu("Restaurant Admin Menu", new String[] { "1. Add customer", "2. Add order",
					"3. Add rider", "4. Assign rider to order", "0. Back" });

			int choice = ScannerUtils.readInt(scanner, "Choose option: ");

			switch (choice) {
			case 1:
				addCustomerFlow();
				break;
			case 2:
				addOrderFlow(restAdmin);
				break;
			case 3:
				addRiderFlow();
				break;
			case 4:
				assignRiderToOrderFlow();
				break;
			case 0:
				back = true;
				break;
			default:
				ConsoleUI.invalidChoice();
			}
		}
	}

	private void riderLogin() {
		Rider rider = system.findRiderById(ScannerUtils.readNonEmptyString(scanner, "Rider ID: "));
		if (rider == null) {
			ConsoleUI.error("Rider not found.");
			return;
		}

		ConsoleUI.success("Login successful. Welcome, " + rider.getFirstName() + "!");

		boolean back = false;
		while (!back) {
			ConsoleUI.printMenu("Rider Menu",
					new String[] { "1. Update order status", "2. Show all assigned orders", "0. Back" });

			int choice = ScannerUtils.readInt(scanner, "Choose option: ");

			switch (choice) {
			case 1:
				String orderCode = ScannerUtils.readNonEmptyString(scanner, "Order code: ");
				Order order = system.findOrderByCode(orderCode);

				if (order == null || !rider.getId().equals(order.getRiderCode())) {
					ConsoleUI.error("Order not found or not assigned to you.");
					break;
				}

				if ("delivered".equals(order.getStatus())) {
					ConsoleUI.error("Order is already delivered, status cannot be changed.");
					break;
				}

				String status = ScannerUtils.readNonEmptyString(scanner, "New status (pending/delivering/delivered): ");

				if ("delivered".equals(status) && "0".equals(order.getDeliveredDate())) {
					String date = ScannerUtils.readNonEmptyString(scanner, "Delivered date (DD-MM-YYYY): ");
					order.setDeliveredDate(date);
				}

				order.setStatus(status);

				if ("delivered".equals(order.getStatus())) {
					rider.setAvailable(true);
					ConsoleUI.success("Order marked as delivered. Rider is now available.");
				}

				break;

			case 2:
				Order[] orders = rider.getAssignedOrders();
				for (Order o : orders)
					System.out.println(o);
				break;
			case 0:
				back = true;
				break;
			default:
				ConsoleUI.invalidChoice();
			}
		}
	}

	private void customerLogin() {
		Customer customer = system.findCustomerByCode(ScannerUtils.readNonEmptyString(scanner, "Customer code: "));
		if (customer == null) {
			ConsoleUI.error("Customer not found.");
			return;
		}

		ConsoleUI.success("Login successful. Welcome, " + customer.getFirstName() + "!");
		ConsoleUI.info("Your current balance: " + ConsoleColors.YELLOW + customer.getBalance() + ConsoleColors.RESET);

		boolean back = false;
		while (!back) {
			ConsoleUI.printMenu("Customer Menu", new String[] { "1. Create new order", "2. Show all customer orders",
					"3. Update address and phone only", "4. Show restaurant details by restaurant code", "0. Back" });

			int choice = ScannerUtils.readInt(scanner, "Choose option: ");
			switch (choice) {
			case 1:
				addOrderFlow(null, customer.getCode());
				break;
			case 2:
				for (Order o : system.getOrdersByCustomerCode(customer.getCode()))
					System.out.println(o);
				break;
			case 3:
				customer.setStreet(ScannerUtils.readNonEmptyString(scanner, "Street: "));
				customer.setCity(ScannerUtils.readNonEmptyString(scanner, "City: "));
				customer.setZipCode(ScannerUtils.readNonEmptyString(scanner, "Zip: "));
				customer.setPhoneNumber(ScannerUtils.readNonEmptyString(scanner, "Phone: "));
				break;
			case 4:
				Restaurant restaurant = system
						.findRestaurantByCode(ScannerUtils.readNonEmptyString(scanner, "Restaurant code: "));
				if (restaurant != null)
					System.out.println(restaurant);
				else
					ConsoleUI.error("Restaurant not found.");
				break;
			case 0:
				back = true;
				break;
			default:
				ConsoleUI.invalidChoice();
			}
		}
	}

	private void addCustomerFlow() {
		String firstName = ScannerUtils.readNonEmptyString(scanner, "First name: ");

		if (!StringValidationUtils.isStringOnlyAlphabetic(firstName)) {
			ConsoleUI.error("First name must contain only alphabetic characters.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		String lastName = ScannerUtils.readNonEmptyString(scanner, "Last name: ");

		if (!StringValidationUtils.isStringOnlyAlphabetic(lastName)) {
			ConsoleUI.error("Last name must contain only alphabetic characters.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		ConsoleUI.info("Enter email requirements: \r\n" + "- Must contain exactly one '@' symbol \r\n"
				+ "- Must have at least one character before the '@' symbol \r\n"
				+ "- Must have at least one character after the '@' symbol \r\n"
				+ "- Must contain at least one '.' symbol after the '@' symbol \r\n"
				+ "- The domain part (after '@') must have at least 2 characters after the last '.' symbol");

		String email = ScannerUtils.readNonEmptyString(scanner, "Email: ");

		if (!StringValidationUtils.isValidEmail(email)) {
			ConsoleUI.error("Invalid email format.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		String phone = ScannerUtils.readNonEmptyString(scanner, "Phone: ");

		if (!StringValidationUtils.isValidPhoneNumber(phone)) {
			ConsoleUI.error("Invalid phone number format.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		double balance = ScannerUtils.readNonNegativeDouble(scanner, "Balance: ");

		if (balance < 0) {
			ConsoleUI.error("Balance cannot be negative.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		String street = ScannerUtils.readNonEmptyString(scanner, "Street: ");

		if (!StringValidationUtils.isStringOnlyAlphabeticWithSpaces(street, 5)) {
			ConsoleUI.error("Street must contain only alphabetic characters and spaces,"
					+ " and be at least 5 characters long.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		String city = ScannerUtils.readNonEmptyString(scanner, "City: ");

		if (!StringValidationUtils.isStringOnlyAlphabeticWithSpaces(city, 5)) {
			ConsoleUI.error(
					"City must contain only alphabetic characters and spaces," + " and be at least 5 characters long.");
			ConsoleUI.error("Customer not created.");
			return;
		}

		String zip = ScannerUtils.readNonEmptyString(scanner, "Zip: ");

		if (!StringValidationUtils.isStringOnlyNumeric(zip)) {
			ConsoleUI.error("Zip code must contain only numeric characters.");
			return;
		}

		Customer customer = new Customer(firstName, lastName, email, phone, balance, street, city, zip);
		if (system.addCustomer(customer))
			ConsoleUI.success("Customer created. Code: " + customer.getCode());
		else
			ConsoleUI.error("Customer not created.");
	}

	private void addRestAdminFlow() {
		String firstName = ScannerUtils.readNonEmptyString(scanner, "First name: ");

		if (!StringValidationUtils.isStringOnlyAlphabetic(firstName)) {
			ConsoleUI.error("First name must contain only alphabetic characters.");
			ConsoleUI.error("Restaurant admin not created.");
			return;
		}

		String username = ScannerUtils.readNonEmptyString(scanner, "Username: ");

		if (!StringValidationUtils.isStringOnlyAlphabetic(username)) {
			ConsoleUI.error("Username must contain only alphabetic characters.");
			ConsoleUI.error("Restaurant admin not created.");
			return;
		}

		// Check if username already exists in the system
		if (system.findAdminByUsername(username) != null) {
			ConsoleUI.error("Username already exists.");
			ConsoleUI.error("Restaurant admin not created.");
			return;
		}

		ConsoleUI.info("Enter password requirements: \r\n" + "- Minimum length of 8 characters \r\n"
				+ "- Contains at least one uppercase letter \r\n" + "- Contains at least one lowercase letter \r\n"
				+ "- Contains at least one digit \r\n"
				+ "- Contains at least one special character (e.g., !@#$%^&*()-+)");

		String password = ScannerUtils.readNonEmptyString(scanner, "Password: ");

		if (!StringValidationUtils.isValidPassword(password)) {
			return;
		}

		RestAdmin restAdmin = new RestAdmin(firstName, username, password);
		if (system.addAdmin(restAdmin))
			ConsoleUI.success(
					"Restaurant admin created. Code: " + restAdmin.getCode() + " Username: " + restAdmin.getUsername());
		else
			ConsoleUI.error("Restaurant admin not created.");
	}

	/**
	 * This method handles the flow for adding a new restaurant, including input
	 * validation.
	 */
	private void addRestaurantFlow() {
		String type = ScannerUtils.readNonEmptyString(scanner, "Type (regular/fast/premium): ").toLowerCase();

		if (!"regular".equals(type) && !"fast".equals(type) && !"premium".equals(type)) {
			ConsoleUI.error("Invalid restaurant type. Valid types are: regular, fast, premium.");
			return;
		}

		String name = ScannerUtils.readNonEmptyString(scanner, "Name: ");

		if (!StringValidationUtils.isStringOnlyAlphabeticWithSpaces(name, 5)) {
			ConsoleUI.error(
					"Name must contain only alphabetic characters and spaces, " + "and be at least 5 characters long.");
			return;
		}

		double rating = ScannerUtils.readDoubleInRange(scanner, "Rating (0-5): ", 0, 5);

		if (rating < 0 || rating > 5) {
			ConsoleUI.error("Rating must be between 0 and 5.");
			return;
		}

		double deliveryFee = ScannerUtils.readNonNegativeDouble(scanner, "Delivery fee: ");

		if (deliveryFee < 0) {
			ConsoleUI.error("Delivery fee cannot be negative.");
			return;
		}

		Restaurant restaurant;

		if ("fast".equals(type)) {
			int prep = ScannerUtils.readNonNegativeInt(scanner, "Average preparation time: ");

			if (prep < 0) {
				ConsoleUI.error("Average preparation time cannot be negative.");
				return;
			}

			double extra = ScannerUtils.readNonNegativeDouble(scanner, "Extra charges: ");

			if (extra < 0) {
				ConsoleUI.error("Extra charges cannot be negative.");
				return;
			}

			restaurant = new FastFoodRestaurant(name, type, rating, true, deliveryFee, prep, extra);

		} else if ("premium".equals(type)) {
			double min = ScannerUtils.readNonNegativeDouble(scanner, "Minimum order amount: ");

			if (min < 0) {
				ConsoleUI.error("Minimum order amount cannot be negative.");
				return;
			}

			double charge = ScannerUtils.readNonNegativeDouble(scanner, "Additional commission charge (%): ");

			if (charge < 0) {
				ConsoleUI.error("Additional commission charge cannot be negative.");
				return;
			}

			if (charge > 100) {
				ConsoleUI.error("Additional commission charge cannot exceed 100%.");
				return;
			}

			restaurant = new PremiumRestaurant(name, type, rating, true, deliveryFee, min, charge / 100);
		} else {
			restaurant = new Restaurant(name, type, rating, true, deliveryFee);
		}
		if (system.addRestaurant(restaurant))
			ConsoleUI.success("Restaurant created. Code: " + restaurant.getCode());
		else
			ConsoleUI.error("Restaurant not created.");
	}

	/**
	 * This method handles the flow for adding a new rider.
	 */
	private void addRiderFlow() {
		String firstName = ScannerUtils.readNonEmptyString(scanner, "First name: ");
		String lastName = ScannerUtils.readNonEmptyString(scanner, "Last name: ");
		String phone = ScannerUtils.readNonEmptyString(scanner, "Phone: ");
		String vehicle = ScannerUtils.readNonEmptyString(scanner, "Vehicle (car/motorcycle/bicycle): ");

		if (!StringValidationUtils.isStringOnlyAlphabetic(firstName)) {
			ConsoleUI.error("First name must contain only alphabetic characters.");
			ConsoleUI.error("Rider not created.");
			return;
		}

		if (!StringValidationUtils.isStringOnlyAlphabetic(lastName)) {
			ConsoleUI.error("Last name must contain only alphabetic characters.");
			ConsoleUI.error("Rider not created.");
			return;
		}
		if (!StringValidationUtils.isValidPhoneNumber(phone)) {
			ConsoleUI.error("Invalid phone number format.");
			ConsoleUI.error("Rider not created.");
			return;
		}

		if (!StringValidationUtils.isStringOnlyAlphabetic(vehicle)) {
			ConsoleUI.error("Vehicle type must contain only alphabetic characters.");
			ConsoleUI.error("Rider not created.");
			return;
		}

		for (String validVehicle : Rider.VALID_VEHICLES) {
			if (validVehicle.equals(vehicle.toLowerCase())) {
				break;
			}
			ConsoleUI.error("Invalid vehicle type. Valid types are: car, motorcycle, bicycle.");
			ConsoleUI.error("Rider not created.");
			return;
		}

		Rider rider = new Rider(firstName, lastName, phone, vehicle.toLowerCase());
		if (system.addRider(rider))
			ConsoleUI.success("Rider created. ID: " + rider.getId());
		else
			ConsoleUI.error("Rider not created.");
	}

	private void addOrderFlow(RestAdmin restAdmin) {
		addOrderFlow(restAdmin, ScannerUtils.readNonEmptyString(scanner, "Customer code: "));
	}

	private void addOrderFlow(RestAdmin restAdmin, String customerCode) {
		Customer customer = system.findCustomerByCode(customerCode);

		if (customer == null) {
			ConsoleUI.error("Customer not found.");
			return;
		}

		String restaurantCode = ScannerUtils.readNonEmptyString(scanner, "Restaurant code: ");
		Restaurant restaurant = system.findRestaurantByCode(restaurantCode);

		if (restaurant == null) {
			ConsoleUI.error("Restaurant not found.");
			return;
		}

		if (!restaurant.isOpen()) {
			ConsoleUI.error("Restaurant is currently closed. Cannot place order.");
			return;
		}

		if (restAdmin != null && !restAdmin.isResponsibleForRestaurant(restaurantCode)) {
			ConsoleUI.error("You are not responsible for this restaurant.");
			return;
		}

		String orderedDate = ScannerUtils.readNonEmptyString(scanner, "Ordered date (DD-MM-YYYY): ");

		if (!StringValidationUtils.isValidOrderDate(orderedDate)) {
			ConsoleUI.error("Invalid date format. Please use DD-MM-YYYY.");
			return;
		}
		double basicPrice = ScannerUtils.readNonNegativeDouble(scanner, "Basic price: ");

		if (basicPrice < 0) {
			ConsoleUI.error("Basic price cannot be negative.");
			return;
		}

		if (customer.getBalance() < restaurant.calculateFinalPrice(basicPrice)) {
			ConsoleUI.error("Customer does not have enough balance to place this order.");
			return;
		}

		Order order = new Order(customerCode, restaurant, orderedDate, basicPrice);

		if (system.addOrder(order)) {
			ConsoleUI.success("Order created. Code: " + order.getCode());
			ConsoleUI.info("Final price (including delivery fee and any extra charges): " + ConsoleColors.YELLOW
					+ order.getFinalPrice() + ConsoleColors.RESET);
			customer.setBalance(customer.getBalance() - order.getFinalPrice());
			ConsoleUI.info(
					"Customer balance updated: " + ConsoleColors.YELLOW + customer.getBalance() + ConsoleColors.RESET);
		}
	}

	private void assignRestaurantAdminFlow() {
		String admin_code = ScannerUtils.readNonEmptyString(scanner, "Admin code: ");
		String restaurantCode = ScannerUtils.readNonEmptyString(scanner, "Restaurant code: ");
		if (system.assignRestaurantToRestAdmin(admin_code, restaurantCode))
			ConsoleUI.success("Assignment done.");
		else
			ConsoleUI.error("Assignment failed.");
	}

	private void assignRiderToOrderFlow() {
		String riderId = ScannerUtils.readNonEmptyString(scanner, "Rider ID: ");
		String orderCode = ScannerUtils.readNonEmptyString(scanner, "Order code: ");
		if (system.assignRiderToOrder(riderId, orderCode))
			ConsoleUI.success("Assignment done.");
		else
			ConsoleUI.error("Assignment failed.");
	}

	private void initData() {
		// create admins
		system.addAdmin(new Admin("System", "admin", "12345")); // code: Ad0001
		system.addAdmin(new RestAdmin("Dana", "resta", "abc123")); // code: Ad0002
		system.addAdmin(new RestAdmin("Yossi", "restb", "abc123")); // code: Ad0003
		system.addAdmin(new RestAdmin("Noa", "restc", "abc123")); // code: Ad0004

		// create customers
		for (int i = 1; i <= 10; i++) {
			system.addCustomer(new Customer("C" + i, "User", "c" + i + "@mail.com", "05012345" + i, 100, "Street " + i,
					"City", "1234" + i));
		} // codes: C0001 - C0010

		// create restaurants
		system.addRestaurant(new Restaurant("Home Food", "regular", 4.3, true, 12)); // code: Re0001
		system.addRestaurant(new Restaurant("Pasta Place", "regular", 4.0, true, 10)); // code: Re0002
		system.addRestaurant(new Restaurant("Grill Box", "regular", 4.1, true, 11)); // code: Re0003
		system.addRestaurant(new FastFoodRestaurant("BurgerX", "fast", 4.5, true, 8, 15, 3)); // code: Re0004
		system.addRestaurant(new FastFoodRestaurant("PizzaGo", "fast", 4.2, true, 7, 20, 4)); // code: Re0005
		system.addRestaurant(new FastFoodRestaurant("TacoNow", "fast", 4.0, true, 7, 10, 2)); // code: Re0006
		system.addRestaurant(new PremiumRestaurant("Chef Table", "premium", 4.9, true, 15, 120, 20)); // code: Re0007
		system.addRestaurant(new PremiumRestaurant("Sea Prime", "premium", 4.8, true, 14, 100, 18)); // code: Re0008
		system.addRestaurant(new PremiumRestaurant("Royal Asia", "premium", 4.7, true, 13, 110, 16)); // code: Re0009
		system.addRestaurant(new Restaurant("Healthy Bowl", "regular", 4.1, true, 9)); // code: Re0010

		// create riders
		for (int i = 1; i <= 5; i++) {
			system.addRider(new Rider("Rider" + i, "Test", "05099999" + i, "car"));
		} // codes/IDs: Ri0001 - Ri0005

		// assign restaurant admins to restaurants
		Restaurant[] restaurants = system.getRestaurants();
		system.assignRestaurantToRestAdmin("Ad0002", restaurants[0].getCode()); // admin code: Ad0002 -> restaurant
																				// code:
																				// Re0001
		system.assignRestaurantToRestAdmin("Ad0002", restaurants[3].getCode()); // admin code: Ad0002 -> restaurant
																				// code:
																				// Re0004
		system.assignRestaurantToRestAdmin("Ad0003", restaurants[1].getCode()); // admin code: Ad0003 -> restaurant
																				// code:
																				// Re0002
		system.assignRestaurantToRestAdmin("Ad0003", restaurants[6].getCode()); // admin code: Ad0003 -> restaurant
																				// code:
																				// Re0007
		system.assignRestaurantToRestAdmin("Ad0004", restaurants[2].getCode()); // admin code: Ad0004 -> restaurant
																				// code:
																				// Re0003
		system.assignRestaurantToRestAdmin("Ad0004", restaurants[7].getCode()); // admin code: Ad0004 -> restaurant
																				// code:
																				// Re0008

		// create some orders and assign riders
		Order order1 = new Order("C0001", restaurants[0], "01-06-2024", 50); // code: O0001
		Order order2 = new Order("C0002", restaurants[3], "02-06-2024", 30); // code: O0002
		Order order3 = new Order("C0003", restaurants[6], "03-06-2024", 150); // code: O0003

		system.addOrder(order1);
		system.addOrder(order2);
		system.addOrder(order3);

		system.assignRiderToOrder("Ri0001", order1.getCode()); // rider code: Ri0001 -> order code: O0001
		system.assignRiderToOrder("Ri0002", order2.getCode()); // rider code: Ri0002 -> order code: O0002
		system.assignRiderToOrder("Ri0003", order3.getCode()); // rider code: Ri0003 -> order code: O0003

		ConsoleUI.info("Initial data loaded: 4 admins, 10 customers, 10 restaurants, 5 riders, 3 orders.");
	}
}
