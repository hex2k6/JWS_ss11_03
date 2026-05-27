package re.ss11_03;

import java.util.Optional;

public interface CartRepository {

    Optional<ShoppingCart> findByUserId(
            Long userId
    );

    ShoppingCart save(
            ShoppingCart cart
    );
}