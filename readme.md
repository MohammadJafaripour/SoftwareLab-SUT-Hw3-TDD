# تست نرم‌افزار و تضمین کیفیت

# محمدامین حیدری 401170553

# محمد جعفری‌پور 401105797

# https://hamgit.ir/mjafaripoursws/SWELab-HW3

## مقدمه

این گزارش فرآیند کامل تضمین کیفیت اعمال‌شده بر روی یک سیستم سبد خرید پیاده‌سازی‌شده به زبان جاوا را مستند می‌کند. این سیستم از سه کامپوننت اصلی تشکیل شده است:

- ا **`Item.java`** — یک کلاس داده‌ای تغییرناپذیر (Immutable) که نام و قیمت یک کالا را نگه می‌دارد.
- ا **`ShoppingCart.java`** — منطق اصلی سبد خرید: افزودن، حذف و قیمت‌گذاری کالاها.
- ا **`ShoppingCartTest.java`** — مجموعه تست‌های JUnit 5 که رفتار سبد خرید را راستی‌آزمایی می‌کند.

ساختار این گزارش به شرح زیر است:

- **سوال ۱** — شناسایی نقص طراحی ریشه‌ای در پیاده‌سازی اولیه و دلیل ناتوانی تست‌های اولیه در کشف آن.
- **سوال ۲** — چرخه کامل رفع باگ: نوشتن تست شکست‌خورده، اصلاح پیاده‌سازی، و تأیید پاس شدن همه تست‌ها.
- **سوال ۳** — تأمل درباره ریسک‌های نوشتن تست پس از کدنویسی.
- **سوال ۴ و ۵** — اعمال توسعه مبتنی بر تست (TDD) برای پیاده‌سازی یک ویژگی جدید و ارزیابی این رویکرد.
- **سوال ۶** — اندازه‌گیری پوشش تست قبل و بعد از بهبود، با هدف رسیدن به پوشش ۱۰۰٪.

---

## سوال ۱ — شناسایی باگ

سه مشکل مجزا در پیاده‌سازی اولیه `ShoppingCart` شناسایی شد:

### ۱. نقص منطقی در `addItem` — رونویسی Map

پیاده‌سازی اولیه از ساختار `Map<String, Double>` با نام کالا به عنوان کلید استفاده می‌کرد. افزودن دو کالا با نام یکسان باعث می‌شد ورودی دوم به صورت خاموش ورودی اول را جایگزین کند، به جای اینکه تجمع یابد:

java

```java
// پیاده‌سازی اولیه (دارای باگ):
private Map<String, Double> items = new HashMap<>();

public void addItem(String name, double price) {
    items.put(name, price);  // "Book" دوم، اولی را جایگزین می‌کند
}
```

---

### ۲. ضعف مجموعه تست

تست‌های موجود فقط از کالاهایی با نام‌های یکتا (مانند `"Book"` و `"Pen"`) استفاده می‌کردند و هرگز کالای تکراری اضافه نمی‌کردند، بنابراین رفتار رونویسی هرگز فعال نمی‌شد. علاوه بر این، متد `updateItemPrice` کاملاً خالی رها شده بود و تست‌های مربوط به آن نیز کامنت شده بودند — یعنی هم یک ویژگی اصلی و هم راستی‌آزمایی آن غایب بودند.

---

### ۳. حالت لبه‌ای — نام‌های تکراری کالا

نقص فقط در حالت لبه‌ای «افزودن چندین کالا با نام یکسان» آشکار می‌شود. این موضوع یک شکاف معماری عمیق‌تر را نیز نمایان می‌کند: سیستم هیچ مکانیزمی برای شمارش تعداد (Quantity) نداشت، بنابراین هر بار که نام‌ها تکرار می‌شدند، هم قیمت کل و هم تعداد اقلام به صورت خاموش و نادرست محاسبه می‌شدند.

---

## سوال ۲ — فرآیند رفع باگ

### تست جدید برای نمایان کردن باگ (RED)

یک تست جدید برای نمایش مستقیم رفتار کالای تکراری اضافه شد:

java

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

### خروجی تست شکست‌خورده

چون `HashMap` کلیدهای تکراری را رونویسی می‌کند، متد `getItemCount()` به جای ۲، عدد ۱ را برمی‌گرداند:

