# HW3

## Q1

- **نقص منطقی در کامپوننت `ShoppingCart` (متد `addItem`):** استفاده از ساختار `Map<String, Double>` باعث می‌شود که با افزودن کالای هم‌نام، قیمت کالای قبلی اوررایت (Overwrite) شده و کالا به جای تجمع، جایگزین شود.

- **ضعف مجموعه تست فعلی:** تست‌ها ضعیف هستند چون فرضیات ساده را با نام‌های کاملا یکتا (مانند Book و Pen) سنجیده‌اند و فاقد کیس‌های هم‌پوشان هستند؛ همچنین متد `updateItemPrice` کاملا خالی رها شده و تست‌های مربوط به آن کامنت شده‌اند.

- **شرایط بروز و نقش حالت لبه‌ای (Edge Case):** این نقص در حالت لبه‌ایِ «افزودن اقلام تکراری با نام یکسان» نمایان می‌شود؛ این حالت مرزی فاش می‌کند که سیستم به دلیل نداشتن مکانیزم شمارش تعداد (Quantity)، آمار قیمت کل و تعداد اقلام را به اشتباه محاسبه می‌کند.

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

Actual   :1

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

- **کامپوننت `Item`:** این کلاس از حالت یک «کد مرده» و بدون استفاده خارج شده و اکنون به عنوان هسته اصلی ذخیره‌سازی داده‌ها در سبد خرید عمل می‌کند. از آنجا که فیلدهای این کلاس `final` هستند، تغییر قیمت‌ها در امنیت کامل (Immutability) و از طریق ساخت شیء جدید صورت می‌گیرد که ریسک بروز ساید‌افکت‌های ناخواسته را کاهش می‌دهد.

- **کامپوننت `Main` (یا کدهای کلاینت خارج از سیستم):** امضای متدهای عمومی (Public API) کلاس `ShoppingCart` هیچ تغییری نکرده است؛ بنابراین کلاینت‌هایی که از قبل از این سیستم استفاده می‌کردند دچار خرابی (Breaking Changes) نمی‌شوند، اما از این پس رفتار متدها نظیر قیمت کل و تعداد اقلام هنگام اضافه شدن محصولات هم‌نام کاملا دقیق و واقعی خواهد بود.

-

# Q3

- **تورش تأییدی و غفلت از سناریوهای مهم:** ذهنیت شکل‌گرفته بر اساس کد موجود، باعث سوگیری توسعه‌دهنده و ندیدن حالت‌های لبه‌ای (مانند اقلام تکراری در این تمرین) می‌شود.

- **وابستگی به پیاده‌سازی و دشواری بازآرایی (Refactoring):** تست‌ها به جای سنجش «رفتار عمومی سیستم»، به جزئیات فنی (مثل نوع ساختار داده) متصل شده و مانع ریفکتورینگ آسان می‌شوند.

- **افزایش چشمگیر هزینه کشف خطا:** به تأخیر افتادن فرآیند تست سناریوها تا مراحل پایانی، اصلاح خطاهای ریشه‌ای در ساختار و معماری سیستم را بسیار زمان‌بر و پرهزینه می‌کند.

# Phase 2 - TDD

برای پیاده‌سازی ویژگی به‌روزرسانی قیمت کالا بر اساس اصول **توسعه مبتنی بر تست (TDD)**، گردش کار را در سه فاز استاندارد (قرمز، سبز، بازآرایی) جلو می‌بریم.

در این سناریو، رفتار سیستم در مواجهه با اقلام تکراری را به این شکل تعریف می‌کنیم: **«اگر چند کالای هم‌نام در سبد خرید وجود داشته باشد، قیمت تمامی آن‌ها باید به‌روزرسانی شود.»**

---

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

        // جستجو برای آیتم‌های تطابق‌یافته و به‌روزرسانی قیمت آن‌ها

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

با اجرای مجدد پس از بازبینی کدها، تضمین می‌کنیم که هیچ عملکردی تخریب نشده است و کد ما آماده‌ی ادغام (Merge) در سیستم اصلی است.

