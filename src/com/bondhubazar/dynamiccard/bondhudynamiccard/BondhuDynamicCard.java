
package com.bondhubazar.dynamiccard.bondhudynamiccard;

// ================================================
// SECTION 1: ANDROID IMPORTS
// Android-এর UI, ছবি, রং এবং Layout ব্যবহারের জন্য
// ================================================

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
import com.google.appinventor.components.runtime.Form;
import com.google.appinventor.components.runtime.HVArrangement;

// Java-এর প্রয়োজনীয় Classes
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// ================================================
// SECTION 2: EXTENSION INFORMATION
// ================================================

@Extension(
    description = "Bondhu Bazar All In One Extension",
    icon = "icon.png"
)

public class BondhuDynamicCard extends AndroidNonvisibleComponent {

    // ============================================
    // SECTION 3: MAIN FORM
    // ============================================

    private final Form form;

    // ============================================
    // SECTION 4: PRODUCT CARD STORAGE
    // প্রতিটি Product ID দিয়ে তার View সংরক্ষণ করা হয়
    // ============================================

    private final HashMap<String, View> cards = new HashMap<>();
    private final HashMap<String, ViewGroup> parents = new HashMap<>();

    private final HashMap<String, TextView> titles = new HashMap<>();
    private final HashMap<String, TextView> prices = new HashMap<>();
    private final HashMap<String, TextView> packs = new HashMap<>();

    private final HashMap<String, ImageView> images = new HashMap<>();
    private final HashMap<String, TextView> hearts = new HashMap<>();

    private final HashMap<String, Button> addButtons = new HashMap<>();
    private final HashMap<String, LinearLayout> quantityRows = new HashMap<>();

    private final HashMap<String, TextView> quantityViews = new HashMap<>();
    private final HashMap<String, TextView> totalViews = new HashMap<>();

    // ============================================
    // SECTION 5: CART STORAGE
    // ============================================

    private final HashMap<String, Integer> quantities = new HashMap<>();
    private final HashMap<String, Double> unitPrices = new HashMap<>();

    // ============================================
    // SECTION 6: FAVORITE STORAGE
    // ============================================

    private final HashMap<String, Boolean> favorites = new HashMap<>();

    // ============================================
    // SECTION 7: STOCK STORAGE
    // ============================================

    private final HashMap<String, Integer> stocks = new HashMap<>();
    private final HashMap<String, Integer> maxQuantities = new HashMap<>();

    // ============================================
    // SECTION 8: IMAGE GALLERY STORAGE
    // ============================================

    private final HashMap<String, ArrayList<String>> galleries =
        new HashMap<>();

    private final HashMap<String, Integer> galleryPositions =
        new HashMap<>();

    // ============================================
    // SECTION 9: PROFILE STORAGE
    // ============================================

    private final HashMap<String, String> profile =
        new HashMap<>();

    // ============================================
    // SECTION 10: TABLE STORAGE
    // LinkedHashMap ব্যবহার করায় Row-এর ক্রম বজায় থাকে
    // ============================================

    private final LinkedHashMap<String, ArrayList<String>> table =
        new LinkedHashMap<>();

    // ============================================
    // SECTION 11: IMAGE REQUEST CONTROL
    // ============================================

    private final HashMap<String, Integer> imageRequests =
        new HashMap<>();

    // ============================================
    // SECTION 12: COLORS
    // ============================================

    private final int GREEN = Color.rgb(20, 83, 45);
    private final int LIGHT_GREEN = Color.rgb(232, 245, 233);

    // ============================================
    // SECTION 13: CONSTRUCTOR
    // Extension তৈরি হলে প্রথমে এটি চালু হয়
    // ============================================

    public BondhuDynamicCard(ComponentContainer container) {
        super(container.$form());
        form = container.$form();
    }

    // ============================================
    // SECTION 14: DP CONVERSION
    // Android-এর Pixel-কে DP-তে পরিবর্তন করে
    // ============================================

    private int dp(float value) {
        return (int) (
            value * form.getResources()
            .getDisplayMetrics().density + 0.5f
        );
    }

    // ============================================
    // SECTION 15: BACKGROUND DESIGN
    // ============================================

    private GradientDrawable background(int color, int radius) {

        GradientDrawable bg = new GradientDrawable();

        bg.setColor(color);
        bg.setCornerRadius(dp(radius));

        return bg;
    }

    // ============================================
    // SECTION 16: TEXTVIEW CREATE
    // ============================================

    private TextView makeText(String text, int size, int color) {

        TextView view = new TextView(form);

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);

