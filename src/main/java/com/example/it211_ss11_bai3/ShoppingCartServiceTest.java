package com.example.it211_ss11_bai3;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    private Product product;
    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(BigDecimal.valueOf(1000));
        product.setStock(10);

        cart = new ShoppingCart();
        cart.setUserId(100L);
        cart.setItems(new ArrayList<>());
    }

    @Test
    void addProductToCart_success() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        shoppingCartService.addProductToCart(100L, 1L, 2);

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(ShoppingCart.class);

        verify(cartRepository).save(captor.capture());

        ShoppingCart savedCart = captor.getValue();

        assertEquals(1, savedCart.getItems().size());
        assertEquals(2, savedCart.getItems().get(0).getQuantity());
    }

    @Test
    void addProductToCart_createNewCartIfNotExists() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.empty());

        shoppingCartService.addProductToCart(100L, 1L, 1);

        verify(cartRepository).save(any(ShoppingCart.class));
    }

    @Test
    void addProductToCart_shouldThrowException_whenStockNotEnough() {

        product.setStock(1);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        assertThrows(InsufficientStockException.class,
                () -> shoppingCartService.addProductToCart(100L, 1L, 5));

        verify(cartRepository, never()).save(any());
    }

    @Test
    void addProductToCart_shouldThrowException_whenQuantityInvalid() {

        assertThrows(InvalidQuantityException.class,
                () -> shoppingCartService.addProductToCart(100L, 1L, 0));

        verify(productRepository, never()).findById(any());
    }

    @Test
    void updateProductQuantity_success() {

        CartItem item = new CartItem(product, 2);
        cart.getItems().add(item);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        shoppingCartService.updateProductQuantity(100L, 1L, 5);

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(ShoppingCart.class);

        verify(cartRepository).save(captor.capture());

        ShoppingCart updatedCart = captor.getValue();

        assertEquals(5,
                updatedCart.getItems().get(0).getQuantity());
    }

    @Test
    void updateProductQuantity_shouldFail_whenStockReducedByAnotherUser() {

        CartItem item = new CartItem(product, 5);
        cart.getItems().add(item);

        // tồn kho mới chỉ còn 5
        product.setStock(5);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        assertThrows(InsufficientStockException.class,
                () -> shoppingCartService.updateProductQuantity(100L, 1L, 7));

        verify(cartRepository, never()).save(any());
    }

    @Test
    void updateProductQuantity_shouldThrowException_whenQuantityNegative() {

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        assertThrows(InvalidQuantityException.class,
                () -> shoppingCartService.updateProductQuantity(100L, 1L, -1));

        verify(cartRepository, never()).save(any());
    }

    @Test
    void removeProductFromCart_success() {

        CartItem item = new CartItem(product, 2);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        shoppingCartService.removeProductFromCart(100L, 1L);

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(ShoppingCart.class);

        verify(cartRepository).save(captor.capture());

        ShoppingCart updatedCart = captor.getValue();

        assertEquals(0, updatedCart.getItems().size());
    }

    @Test
    void removeProductFromCart_shouldStillWork_whenProductDeletedFromSystem() {

        CartItem item = new CartItem(product, 2);
        cart.getItems().add(item);

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        shoppingCartService.removeProductFromCart(100L, 1L);

        verify(cartRepository).save(any(ShoppingCart.class));
    }

    @Test
    void removeProductFromCart_shouldThrowException_whenItemNotInCart() {

        when(cartRepository.findByUserId(100L))
                .thenReturn(Optional.of(cart));

        assertThrows(CartItemNotFoundException.class,
                () -> shoppingCartService.removeProductFromCart(100L, 1L));

        verify(cartRepository, never()).save(any());
    }
}