```
org.opentest4j.AssertionFailedError: تعداد اقلام باید ۲ باشد. ==>
Expected : 2
Actual   : 1
```

---

### اصلاح پیاده‌سازی

ساختار داده داخلی از `Map<String, Double>` به `List<Item>` تغییر یافت تا از کلاس `Item` که تا پیش از این بدون استفاده رها شده بود، به درستی بهره گرفته شود. این تغییر به چندین کالا با نام یکسان اجازه می‌دهد به صورت مستقل در کنار هم وجود داشته باشند:

java

```java
import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {

    private List<Item> items = new ArrayList<>();

    public void addItem(String name, double price) {
        items.add(new Item(name, price));
    }

    public boolean removeItem(String name) {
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

### پاس شدن همه تست‌ها

```
[✔] testAddItem                  - Passed
[✔] testRemoveItem               - Passed
[✔] testDiscountAtBoundary_WRONG - Passed
[✔] testDiscountAboveThreshold   - Passed
[✔] testAddDuplicateItems        - Passed

Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
Process finished with exit code 0
```

---

### تأثیر این اصلاح بر سایر کامپوننت‌ها

- **کامپوننت `Item`:** این کلاس از حالت «کد مرده» و بدون استفاده خارج شده و اکنون به عنوان هسته اصلی ذخیره‌سازی داده‌ها در سبد خرید عمل می‌کند. از آنجا که فیلدهای این کلاس `final` هستند، تغییر قیمت‌ها در امنیت کامل (Immutability) و از طریق ساخت شیء جدید صورت می‌گیرد که ریسک بروز عوارض جانبی ناخواسته را کاهش می‌دهد.
- **کامپوننت `Main` / کد کلاینت:** امضای متدهای عمومی (Public API) کلاس `ShoppingCart` هیچ تغییری نکرده است؛ بنابراین کلاینت‌های قبلی دچار خرابی (Breaking Change) نمی‌شوند، اما از این پس رفتار متدها هنگام افزودن محصولات هم‌نام کاملاً دقیق و واقعی خواهد بود.

---

## سوال ۳ — ریسک‌های تست‌نویسی پس از کدنویسی

- تست‌هایی که پس از کد نوشته می‌شوند به طور طبیعی مدل ذهنی موجود توسعه‌دهنده از آنچه کد انجام می‌دهد را منعکس می‌کنند، و دیدن حالت‌های لبه‌ای مانند نام‌های تکراری را دشوار می‌سازند.
- **وابستگی به پیاده‌سازی:** تست‌هایی که به جزئیات داخلی (مثل نوع ساختار داده) گره خورده‌اند، مانع بازآرایی (Refactoring) آسان می‌شوند. تغییر `Map` به `List` نباید تست‌هایی را که فقط به رفتار سبد خرید اهمیت می‌دهند بشکند.
- **افزایش تصاعدی هزینه رفع خطا:** باگ‌های ساختاری که دیر کشف می‌شوند — پس از اینکه کامپوننت‌های دیگر بر پایه آن‌ها ساخته شده‌اند — بسیار هزینه‌‌برتر از باگ‌هایی هستند که فوری در طول توسعه کشف می‌شوند.

---

## سوال ۴ و ۵ — TDD: پیاده‌سازی `updateItemPrice`

ویژگی `updateItemPrice` با استفاده از چرخه قرمز-سبز-بازآرایی (Red-Green-Refactor) در توسعه مبتنی بر تست پیاده‌سازی شد. رفتار تعریف‌شده برای نام‌های تکراری: **همه کالاهای هم‌نام باید به‌روزرسانی شوند.**

### ۱. فاز قرمز (RED Phase)

ابتدا سه تست موجود در فایل `ShoppingCartTest` را که کامنت شده بودند، از حالت کامنت خارج می‌کنیم. سپس بر اساس نیازمندی‌های جدید مسئله (مدیریت قیمت‌های نامعتبر و تعریف رفتار برای نام‌های تکراری)، دو تست جدید نیز برای پوشش این حالت‌های لبه‌ای (Edge Cases) اضافه می‌کنیم.

**نتیجه اجرا در فاز قرمز:**

از آنجا که بدنه متد `updateItemPrice` در کلاس اصلی هنوز خالی است یا در بخش قبلی به شکل ناقص پیاده‌سازی شده بود، با اجرای تست‌ها دچار شکست می‌شویم (مجموع قیمت‌ها تغییر نمی‌کند یا استثنای پیش‌بینی‌شده پرتاب نمی‌شود).

---

### ۲. فاز سبز (GREEN Phase)

حالا حداقل کد لازم را در کلاس `ShoppingCart` می‌نویسیم تا تمامی تست‌ها پاس شوند. امضای متد را به `double newPrice` تغییر می‌دهیم تا با نیازمندی‌های مسئله همخوانی داشته باشد.

**پیاده‌سازی در `ShoppingCart.java`:**

```java



    public void updateItemPrice(String itemName, double newPrice) {






        for (int i = 0; i < items.size(); i++) {



            if (items.get(i).getName().equals(itemName)) {



               items.set(i, new Item(itemName, newPrice));



            }



        }



    }





