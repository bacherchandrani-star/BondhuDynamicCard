package com.bondhubazar.dynamiccard.bondhudynamiccard;

// =============================================
// Android Imports
// =============================================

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

// =============================================
// App Inventor Imports
// =============================================

import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleEvent;

import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.HVArrangement;
import com.google.appinventor.components.runtime.Form;
import com.google.appinventor.components.runtime.EventDispatcher;

// =============================================
// Java Imports
// =============================================

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

// =============================================
// EXTENSION
// =============================================

@Extension(
    description = "Bondhu Bazar Dynamic Product Card with Image, Cart, Quantity, Favorite and Ripple.",
    icon = "icon.png"
)

public class BondhuDynamicCard
        extends AndroidNonvisibleComponent {

    private final Form form;

    // =============================================
    // CARD STORAGE
    // =============================================

    private final HashMap<String, View> cards =
        new HashMap<>();

    private final HashMap<String, TextView> titles =
        new HashMap<>();

    private final HashMap<String, TextView> prices =
        new HashMap<>();

    private final HashMap<String, TextView> packs =
        new HashMap<>();

    private final HashMap<String, TextView> hearts =
        new HashMap<>();

    private final HashMap<String, ImageView> images =
        new HashMap<>();

    private final HashMap<String, TextView> quantityLabels =
        new HashMap<>();

    private final HashMap<String, Button> addButtons =
        new HashMap<>();

    private final HashMap<String, LinearLayout> quantityRows =
        new HashMap<>();

    // =============================================
    // PRODUCT DATA
    // =============================================

    private final HashMap<String, Integer> quantities =
        new HashMap<>();

    private final HashMap<String, Boolean> favoriteStates =
        new HashMap<>();

    // =============================================
    // CONSTRUCTOR
    // =============================================

    public BondhuDynamicCard(ComponentContainer container) {

        super(container.$form());

        form = container.$form();
    }

    // =============================================
    // DP CONVERTER
    // =============================================

    private int dp(float value) {

        return (int) (
            value *
            form.getResources()
                .getDisplayMetrics()
                .density + 0.5f
        );
    }

    // =============================================
    // ROUNDED BACKGROUND
    // =============================================

    private GradientDrawable rounded(
        int color,
        int radius
    ) {

        GradientDrawable bg =
            new GradientDrawable();

        bg.setColor(color);

        bg.setCornerRadius(dp(radius));

        return bg;
    }

    // =============================================
    // CARD RIPPLE
    // =============================================

    private RippleDrawable createCardRipple() {

        GradientDrawable background =
            rounded(Color.WHITE, 18);

        GradientDrawable mask =
            rounded(Color.WHITE, 18);

        ColorStateList rippleColor =
            ColorStateList.valueOf(
                Color.parseColor("#40166534")
            );

        return new RippleDrawable(
            rippleColor,
            background,
            mask
        );
    }

    // =============================================
    // TEXT CREATOR
    // =============================================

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

    // =============================================
    // BUTTON CREATOR
    // =============================================

    private Button makeButton(
        String text,
        int textSize,
        int textColor,
        int backgroundColor
    ) {

        Button button = new Button(form);

        button.setText(text);

        button.setTextSize(textSize);

        button.setTextColor(textColor);

        button.setAllCaps(false);

        button.setTypeface(
            null,
            Typeface.BOLD
        );

        button.setBackground(
            rounded(backgroundColor, 30)
        );

        return button;
    }

    // =============================================
    // CREATE CARD
    // =============================================

    @SimpleFunction(
        description = "Create a dynamic product card."
    )

    public void CreateCard(
        HVArrangement parent,
        String id,
        String title,
        String pack,
        String price
    ) {

        if (parent == null || id == null) {
            return;
        }

        if (id.trim().isEmpty()) {
            return;
        }

        View parentView = parent.getView();

        if (!(parentView instanceof ViewGroup)) {
            return;
        }

        ViewGroup container =
            (ViewGroup) parentView;

        // একই ID থাকলে আগের Card মুছে ফেলবে
        if (cards.containsKey(id)) {
            RemoveCard(id);
        }

        // =============================================
        // OUTER CARD
        // =============================================

        FrameLayout card =
            new FrameLayout(form);

        // Ripple-সহ Background
        card.setBackground(
            createCardRipple()
        );

        card.setClickable(true);

        card.setFocusable(true);

        card.setElevation(dp(4));

        // =============================================
        // CONTENT LAYOUT
        // =============================================

        LinearLayout content =
            new LinearLayout(form);

        content.setOrientation(
            LinearLayout.VERTICAL
        );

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

        card.addView(
            content,
            contentParams
        );

        // =============================================
        // TOP SECTION
        // =============================================

        LinearLayout top =
            new LinearLayout(form);

        top.setOrientation(
            LinearLayout.HORIZONTAL
        );

        top.setGravity(
            Gravity.CENTER_VERTICAL
        );

        // =============================================
        // PRODUCT IMAGE
        // =============================================

        ImageView image =
            new ImageView(form);

        image.setScaleType(
            ImageView.ScaleType.CENTER_CROP
        );

        image.setBackground(
            rounded(
                Color.rgb(248, 248, 248),
                14
            )
        );

        image.setClipToOutline(true);

        LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(
                dp(112),
                dp(112)
            );

        top.addView(
            image,
            imageParams
        );

        // =============================================
        // PRODUCT DETAILS
        // =============================================

        LinearLayout details =
            new LinearLayout(form);

        details.setOrientation(
            LinearLayout.VERTICAL
        );

        details.setGravity(
            Gravity.CENTER_VERTICAL
        );

        details.setPadding(
            dp(12),
            0,
            0,
            0
        );

        LinearLayout.LayoutParams detailsParams =
            new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
            );

        top.addView(
            details,
            detailsParams
        );

        // =============================================
        // NAME + HEART
        // =============================================

        LinearLayout nameRow =
            new LinearLayout(form);

        nameRow.setOrientation(
            LinearLayout.HORIZONTAL
        );

        nameRow.setGravity(
            Gravity.CENTER_VERTICAL
        );

        // Product Name
        TextView name =
            makeText(
                title,
                20,
                Color.BLACK
            );

        name.setTypeface(
            null,
            Typeface.BOLD
        );

        name.setMaxLines(2);

        LinearLayout.LayoutParams nameParams =
            new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
            );

        nameRow.addView(
            name,
            nameParams
        );

        // =============================================
        // FAVORITE HEART
        // =============================================

        TextView heart =
            makeText(
                "♡",
                30,
                Color.RED
            );

        heart.setGravity(
            Gravity.CENTER
        );

        heart.setClickable(true);

        heart.setFocusable(true);

        nameRow.addView(
            heart,
            new LinearLayout.LayoutParams(
                dp(38),
                dp(42)
            )
        );

        details.addView(nameRow);

        // =============================================
        // PRICE
        // =============================================

        TextView priceText =
            makeText(
                price,
                24,
                Color.rgb(0, 120, 45)
            );

        priceText.setTypeface(
            null,
            Typeface.BOLD
        );

        priceText.setPadding(
            0,
            dp(5),
            0,
            dp(3)
        );

        details.addView(priceText);

        // =============================================
        // PACK
        // =============================================

        TextView packText =
            makeText(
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

        // TOP CONTENT ADD
        content.addView(top);

        // =============================================
        // ADD TO CART BUTTON
        // =============================================

        Button addButton =
            makeButton(
                "🛒 Add to Cart",
                16,
                Color.WHITE,
                Color.rgb(20, 145, 55)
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

        content.addView(
            addButton,
            addParams
        );

        // =============================================
        // QUANTITY ROW
        // =============================================

        LinearLayout qtyRow =
            new LinearLayout(form);

        qtyRow.setOrientation(
            LinearLayout.HORIZONTAL
        );

        qtyRow.setGravity(
            Gravity.CENTER
        );

        qtyRow.setVisibility(
            View.GONE
        );

        // =============================================
        // MINUS BUTTON
        // =============================================

        Button minus =
            makeButton(
                "−",
                24,
                Color.WHITE,
                Color.RED
            );

        // =============================================
        // QUANTITY TEXT
        // =============================================

        TextView qtyText =
            makeText(
                "0",
                21,
                Color.BLACK
            );

        qtyText.setTypeface(
            null,
            Typeface.BOLD
        );

        qtyText.setGravity(
            Gravity.CENTER
        );

        qtyText.setBackground(
            rounded(
                Color.rgb(225, 250, 230),
                12
            )
        );

        // =============================================
        // PLUS BUTTON
        // =============================================

        Button plus =
            makeButton(
                "+",
                24,
                Color.WHITE,
                Color.rgb(0, 150, 45)
            );

        // =============================================
        // QUANTITY ROW LAYOUT
        // =============================================

        LinearLayout.LayoutParams minusParams =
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

        LinearLayout.LayoutParams plusParams =
            new LinearLayout.LayoutParams(
                0,
                dp(48),
                1
            );

        qtyRow.addView(
            minus,
            minusParams
        );

        qtyRow.addView(
            qtyText,
            numberParams
        );

        qtyRow.addView(
            plus,
            plusParams
        );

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

        content.addView(
            qtyRow,
            qtyParams
        );

        // =============================================
        // SAVE VIEWS
        // =============================================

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

        // =============================================
        // FAVORITE CLICK
        // =============================================

        heart.setOnClickListener(v -> {

            boolean selected =
                !Boolean.TRUE.equals(
                    favoriteStates.get(id)
                );

            favoriteStates.put(
                id,
                selected
            );

            heart.setText(
                selected ? "♥" : "♡"
            );

            heart.setTextColor(
                selected
                    ? Color.RED
                    : Color.RED
            );

            FavoriteChanged(
                id,
                selected
            );
        });

        // =============================================
        // ADD TO CART CLICK
        // =============================================

        addButton.setOnClickListener(v -> {

            int qty = 1;

            quantities.put(
                id,
                qty
            );

            qtyText.setText(
                String.valueOf(qty)
            );

            addButton.setVisibility(
                View.GONE
            );

            qtyRow.setVisibility(
                View.VISIBLE
            );

            AddToCartClicked(id);

            QuantityChanged(
                id,
                qty
            );
        });

        // =============================================
        // PLUS CLICK
        // =============================================

        plus.setOnClickListener(v -> {

            Integer oldQty =
                quantities.get(id);

            int qty =
                (oldQty == null ? 0 : oldQty) + 1;

            quantities.put(
                id,
                qty
            );

            qtyText.setText(
                String.valueOf(qty)
            );

            QuantityChanged(
                id,
                qty
            );
        });

        // =============================================
        // MINUS CLICK
        // =============================================

        minus.setOnClickListener(v -> {

            Integer oldQty =
                quantities.get(id);

            int qty =
                (oldQty == null ? 0 : oldQty) - 1;

            if (qty <= 0) {

                qty = 0;

                qtyRow.setVisibility(
                    View.GONE
                );

                addButton.setVisibility(
                    View.VISIBLE
                );
            }

            quantities.put(
                id,
                qty
            );

            qtyText.setText(
                String.valueOf(qty)
            );

            QuantityChanged(
                id,
                qty
            );
        });

        // =============================================
        // CARD CLICK
        // =============================================

        card.setOnClickListener(v -> {

            CardClicked(id);

        });

        // =============================================
        // ADD CARD TO PARENT
        // =============================================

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

        container.addView(
            card,
            cardParams
        );

        // =============================================
        // CARD CREATED EVENT
        // =============================================

        CardCreated(id);
    }

    // =============================================
    // SET IMAGE FROM URL
    // =============================================

    @SimpleFunction(
        description = "Load a product image from an image URL."
    )

    public void SetImage(
        String id,
        String imageUrl
    ) {

        ImageView image =
            images.get(id);

        if (image == null) {
            return;
        }

        if (imageUrl == null ||
            imageUrl.trim().isEmpty()) {

            ImageError(
                id,
                "Image URL is empty"
            );

            return;
        }

        final String finalUrl =
            imageUrl.trim();

        new Thread(() -> {

            HttpURLConnection connection = null;

            Bitmap bitmap = null;

            try {

                URL url =
                    new URL(finalUrl);

                connection =
                    (HttpURLConnection)
                    url.openConnection();

                connection.setConnectTimeout(
                    15000
                );

                connection.setReadTimeout(
                    15000
                );

                connection.setRequestMethod(
                    "GET"
                );

                connection.setDoInput(
                    true
                );

                connection.connect();

                int responseCode =
                    connection.getResponseCode();

                if (responseCode !=
                    HttpURLConnection.HTTP_OK) {

                    throw new Exception(
                        "HTTP Error: " +
                        responseCode
                    );
                }

                bitmap =
                    BitmapFactory.decodeStream(
                        connection.getInputStream()
                    );

                if (bitmap == null) {

                    throw new Exception(
                        "Unable to decode image"
                    );
                }

                final Bitmap finalBitmap =
                    bitmap;

                form.runOnUiThread(() -> {

                    // Card এখনও আছে কি না পরীক্ষা
                    if (images.get(id) == image) {

                        image.setImageBitmap(
                            finalBitmap
                        );
                    }

                });

            } catch (Exception e) {

                final String error =
                    e.getMessage() == null
                        ? "Unknown image error"
                        : e.getMessage();

                form.runOnUiThread(() -> {

                    if (images.get(id) == image) {

                        ImageError(
                            id,
                            error
                        );
                    }

                });

            } finally {

                if (connection != null) {

                    connection.disconnect();
                }
            }

        }).start();
    }

    // =============================================
    // SET TITLE
    // =============================================

    @SimpleFunction(
        description = "Change product title."
    )

    public void SetTitle(
        String id,
        String title
    ) {

        TextView view =
            titles.get(id);

        if (view != null) {

            view.setText(
                title
            );
        }
    }

    // =============================================
    // SET PRICE
    // =============================================

    @SimpleFunction(
        description = "Change product price."
    )

    public void SetPrice(
        String id,
        String price
    ) {

        TextView view =
            prices.get(id);

        if (view != null) {

            view.setText(
                price
            );
        }
    }

    // =============================================
    // SET PACK
    // =============================================

    @SimpleFunction(
        description = "Change product pack size."
    )

    public void SetPack(
        String id,
        String pack
    ) {

        TextView view =
            packs.get(id);

        if (view != null) {

            view.setText(
                pack
            );
        }
    }

    // =============================================
    // GET QUANTITY
    // =============================================

    @SimpleFunction(
        description = "Get current product quantity."
    )

    public int GetQuantity(
        String id
    ) {

        Integer qty =
            quantities.get(id);

        return qty == null
            ? 0
            : qty;
    }

    // =============================================
    // IS FAVORITE
    // =============================================

    @SimpleFunction(
        description = "Check whether a product is favorite."
    )

    public boolean IsFavorite(
        String id
    ) {

        Boolean value =
            favoriteStates.get(id);

        return value != null &&
               value;
    }

    // =============================================
    // REMOVE CARD
    // =============================================

    @SimpleFunction(
        description = "Remove a product card using its ID."
    )

    public void RemoveCard(
        String id
    ) {

        View card =
            cards.get(id);

        if (card != null) {

            if (card.getParent()
                instanceof ViewGroup) {

                ((ViewGroup)
                    card.getParent())
                    .removeView(card);
            }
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

    // =============================================
    // CLEAR ALL CARDS
    // =============================================

    @SimpleFunction(
        description = "Remove all cards from the given arrangement."
    )

    public void ClearCards(
        HVArrangement parent
    ) {

        if (parent == null) {
            return;
        }

        View view =
            parent.getView();

        if (view instanceof ViewGroup) {

            ((ViewGroup)
                view).removeAllViews();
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

    // =============================================
    // CARD CREATED EVENT
    // =============================================

    @SimpleEvent(
        description = "Triggered when a product card is created."
    )

    public void CardCreated(
        String id
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "CardCreated",
            id
        );
    }

    // =============================================
    // ADD TO CART EVENT
    // =============================================

    @SimpleEvent(
        description = "Triggered when Add to Cart is clicked."
    )

    public void AddToCartClicked(
        String id
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "AddToCartClicked",
            id
        );
    }

    // =============================================
    // QUANTITY CHANGED EVENT
    // =============================================

    @SimpleEvent(
        description = "Triggered whenever product quantity changes."
    )

    public void QuantityChanged(
        String id,
        int quantity
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "QuantityChanged",
            id,
            quantity
        );
    }

    // =============================================
    // FAVORITE CHANGED EVENT
    // =============================================

    @SimpleEvent(
        description = "Triggered when favorite state changes."
    )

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

    // =============================================
    // CARD CLICKED EVENT
    // =============================================

    @SimpleEvent(
        description = "Triggered when the card background is clicked."
    )

    public void CardClicked(
        String id
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "CardClicked",
            id
        );
    }

    // =============================================
    // IMAGE ERROR EVENT
    // =============================================

    @SimpleEvent(
        description = "Triggered when an image fails to load."
    )

    public void ImageError(
        String id,
        String error
    ) {

        EventDispatcher.dispatchEvent(
            this,
            "ImageError",
            id,
            error
        );
    }

}
