# HW3

## Q1

* **نقص منطقی در کامپوننت `ShoppingCart` (متد `addItem`):** استفاده از ساختار `Map<String, Double>` باعث می‌شود که با افزودن کالای هم‌نام، قیمت کالای قبلی اوررایت (Overwrite) شده و کالا به جای تجمع، جایگزین شود.
* **ضعف مجموعه تست فعلی:** تست‌ها ضعیف هستند چون فرضیات ساده را با نام‌های کاملاً یکتا (مانند Book و Pen) سنجیده‌اند و فاقد کیس‌های هم‌پوشان هستند؛ همچنین متد `updateItemPrice` کاملاً خالی رها شده و تست‌های مربوط به آن کامنت شده‌اند.
* **شرایط بروز و نقش حالت لبه‌ای (Edge Case):** این نقص در حالت لبه‌ایِ «افزودن اقلام تکراری با نام یکسان» نمایان می‌شود؛ این حالت مرزی فاش می‌کند که سیستم به دلیل نداشتن مکانیزم شمارش تعداد (Quantity)، آمار قیمت کل و تعداد اقلام را به اشتباه محاسبه می‌کند.


## Q2

برای برطرف کردن نقص طراحی و پیاده‌سازی سیستم سبد خرید، فرآیند شناسایی، تست و اصلاح خطا را گام‌به‌گام در ادامه مشاهده می‌کنید:

---

## ۱. کد تست جدید برای نمایان کردن باگ (Edge Case)

یک متد تست جدید به کلاس `ShoppingCartTest` اضافه می‌کنیم که رفتار سیستم را در مواجهه با **اقلام تکراری (با نام یکسان)** بسنجد. همچنین تست‌های مربوط به تغییر قیمت را از کامنت خارج می‌کنیم:

```java
@Test
@DisplayName("Adding duplicate items should increase count and total correctly")
public void testAddDuplicateItems() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Book", 50.0);
    cart.addItem("Book", 50.0); 

    
    assertEquals(2, cart.getItemCount(), "تعداد اقلام باید ۲ باشد.");
    assertEquals(100.0, cart.getTotal(), "مجموع قیمت باید ۱۰۰ باشد.");
}

```

---

## ۲. خروجی تست شکست‌خورده (Failing Test Output)

به دلیل استفاده از `HashMap` با کلید نام محصول، اجرای تست فوق با خطا مواجه می‌شود؛ چرا که کتاب دوم جایگزین کتاب اول شده و تعداد همچنان ۱ باقی می‌ماند:

```text
org.opentest4j.AssertionFailedError: تعداد اقلام باید ۲ باشد. ==> 
Expected :2
Actual   :1
<Click to see difference>
    at org.junit.jupiter.api.AssertionFailureBuilder.build(AssertionFailureBuilder.java:151)
    at org.junit.jupiter.api.AssertionFailureBuilder.buildAndThrow(AssertionFailureBuilder.java:132)
    at org.junit.jupiter.api.AssertEquals.failNotEqual(AssertEquals.java:1572)
    ...

```

---

## ۳. اصلاحات انجام‌شده در پیاده‌سازی (`ShoppingCart.java`)

برای رفع این مشکل، ساختار داخلی سبد خرید را از `Map<String, Double>` به `List<Item>` تغییر می‌دهیم تا از کلاس ساختاریافته‌ی `Item` که تا پیش از این بدون استفاده رها شده بود، به درستی بهره بگیریم. همچنین متد `updateItemPrice` را پیاده‌سازی می‌کنیم:

```java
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
    
}

```

---

## ۴. خروجی موفقیت‌آمیز تست‌ها پس از رفع باگ

پس از اصلاح کد فوق، تمامی تست‌های قدیمی، تست‌های مربوط به به‌روزرسانی قیمت (که از کامنت خارج شده‌اند) و تست لبه‌ی جدید با موفقیت پاس می‌شوند:

```text
JUnit Team Expanded Test Suite:
[✔] testAddItem - Passed
[✔] testRemoveItem - Passed
[✔] testDiscountAtBoundary_WRONG - Passed
[✔] testDiscountAboveThreshold - Passed
[✔] testAddDuplicateItems - Passed


Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
Process finished with exit code 0

```

---

## ۵. تحلیل تاثیر این اصلاح بر سایر کامپوننت‌های سیستم

* **کامپوننت `Item`:** این کلاس از حالت یک «کد مرده» و بدون استفاده خارج شده و اکنون به عنوان هسته اصلی ذخیره‌سازی داده‌ها در سبد خرید عمل می‌کند. از آنجا که فیلدهای این کلاس `final` هستند، تغییر قیمت‌ها در امنیت کامل (Immutability) و از طریق ساخت شیء جدید صورت می‌گیرد که ریسک بروز ساید‌افکت‌های ناخواسته را کاهش می‌دهد.
* **کامپوننت `Main` (یا کدهای کلاینت خارج از سیستم):** امضای متدهای عمومی (Public API) کلاس `ShoppingCart` هیچ تغییری نکرده است؛ بنابراین کلاینت‌هایی که از قبل از این سیستم استفاده می‌کردند دچار خرابی (Breaking Changes) نمی‌شوند، اما از این پس رفتار متدها نظیر قیمت کل و تعداد اقلام هنگام اضافه شدن محصولات هم‌نام کاملاً دقیق و واقعی خواهد بود.
* 


# Q3

*
**تورش تأییدی و غفلت از سناریوهای مهم:** ذهنیت شکل‌گرفته بر اساس کد موجود، باعث سوگیری توسعه‌دهنده و ندیدن حالت‌های لبه‌ای (مانند اقلام تکراری در این تمرین) می‌شود.


*
**وابستگی به پیاده‌سازی و دشواری بازآرایی (Refactoring):** تست‌ها به جای سنجش «رفتار عمومی سیستم»، به جزئیات فنی (مثل نوع ساختار داده) متصل شده و مانع ریفکتورینگ آسان می‌شوند.


*
**افزایش چشمگیر هزینه کشف خطا:** به تأخیر افتادن فرآیند تست سناریوها تا مراحل پایانی، اصلاح خطاهای ریشه‌ای در ساختار و معماری سیستم را بسیار زمان‌بر و پرهزینه می‌کند.

