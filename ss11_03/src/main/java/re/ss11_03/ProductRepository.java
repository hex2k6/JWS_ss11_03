package re.ss11_03;

public interface ProductRepository {

    Product findById(Long id);

    void save(Product product);
}