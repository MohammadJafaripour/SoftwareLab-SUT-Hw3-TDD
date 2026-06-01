import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShoppingCartTest {

    @Test
    public void testAddItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);
        assertEquals(1, cart.getItemCount());
        assertEquals(50.0, cart.getTotal());
    }

    @Test
    public void testRemoveItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Pen", 5);
        boolean removed = cart.removeItem("Pen");

        assertTrue(removed);
        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getTotal());
    }


    @Test
    public void testDiscountAtBoundary_WRONG() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("A", 40);
        cart.addItem("B", 60);

        double discounted = cart.getTotalWithDiscount();

        assertEquals(90.0, discounted);
    }

    @Test
    public void testDiscountAboveThreshold() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Laptop Bag", 120);

        double discounted = cart.getTotalWithDiscount();

        assertEquals(108.0, discounted);
    }

    @Test
    @DisplayName("Adding duplicate items should increase count and total correctly")
    public void testAddDuplicateItems() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50.0);
        cart.addItem("Book", 50.0);

        assertEquals(2, cart.getItemCount(), "تعداد اقلام باید ۲ باشد.");
        assertEquals(100.0, cart.getTotal(), "مجموع قیمت باید ۱۰۰ باشد.");
    }

    @Test
    public void testUpdateItemPrice_ShouldChangePrice() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Book", 50);
        cart.updateItemPrice("Book", 80);

        assertEquals(80.0, cart.getTotal()); // باید مجموع تغییر کند
    }

    @Test
    public void testUpdateItemPrice_ShouldNotChangeCount() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Pen", 10);
        cart.updateItemPrice("Pen", 20);

        assertEquals(1, cart.getItemCount());
    }

    @Test
    public void testUpdateItemPrice_ItemNotFound_ShouldDoNothing() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Notebook", 30);
        cart.updateItemPrice("Eraser", 5);

        assertEquals(30.0, cart.getTotal());
    }

    // Empty cart 

    @Test
    @DisplayName("Empty cart should have zero items and zero total")
    public void testEmptyCart_ItemCountAndTotal() {
        ShoppingCart cart = new ShoppingCart();
        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getTotal());
    }

    @Test
    @DisplayName("Empty cart should return zero with no discount applied")
    public void testEmptyCart_NoDiscount() {
        ShoppingCart cart = new ShoppingCart();
        assertEquals(0.0, cart.getTotalWithDiscount());
    }

    //  Negative prices 

    @Test
    @DisplayName("updateItemPrice with negative price should throw IllegalArgumentException")
    public void testUpdateItemPrice_NegativePrice_ShouldThrow() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);
        assertThrows(IllegalArgumentException.class, () -> {
            cart.updateItemPrice("Book", -1);
        });
    }

    // Total == 100 

    @Test
    @DisplayName("Total exactly 100 should qualify for 10% discount")
    public void testDiscount_TotalExactly100() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Item", 100);
        assertEquals(90.0, cart.getTotalWithDiscount());
    }

    // Total below 100 

    @Test
    @DisplayName("Total below 100 should return full price without discount")
    public void testNoDiscount_TotalBelow100() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Pen", 10);
        assertEquals(10.0, cart.getTotalWithDiscount());
    }

    // Remove nonexistent item 

    @Test
    @DisplayName("Removing an item that does not exist should return false and leave cart unchanged")
    public void testRemoveItem_NotFound_ShouldReturnFalse() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Pen", 5);
        boolean removed = cart.removeItem("Eraser");
        assertFalse(removed);
        assertEquals(1, cart.getItemCount());
        assertEquals(5.0, cart.getTotal());
    }

    @Test
    @DisplayName("Removing from an empty cart should return false")
    public void testRemoveItem_EmptyCart_ShouldReturnFalse() {
        ShoppingCart cart = new ShoppingCart();
        boolean removed = cart.removeItem("Book");
        assertFalse(removed);
        assertEquals(0, cart.getItemCount());
    }

    // items with same name 

    @Test
    @DisplayName("updateItemPrice should update ALL items with the same name")
    public void testUpdateItemPrice_DuplicateNames_ShouldUpdateAll() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);
        cart.addItem("Book", 50);
        cart.updateItemPrice("Book", 30);
        assertEquals(60.0, cart.getTotal());
        assertEquals(2, cart.getItemCount());
    }

    @Test
    @DisplayName("removeItem with duplicate names should remove only the first occurrence")
    public void testRemoveItem_DuplicateNames_ShouldRemoveOnlyFirst() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Book", 50);
        cart.addItem("Book", 50);
        cart.removeItem("Book");
        assertEquals(1, cart.getItemCount());
        assertEquals(50.0, cart.getTotal());
    }

    // Large input

    @Test
    @DisplayName("Cart with 1000 items should compute correct count and total")
    public void testLargeNumberOfItems() {
        ShoppingCart cart = new ShoppingCart();
        for (int i = 0; i < 1000; i++) {
            cart.addItem("Item" + i, 1.0);
        }
        assertEquals(1000, cart.getItemCount());
        assertEquals(1000.0, cart.getTotal());
        assertEquals(900.0, cart.getTotalWithDiscount());
    }

    // check after refactoring 

    @Test
    @DisplayName("After adding and removing items, total should reflect only remaining items")
    public void testRefactoringBehavior_AddThenRemove() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Laptop", 800);
        cart.addItem("Mouse", 25);
        cart.addItem("Keyboard", 75);
        cart.removeItem("Mouse");
        assertEquals(2, cart.getItemCount());
        assertEquals(875.0, cart.getTotal());
        assertEquals(787.5, cart.getTotalWithDiscount()); 
    }

    @Test
    @DisplayName("After updating price, discount calculation should use updated total")
    public void testRefactoringBehavior_UpdateThenDiscount() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Phone", 80); 
        assertEquals(80.0, cart.getTotalWithDiscount());

        cart.updateItemPrice("Phone", 150); 
        assertEquals(135.0, cart.getTotalWithDiscount());
    }

}
