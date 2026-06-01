import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    // تغییر ساختار داده به لیستی از شیء Item برای پشتیبانی از اقلام تکراری
    private List<Item> items = new ArrayList<>();

    public void addItem(String name, double price) {
        items.add(new Item(name, price));
    }

    public boolean removeItem(String name) {
        // حذف اولین قلم یافت شده با این نام (یا تغییر به removeIf برای حذف همه)
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return items.remove(item);
            }
        }
        return false;
    }

    public double getTotal() {
        double total = 0.0;
        for (Item item : items) {
            total += item.getPrice();
        }
        return total;
    }

    public double getTotalWithDiscount() {
        double total = getTotal();
        if (total >= 100) {
            return total * 0.9;
        }
        return total;
    }

    public int getItemCount() {
        return items.size();
    }

    // پیاده‌سازی متد ناقص قبلی با جایگزینی شیء جدید (به دلیل Final بودن فیلدهای Item)
    public void updateItemPrice(String itemName, double newPrice) {

        // جلوگیری از ورود قیمت‌های نامعتبر
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        // جستجو برای آیتم‌های تطابق‌یافته و به‌روزرسانی قیمت آن‌ها
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equals(itemName)) {
                items.set(i, new Item(itemName, newPrice));
            }
        }
    }
}