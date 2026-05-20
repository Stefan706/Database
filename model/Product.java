package model;

/**
 * Clasa Model care reprezinta entitatea Produs din depozit.
 * Mapata 1:1 prin reflexie pe tabelul product din PostgreSQL.
 */
public class Product {
    private int id;
    private String name;
    private double price;
    private int stock;

    /**
     * Constructor implicit necesar operatiilor reflexive de instantiere.
     */
    public Product() {
    }

    /**
     * Constructor cu toate argumentele.
     *
     * @param id    identificatorul produsului
     * @param name  denumirea produsului
     * @param price pretul unitar al produsului
     * @param stock stocul disponibil in depozit
     */
    public Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /**
     * Constructor fara ID pentru crearea unui produs nou in baza de date.
     *
     * @param name  denumirea produsului
     * @param price pretul unitar
     * @param stock stocul initial
     */
    public Product(String name, double price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}