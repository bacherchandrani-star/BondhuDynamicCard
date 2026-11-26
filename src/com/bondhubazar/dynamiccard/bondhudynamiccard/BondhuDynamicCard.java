
package com.bondhubazar.dynamiccard.bondhudynamiccard;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;

import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;

import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.HVArrangement;
import com.google.appinventor.components.runtime.Form;
import com.google.appinventor.components.runtime.EventDispatcher;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

@Extension(
    description = "Bondhu Bazar Product Cards with Full Card Ripple, Cart and Favorites.",
    icon = "icon.png"
)

public class BondhuDynamicCard extends AndroidNonvisibleComponent {

    private final Form form;

    // Product Views
    private final HashMap<String, View> cards = new HashMap<>();
    private final HashMap<String, TextView> titles = new HashMap<>();
    private final HashMap<String, TextView> prices = new HashMap<>();
    private final HashMap<String, TextView> packs = new HashMap<>();
    private final HashMap<String, TextView> hearts = new HashMap<>();
    private final HashMap<String, ImageView> images = new HashMap<>();
    private final HashMap<String, TextView> quantityLabels = new HashMap<>();
    private final HashMap<String, Button> addButtons = new HashMap<>();
    private final HashMap<String, LinearLayout> quantityRows = new HashMap<>();

    // Product Data
    private final HashMap<String, Integer> quantities = new HashMap<>();
    private final HashMap<String, Boolean> favoriteStates = new HashMap<>();

    // Constructor
    public BondhuDynamicCard(ComponentContainer container) {
        super(container.$form());
        form = container.$form();
    }

    // DP Converter
    private int dp(float value) {
        return (int) (
            value * form.getResources()
                .getDisplayMetrics().density + 0.5f
        );
    }

    // Rounded Background
    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable bg = new GradientDrawable();

        bg.setColor(color);
        bg.setCornerRadius(dp(radius));

