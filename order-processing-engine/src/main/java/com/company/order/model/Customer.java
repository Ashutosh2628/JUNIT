package com.company.order.model;

public class Customer {

    private Long id;
    private boolean active;
    private boolean premium;

    public Customer() {
    }

    public Customer(Long id, boolean active, boolean premium) {
        this.id = id;
        this.active = active;
        this.premium = premium;
    }

    public Long getId() {
        return id;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isPremium() {
        return premium;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }
}
