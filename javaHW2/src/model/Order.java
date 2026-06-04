package model;

import restaurant.Restaurant;
import utils.ConsoleUI;
import utils.StringValidationUtils;

public class Order {
	private final String code;
	private String customerCode;
	private Restaurant restaurant;
	private String restaurantCode;
	private String riderCode;

	private String orderedDate;
	private String deliveredDate;

	private double basicPrice;
	private double finalPrice;
	private String status;

	private static int count = 0;
	private static final String[] VALID_STATUSES = { "pending", "delivering", "delivered" };

	public Order(String customerCode, Restaurant restaurant, String riderCode, String orderedDate, double basicPrice) {
		this.code = generateOrderCode();
		this.customerCode = customerCode;
		this.restaurant = restaurant;
		this.restaurantCode = restaurant.getCode();
		this.riderCode = riderCode;
		this.orderedDate = orderedDate;
		this.basicPrice = basicPrice;
		this.finalPrice = calculateFinalPrice();
		this.status = "pending";
		this.deliveredDate = "0";
	}

	public Order(String customerCode, Restaurant restaurant, String orderedDate, double basicPrice) {
		this(customerCode, restaurant, null, orderedDate, basicPrice);
	}

	private String generateOrderCode() {
		count++;
		return String.format("O%04d", count);
	}
	
	/**
	 * Calculates the final price of the order based on the restaurant's pricing
	 * rules. If no restaurant is associated, it returns the basic price.
	 */
	private double calculateFinalPrice() {
		if (restaurant == null) {
			return basicPrice;
		}
		return restaurant.calculateFinalPrice(basicPrice);
	}

	public String getCode() {
		return code;
	}

	public String getCustomerCode() {
		return customerCode;
	}

	public Restaurant getRestaurant() {
		return restaurant;
	}

	public String getRestaurantCode() {
		return restaurantCode;
	}

	public String getRiderCode() {
		return riderCode;
	}

	public String getOrderedDate() {
		return orderedDate;
	}

	public String getDeliverdDate() {
		return deliveredDate;
	}

	public String getDeliveredDate() {
		return deliveredDate;
	}

	public double getBasicPrice() {
		return basicPrice;
	}

	public double getFinalPrice() {
		return finalPrice;
	}

	public String getStatus() {
		return status;
	}

	public void setCustomerCode(String customerCode) {
		if (StringValidationUtils.isNullOrEmpty(customerCode)) {
			ConsoleUI.error("Customer code cannot be null or empty.");
			return;
		}
		
		if (this.customerCode != null && this.customerCode.equals(customerCode)) {
			ConsoleUI.info("Customer code is already set to " + customerCode + ", no change needed.");
			return;
		}
		
		this.customerCode = customerCode;
	}

	public void setRestaurant(Restaurant restaurant) {
		if (restaurant == null) {
			ConsoleUI.error("Restaurant cannot be null.");
			return;
		}
		
		if (this.restaurant != null && this.restaurant.getCode().equals(restaurant.getCode())) {
			ConsoleUI.info("Restaurant is already set to " + restaurant.getName() + ", no change needed.");
			return;
		}
		
		if (this.restaurant != null) {
			ConsoleUI.info("Changing restaurant from " + this.restaurant.getName() + " to " + restaurant.getName());
		} 
		else 
		{
			ConsoleUI.info("Setting restaurant to " + restaurant.getName());
		}
		
		this.restaurant = restaurant;
		this.restaurantCode = restaurant.getCode();
		this.finalPrice = calculateFinalPrice();
	}

	public void setRiderCode(String riderCode) {
		this.riderCode = riderCode;
	}

	public void setOrderedDate(String orderedDate) {
		if (StringValidationUtils.isValidOrderDate(orderedDate))
			this.orderedDate = orderedDate;
	}

	public void setDeliveredDate(String deliveredDate) {
		if ("0".equals(deliveredDate)) {
			this.deliveredDate = "0";
			return;
		}
		if (!StringValidationUtils.isValidOrderDate(deliveredDate)) {
			ConsoleUI.error("Invalid delivered date format.");
			return;
		}
		if (StringValidationUtils.isBefore(deliveredDate, orderedDate)) {
			ConsoleUI.error("Delivered date cannot be before ordered date.");
			return;
		}

		this.deliveredDate = deliveredDate;
	}

	public void setBasicPrice(double basicPrice) {
		if (basicPrice < 0) {
			ConsoleUI.error("Basic price cannot be negative.");
			return;
		}
		this.basicPrice = basicPrice;
		this.finalPrice = calculateFinalPrice();
	}

	private boolean isValidStatus(String value) {
		for (String validStatus : VALID_STATUSES) {
			if (validStatus.equals(value)) {
				return true;
			}
		}
		ConsoleUI.error("Invalid status: " + value + ". Valid statuses are: pending, delivering, delivered.");
		return false;
	}

	public void setStatus(String status) {
		if (StringValidationUtils.isNullOrEmpty(status) || !isValidStatus(status)) {
			ConsoleUI.error("Status cannot be null, empty, or invalid.");
			return;
		}
		if (this.status != null && this.status.equals("delivered") && !status.equals("delivered")) {
			ConsoleUI.error("Cannot change status from delivered back to pending or delivering.");
			return;
		}
		if (this.status != null && this.status.equals("delivering") && status.equals("pending")) {
			ConsoleUI.error("Cannot change status from delivering back to pending.");
			return;
		}
		if (status.equals("delivering") && StringValidationUtils.isNullOrEmpty(this.riderCode)) {
			ConsoleUI.error("Cannot set status to delivering without an assigned rider.");
			return;
		}

		if (status.equals("delivered") && "0".equals(this.deliveredDate)) {
			ConsoleUI.error("Cannot set status to delivered without a valid delivered date.");
			return;
		}

		if (status.equals(this.status)) {
			ConsoleUI.info("Status is already " + status + ", no change needed.");
			return;
		}

		ConsoleUI.info("Changing status from " + this.status + " to " + status);

		this.status = status;
	}

	@Override
	public String toString() {
		return "Order [code=" + code + ", customerCode=" + customerCode + ", restaurantCode=" + restaurantCode
				+ ", riderCode=" + riderCode + ", orderedDate=" + orderedDate + ", deliveredDate=" + deliveredDate
				+ ", basicPrice=" + basicPrice + ", finalPrice=" + finalPrice + ", status=" + status + "]";
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		return code.equals(((Order) obj).code);
	}
}