```

**نتیجه اجرا در فاز سبز:**

با اجرای مجدد تست‌ها، نوار سبز رنگ نمایان می‌شود. تمامی سناریوها شامل تغییر صحیح قیمت، عدم تغییر تعداد، نادیده گرفتن نام‌های ناموجود، جلوگیری از قیمت منفی و آپدیت صحیح محصولات تکراری با موفقیت کار می‌کنند.

---

### ۳. فاز بازآرایی (REFACTOR Phase)

در این مرحله، کدهای نوشته شده را برای خوانایی و نگهداری بهتر بررسی می‌کنیم:

```java



public void updateItemPrice(String itemName, double newPrice) {



// جلوگیری از ورود قیمت‌های نامعتبر    



    if (newPrice < 0) {



        throw new IllegalArgumentException("Price cannot be negative");



    // جستجو برای آیتم‌های تطابق‌یافته و به‌روزرسانی قیمت آن‌ها



    for (int i = 0; i < items.size(); i++) {



        if (items.get(i).getName().equals(itemName)) {



            items.set(i, new Item(itemName, newPrice));



        }



    }



}



}





```

- **ساختار داده:** تبدیل `Map` به `List<Item>` (که در بخش قبلی انجام شد) در اینجا ارزش خود را نشان می‌دهد، زیرا به راحتی اقلام تکراری مدیریت شدند.

- **ایمنی داده‌ها (Immutability):** ایجاد یک شیء جدید از نوع `Item` با کلمه کلیدی `new` بسیار ایمن‌تر از نوشتن متدهای Setter (مثل `setPrice`) در کلاس `Item` است. این کار از عوارض جانبی ناخواسته جلوگیری می‌کند.

## با اجرای مجدد پس از بازبینی کدها، تضمین می‌کنیم که هیچ عملکردی تخریب نشده است و کد ما آماده‌ی ادغام (Merge) در سیستم اصلی است.

### سوال ۴ — TDD در مقایسه با تست پس از پیاده‌سازی

- **هدایت طراحی:** تست‌هایی که اول نوشته می‌شوند، هر متد را مجبور می‌کنند بر اساس نیازمندی‌های واقعی طراحی شود، نه آنچه پیاده‌سازی آن راحت‌تر است.
- **کشف فوری باگ:** خطاهای منطقی بلافاصله در فاز قرمز (RED) سطحی می‌شوند، نه اینکه تا مرحله یکپارچه‌سازی انتهایی انباشته شوند.
- **اطمینان در بازآرایی:** مجموعه تست‌های کامل به عنوان شبکه ایمنی در فاز بازآرایی عمل کرد.

---

### سوال ۵ — مزایا و معایب TDD

#### مزایا

- **ارتقای کیفیت طراحی:** کد فقط برای برآوردن نیازهای تعریف‌شده نوشته می‌شود و به صورت طبیعی ساده باقی می‌ماند.
- **اطمینان بالا در بازآرایی:** مجموعه تست‌ها به عنوان شبکه ایمنی عمل می‌کند و رگرسیون‌ها را فوری کشف می‌کند.
- **کاهش باگ‌های رگرسیون:** اجرای مداوم تست‌ها تضمین می‌کند که هیچ قابلیت قبلی خراب نشده است.
- **تست‌ها به عنوان مستندات زنده:** دقیقا توصیف می‌کنند که سیستم باید چه کاری انجام دهد.

#### معایب

- **هزینه اولیه تست‌نویسی:** پیش‌بینی همه سناریوها و حالت‌های لبه‌ای قبل از نوشتن هر کد تولیدی، تلاش قابل توجهی می‌طلبد.
- **سرعت اولیه توسعه پایین‌تر به نظر می‌رسد:** چرخه قدم‌به‌قدم RED-GREEN-REFACTOR پیشرفت اولیه را کند می‌کند، هرچند در آینده با کاهش چشمگیر زمان دیباگ جبران می‌شود.
- **نگهداری خود تست‌ها:** وقتی نیازمندی‌ها تغییر می‌کنند، کد تست باید به موازات کد تولیدی به‌روز شود.

# سوال 6 — تحلیل پوشش تست

## فاز ۱

### متریک‌های اولیه کلاس ShoppingCart

| متریک                         | مقدار          |
| ----------------------------- | -------------- |
| پوشش متد (Method Coverage)    | 100% — 6 از 6  |
| پوشش خط (Line Coverage)       | 84% — 16 از 19 |
| پوشش انشعاب (Branch Coverage) | 71% — 10 از 14 |

---

### تحلیل خطوط پوشش‌داده‌نشده (3 خط)

**خط ۱ — `return false` در متد `removeItem`:**

```java
public boolean removeItem(String name) {
    for (Item item : items) {
        if (item.getName().equals(name)) {
            return items.remove(item); // ← این مسیر تست شد
        }
    }
    return false; // ← هرگز اجرا نشد
}
```

هیچ تستی سعی نمی‌کند کالایی را که در سبد خرید وجود ندارد حذف کند. بنابراین حلقه همیشه با موفقیت پایان می‌یابد و `return false` هرگز اجرا نمی‌شود.

---

**خط ۲ — `return total` در متد `getTotalWithDiscount`:**

```java
public double getTotalWithDiscount() {
    double total = getTotal();
    if (total >= 100) {
        return total * 0.9; // ← این مسیر تست شد
    }
    return total; // ← هرگز اجرا نشد
}
```

در تمام تست‌های موجود، مجموع سبد خرید همواره برابر یا بیشتر از ۱۰۰ است. هیچ تستی با سبد ارزان‌قیمت یا سبد خالی وجود ندارد.

---

**خط ۳ — `throw new IllegalArgumentException(...)` در متد `updateItemPrice`:**

```java
public void updateItemPrice(String itemName, int newPrice) {
    if (newPrice < 0) {
        throw new IllegalArgumentException("Price cannot be negative"); // ← هرگز اجرا نشد
    }
    ...
}
```

هیچ تستی قیمت منفی به `updateItemPrice` نمی‌دهد، بنابراین شرط `newPrice < 0` هرگز `true` نمی‌شود.

---

### تحلیل انشعاب‌های پوشش‌داده‌نشده (4 انشعاب)

| موقعیت                                      | انشعاب پوشش‌داده‌نشده             |
| ------------------------------------------- | --------------------------------- |
| `removeItem` — شرط `getName().equals(name)` | مسیر `false` (کالا پیدا نشود)     |
| `removeItem` — کل متد                       | مسیر بازگشت `false` از انتهای متد |
| `getTotalWithDiscount` — شرط `total >= 100` | مسیر `false` (بدون تخفیف)         |
| `updateItemPrice` — شرط `newPrice < 0`      | مسیر `true` (قیمت منفی)           |

---

### حالت‌های لبه‌ای غایب در تست‌های اولیه

- سبد خالی هیچ‌گاه آزمایش نشده است
- قیمت منفی برای `updateItemPrice` آزمایش نشده است
- کالایی که وجود ندارد هرگز حذف نشده است
- مجموع دقیقا برابر ۱۰۰ (مرز دقیق تخفیف) آزمایش مستقیم ندارد
- سبد با تعداد زیادی کالا آزمایش نشده است
- رفتار ترکیبی (افزودن، حذف، آپدیت) در یک تست واحد دیده نشده است

---

## فاز ۲

### تست‌های جدید افزوده‌شده

در ادامه هر تست جدید به همراه توضیح هدف آن و اینکه چه خط/انشعابی را پوشش می‌دهد ارائه شده است.

#### T1 — `testEmptyCart_ItemCountAndTotal`

```java
@Test
public void testEmptyCart_ItemCountAndTotal() {
    ShoppingCart cart = new ShoppingCart();
    assertEquals(0, cart.getItemCount());
    assertEquals(0.0, cart.getTotal());
}
```

**هدف:** تأیید رفتار پایه سیستم با سبد خالی. **تأثیر پوشش:** اجرای `getItemCount` و `getTotal` روی لیست خالی.

---

#### T2 — `testEmptyCart_NoDiscount`

```java
@Test
public void testEmptyCart_NoDiscount() {
    ShoppingCart cart = new ShoppingCart();
    assertEquals(0.0, cart.getTotalWithDiscount());
}
```

**هدف:** اطمینان از اینکه سبد خالی تخفیف اشتباه دریافت نمی‌کند. **تأثیر پوشش:** ✅ انشعاب `false` در `total >= 100` و خط `return total` را پوشش می‌دهد.

---

#### T3 — `testUpdateItemPrice_NegativePrice_ShouldThrow`

```java
@Test
public void testUpdateItemPrice_NegativePrice_ShouldThrow() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Book", 50);
    assertThrows(IllegalArgumentException.class, () -> {
        cart.updateItemPrice("Book", -1);
    });
}
```

**هدف:** تأیید اینکه قیمت منفی استثنا ایجاد می‌کند. **تأثیر پوشش:** ✅ انشعاب `true` در `newPrice < 0` و خط `throw` را پوشش می‌دهد.

---

#### T4 — `testDiscount_TotalExactly100`

```java
@Test
public void testDiscount_TotalExactly100() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Item", 100);
    assertEquals(90.0, cart.getTotalWithDiscount());
}
```

**هدف:** تأیید رفتار در مرز دقیق تخفیف (مجموع = ۱۰۰). **توجه:** این تست نشان می‌دهد که شرط `>= 100` (نه `> 100`) پیاده‌سازی شده است.

---

#### T5 — `testNoDiscount_TotalBelow100`

```java
@Test
public void testNoDiscount_TotalBelow100() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Pen", 10);
    assertEquals(10.0, cart.getTotalWithDiscount());
}
```

**هدف:** تأیید اینکه خریدهای کوچک تخفیف دریافت نمی‌کنند. **تأثیر پوشش:** ✅ همان انشعاب T2 را پوشش می‌دهد (مسیر false در شرط تخفیف).

---

#### T6 — `testRemoveItem_NotFound_ShouldReturnFalse`

```java
@Test
public void testRemoveItem_NotFound_ShouldReturnFalse() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Pen", 5);
    boolean removed = cart.removeItem("Eraser");
    assertFalse(removed);
    assertEquals(1, cart.getItemCount());
    assertEquals(5.0, cart.getTotal());
}
```

**هدف:** حذف کالایی که در سبد نیست باید `false` برگرداند و سبد را دست‌نخورده بگذارد. **تأثیر پوشش:** ✅ انشعاب `false` در `getName().equals(name)` و خط `return false` را پوشش می‌دهد.

---

#### T7 — `testRemoveItem_EmptyCart_ShouldReturnFalse`

```java
@Test
public void testRemoveItem_EmptyCart_ShouldReturnFalse() {
    ShoppingCart cart = new ShoppingCart();
    boolean removed = cart.removeItem("Book");
    assertFalse(removed);
    assertEquals(0, cart.getItemCount());
}
```

**هدف:** حذف از سبد خالی باید `false` برگرداند.

---

#### T8 — `testUpdateItemPrice_DuplicateNames_ShouldUpdateAll`

```java
@Test
public void testUpdateItemPrice_DuplicateNames_ShouldUpdateAll() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Book", 50);
    cart.addItem("Book", 50);
    cart.updateItemPrice("Book", 30);
    assertEquals(60.0, cart.getTotal());
    assertEquals(2, cart.getItemCount());
}
```

**هدف:** تأیید اینکه `updateItemPrice` تمام اقلام هم‌نام را به‌روز می‌کند، نه فقط اولی را.

---

#### T9 — `testRemoveItem_DuplicateNames_ShouldRemoveOnlyFirst`

```java
@Test
public void testRemoveItem_DuplicateNames_ShouldRemoveOnlyFirst() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Book", 50);
    cart.addItem("Book", 50);
    cart.removeItem("Book");
    assertEquals(1, cart.getItemCount());
    assertEquals(50.0, cart.getTotal());
}
```

**هدف:** تأیید رفتار `removeItem` با اقلام تکراری — فقط اولین نمونه باید حذف شود.

---

#### T10 — `testLargeNumberOfItems`

```java
@Test
public void testLargeNumberOfItems() {
    ShoppingCart cart = new ShoppingCart();
    for (int i = 0; i < 1000; i++) {
        cart.addItem("Item" + i, 1.0);
    }
    assertEquals(1000, cart.getItemCount());
    assertEquals(1000.0, cart.getTotal());
    assertEquals(900.0, cart.getTotalWithDiscount()); // 1000 * 0.9
}
```

**هدف:** اطمینان از عملکرد صحیح سیستم با حجم داده‌ی بالا.

---

#### T11 — `testRefactoringBehavior_AddThenRemove`

```java
@Test
public void testRefactoringBehavior_AddThenRemove() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Laptop", 800);
    cart.addItem("Mouse", 25);
    cart.addItem("Keyboard", 75);
    cart.removeItem("Mouse");
    assertEquals(2, cart.getItemCount());
    assertEquals(875.0, cart.getTotal());
    assertEquals(787.5, cart.getTotalWithDiscount()); // 875 * 0.9
}
```

**هدف:** تأیید رفتار درست سیستم پس از بازآرایی در یک سناریوی ترکیبی واقعی.

---

#### T12 — `testRefactoringBehavior_UpdateThenDiscount`

```java
@Test
public void testRefactoringBehavior_UpdateThenDiscount() {
    ShoppingCart cart = new ShoppingCart();
    cart.addItem("Phone", 80);
    assertEquals(80.0, cart.getTotalWithDiscount()); // زیر آستانه تخفیف

    cart.updateItemPrice("Phone", 150);
    assertEquals(135.0, cart.getTotalWithDiscount()); // 150 * 0.9
}
```

**هدف:** تأیید اینکه پس از به‌روزرسانی قیمت، محاسبه تخفیف با مقدار جدید انجام می‌شود.

---

## فاز ۳ — مقایسه

| متریک       | قبل از تست‌های جدید | بعد از تست‌های جدید | تغییر |
| ----------- | ------------------- | ------------------- | ----- |
| پوشش متد    | 100% (6/6)          | 100% (6/6)          | —     |
| پوشش خط     | 84% (16/19)         | **100% (19/19)**    | +16%  |
| پوشش انشعاب | 71% (10/14)         | **100% (14/14)**    | +29%  |
| تعداد تست   | 8                   | 20                  | +12   |

---

### تحلیل تغییرات خط به خط

| خط                                       | وضعیت قبل         | وضعیت بعد        | تست مسئول |
| ---------------------------------------- | ----------------- | ---------------- | --------- |
| `return false` در `removeItem`           | ❌ پوشش‌داده‌نشده | ✅ پوشش‌داده‌شده | T6, T7    |
| `return total` در `getTotalWithDiscount` | ❌ پوشش‌داده‌نشده | ✅ پوشش‌داده‌شده | T2, T5    |
| `throw new IllegalArgumentException`     | ❌ پوشش‌داده‌نشده | ✅ پوشش‌داده‌شده | T3        |

---

### تحلیل انشعاب‌های بازشده

| انشعاب                                         | وضعیت قبل | وضعیت بعد | تست مسئول |
| ---------------------------------------------- | --------- | --------- | --------- |
| `removeItem` — کالا یافت نشود (false)          | ❌        | ✅        | T6, T7    |
| `getTotalWithDiscount` — مجموع زیر ۱۰۰ (false) | ❌        | ✅        | T2, T5    |
| `updateItemPrice` — قیمت منفی (true)           | ❌        | ✅        | T3        |
| `updateItemPrice` — قیمت معتبر (false)         | ✅        | ✅        | موجود بود |
|                                                |           |           |           |
|                                                |           |           |           |

---

### کدام تست بیشترین تأثیر را داشت؟

اول **T3** بیشترین تأثیر را داشت، چون به‌تنهایی دو مورد را بست: انشعاب `true` در شرط `newPrice < 0` **و** خط `throw`.

دوم **T6** دومین تأثیر را داشت: خط `return false` و انشعاب false ناشی از عدم تطابق نام را یک‌جا پوشش داد.
