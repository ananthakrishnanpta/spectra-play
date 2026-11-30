package com.qshop.ecommerce.account;

public enum Reward {
    WELCOME("Welcome reward", "Create an account.", 40, 10, 1),
    BROWSE("Browse the catalog", "Open four different products.", 60, 0, 4),
    FIRST_ORDER("First order", "Pay for one order.", 100, 25, 1),
    BIGGER_BASKET("Bigger basket", "Pay for an order with three or more items.", 80, 15, 1),
    LARGE_ORDER("Large order", "Pay a single order of ₹15,000 or more.", 200, 40, 1),
    THREE_CATEGORIES("Three categories", "Pay for products from three categories.", 150, 30, 3);

    private final String title;
    private final String detail;
    private final int loyaltyPoints;
    private final int rewardPoints;
    private final int goal;

    Reward(String title, String detail, int loyaltyPoints, int rewardPoints, int goal) {
        this.title = title;
        this.detail = detail;
        this.loyaltyPoints = loyaltyPoints;
        this.rewardPoints = rewardPoints;
        this.goal = goal;
    }

    public String title() { return title; }
    public String detail() { return detail; }
    public int loyaltyPoints() { return loyaltyPoints; }
    public int rewardPoints() { return rewardPoints; }
    public int goal() { return goal; }
}
