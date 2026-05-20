package dataAccessLayer;

import model.Bill;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clasa DAO specializata pentru structuri de tip Java Record (Bill).
 * Respecta intru totul cerinta restrictionarii operatiilor de tip UPDATE sau DELETE
 * pe tabelul istoric Log (permite doar insert si read/select).
 */
public class BillDAO {
    protected static final Logger LOGGER = Logger.getLogger(BillDAO.class.getName());

    /**
     * Insereaza o factura de tip Java Record imuabil in tabelul de log-uri.
     *
     * @param bill obiectul factura ce contine istoricul stabil al tranzactiei
     */
    public void insert(Bill bill) {
        Connection connection = null;
        PreparedStatement statement = null;
        String query = "INSERT INTO log (orderid, clientname, productname, quantity, totalprice, logdate) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query);
            statement.setInt(1, bill.orderId());
            statement.setString(2, bill.clientName());
            statement.setString(3, bill.productName());
            statement.setInt(4, bill.quantity());
            statement.setDouble(5, bill.totalPrice());
            statement.setObject(6, bill.logDate());
            statement.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "BillDAO:insert " + e.getMessage());
        } finally {
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
    }

    /**
     * Citeste toate inregistrarile istorice de facturi stocate in log.
     *
     * @return o lista completa de inregistrari Bill imuabile
     */
    public List<Bill> findAllBills() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<Bill> bills = new ArrayList<>();
        String query = "SELECT * FROM log";
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(query);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int orderId = resultSet.getInt("orderid");
                String clientName = resultSet.getString("clientname");
                String productName = resultSet.getString("productname");
                int quantity = resultSet.getInt("quantity");
                double totalPrice = resultSet.getDouble("totalprice");
                LocalDateTime logDate = resultSet.getTimestamp("logdate").toLocalDateTime();
                bills.add(new Bill(id, orderId, clientName, productName, quantity, totalPrice, logDate));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "BillDAO:findAllBills " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return bills;
    }
}