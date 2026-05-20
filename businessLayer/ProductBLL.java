package businessLayer;

import model.Product;
import dataAccessLayer.ProductDAO;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Clasa din stratul Business Logic responsabila de actiunile
 * si validarile ce privesc entitatea Product.
 */
public class ProductBLL {
    private ProductDAO productDAO;

    public ProductBLL() {
        productDAO = new ProductDAO();
    }

    public Product findProductById(int id) {
        Product product = productDAO.findById(id);
        if (product == null) {
            throw new NoSuchElementException("Produsul cu id-ul " + id + " nu a fost gasit");
        }
        return product;
    }

    public List<Product> findAllProducts() {
        List<Product> products = productDAO.findAll();
        if (products == null || products.isEmpty()) {
            throw new NoSuchElementException("Nu exista produse in baza de date");
        }
        return products;
    }

    /**
     * Exemplu de procesare a unei Liste folosind Stream API si Lambda Expressions.
     * Filtreaza lista completa de produse pentru a le returna doar pe cele cu stoc disponibil.
     *
     * @return lista de produse in stoc (stock > 0)
     */
    public List<Product> getAvailableProducts() {
        List<Product> allProducts = findAllProducts();

        return allProducts.stream()
                .filter(product -> product.getStock() > 0)
                .collect(java.util.stream.Collectors.toList());
    }

    public void insertProduct(Product product) {
        validateData(product);
        productDAO.insert(product);
    }

    public void updateProduct(Product product) {
        validateData(product);
        productDAO.update(product);
    }

    public void deleteProduct(int id) {
        findProductById(id);
        productDAO.delete(id);
    }

    private void validateData(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Numele produsului nu poate fi gol");
        }
        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Pretul trebuie sa fie mai mare decat 0");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Stocul nu poate fi negativ");
        }
    }
}