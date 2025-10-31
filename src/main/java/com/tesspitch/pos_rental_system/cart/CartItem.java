package com.tesspitch.pos_rental_system.cart;

public class CartItem {
    private String sku;
    private String name;
    private double unitPrice; // using double for simplicity in template binding
    private double priceForRent;
    private double priceForPurchase;
    private double deposit;
    private int quantity = 1;
    private boolean rental = false;

    //ประกาศ Constructor 
    public CartItem() {}

    
    public CartItem(String sku, String name, double unitPrice, int quantity, boolean rental) {
        this.sku = sku; this.name = name; this.unitPrice = unitPrice; this.quantity = quantity; this.rental = rental;
    }

    public double getPriceForRent() { return priceForRent; }
    public void setPriceForRent(double priceForRent) { this.priceForRent = priceForRent; }

    public double getPriceForPurchase() { return priceForPurchase; }
    public void setPriceForPurchase(double priceForPurchase) { this.priceForPurchase = priceForPurchase; }

    public double getDeposit() { return deposit; }
    public void setDeposit(double deposit) { this.deposit = deposit; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public boolean isRental() { return rental; }
    public void setRental(boolean rental) { this.rental = rental; }
}