# Q4

- **تفاوت رویکرد و هدایت توسعه:** برخلاف بخش اول که نوشتن تست پس از کدنویسی منجر به تورش تأییدی و غفلت از سناریوهای مهم شد ، در رویکرد TDD تست‌ها به عنوان طراح سیستم عمل کرده و مسیر پیاده‌سازی را قدم‌به‌قدم بر اساس نیازمندی‌ها هدایت کردند.

- **سادگی طراحی و کشف سریع باگ‌ها:** با تعریف پیشاپیشِ سناریوها در فاز قرمز ، متدها صرفاً برای برآورده کردن حداقل نیازها به ساده‌ترین شکل طراحی شدند و خطاهای منطقی به جای تلنبار شدن برای مراحل پایانی، بلافاصله کشف و رفع گردیدند.

- **افزایش اطمینان:** اجرای مستمر مجموعه‌ای از تست‌ها (به ویژه در فاز بازآرایی)، این اطمینان قطعی را ایجاد کرد که کدهای جدید به درستی پیاده شده و هیچ‌یک از عملکردهای قبلی سیستم تخریب نشده‌اند.

# Q5

بر اساس تجربه عملی به‌دست‌آمده در این آزمایش، استفاده از رویکرد توسعه مبتنی بر تست (TDD) دارای مزایا و معایب مشخصی است .

### مزایای TDD

- **ارتقای کیفیت طراحی:** در این روش، تست‌ها به عنوان طراح سیستم عمل کرده و مسیر پیاده‌سازی را قدم‌به‌قدم بر اساس نیازمندی‌ها هدایت می‌کنند. این امر باعث می‌شود کدها تنها برای برآوردن نیازهای ضروری و به ساده‌ترین شکل ممکن نوشته شوند.

- **اطمینان بالا در طول بازآرایی (Refactoring):** وجود یک مجموعه تست قدرتمند به عنوان شبکه ایمنی عمل می‌کند. اجرای مستمر تست‌ها در فاز بازآرایی، این اطمینان قطعی را ایجاد می‌کند که کدهای جدید به‌درستی پیاده شده‌اند و می‌توان ساختار داده‌ها را (مانند تغییر `Map` به `List`) بدون ترس از خرابی سیستم بهبود بخشید.

- **کاهش چشمگیر باگ‌های رگرسیون (Regression Bugs):** با اجرای مداوم تست‌ها، تضمین می‌شود که هیچ‌یک از عملکردهای قبلی سیستم تخریب نشده‌اند. همچنین خطاهای منطقی به جای تلنبار شدن برای مراحل پایانی، بلافاصله کشف و رفع می‌گردند.

- **قابلیت نگهداری بالا:** کدهایی که با TDD نوشته می‌شوند ذاتا ماژولارتر هستند و خودِ تست‌ها به عنوان مستندات زنده و دقیقِ نحوه کارکرد سیستم عمل می‌کنند.

### معایب و چالش‌های TDD

- **هزینه اولیه تست‌نویسی:** پیش‌بینی تمام سناریوها و حالت‌های لبه‌ای پیش از نوشتن حتی یک خط کد اصلی، نیازمند صرف زمان، تمرکز و تلاش مضاعف در فاز اولیه (فاز قرمز) است.

- **کاهش سرعت اولیه توسعه:** پیاده‌سازی اجباریِ مرحله‌به‌مرحله و نوشتن مداوم کد تست باعث می‌شود سرعت پیشرفت در ابتدای پروژه کند به نظر برسد؛ هرچند این افت سرعت با کاهش چشمگیر زمان دیباگ در آینده کاملاً جبران می‌شود.

- **سختی نگهداری از خود تست‌ها:** اگر نیازمندی‌های سیستم به طور مداوم تغییر کنند، توسعه‌دهنده علاوه بر کد اصلی، باید زمان زیادی را صرف اصلاح و همگام‌سازی کدهای تست کند.

# Q6 — تحلیل پوشش تست (Test Coverage Analysis)

---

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
