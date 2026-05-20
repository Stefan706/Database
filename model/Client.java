package model;

/**
 * Clasa Model care reprezinta entitatea Client din baza de date.
 * Aceasta clasa este utilizata de tehnicile de reflexie pentru a mapa
 * atributele obiectului pe coloanele tabelului din PostgreSQL.
 */
public class Client {
    private int id;
    private String name;
    private String address;
    private String email;

    /**
     * Constructor implicit fara argumente, obligatoriu pentru
     * instantierea dinamica prin reflexie.
     */
    public Client() {
    }

    /**
     * Constructor complet pentru crearea unui obiect Client existent cu ID.
     *
     * @param id      identificatorul unic al clientului din baza de date
     * @param name    numele complet al clientului
     * @param address adresa de livrare a clientului
     * @param email   adresa de e-mail a clientului
     */
    public Client(int id, String name, String address, String email) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.email = email;
    }

    /**
     * Constructor fara ID, utilizat pentru inserarea unui client nou.
     * ID-ul va fi generat automat de baza de date (SERIAL).
     *
     * @param name    numele complet al clientului
     * @param address adresa de livrare a clientului
     * @param email   adresa de e-mail a clientului
     */
    public Client(String name, String address, String email) {
        this.name = name;
        this.address = address;
        this.email = email;
    }

    /**
     * Returneaza ID-ul clientului.
     * @return id-ul curent
     */
    public int getId() { return id; }

    /**
     * Seteaza ID-ul clientului.
     * @param id noul id
     */
    public void setId(int id) { this.id = id; }

    /**
     * Returneaza numele clientului.
     * @return numele curent
     */
    public String getName() { return name; }

    /**
     * Seteaza numele clientului.
     * @param name noul nume
     */
    public void setName(String name) { this.name = name; }

    /**
     * Returneaza adresa clientului.
     * @return adresa curenta
     */
    public String getAddress() { return address; }

    /**
     * Seteaza adresa clientului.
     * @param address noua adresa
     */
    public void setAddress(String address) { this.address = address; }

    /**
     * Returneaza adresa de e-mail.
     * @return email-ul curent
     */
    public String getEmail() { return email; }

    /**
     * Seteaza adresa de e-mail.
     * @param email noul email
     */
    public void setEmail(String email) { this.email = email; }
}