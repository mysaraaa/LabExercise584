package person.bean;

import java.io.Serializable;

public class CoffeeBean implements Serializable {

    private int numSugar;
    private double price;
    private String typeCoffee;

    public CoffeeBean() {
    }

    public CoffeeBean(int numSugar, double price, String typeCoffee) {
        this.numSugar = numSugar;
        this.price = price;
        this.typeCoffee = typeCoffee;
    }

    public int getNumSugar() { return numSugar; }
    public double getPrice() { return price; }
    public String getTypeCoffee() { return typeCoffee; }

    public void setNumSugar(int numSugar) { this.numSugar = numSugar; }
    public void setPrice(double price) { this.price = price; }
    public void setTypeCoffee(String typeCoffee) { this.typeCoffee = typeCoffee; }
}