        return view;
    }

    // ============================================
    // SECTION 17: BUTTON CREATE
    // ============================================

    private Button makeButton(String text, int color) {

        Button button = new Button(form);

        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackground(background(color, 25));

        return button;
    }

    // ============================================
    // SECTION 18: PRICE CONVERSION
    // ₹49/- এর মতো Text থেকে 49 বের করে
    // ============================================

    private double parsePrice(String value) {

        if (value == null) return 0;

        String cleaned = value.replaceAll("[^0-9.]", "");

        try {
            return Double.parseDouble(cleaned);
        } catch (Exception e) {
            return 0;
        }
    }

    // ============================================
    // SECTION 19: ARRANGEMENT CONTENT FINDER
    // Kodular Arrangement-এর ভিতরের Layout খুঁজে নেয়
    // ============================================

    private ViewGroup findContent(HVArrangement parent) {

        if (parent == null) return null;

        View view = parent.getView();

        if (!(view instanceof ViewGroup)) return null;

        ViewGroup group = (ViewGroup) view;

        if (group.getChildCount() > 0 &&
            group.getChildAt(0) instanceof ViewGroup) {

            group = (ViewGroup) group.getChildAt(0);
        }

        return group;
    }

    // ============================================
    // SECTION 20: LAYOUT ORIENTATION
    // 0 = Vertical, 1 = Horizontal
    // ============================================

    @SimpleFunction(description = "Set Card Layout Orientation")
    public void SetLayoutOrientation(HVArrangement parent, int mode) {

        ViewGroup group = findContent(parent);

        if (group instanceof LinearLayout) {

            ((LinearLayout) group).setOrientation(
                mode == 1
                    ? LinearLayout.HORIZONTAL
                    : LinearLayout.VERTICAL
            );
        }
    }

    // ============================================
    // SECTION 21: TOTAL PRICE CALCULATION
    // ============================================

    private double getTotal(String id) {

        Integer qty = quantities.get(id);
        Double price = unitPrices.get(id);

        if (qty == null || price == null) return 0;

        return qty * price;
    }

    // ============================================
    // SECTION 22: UPDATE CARD TOTAL
    // ============================================

    private void updateTotal(String id) {

        TextView total = totalViews.get(id);

        if (total == null) return;

        int qty = GetQuantity(id);

        total.setText(
            "Total Price: ₹" +
            String.format(Locale.US, "%.2f", getTotal(id))
        );

        total.setVisibility(
            qty > 0 ? View.VISIBLE : View.GONE
        );
    }

    // ============================================
    // SECTION 23: IMAGE LOADER
    // Background Thread-এ Internet থেকে ছবি আনে
    // ============================================

    private void loadImage(
        String imageUrl,
        ImageView target,
        String productId
    ) {

        if (imageUrl == null || target == null) return;

        final int request =
            (imageRequests.containsKey(productId)
                ? imageRequests.get(productId) : 0) + 1;

        imageRequests.put(productId, request);

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(imageUrl);

                connection =
                    (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoInput(true);

                connection.connect();

                Bitmap bitmap;

                try (InputStream input = connection.getInputStream()) {
                    bitmap = BitmapFactory.decodeStream(input);
                }

                if (bitmap == null) {
                    throw new Exception("Invalid Image");
                }

                final Bitmap result = bitmap;

                form.runOnUiThread(() -> {

                    if (target.getTag() != null &&
                        Integer.valueOf(request).equals(
                            imageRequests.get(productId))) {

                        target.setImageBitmap(result);
                    }
                });

            } catch (Exception e) {

                String error = e.getMessage();

                form.runOnUiThread(() ->
                    ImageError(
                        productId,
                        error == null ? "Image Loading Failed" : error
                    )
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    // ============================================
    // SECTION 24: CREATE PRODUCT CARD
    // ============================================

    @SimpleFunction(description = "Create Product Card")
    public void CreateCard(
        HVArrangement parent,
        String id,
        String title,
        String pack,
        String price
    ) {

        if (parent == null || id == null || id.trim().isEmpty()) {
            return;
        }

        ViewGroup container = findContent(parent);

        if (container == null) return;

        // একই ID থাকলে আগের কার্ড সরিয়ে নতুন কার্ড তৈরি
        if (cards.containsKey(id)) {
            RemoveCard(id);
        }

        // Main Card
        LinearLayout card = new LinearLayout(form);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(background(Color.WHITE, 18));
        card.setElevation(dp(4));
        card.setTag(id);

        // Card Top Layout
        LinearLayout top = new LinearLayout(form);

        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        // Product Image
        ImageView image = new ImageView(form);

        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(background(LIGHT_GREEN, 12));
        image.setTag(id);

        top.addView(
            image,
            new LinearLayout.LayoutParams(dp(112), dp(112))
        );

        // Product Details
        LinearLayout details = new LinearLayout(form);

        details.setOrientation(LinearLayout.VERTICAL);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.setPadding(dp(12), 0, 0, 0);

        top.addView(
            details,
            new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
            )
        );

        // Name and Favorite
        LinearLayout nameRow = new LinearLayout(form);

        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = makeText(title, 19, Color.BLACK);

        name.setTypeface(null, Typeface.BOLD);
        name.setMaxLines(2);

        nameRow.addView(
            name,
            new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
            )
        );

        TextView heart = makeText("♡", 27, GREEN);

        heart.setGravity(Gravity.CENTER);
        heart.setBackground(background(LIGHT_GREEN, 50));

        nameRow.addView(
            heart,
            new LinearLayout.LayoutParams(dp(42), dp(42))
        );

        details.addView(nameRow);

        // Price
        TextView priceView = makeText(price, 23, GREEN);

        priceView.setTypeface(null, Typeface.BOLD);
        details.addView(priceView);

        // Pack
        TextView packView = makeText(pack, 13, GREEN);

        packView.setPadding(dp(8), dp(5), dp(8), dp(5));
        packView.setBackground(background(LIGHT_GREEN, 20));

        details.addView(packView);

        card.addView(top);

        // Add To Cart Button
        Button addButton = makeButton("🛒 Add to Cart", GREEN);

        LinearLayout.LayoutParams buttonParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(50)
            );

        buttonParams.setMargins(0, dp(12), 0, 0);

        card.addView(addButton, buttonParams);

        // Quantity Row
        LinearLayout qtyRow = new LinearLayout(form);

        qtyRow.setOrientation(LinearLayout.HORIZONTAL);
        qtyRow.setGravity(Gravity.CENTER);
        qtyRow.setVisibility(View.GONE);

        Button minus = makeButton("−", Color.RED);
        Button plus = makeButton("+", GREEN);

        TextView qtyText = makeText("0", 20, GREEN);

        qtyText.setGravity(Gravity.CENTER);
        qtyText.setBackground(background(LIGHT_GREEN, 10));

        qtyRow.addView(
            minus,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        LinearLayout.LayoutParams numberParams =
            new LinearLayout.LayoutParams(0, dp(48), 2);

        numberParams.setMargins(dp(8), 0, dp(8), 0);

        qtyRow.addView(qtyText, numberParams);

        qtyRow.addView(
            plus,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        LinearLayout.LayoutParams qtyParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(50)
            );

        qtyParams.setMargins(0, dp(12), 0, 0);

        card.addView(qtyRow, qtyParams);

        // Total Price
        TextView total = makeText("Total Price: ₹0.00", 16, GREEN);

        total.setTypeface(null, Typeface.BOLD);
        total.setPadding(dp(10), dp(10), dp(10), dp(10));
        total.setBackground(background(LIGHT_GREEN, 10));
        total.setVisibility(View.GONE);

        card.addView(total);

        // Save all Views
        cards.put(id, card);
        parents.put(id, container);

        titles.put(id, name);
        prices.put(id, priceView);
        packs.put(id, packView);
        images.put(id, image);
        hearts.put(id, heart);

        addButtons.put(id, addButton);
        quantityRows.put(id, qtyRow);
        quantityViews.put(id, qtyText);
        totalViews.put(id, total);

        quantities.put(id, 0);
        unitPrices.put(id, parsePrice(price));
        favorites.put(id, false);

        // নতুন Product-এর Default Stock
        if (!stocks.containsKey(id)) {
            stocks.put(id, 999999);
        }

        if (!maxQuantities.containsKey(id)) {
            maxQuantities.put(id, 999999);
        }

        // Favorite Click
        heart.setOnClickListener(v -> {

            boolean selected = !IsFavorite(id);

            favorites.put(id, selected);

            heart.setText(selected ? "♥" : "♡");

            heart.setTextColor(
                selected ? Color.RED : GREEN
            );

            FavoriteChanged(id, selected);
        });

        // Add To Cart Click
        addButton.setOnClickListener(v -> {

            if (GetStock(id) <= 0) {
                StockLimitReached(id);
                return;
            }

            if (GetMaxQuantity(id) <= 0) {
                StockLimitReached(id);
                return;
            }

            quantities.put(id, 1);
            stocks.put(id, GetStock(id) - 1);

            qtyText.setText("1");

            addButton.setVisibility(View.GONE);
            qtyRow.setVisibility(View.VISIBLE);

            updateTotal(id);

            AddToCartClicked(id);
            QuantityChanged(id, 1);
            TotalPriceChanged(id, getTotal(id));
            StockChanged(id, GetStock(id));
        });

        // Plus Click
        plus.setOnClickListener(v -> {

            int qty = GetQuantity(id);

            if (qty >= GetMaxQuantity(id)) {
                StockLimitReached(id);
                return;
            }

            if (GetStock(id) <= 0) {
                StockLimitReached(id);
                return;
            }

            qty++;

            quantities.put(id, qty);
            stocks.put(id, GetStock(id) - 1);

            qtyText.setText(String.valueOf(qty));

            updateTotal(id);

            QuantityChanged(id, qty);
            TotalPriceChanged(id, getTotal(id));
            StockChanged(id, GetStock(id));
        });

        // Minus Click
        minus.setOnClickListener(v -> {

            int qty = GetQuantity(id);

            if (qty <= 0) return;

            qty--;

            quantities.put(id, qty);

            // Quantity কমলে Stock ফেরত যাবে
            stocks.put(id, GetStock(id) + 1);

            qtyText.setText(String.valueOf(qty));

            if (qty == 0) {

                qtyRow.setVisibility(View.GONE);
                addButton.setVisibility(View.VISIBLE);
            }

            updateTotal(id);

            QuantityChanged(id, qty);
            TotalPriceChanged(id, getTotal(id));
            StockChanged(id, GetStock(id));
        });

        // Card Click
        card.setOnClickListener(v -> CardClicked(id));

        // Parent Layout-এ Card যোগ করা
        LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );

        cardParams.setMargins(dp(6), dp(7), dp(6), dp(7));

        container.addView(card, cardParams);

        CardCreated(id);
    }

    // ============================================
    // SECTION 25: SET PRODUCT IMAGE
    // ============================================

    @SimpleFunction(description = "Set Product Image URL")
    public void SetImage(String id, String imageUrl) {

        ImageView image = images.get(id);

        if (image == null || imageUrl == null) return;

        image.setTag(id);

        loadImage(imageUrl, image, id);
    }

    // ============================================
    // SECTION 26: SET PRODUCT TITLE
    // ============================================

    @SimpleFunction(description = "Change Product Title")
    public void SetTitle(String id, String title) {

        TextView view = titles.get(id);

        if (view == null) return;

        view.setText(title);

        ProductUpdated(id);
    }

    // ============================================
    // SECTION 27: SET PRODUCT PRICE
    // ============================================

    @SimpleFunction(description = "Change Product Price")
    public void SetPrice(String id, String price) {

        TextView view = prices.get(id);

        if (view == null) return;

        view.setText(price);

        unitPrices.put(id, parsePrice(price));

        updateTotal(id);

        ProductUpdated(id);

        TotalPriceChanged(id, getTotal(id));
    }

    // ============================================
    // SECTION 28: SET PRODUCT PACK
    // ============================================

    @SimpleFunction(description = "Change Product Pack")
    public void SetPack(String id, String pack) {

        TextView view = packs.get(id);

        if (view == null) return;

        view.setText(pack);

        ProductUpdated(id);
    }

    // ============================================
    // SECTION 29: EDIT COMPLETE PRODUCT
    // ============================================

    @SimpleFunction(description = "Edit Complete Product")
    public void EditCard(
        String id,
        String title,
        String pack,
        String price
    ) {

        if (!cards.containsKey(id)) return;

        SetTitle(id, title);
        SetPack(id, pack);
        SetPrice(id, price);

        ProductUpdated(id);
    }

    // ============================================
    // SECTION 30: CARD CLICK EVENT
    // ============================================

    @SimpleFunction(description = "Enable Card Click")
    public void EnableCardClick(String id, boolean enabled) {

        View card = cards.get(id);

        if (card != null) {

            card.setClickable(enabled);
        }
    }

    // ============================================
    // SECTION 31: GET QUANTITY
    // ============================================

    @SimpleFunction(description = "Get Product Quantity")
    public int GetQuantity(String id) {

        Integer qty = quantities.get(id);

        return qty == null ? 0 : qty;
    }

    // ============================================
    // SECTION 32: GET PRODUCT TOTAL
    // ============================================

    @SimpleFunction(description = "Get Product Total Price")
    public double GetTotalPrice(String id) {

        return getTotal(id);
    }

    // ============================================
    // SECTION 33: GET CART GRAND TOTAL
    // ============================================

    @SimpleFunction(description = "Get Cart Grand Total")
    public double GetCartGrandTotal() {

        double total = 0;

        for (String id : quantities.keySet()) {
            total += getTotal(id);
        }

        return total;
    }

    // ============================================
    // SECTION 34: GET FAVORITE STATUS
    // ============================================

    @SimpleFunction(description = "Check Favorite Status")
    public boolean IsFavorite(String id) {

        return Boolean.TRUE.equals(favorites.get(id));
    }

    // ============================================
    // SECTION 35: REMOVE FAVORITE
    // ============================================

    @SimpleFunction(description = "Remove Product Favorite")
    public void RemoveFavorite(String id) {

        favorites.put(id, false);

        TextView heart = hearts.get(id);

        if (heart != null) {

            heart.setText("♡");
            heart.setTextColor(GREEN);
        }

        FavoriteChanged(id, false);
    }

    // ============================================
    // SECTION 36: ADD FAVORITE
    // ============================================

    @SimpleFunction(description = "Add Product Favorite")
    public void AddFavorite(String id) {

        favorites.put(id, true);

        TextView heart = hearts.get(id);

        if (heart != null) {

            heart.setText("♥");
            heart.setTextColor(Color.RED);
        }

        FavoriteChanged(id, true);
    }

    // ============================================
    // SECTION 37: GET FAVORITE PRODUCT IDS
    // ============================================

    @SimpleFunction(description = "Get Favorite Product IDs")
    public String GetFavoriteList() {

        StringBuilder result = new StringBuilder();

        for (String id : favorites.keySet()) {

            if (IsFavorite(id)) {

                if (result.length() > 0) {
                    result.append("\n");
                }

                result.append(id);
            }
        }

        return result.toString();
    }

    // ============================================
    // SECTION 38: SET STOCK
    // ============================================

    @SimpleFunction(description = "Set Product Stock")
    public void SetStock(String id, int stock) {

        stocks.put(id, Math.max(0, stock));

        StockChanged(id, GetStock(id));
    }

    // ============================================
    // SECTION 39: GET STOCK
    // ============================================

    @SimpleFunction(description = "Get Product Stock")
    public int GetStock(String id) {

        Integer stock = stocks.get(id);

        return stock == null ? 0 : stock;
    }

    // ============================================
    // SECTION 40: SET MAXIMUM QUANTITY
    // ============================================

    @SimpleFunction(description = "Set Maximum Cart Quantity")
    public void SetMaxQuantity(String id, int maximum) {

        maxQuantities.put(id, Math.max(0, maximum));

        StockChanged(id, GetStock(id));
    }

    // ============================================
    // SECTION 41: GET MAXIMUM QUANTITY
    // ============================================

    @SimpleFunction(description = "Get Maximum Cart Quantity")
    public int GetMaxQuantity(String id) {

        Integer maximum = maxQuantities.get(id);

        return maximum == null ? 0 : maximum;
    }

    // ============================================
    // SECTION 42: RESTORE STOCK
    // ============================================

    @SimpleFunction(description = "Restore Product Stock")
    public void RestoreStock(String id, int amount) {

        if (amount <= 0) return;

        stocks.put(id, GetStock(id) + amount);

        StockChanged(id, GetStock(id));
    }

    // ============================================
    // SECTION 43: ADD CART ITEM
    // ============================================

    @SimpleFunction(description = "Add Product To Cart")
    public void AddCartItem(String id) {

        if (!cards.containsKey(id)) return;

        if (GetQuantity(id) == 0) {

            Button button = addButtons.get(id);

            if (button != null) button.performClick();

        } else {

            LinearLayout row = quantityRows.get(id);

            if (row != null && row.getChildCount() > 2) {
                row.getChildAt(2).performClick();
            }
        }
    }

    // ============================================
    // SECTION 44: REMOVE CART ITEM
    // ============================================

    @SimpleFunction(description = "Remove Product From Cart")
    public void RemoveCartItem(String id) {

        int qty = GetQuantity(id);

        if (qty <= 0) return;

        // সম্পূর্ণ Quantity Stock-এ ফেরত দেওয়া
        stocks.put(id, GetStock(id) + qty);

        quantities.put(id, 0);

        TextView qtyText = quantityViews.get(id);

        if (qtyText != null) qtyText.setText("0");

        LinearLayout row = quantityRows.get(id);
        Button add = addButtons.get(id);

        if (row != null) row.setVisibility(View.GONE);
        if (add != null) add.setVisibility(View.VISIBLE);

        updateTotal(id);

        QuantityChanged(id, 0);
        TotalPriceChanged(id, 0);
        StockChanged(id, GetStock(id));

        CartItemRemoved(id);
    }

    // ============================================
    // SECTION 45: CART ITEM DELETE
    // ============================================

    @SimpleFunction(description = "Delete Cart Item")
    public void DeleteCartItem(String id) {

        RemoveCartItem(id);
    }

    // ============================================
    // SECTION 46: CLEAR CART
    // ============================================

    @SimpleFunction(description = "Clear Entire Cart")
    public void ClearCart() {

        ArrayList<String> ids =
            new ArrayList<>(quantities.keySet());

        for (String id : ids) {

            RemoveCartItem(id);
        }

        CartCleared();
    }

    // ============================================
    // SECTION 47: GET CART ITEM LIST
    // প্রতিটি লাইনে একটি Product ID থাকবে
    // ============================================

    @SimpleFunction(description = "Get Cart Item List")
    public String GetCartItemList() {

        StringBuilder result = new StringBuilder();

        for (String id : quantities.keySet()) {

            if (GetQuantity(id) > 0) {

                if (result.length() > 0) {
                    result.append("\n");
                }

                result.append(id);
            }
        }

        return result.toString();
    }

    // ============================================
    // SECTION 48: GET CART ITEM COUNT
    // ============================================

    @SimpleFunction(description = "Get Cart Item Count")
    public int GetCartItemCount() {

        int count = 0;

        for (String id : quantities.keySet()) {

            if (GetQuantity(id) > 0) count++;
        }

        return count;
    }

    // ============================================
    // SECTION 49: GET CART QUANTITY TOTAL
    // ============================================

    @SimpleFunction(description = "Get Cart Total Quantity")
    public int GetCartTotalQuantity() {

        int total = 0;

        for (String id : quantities.keySet()) {
            total += GetQuantity(id);
        }

        return total;
    }

    // ============================================
    // SECTION 50: ADD GALLERY IMAGE
    // ============================================

    @SimpleFunction(description = "Add Image To Product Gallery")
    public void AddGalleryImage(String id, String imageUrl) {

        if (id == null || imageUrl == null) return;

        ArrayList<String> list = galleries.get(id);

        if (list == null) {

            list = new ArrayList<>();

            galleries.put(id, list);
        }

        list.add(imageUrl);

        GalleryChanged(id, list.size());
    }

    // ============================================
    // SECTION 51: GET IMAGE COUNT
    // ============================================

    @SimpleFunction(description = "Get Gallery Image Count")
    public int GetImageCount(String id) {

        ArrayList<String> list = galleries.get(id);

        return list == null ? 0 : list.size();
    }

    // ============================================
    // SECTION 52: CLEAR GALLERY
    // ============================================

    @SimpleFunction(description = "Clear Product Gallery")
    public void ClearGallery(String id) {

        galleries.remove(id);
        galleryPositions.remove(id);

        GalleryChanged(id, 0);
    }

    // ============================================
    // SECTION 53: GALLERY IMAGE VIEWER
    // ছবি Popup-এর মধ্যে বড় করে দেখায়
    // ============================================

    private void showGalleryImage(
        String id,
        Dialog dialog,
        ImageView imageView,
        TextView counter
    ) {

        ArrayList<String> list = galleries.get(id);

        if (list == null || list.isEmpty()) return;

        int position = galleryPositions.containsKey(id)
            ? galleryPositions.get(id) : 0;

        if (position < 0) position = 0;
        if (position >= list.size()) position = list.size() - 1;

        galleryPositions.put(id, position);

        counter.setText(
            (position + 1) + " / " + list.size()
        );

        String imageUrl = list.get(position);

        loadImage(imageUrl, imageView, "gallery_" + id);
        
        GalleryImageSelected(id, position, imageUrl);
    }

    // ============================================
    // SECTION 54: SHOW GALLERY POPUP
    // ============================================

    @SimpleFunction(description = "Show Image Gallery Popup")
    public void ShowGallery(String id) {

        ArrayList<String> list = galleries.get(id);

        if (list == null || list.isEmpty()) {
            GalleryChanged(id, 0);
            return;
        }

        galleryPositions.put(id, 0);

        Dialog dialog = new Dialog(form);

        LinearLayout root = new LinearLayout(form);

        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        root.setBackground(background(Color.WHITE, 16));

        // বড় Image View
        ImageView imageView = new ImageView(form);

        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setBackground(background(Color.BLACK, 8));

        root.addView(
            imageView,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(300)
            )
        );

        // Image Counter
        TextView counter = makeText("1 / " + list.size(), 16, GREEN);

        counter.setGravity(Gravity.CENTER);

        root.addView(
            counter,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(40)
            )
        );

        // Gallery Controls
        LinearLayout controls = new LinearLayout(form);

        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);

        Button previous = makeButton("Previous", GREEN);
        Button next = makeButton("Next", GREEN);
        Button close = makeButton("Close", Color.RED);

        controls.addView(
            previous,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        controls.addView(
            next,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        controls.addView(
            close,
            new LinearLayout.LayoutParams(0, dp(48), 1)
        );

        root.addView(controls);

        dialog.setContentView(root);

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        // প্রথম ছবি দেখানো
        showGalleryImage(id, dialog, imageView, counter);

        // Previous Button
        previous.setOnClickListener(v -> {

            int position = galleryPositions.get(id);

            if (position > 0) {

                galleryPositions.put(id, position - 1);

                showGalleryImage(id, dialog, imageView, counter);
            }
        });

        // Next Button
        next.setOnClickListener(v -> {

            int position = galleryPositions.get(id);

            if (position < GetImageCount(id) - 1) {

                galleryPositions.put(id, position + 1);

                showGalleryImage(id, dialog, imageView, counter);
            }
        });

        // Close Button
        close.setOnClickListener(v -> {

            dialog.dismiss();

            GalleryClosed(id);
        });
    }

    // ============================================
    // SECTION 55: REMOVE GALLERY IMAGE
    // ============================================

    @SimpleFunction(description = "Remove Gallery Image")
    public void RemoveGalleryImage(String id, int position) {

        ArrayList<String> list = galleries.get(id);

        if (list == null ||
            position < 0 ||
            position >= list.size()) return;

        list.remove(position);

        galleryPositions.put(id, 0);

        GalleryChanged(id, list.size());
    }

    // ============================================
    // SECTION 56: GET GALLERY IMAGE URL
    // ============================================

    @SimpleFunction(description = "Get Gallery Image URL")
    public String GetGalleryImage(String id, int position) {

        ArrayList<String> list = galleries.get(id);

        if (list == null ||
            position < 0 ||
            position >= list.size()) return "";

        return list.get(position);
    }

    // ============================================
    // SECTION 57: PROFILE INFORMATION SET
    // ============================================

    @SimpleFunction(description = "Set User Profile Information")
    public void SetProfile(String key, String value) {

        if (key == null) return;

        profile.put(key, value == null ? "" : value);

        ProfileChanged(key, profile.get(key));
    }

    // ============================================
    // SECTION 58: GET PROFILE INFORMATION
    // ============================================

    @SimpleFunction(description = "Get User Profile Information")
    public String GetProfile(String key) {

        String value = profile.get(key);

        return value == null ? "" : value;
    }

    // ============================================
    // SECTION 59: UPDATE PROFILE INFORMATION
    // ============================================

    @SimpleFunction(description = "Update User Profile Information")
    public void UpdateProfile(String key, String value) {

        SetProfile(key, value);
    }

    // ============================================
    // SECTION 60: CLEAR PROFILE
    // ============================================

    @SimpleFunction(description = "Clear User Profile")
    public void ClearProfile() {

        profile.clear();

        ProfileCleared();
    }

    // ============================================
    // SECTION 61: GET ALL PROFILE DATA
    // প্রতিটি লাইনে Key=Value থাকবে
    // ============================================

    @SimpleFunction(description = "Get All Profile Information")
    public String GetAllProfile() {

        StringBuilder result = new StringBuilder();

        for (String key : profile.keySet()) {

            if (result.length() > 0) {
                result.append("\n");
            }

            result.append(key)
                .append("=")
                .append(profile.get(key));
        }

        return result.toString();
    }

    // ============================================
    // SECTION 62: ADD TABLE ROW
    // ============================================

    @SimpleFunction(description = "Add Table Row")
    public void AddTableRow(String rowId, String value) {

        if (rowId == null) return;

        ArrayList<String> row = table.get(rowId);

        if (row == null) {

            row = new ArrayList<>();

            table.put(rowId, row);
        }

        row.add(value == null ? "" : value);

        TableChanged(rowId);
    }

    // ============================================
    // SECTION 63: ADD COMPLETE TABLE ROW
    // ============================================

    @SimpleFunction(description = "Add Complete Table Row")
    public void AddTableRowData(
        String rowId,
        String column1,
        String column2,
        String column3,
        String column4,
        String column5
    ) {

        if (rowId == null) return;

        ArrayList<String> row = new ArrayList<>();

        row.add(column1 == null ? "" : column1);
        row.add(column2 == null ? "" : column2);
        row.add(column3 == null ? "" : column3);
        row.add(column4 == null ? "" : column4);
        row.add(column5 == null ? "" : column5);

        table.put(rowId, row);

        TableChanged(rowId);
    }

    // ============================================
    // SECTION 64: EDIT TABLE CELL
    // ============================================

    @SimpleFunction(description = "Edit Table Cell")
    public void EditTableRow(
        String rowId,
        int position,
        String value
    ) {

        ArrayList<String> row = table.get(rowId);

        if (row == null ||
            position < 0 ||
            position >= row.size()) return;

        row.set(position, value == null ? "" : value);

        TableChanged(rowId);
    }

    // ============================================
    // SECTION 65: GET TABLE CELL
    // ============================================

    @SimpleFunction(description = "Get Table Cell")
    public String GetTableRow(
        String rowId,
        int position
    ) {

        ArrayList<String> row = table.get(rowId);

        if (row == null ||
            position < 0 ||
            position >= row.size()) return "";

        return row.get(position);
    }

    // ============================================
    // SECTION 66: GET TABLE ROW COUNT
    // ============================================

    @SimpleFunction(description = "Get Table Row Count")
    public int GetTableRowCount(String rowId) {

        ArrayList<String> row = table.get(rowId);

        return row == null ? 0 : row.size();
    }

    // ============================================
    // SECTION 67: GET TABLE ROW IDS
    // ============================================

    @SimpleFunction(description = "Get All Table Row IDs")
    public String GetTableRowIds() {

        StringBuilder result = new StringBuilder();

        for (String id : table.keySet()) {

            if (result.length() > 0) {
                result.append("\n");
            }

            result.append(id);
        }

        return result.toString();
    }

    // ============================================
    // SECTION 68: DELETE TABLE ROW
    // ============================================

    @SimpleFunction(description = "Delete Table Row")
    public void DeleteTableRow(String rowId) {

        table.remove(rowId);

        TableChanged(rowId);
    }

    // ============================================
    // SECTION 69: CLEAR TABLE
    // ============================================

    @SimpleFunction(description = "Clear Entire Table")
    public void ClearTable() {

        table.clear();

        TableCleared();
    }

    // ============================================
    // SECTION 70: SUPABASE HTTP REQUEST
    //
    // method = GET / POST / PATCH / DELETE
    // url = Supabase REST API URL
    // apiKey = Supabase anon/publishable API Key
    // body = JSON Request Body
    //
    // Network কাজ Background Thread-এ হয়
    // ============================================

    @SimpleFunction(description = "Send Supabase REST API Request")
    public void SupabaseRequest(
        String method,
        String url,
        String apiKey,
        String body
    ) {

        if (method == null || url == null || apiKey == null) {
            DatabaseError("Invalid Supabase Parameters");
            return;
        }

        final String requestMethod =
            method.trim().toUpperCase(Locale.US);

        if (!requestMethod.equals("GET") &&
            !requestMethod.equals("POST") &&
            !requestMethod.equals("PATCH") &&
            !requestMethod.equals("DELETE")) {

            DatabaseError("Unsupported HTTP Method");
            return;
        }

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL apiUrl = new URL(url);

                connection =
                    (HttpURLConnection) apiUrl.openConnection();

                connection.setRequestMethod(requestMethod);

                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                // Supabase API Key
                connection.setRequestProperty(
                    "apikey",
                    apiKey
                );

                // Supabase Authorization
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer " + apiKey
                );

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                );

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                );

                // Response-এ পরিবর্তিত ডেটা ফেরত চাওয়া
                if (requestMethod.equals("POST") ||
                    requestMethod.equals("PATCH") ||
                    requestMethod.equals("DELETE")) {

                    connection.setRequestProperty(
                        "Prefer",
                        "return=representation"
                    );
                }

                // POST এবং PATCH-এর Body পাঠানো
                if (requestMethod.equals("POST") ||
                    requestMethod.equals("PATCH")) {

                    connection.setDoOutput(true);

                    byte[] data =
                        (body == null ? "" : body)
                        .getBytes(StandardCharsets.UTF_8);

                    try (OutputStream output =
                        connection.getOutputStream()) {

                        output.write(data);
                        output.flush();
                    }
                }

                // Server Response Code
                int responseCode =
                    connection.getResponseCode();

                InputStream input;

                if (responseCode >= 200 &&
                    responseCode < 400) {

                    input = connection.getInputStream();

                } else {

                    input = connection.getErrorStream();
                }

                String response = "";

                if (input != null) {

                    ByteArrayOutputStream buffer =
                        new ByteArrayOutputStream();

                    byte[] bytes = new byte[4096];

                    int length;

                    while ((length = input.read(bytes)) != -1) {

                        buffer.write(bytes, 0, length);
                    }

                    input.close();

                    response = buffer.toString("UTF-8");
                }

                final String finalResponse = response;
                final int finalCode = responseCode;

                form.runOnUiThread(() -> {

                    if (finalCode >= 200 && finalCode < 300) {

                        DatabaseResponse(
                            requestMethod,
                            finalCode,
                            finalResponse
                        );

                    } else {

                        DatabaseError(
                            "HTTP " + finalCode + ": " + finalResponse
                        );
                    }
                });

            } catch (Exception e) {

                final String error = e.getMessage();

                form.runOnUiThread(() -> {

                    DatabaseError(
                        error == null ? "Database Connection Error" : error
                    );
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    // ============================================
    // SECTION 71: SUPABASE GET
    // ============================================

    @SimpleFunction(description = "Supabase GET Data")
    public void SupabaseGET(String url, String apiKey) {

        SupabaseRequest("GET", url, apiKey, "");
    }

    // ============================================
    // SECTION 72: SUPABASE POST
    // ============================================

    @SimpleFunction(description = "Supabase POST Data")
    public void SupabasePOST(
        String url,
        String apiKey,
        String jsonBody
    ) {

        SupabaseRequest("POST", url, apiKey, jsonBody);
    }

    // ============================================
    // SECTION 73: SUPABASE PATCH
    // ============================================

    @SimpleFunction(description = "Supabase PATCH Data")
    public void SupabasePATCH(
        String url,
        String apiKey,
        String jsonBody
    ) {

        SupabaseRequest("PATCH", url, apiKey, jsonBody);
    }

    // ============================================
    // SECTION 74: SUPABASE DELETE
    // ============================================

    @SimpleFunction(description = "Supabase DELETE Data")
    public void SupabaseDELETE(
        String url,
        String apiKey
    ) {

        SupabaseRequest("DELETE", url, apiKey, "");
    }

    // ============================================
    // SECTION 75: SET CARD WIDTH
    // Horizontal Layout-এ কার্ডের Width নির্ধারণ
    // ============================================

    @SimpleFunction(description = "Set Product Card Width")
    public void SetCardWidth(HVArrangement parent, int width) {

        ViewGroup target = findContent(parent);

        if (target == null) return;

        for (String id : cards.keySet()) {

            if (parents.get(id) == target) {

                View card = cards.get(id);

                if (card != null) {

                    ViewGroup.LayoutParams params =
                        card.getLayoutParams();

                    params.width = dp(width);

                    card.setLayoutParams(params);
                }
            }
        }
    }

    // ============================================
    // SECTION 76: REMOVE PRODUCT CARD
    // ============================================

    @SimpleFunction(description = "Delete Product Card")
    public void RemoveCard(String id) {

        if (!cards.containsKey(id)) return;

        // Cart-এ Quantity থাকলে Stock ফেরত দেওয়া
        RemoveCartItem(id);

        View card = cards.get(id);

        // Parent থেকে Card সরানো
        if (card != null &&
            card.getParent() instanceof ViewGroup) {

            ((ViewGroup) card.getParent()).removeView(card);
        }

        // সব References মুছে ফেলা
        cards.remove(id);
        parents.remove(id);

        titles.remove(id);
        prices.remove(id);
        packs.remove(id);
        images.remove(id);
        hearts.remove(id);

        addButtons.remove(id);
        quantityRows.remove(id);

        quantityViews.remove(id);
        totalViews.remove(id);

        quantities.remove(id);
        unitPrices.remove(id);

        favorites.remove(id);
        stocks.remove(id);
        maxQuantities.remove(id);

        galleries.remove(id);
        galleryPositions.remove(id);
        imageRequests.remove(id);

        CardDeleted(id);
    }

    // ============================================
    // SECTION 77: CLEAR ALL PRODUCT CARDS
    // ============================================

    @SimpleFunction(description = "Clear All Product Cards")
    public void ClearCards(HVArrangement parent) {

        ViewGroup target = findContent(parent);

        if (target == null) return;

        ArrayList<String> ids = new ArrayList<>();

        // যে Parent-এ Card রয়েছে সেগুলোর ID সংগ্রহ
        for (String id : cards.keySet()) {

            if (parents.get(id) == target) {

                ids.add(id);
            }
        }

        // একে একে Card Delete
        for (String id : ids) {

            RemoveCard(id);
        }

        CardsCleared();
    }

    // ============================================
    // SECTION 78: REMOVE ALL PRODUCT DATA
    // ============================================

    @SimpleFunction(description = "Clear All Extension Data")
    public void ClearAllData() {

        ClearCart();
        ClearTable();
        ClearProfile();

        ArrayList<String> ids =
            new ArrayList<>(cards.keySet());

        for (String id : ids) {

            RemoveCard(id);
        }

        favorites.clear();
        galleries.clear();
        stocks.clear();
        maxQuantities.clear();

        AllDataCleared();
    }

    // ============================================
    // SECTION 79: CARD CREATED EVENT
    // ============================================

    @SimpleEvent(description = "Product Card Created")
    public void CardCreated(String id) {

        EventDispatcher.dispatchEvent(
            this, "CardCreated", id
        );
    }

    // ============================================
    // SECTION 80: CARD CLICKED EVENT
    // ============================================

    @SimpleEvent(description = "Product Card Clicked")
    public void CardClicked(String id) {

        EventDispatcher.dispatchEvent(
            this, "CardClicked", id
        );
    }

    // ============================================
    // SECTION 81: CARD DELETED EVENT
    // ============================================

    @SimpleEvent(description = "Product Card Deleted")
    public void CardDeleted(String id) {

        EventDispatcher.dispatchEvent(
            this, "CardDeleted", id
        );
    }

    // ============================================
    // SECTION 82: CARDS CLEARED EVENT
    // ============================================

    @SimpleEvent(description = "All Product Cards Cleared")
    public void CardsCleared() {

        EventDispatcher.dispatchEvent(
            this, "CardsCleared"
        );
    }

    // ============================================
    // SECTION 83: PRODUCT UPDATED EVENT
    // ============================================

    @SimpleEvent(description = "Product Information Updated")
    public void ProductUpdated(String id) {

        EventDispatcher.dispatchEvent(
            this, "ProductUpdated", id
        );
    }

    // ============================================
    // SECTION 84: ADD TO CART EVENT
    // ============================================

    @SimpleEvent(description = "Add To Cart Clicked")
    public void AddToCartClicked(String id) {

        EventDispatcher.dispatchEvent(
            this, "AddToCartClicked", id
        );
    }

    // ============================================
    // SECTION 85: QUANTITY CHANGED EVENT
    // ============================================

    @SimpleEvent(description = "Cart Quantity Changed")
    public void QuantityChanged(String id, int quantity) {

        EventDispatcher.dispatchEvent(
            this, "QuantityChanged", id, quantity
        );
    }

    // ============================================
    // SECTION 86: CART ITEM REMOVED EVENT
    // ============================================

    @SimpleEvent(description = "Cart Item Removed")
    public void CartItemRemoved(String id) {

        EventDispatcher.dispatchEvent(
            this, "CartItemRemoved", id
        );
    }

    // ============================================
    // SECTION 87: CART CLEARED EVENT
    // ============================================

    @SimpleEvent(description = "Cart Cleared")
    public void CartCleared() {

        EventDispatcher.dispatchEvent(
            this, "CartCleared"
        );
    }

    // ============================================
    // SECTION 88: TOTAL PRICE EVENT
    // ============================================

    @SimpleEvent(description = "Total Price Changed")
    public void TotalPriceChanged(
        String id,
        double totalPrice
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "TotalPriceChanged",
            id,
            totalPrice
        );
    }

    // ============================================
    // SECTION 89: FAVORITE EVENT
    // ============================================

    @SimpleEvent(description = "Favorite Status Changed")
    public void FavoriteChanged(
        String id,
        boolean isFavorite
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "FavoriteChanged",
            id,
            isFavorite
        );
    }

    // ============================================
    // SECTION 90: STOCK CHANGED EVENT
    // ============================================

    @SimpleEvent(description = "Product Stock Changed")
    public void StockChanged(String id, int stock) {

        EventDispatcher.dispatchEvent(
            this, "StockChanged", id, stock
        );
    }

    // ============================================
    // SECTION 91: STOCK LIMIT EVENT
    // ============================================

    @SimpleEvent(description = "Stock Limit Reached")
    public void StockLimitReached(String id) {

        EventDispatcher.dispatchEvent(
            this, "StockLimitReached", id
        );
    }

    // ============================================
    // SECTION 92: IMAGE ERROR EVENT
    // ============================================

    @SimpleEvent(description = "Product Image Error")
    public void ImageError(String id, String message) {

        EventDispatcher.dispatchEvent(
            this, "ImageError", id, message
        );
    }

    // ============================================
    // SECTION 93: GALLERY CHANGED EVENT
    // ============================================

    @SimpleEvent(description = "Gallery Changed")
    public void GalleryChanged(String id, int count) {

        EventDispatcher.dispatchEvent(
            this, "GalleryChanged", id, count
        );
    }

    // ============================================
    // SECTION 94: GALLERY IMAGE SELECTED EVENT
    // ============================================

    @SimpleEvent(description = "Gallery Image Selected")
    public void GalleryImageSelected(
        String id,
        int position,
        String imageUrl
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "GalleryImageSelected",
            id,
            position,
            imageUrl
        );
    }

    // ============================================
    // SECTION 95: GALLERY CLOSED EVENT
    // ============================================

    @SimpleEvent(description = "Gallery Closed")
    public void GalleryClosed(String id) {

        EventDispatcher.dispatchEvent(
            this, "GalleryClosed", id
        );
    }

    // ============================================
    // SECTION 96: PROFILE CHANGED EVENT
    // ============================================

    @SimpleEvent(description = "Profile Information Changed")
    public void ProfileChanged(String key, String value) {

        EventDispatcher.dispatchEvent(
            this, "ProfileChanged", key, value
        );
    }

    // ============================================
    // SECTION 97: PROFILE CLEARED EVENT
    // ============================================

    @SimpleEvent(description = "Profile Cleared")
    public void ProfileCleared() {

        EventDispatcher.dispatchEvent(
            this, "ProfileCleared"
        );
    }

    // ============================================
    // SECTION 98: TABLE CHANGED EVENT
    // ============================================

    @SimpleEvent(description = "Table Data Changed")
    public void TableChanged(String rowId) {

        EventDispatcher.dispatchEvent(
            this, "TableChanged", rowId
        );
    }

    // ============================================
    // SECTION 99: TABLE CLEARED EVENT
    // ============================================

    @SimpleEvent(description = "Table Cleared")
    public void TableCleared() {

        EventDispatcher.dispatchEvent(
            this, "TableCleared"
        );
    }

    // ============================================
    // SECTION 100: DATABASE RESPONSE EVENT
    // ============================================

    @SimpleEvent(description = "Supabase Database Response")
    public void DatabaseResponse(
        String method,
        int statusCode,
        String response
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "DatabaseResponse",
            method,
            statusCode,
            response
        );
    }

    // ============================================
    // SECTION 101: DATABASE ERROR EVENT
    // ============================================

    @SimpleEvent(description = "Supabase Database Error")
    public void DatabaseError(String message) {

        EventDispatcher.dispatchEvent(
            this, "DatabaseError", message
        );
    }

    // ============================================
    // SECTION 102: ALL DATA CLEARED EVENT
    // ============================================

    @SimpleEvent(description = "All Extension Data Cleared")
    public void AllDataCleared() {

        EventDispatcher.dispatchEvent(
            this, "AllDataCleared"
        );
    }

    // ============================================
    // END OF BONDHU BAZAR ALL IN ONE EXTENSION
    // ============================================

}

