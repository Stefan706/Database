package businessLayer;

import model.Client;
import dataAccessLayer.ClientDAO;
import java.util.NoSuchElementException;
import java.util.List;

/**
 * Clasa din stratul Business Logic responsabila de actiunile
 * si validarile ce privesc entitatea Client.
 */
public class ClientBLL {
    private ClientDAO clientDAO;

    /**
     * Initializeaza legatura cu stratul de date corespunzator clienților.
     */
    public ClientBLL() {
        clientDAO = new ClientDAO();
    }

    /**
     * Cauta un client dupa ID si arunca excepție daca rezultatul este null.
     *
     * @param id identificatorul cautat
     * @return obiectul Client gasit
     * @throws NoSuchElementException daca id-ul nu se gaseste in PostgreSQL
     */
    public Client findClientById(int id) {
        Client client = clientDAO.findById(id);
        if (client == null) {
            throw new NoSuchElementException("Clientul cu id-ul " + id + " nu a fost gasit");
        }
        return client;
    }

    /**
     * Extrage toti clientii din sistem.
     *
     * @return o lista cu toti clientii
     * @throws NoSuchElementException daca tabela este complet goala
     */
    public List<Client> findAllClients() {
        List<Client> clients = clientDAO.findAll();
        if (clients == null || clients.isEmpty()) {
            throw new NoSuchElementException("Nu exista clienti in baza de date");
        }
        return clients;
    }

    /**
     * Valideaza si insereaza un client in baza de date.
     *
     * @param client instanta clientului propus pentru salvare
     */
    public void insertClient(Client client) {
        validateClient(client);
        clientDAO.insert(client);
    }

    /**
     * Valideaza si actualizeaza datele unui client existent.
     *
     * @param client instanta clientului cu noile date
     */
    public void updateClient(Client client) {
        validateClient(client);
        clientDAO.update(client);
    }

    /**
     * Sterge un client din sistem pe baza ID-ului sau.
     *
     * @param id ID-ul clientului sters
     */
    public void deleteClient(int id) {
        findClientById(id);
        clientDAO.delete(id);
    }

    /**
     * Metoda interna de validare a regulilor de afaceri pentru clienti.
     *
     * @param client clientul validat
     * @throws IllegalArgumentException daca numele e gol sau email-ul nu e valid
     */
    private void validateClient(Client client) {
        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Numele clientului nu poate fi gol");
        }
        if (client.getEmail() == null || !client.getEmail().contains("@")) {
            throw new IllegalArgumentException("Formatul email-ului nu este valid");
        }
    }
}