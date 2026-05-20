package businessLayer;

import model.Order;
import model.Client;
import model.Product;
import model.Bill;
import dataAccessLayer.OrderDAO;
import dataAccessLayer.ClientDAO;
import dataAccessLayer.ProductDAO;
import dataAccessLayer.BillDAO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Clasa nucleu a aplicatiei responsabila de procesarea fluxului de comenzi.
 * Sincronizeaza validarile de stoc, alterarea entitatilor Product din depozit
 * si generarea automata de chitante imuabile salvate ca inregistrari in istoric.
 */
public class OrderBLL {
    private OrderDAO orderDAO;
    private ProductDAO productDAO;
    private ClientDAO clientDAO;
    private BillDAO billDAO;

    /**
     * Instantiaza toate conexiunile DAO necesare orchestrarii unei comenzi.
     */
    public OrderBLL() {
        orderDAO = new OrderDAO();
        productDAO = new ProductDAO();
        clientDAO = new ClientDAO();
        billDAO = new BillDAO();
    }

    /**
     * Cauta o comanda in sistem pe baza identificatorului.
     *
     * @param id cheia primara cautata
     * @return instanta obiectului Order
     * @throws NoSuchElementException daca comanda nu a fost identificata
     */
    public Order findOrderById(int id) {
        Order order = orderDAO.findById(id);
        if (order == null) {
            throw new NoSuchElementException("Comanda cu id-ul " + id + " nu a fost gasita");
        }
        return order;
    }

    /**
     * Intoarce istoricul tuturor ID-urilor de comenzi plasate.
     * @return o lista de comenzi
     */
    public List<Order> findAllOrders() {
        List<Order> orders = orderDAO.findAll();
        if (orders == null || orders.isEmpty()) {
            throw new NoSuchElementException("Nu exista comenzi in baza de date");
        }
        return orders;
    }

    /**
     * Insereaza o comanda si efectueaza tranzactia logica:
     * Verifica existenta clientului si a produsului, valideaza stocul (Under-stock safety),
     * decrementeaza stocul produsului, insereaza comanda si emite factura imuabila text (Bill).
     *
     * @param order obiectul de tip comanda configurat de utilizator
     * @throws IllegalArgumentException daca stocul e insuficient sau datele sunt incorecte
     */
    public void insertOrder(Order order) {
        Client client = clientDAO.findById(order.getClientId());
        if (client == null) {
            throw new IllegalArgumentException("Clientul selectat nu exista");
        }

        Product product = productDAO.findById(order.getProductId());
        if (product == null) {
            throw new IllegalArgumentException("Produsul selectat nu exista");
        }

        if (product.getStock() < order.getQuantity()) {
            throw new IllegalArgumentException("Stoc insuficient (Under-stock safety activated)!");
        }
        if (order.getQuantity()<0) {
            throw new IllegalArgumentException("Stoc insuficient (Under-stock safety activated)!");
        }


        product.setStock(product.getStock() - order.getQuantity());
        productDAO.update(product);


        order = orderDAO.insert(order);


        double totalPrice = product.getPrice() * order.getQuantity();
        Bill bill = new Bill(0, order.getId(), client.getName(), product.getName(), order.getQuantity(), totalPrice, LocalDateTime.now());
        billDAO.insert(bill);
    }
}