package crud.modelo;

import java.time.LocalDate;

public class Order {
    private int id;
    private int customerId;
    private String customerName;
    private LocalDate orderDate;

    public Order(int id, int customerId, String customerName, LocalDate orderDate) {
        this.id           = id;
        this.customerId   = customerId;
        this.customerName = customerName;
        this.orderDate    = orderDate;
    }

    public int        getId()           { return id; }
    public int        getCustomerId()   { return customerId; }
    public String     getCustomerName() { return customerName; }
    public LocalDate  getOrderDate()    { return orderDate; }
    public void       setCustomerId(int customerId)     { this.customerId = customerId; }
    public void       setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    @Override
    public String toString() {
        return id + " — " + customerName + " (" + orderDate + ")";
    }
}
