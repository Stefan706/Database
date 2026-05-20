package model;

/**
 * Clasa Model care reprezinta o comanda plasata in sistem.
 * Mapata prin intermediul DAO generic pe tabelul orders din baza de date.
 */
public class Order {
    private int id;
    private int clientId;
    private int productId;
    private int quantity;

    /**
     * Constructor implicit fara argumente.
     */
    public Order() {
    }

    /**
     * Constructor complet cu ID.
     *
     * @param id        identificatorul unic al comenzii
     * @param clientId  ID-ul clientului care plaseaza comanda
     * @param productId ID-ul produsului comandat
     * @param quantity  cantitatea cumparata
     */
    public Order(int id, int clientId, int productId, int quantity) {
        this.id = id;
        this.clientId = clientId;
        this.productId = productId;
        this.quantity = quantity;
    }

    /**
     * Constructor fara ID, utilizat pentru lansarea unei comenzi noi.
     *
     * @param clientId  ID-ul clientului
     * @param productId ID-ul produsului
     * @param quantity  cantitatea dorita
     */
    public Order(int clientId, int productId, int quantity) {
        this.clientId = clientId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}