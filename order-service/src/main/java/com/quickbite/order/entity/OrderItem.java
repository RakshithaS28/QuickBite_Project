package com.quickbite.order.entity;
import jakarta.persistence.*;
@Entity @Table(name="order_items") public class OrderItem { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private Long menuItemId; private String name; private double unitPrice; private int quantity; public OrderItem(){} public OrderItem(Long menuItemId,String name,double unitPrice,int quantity){this.menuItemId=menuItemId;this.name=name;this.unitPrice=unitPrice;this.quantity=quantity;} public Long getId(){return id;} public Long getMenuItemId(){return menuItemId;} public String getName(){return name;} public double getUnitPrice(){return unitPrice;} public int getQuantity(){return quantity;} public void setId(Long v){id=v;}
}
