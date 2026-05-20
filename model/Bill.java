package model;

import java.time.LocalDateTime;

/**
 * Reprezinta o clasa imuabila Bill utilizand facilitatea de Java Records.
 * Obiectele de acest tip stocheaza detaliile finale ale unei comenzi procesate
 * si sunt salvate ca inregistrari in tabelul de log-uri.
 *
 * @param id          ID-ul autogenerat al facturii din tabelul log
 * @param orderId     ID-ul comenzii asociate
 * @param clientName  numele clientului salvat ca instanta text
 * @param productName numele produsului la momentul achizitiei
 * @param quantity    cantitatea comandata
 * @param totalPrice  valoarea totala calculata (cantitate * pret)
 * @param logDate     data si ora la care a fost emisa factura
 */
public record Bill(int id, int orderId, String clientName, String productName, int quantity, double totalPrice, LocalDateTime logDate) {
}