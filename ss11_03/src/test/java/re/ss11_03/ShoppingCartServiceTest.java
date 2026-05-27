package re.ss11_03;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShoppingCartServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    @Captor
    private ArgumentCaptor<ShoppingCart> cartCaptor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // 1. Happy Path - thêm sản phẩm thành công
    @Test
    void shouldAddProductToCartSuccessfully() {

        Product product =
                new Product(1L,
                        "Laptop",
                        2000,
                        10);

        ShoppingCart cart =
                new ShoppingCart(100L);

        when(productRepository.findById(1L))
                .thenReturn(product);

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ShoppingCart result =
                shoppingCartService.addProductToCart(
                        100L,
                        1L,
                        2
                );

        assertThat(result.getItems())
                .hasSize(1);

        assertThat(result.getItems().get(0)
                .getQuantity())
                .isEqualTo(2);

        verify(cartRepository)
                .save(cartCaptor.capture());

        assertThat(cartCaptor.getValue()
                .getItems())
                .hasSize(1);
    }

    // 2. Happy Path - cập nhật số lượng thành công
    @Test
    void shouldUpdateProductQuantitySuccessfully() {

        Product product =
                new Product(1L,
                        "Laptop",
                        2000,
                        10);

        ShoppingCart cart =
                new ShoppingCart(100L);

        cart.addItem(
                new CartItem(1L, 2)
        );

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        when(productRepository.findById(1L))
                .thenReturn(product);

        when(cartRepository.save(any()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ShoppingCart result =
                shoppingCartService
                        .updateProductQuantity(
                                100L,
                                1L,
                                5
                        );

        assertThat(result.getItems()
                .get(0)
                .getQuantity())
                .isEqualTo(5);

        verify(cartRepository)
                .save(cart);
    }

    // 3. Happy Path - xóa sản phẩm thành công
    @Test
    void shouldRemoveProductSuccessfully() {

        ShoppingCart cart =
                new ShoppingCart(100L);

        cart.addItem(
                new CartItem(1L, 2)
        );

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ShoppingCart result =
                shoppingCartService.removeProductFromCart(
                        100L,
                        1L
                );

        assertThat(result.getItems())
                .isEmpty();

        verify(cartRepository)
                .save(cart);
    }

    // 4. quantity <= 0
    @Test
    void shouldThrowExceptionWhenQuantityInvalid() {

        assertThatThrownBy(() ->
                shoppingCartService
                        .addProductToCart(
                                100L,
                                1L,
                                0
                        ))
                .isInstanceOf(
                        IllegalArgumentException.class
                )
                .hasMessage(
                        "Quantity must be positive"
                );

        verify(cartRepository,
                never())
                .save(any());
    }

    // 5. product not found
    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById(1L))
                .thenReturn(null);

        assertThatThrownBy(() ->
                shoppingCartService
                        .addProductToCart(
                                100L,
                                1L,
                                2
                        ))
                .isInstanceOf(
                        IllegalArgumentException.class
                )
                .hasMessage(
                        "Product not found"
                );

        verify(cartRepository,
                never())
                .save(any());
    }

    // 6. không đủ tồn kho
    @Test
    void shouldThrowExceptionWhenStockNotEnough() {

        Product product =
                new Product(1L,
                        "Laptop",
                        2000,
                        2);

        ShoppingCart cart =
                new ShoppingCart(100L);

        when(productRepository.findById(1L))
                .thenReturn(product);

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        assertThatThrownBy(() ->
                shoppingCartService
                        .addProductToCart(
                                100L,
                                1L,
                                5
                        ))
                .isInstanceOf(
                        IllegalStateException.class
                )
                .hasMessageContaining(
                        "Not enough stock"
                );

        verify(cartRepository,
                never())
                .save(any());
    }

    // 7. stock thay đổi do user khác mua
    @Test
    void shouldFailWhenStockReducedByAnotherUser() {

        Product product =
                new Product(1L,
                        "Laptop",
                        2000,
                        2);

        ShoppingCart cart =
                new ShoppingCart(100L);

        cart.addItem(
                new CartItem(1L, 5)
        );

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        when(productRepository.findById(1L))
                .thenReturn(product);

        assertThatThrownBy(() ->
                shoppingCartService
                        .updateProductQuantity(
                                100L,
                                1L,
                                7
                        ))
                .isInstanceOf(
                        IllegalStateException.class
                )
                .hasMessageContaining(
                        "Not enough stock"
                );

        verify(cartRepository,
                never())
                .save(any());
    }

    // 8. tự tạo cart nếu chưa có
    @Test
    void shouldCreateCartIfNotExists() {

        Product product =
                new Product(1L,
                        "Laptop",
                        2000,
                        10);

        when(productRepository.findById(1L))
                .thenReturn(product);

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.empty());

        when(cartRepository.save(any()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ShoppingCart result =
                shoppingCartService
                        .addProductToCart(
                                100L,
                                1L,
                                2
                        );

        assertThat(result.getUserId())
                .isEqualTo(100L);

        assertThat(result.getItems())
                .hasSize(1);
    }

    // 9. xóa sản phẩm khỏi cart dù product bị xóa khỏi DB
    @Test
    void shouldRemoveProductEvenIfDeletedInSystem() {

        ShoppingCart cart =
                new ShoppingCart(100L);

        cart.addItem(
                new CartItem(1L, 2)
        );

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ShoppingCart result =
                shoppingCartService
                        .removeProductFromCart(
                                100L,
                                1L
                        );

        assertThat(result.getItems())
                .isEmpty();

        verify(cartRepository)
                .save(cart);
    }

    // 10. cart không tồn tại
    @Test
    void shouldThrowExceptionWhenCartNotFound() {

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                shoppingCartService
                        .updateProductQuantity(
                                100L,
                                1L,
                                3
                        ))
                .isInstanceOf(
                        IllegalArgumentException.class
                )
                .hasMessageContaining(
                        "Cart not found"
                );
    }
}