package crud.modelo;

import java.time.LocalDate;

public class Shipment {
    private int id;
    private int orderId;
    private LocalDate shipmentDate;

    public Shipment(int id, int orderId, LocalDate shipmentDate) {
        this.id           = id;
        this.orderId      = orderId;
        this.shipmentDate = shipmentDate;
    }

    public int       getId()           { return id; }
    public int       getOrderId()      { return orderId; }
    public LocalDate getShipmentDate() { return shipmentDate; }
    public void      setOrderId(int orderId)             { this.orderId = orderId; }
    public void      setShipmentDate(LocalDate date)     { this.shipmentDate = date; }

    @Override
    public String toString() {
        return id + " — Pedido " + orderId + " (" + shipmentDate + ")";
    }
}
