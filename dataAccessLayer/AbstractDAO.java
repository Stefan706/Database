package dataAccessLayer;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clasa generica AbstractDAO care implementeaza operatiile fundamentale CRUD.
 * Foloseste intensiv tehnici de reflexie (Java Reflection) pentru inspectarea
 * claselor de tip Model si generarea dinamica a interogarilor SQL pe PostgreSQL.
 *
 * @param <T> Tipul modelului de date pe care opereaza clasa DAO mostenitoare.
 */
public class AbstractDAO<T> {
    protected static final Logger LOGGER = Logger.getLogger(AbstractDAO.class.getName());
    private final Class<T> type;

    /**
     * Constructorul clasei generice. Determina dinamic, la runtime,
     * clasa exacta pasata ca parametru generic (T).
     */
    @SuppressWarnings("unchecked")
    public AbstractDAO() {
        this.type = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    private String getTableName() {
        String name = type.getSimpleName().toLowerCase();
        if (name.equals("order")) {
            return "orders";
        }
        return name;
    }

    private String createSelectQuery(String field) {
        return "SELECT * FROM " + getTableName() + " WHERE " + field.toLowerCase() + " = ?";
    }

    private String createSelectAllQuery() {
        return "SELECT * FROM " + getTableName();
    }

    /**
     * Construieste interogarea de INSERT utilizand Stream API pe Array-uri.
     * Sari peste primul field (id), extrage numele si le uneste prin virgula.
     */
    private String createInsertQuery() {
        Field[] fields = type.getDeclaredFields();

        String columns = java.util.Arrays.stream(fields)
                .skip(1)
                .map(field -> field.getName().toLowerCase())
                .collect(java.util.stream.Collectors.joining(", "));

        String values = java.util.Arrays.stream(fields)
                .skip(1)
                .map(field -> "?")
                .collect(java.util.stream.Collectors.joining(", "));

        return "INSERT INTO " + getTableName() + " (" + columns + ") VALUES (" + values + ")";
    }

    private String createUpdateQuery() {
        StringBuilder sb = new StringBuilder();
        sb.append("UPDATE ").append(getTableName()).append(" SET ");
        Field[] fields = type.getDeclaredFields();
        for (int i = 1; i < fields.length; i++) {
            sb.append(fields[i].getName().toLowerCase()).append(" = ?");
            if (i < fields.length - 1) sb.append(", ");
        }
        sb.append(" WHERE ").append(fields[0].getName().toLowerCase()).append(" = ?");
        return sb.toString();
    }

    private String createDeleteQuery() {
        return "DELETE FROM " + getTableName() + " WHERE id = ?";
    }

    public List<T> findAll() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(createSelectAllQuery());
            resultSet = statement.executeQuery();
            return createObjects(resultSet);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:findAll " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return new ArrayList<>();
    }

    public T findById(int id) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(createSelectQuery("id"));
            statement.setInt(1, id);
            resultSet = statement.executeQuery();
            List<T> results = createObjects(resultSet);
            if (results != null && !results.isEmpty()) {
                return results.get(0);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:findById " + e.getMessage());
        } finally {
            ConnectionFactory.close(resultSet);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    public T insert(T t) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(createInsertQuery(), Statement.RETURN_GENERATED_KEYS);
            Field[] fields = type.getDeclaredFields();
            int parameterIndex = 1;
            for (int i = 1; i < fields.length; i++) {
                fields[i].setAccessible(true);
                statement.setObject(parameterIndex++, fields[i].get(t));
            }
            statement.executeUpdate();
            generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                int insertedId = generatedKeys.getInt(1);
                for (Field field : fields) {
                    if (field.getName().equalsIgnoreCase("id")) {
                        field.setAccessible(true);
                        field.set(t, insertedId);
                        break;
                    }
                }
            }
            return t;
        } catch (SQLException | IllegalAccessException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:insert " + e.getMessage());
        } finally {
            ConnectionFactory.close(generatedKeys);
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    public T update(T t) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(createUpdateQuery());
            Field[] fields = type.getDeclaredFields();
            int parameterIndex = 1;
            for (int i = 1; i < fields.length; i++) {
                fields[i].setAccessible(true);
                statement.setObject(parameterIndex++, fields[i].get(t));
            }
            fields[0].setAccessible(true);
            statement.setObject(parameterIndex, fields[0].get(t));
            statement.executeUpdate();
            return t;
        } catch (SQLException | IllegalAccessException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:update " + e.getMessage());
        } finally {
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
        return null;
    }

    public void delete(int id) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = ConnectionFactory.getConnection();
            statement = connection.prepareStatement(createDeleteQuery());
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, type.getName() + "DAO:delete " + e.getMessage());
        } finally {
            ConnectionFactory.close(statement);
            ConnectionFactory.close(connection);
        }
    }

    private List<T> createObjects(ResultSet resultSet) {
        List<T> list = new ArrayList<>();
        try {
            while (resultSet.next()) {
                T instance = type.getDeclaredConstructor().newInstance();
                for (Field field : type.getDeclaredFields()) {
                    String fieldName = field.getName();
                    Object value = resultSet.getObject(fieldName.toLowerCase());
                    PropertyDescriptor propertyDescriptor = new PropertyDescriptor(fieldName, type);
                    Method method = propertyDescriptor.getWriteMethod();
                    method.invoke(instance, value);
                }
                list.add(instance);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}