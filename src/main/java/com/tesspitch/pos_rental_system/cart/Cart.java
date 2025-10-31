package com.tesspitch.pos_rental_system.cart;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {

    //สร้าง List items เพื่อเก็บ CartItem หลายๆรายการ
    private List<CartItem> items = new ArrayList<>();

    //Function Get สินค้าในตะกร้า
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    //Function เพิ่มสินค้าในตะกร้า
    public void addItem(CartItem item) {
        // merge if same product and same rental flag
        for (CartItem it : items) {
            if (it.getSku().equals(item.getSku()) && it.isRental() == item.isRental()) {
                it.setQuantity(it.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    //Function ลบสินค้าในตะกร้า
    public void removeItem(String sku, boolean rental) {
        items.removeIf(i -> i.getSku().equals(sku) && i.isRental() == rental);
    }
    //Function ล้างตะกร้า
    public void clear() { items.clear(); }
}