        return bg;
    }

    // Full Card Ripple
    private RippleDrawable createCardRipple() {

        GradientDrawable background = rounded(
            Color.WHITE,
            18
        );

        GradientDrawable mask = rounded(
            Color.WHITE,
            18
        );

        return new RippleDrawable(
            ColorStateList.valueOf(
                Color.parseColor("#40166534")
            ),
            background,
            mask
        );
    }

    // TextView Creator
    private TextView makeText(
        String text,
        int size,
        int color
    ) {

        TextView view = new TextView(form);

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);

        return view;
    }

    // Create Product Card
    @SimpleFunction(
        description = "Create a product card with full card ripple."
    )

    public void CreateCard(
        HVArrangement parent,
        String id,
        String title,
        String pack,
        String price
    ) {

        View parentView = parent.getView();

        if (!(parentView instanceof ViewGroup)) {
            return;
        }

        ViewGroup container = (ViewGroup) parentView;

        // Remove old card if same ID exists
        if (cards.containsKey(id)) {
            RemoveCard(id);
        }

        // =================================
        // OUTER CARD
        // =================================

        FrameLayout card = new FrameLayout(form);

        card.setBackground(rounded(Color.WHITE, 18));

        card.setForeground(createCardRipple());

        card.setClickable(true);
        card.setFocusable(true);

        card.setElevation(dp(4));

        // =================================
        // INNER CONTENT
        // =================================

        LinearLayout content = new LinearLayout(form);

        content.setOrientation(LinearLayout.VERTICAL);

        content.setPadding(
            dp(10),
            dp(10),
            dp(10),
            dp(10)
        );

        FrameLayout.LayoutParams contentParams =
            new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            );

        card.addView(content, contentParams);

        // =================================
        // TOP SECTION
        // =================================

        LinearLayout top = new LinearLayout(form);

        top.setOrientation(LinearLayout.HORIZONTAL);

        top.setGravity(Gravity.CENTER_VERTICAL);

        // Product Image
        ImageView image = new ImageView(form);

        image.setScaleType(
            ImageView.ScaleType.CENTER_CROP
        );

        image.setBackground(
            rounded(Color.rgb(248, 248, 248), 14)
        );

        image.setClipToOutline(true);

        LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(
                dp(112),
                dp(112)
            );

        top.addView(image, imageParams);

        // Product Details
        LinearLayout details = new LinearLayout(form);

        details.setOrientation(LinearLayout.VERTICAL);

        details.setGravity(Gravity.CENTER_VERTICAL);

        details.setPadding(dp(12), 0, 0, 0);

        LinearLayout.LayoutParams detailsParams =
            new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
            );

        top.addView(details, detailsParams);

        // =================================
        // NAME AND HEART
        // =================================

        LinearLayout nameRow = new LinearLayout(form);

        nameRow.setOrientation(LinearLayout.HORIZONTAL);

        nameRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = makeText(
            title,
            20,
            Color.BLACK
        );

        name.setTypeface(null, Typeface.BOLD);

        name.setMaxLines(2);

        LinearLayout.LayoutParams nameParams =
            new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
            );

        nameRow.addView(name, nameParams);

        // Favorite Heart
        TextView heart = makeText(
            "♡",
            30,
            Color.RED
        );

        heart.setGravity(Gravity.CENTER);

        nameRow.addView(
            heart,
            new LinearLayout.LayoutParams(
                dp(38),
                dp(42)
            )
        );

        details.addView(nameRow);

        // =================================
        // PRICE
        // =================================

        TextView priceText = makeText(
            price,
            24,
            Color.rgb(0, 120, 45)
        );

        priceText.setTypeface(null, Typeface.BOLD);

        priceText.setPadding(
            0,
            dp(5),
            0,
            dp(3)
        );

        details.addView(priceText);

        // =================================
        // PACK SIZE
        // =================================

        TextView packText = makeText(
            pack,
            14,
            Color.rgb(35, 130, 75)
        );

        packText.setPadding(
            dp(8),
            dp(4),
            dp(8),
            dp(4)
        );

        packText.setBackground(
            rounded(
                Color.rgb(225, 245, 232),
                20
            )
        );

        details.addView(packText);

        content.addView(top);

        // =================================
        // ADD TO CART BUTTON
        // =================================

        Button addButton = new Button(form);

        addButton.setText("🛒 Add to Cart");

        addButton.setTextSize(16);

        addButton.setTextColor(Color.WHITE);

        addButton.setAllCaps(false);

        addButton.setTypeface(null, Typeface.BOLD);

        addButton.setBackground(
            rounded(
                Color.rgb(20, 145, 55),
                30
            )
        );

        LinearLayout.LayoutParams addParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(50)
            );

        addParams.setMargins(
            0,
            dp(12),
            0,
            0
        );

        content.addView(addButton, addParams);

        // =================================
        // QUANTITY ROW
        // =================================

        LinearLayout qtyRow = new LinearLayout(form);

        qtyRow.setOrientation(
            LinearLayout.HORIZONTAL
        );

        qtyRow.setGravity(Gravity.CENTER);

        qtyRow.setVisibility(View.GONE);

        // Minus Button
        Button minus = new Button(form);

        minus.setText("−");

        minus.setTextSize(24);

        minus.setTextColor(Color.WHITE);

        minus.setAllCaps(false);

        minus.setBackground(
            rounded(Color.RED, 30)
        );

        // Quantity Text
        TextView qtyText = makeText(
            "1",
            21,
            Color.BLACK
        );

        qtyText.setGravity(Gravity.CENTER);

        qtyText.setBackground(
            rounded(
                Color.rgb(225, 250, 230),
                12
            )
        );

        // Plus Button
        Button plus = new Button(form);

        plus.setText("+");

        plus.setTextSize(24);

        plus.setTextColor(Color.WHITE);

        plus.setAllCaps(false);

        plus.setBackground(
            rounded(
                Color.rgb(0, 150, 45),
                30
            )
        );

        LinearLayout.LayoutParams controlParams =
            new LinearLayout.LayoutParams(
                0,
                dp(48),
                1
            );

        LinearLayout.LayoutParams numberParams =
            new LinearLayout.LayoutParams(
                0,
                dp(48),
                2
            );

        numberParams.setMargins(
            dp(12),
            0,
            dp(12),
            0
        );

        qtyRow.addView(minus, controlParams);

        qtyRow.addView(qtyText, numberParams);

        qtyRow.addView(plus, controlParams);

        LinearLayout.LayoutParams qtyParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(50)
            );

        qtyParams.setMargins(
            0,
            dp(12),
            0,
            0
        );

        content.addView(qtyRow, qtyParams);

        // =================================
        // SAVE REFERENCES
        // =================================

        cards.put(id, card);

        titles.put(id, name);

        prices.put(id, priceText);

        packs.put(id, packText);

        hearts.put(id, heart);

        images.put(id, image);

        quantityLabels.put(id, qtyText);

        addButtons.put(id, addButton);

        quantityRows.put(id, qtyRow);

        quantities.put(id, 0);

        favoriteStates.put(id, false);

        // =================================
        // FAVORITE CLICK
        // =================================

        heart.setOnClickListener(v -> {

            boolean selected =
                !favoriteStates.get(id);

            favoriteStates.put(id, selected);

            heart.setText(
                selected ? "♥" : "♡"
            );

            FavoriteChanged(id, selected);
        });

        // =================================
        // ADD TO CART CLICK
        // =================================

        addButton.setOnClickListener(v -> {

            quantities.put(id, 1);

            qtyText.setText("1");

            addButton.setVisibility(View.GONE);

            qtyRow.setVisibility(View.VISIBLE);

            AddToCartClicked(id);

            QuantityChanged(id, 1);
        });

        // =================================
        // PLUS CLICK
        // =================================

        plus.setOnClickListener(v -> {

            Integer oldQty = quantities.get(id);

            int qty = (oldQty == null ? 0 : oldQty) + 1;

            quantities.put(id, qty);

            qtyText.setText(
                String.valueOf(qty)
            );

            QuantityChanged(id, qty);
        });

        // =================================
        // MINUS CLICK
        // =================================

        minus.setOnClickListener(v -> {

            Integer oldQty = quantities.get(id);

            int qty = (oldQty == null ? 0 : oldQty) - 1;

            if (qty <= 0) {

                qty = 0;

                qtyRow.setVisibility(View.GONE);

                addButton.setVisibility(View.VISIBLE);
            }

            quantities.put(id, qty);

            qtyText.setText(
                String.valueOf(qty)
            );

            QuantityChanged(id, qty);
        });

        // =================================
        // CARD CLICK
        // =================================

        card.setOnClickListener(v -> {

            // Card background click.
            // Add a CardClicked event here if needed.

        });

        // =================================
        // ADD CARD TO PARENT
        // =================================

        LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );

        cardParams.setMargins(
            dp(5),
            dp(7),
            dp(5),
            dp(7)
        );

        container.addView(card, cardParams);

        CardCreated(id);
    }

    // =================================
    // SET PRODUCT IMAGE
    // =================================

    @SimpleFunction(
        description = "Set product image using URL."
    )

    public void SetImage(
        String id,
        String imageUrl
    ) {

        ImageView image = images.get(id);

        if (image == null) {
            return;
        }

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(imageUrl);

                connection = (HttpURLConnection)
                    url.openConnection();

                connection.setConnectTimeout(10000);

                connection.setReadTimeout(10000);

                connection.setDoInput(true);

                connection.connect();

                Bitmap bitmap = BitmapFactory.decodeStream(
                    connection.getInputStream()
                );

                if (bitmap == null) {
                    throw new Exception("Invalid image");
                }

                final Bitmap result = bitmap;

                form.runOnUiThread(() -> {

                    if (images.get(id) == image) {
                        image.setImageBitmap(result);
                    }

                });

            } catch (Exception e) {

                final String error = e.getMessage();

                form.runOnUiThread(() -> {

                    if (images.get(id) == image) {
                        ImageError(id, error);
                    }

                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    // =================================
    // SET TITLE
    // =================================

    @SimpleFunction(
        description = "Change product name."
    )

    public void SetTitle(
        String id,
        String title
    ) {

        if (titles.containsKey(id)) {
            titles.get(id).setText(title);
        }
    }

    // =================================
    // SET PRICE
    // =================================

    @SimpleFunction(
        description = "Change product price."
    )

    public void SetPrice(
        String id,
        String price
    ) {

        if (prices.containsKey(id)) {
            prices.get(id).setText(price);
        }
    }

    // =================================
    // SET PACK
    // =================================

    @SimpleFunction(
        description = "Change product pack size."
    )

    public void SetPack(
        String id,
        String pack
    ) {

        if (packs.containsKey(id)) {
            packs.get(id).setText(pack);
        }
    }

    // =================================
    // GET QUANTITY
    // =================================

    @SimpleFunction(
        description = "Get current product quantity."
    )

    public int GetQuantity(String id) {

        Integer qty = quantities.get(id);

        return qty == null ? 0 : qty;
    }

    // =================================
    // CHECK FAVORITE
    // =================================

    @SimpleFunction(
        description = "Check whether product is favorite."
    )

    public boolean IsFavorite(String id) {

        Boolean value = favoriteStates.get(id);

        return value != null && value;
    }

    // =================================
    // REMOVE CARD
    // =================================

    @SimpleFunction(
        description = "Remove a product card."
    )

    public void RemoveCard(String id) {

        View card = cards.get(id);

        if (card != null &&
            card.getParent() instanceof ViewGroup) {

            ((ViewGroup) card.getParent())
                .removeView(card);
        }

        cards.remove(id);

        titles.remove(id);

        prices.remove(id);

        packs.remove(id);

        hearts.remove(id);

        images.remove(id);

        quantityLabels.remove(id);

        addButtons.remove(id);

        quantityRows.remove(id);

        quantities.remove(id);

        favoriteStates.remove(id);
    }

    // =================================
    // CLEAR ALL CARDS
    // =================================

    @SimpleFunction(
        description = "Remove all product cards."
    )

    public void ClearCards(HVArrangement parent) {

        View view = parent.getView();

        if (view instanceof ViewGroup) {

            ((ViewGroup) view).removeAllViews();
        }

        cards.clear();

        titles.clear();

        prices.clear();

        packs.clear();

        hearts.clear();

        images.clear();

        quantityLabels.clear();

        addButtons.clear();

        quantityRows.clear();

        quantities.clear();

        favoriteStates.clear();
    }

    // =================================
    // EVENTS
    // =================================

    @SimpleEvent(
        description = "Fires when a product card is created."
    )

    public void CardCreated(String id) {

        EventDispatcher.dispatchEvent(
            this,
            "CardCreated",
            id
        );
    }

    @SimpleEvent(
        description = "Fires when Add to Cart is clicked."
    )

    public void AddToCartClicked(String id) {

      
