package com.soniyasajghor.hisab;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout root, list;
    TextView totals;
    EditText productName, buyPrice, sellPrice;
    EditText serviceName, servicePrice;

    double totalBuy = 0, totalSales = 0, totalProfit = 0;
    int count = 0;

    JSONArray records = new JSONArray();
    android.content.SharedPreferences prefs;

    int pink = Color.rgb(230, 70, 140);
    int gold = Color.rgb(190, 145, 45);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences("hisab", MODE_PRIVATE);
        loadRecords();

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 25);
        root.setBackgroundColor(Color.rgb(255, 245, 250));
        scroll.addView(root);

        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("🌸 সোনিয়া সাজঘর 🌸\nঅ্যান্ড বিউটি পার্লার");
        title.setTextSize(25);
        title.setTextColor(pink);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(5, 20, 5, 20);
        root.addView(title);

        TextView date = new TextView(this);
        date.setText("তারিখ: " +
            new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date()));
        date.setTextSize(17);
        date.setGravity(Gravity.CENTER);
        root.addView(date);

        heading("📦 পণ্য বিক্রির হিসাব");

        productName = input("পণ্যের নাম লিখুন");
        buyPrice = input("কেনা দাম");
        sellPrice = input("বিক্রির দাম");

        Button addProduct = button("পণ্য যোগ করুন");
        root.addView(addProduct);

        addProduct.setOnClickListener(v -> addProduct());

        heading("💄 সার্ভিসের হিসাব");

        serviceName = input("সার্ভিসের নাম (যেমন: ফেসিয়াল)");
        servicePrice = input("সার্ভিসের মূল্য");

        Button addService = button("সার্ভিস যোগ করুন");
        root.addView(addService);

        addService.setOnClickListener(v -> addService());

        heading("📊 আজকের মোট হিসাব");

        totals = new TextView(this);
        totals.setTextSize(17);
        totals.setTextColor(Color.rgb(70, 50, 60));
        totals.setPadding(12, 15, 12, 15);
        totals.setBackgroundColor(Color.WHITE);
        root.addView(totals);

        heading("🧾 বিক্রির তালিকা");

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        refresh();
    }

    void heading(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(20);
        t.setTextColor(pink);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(5, 22, 5, 10);
        root.addView(t);
    }

    EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setPadding(12, 8, 12, 8);
        e.setBackgroundColor(Color.WHITE);
        root.addView(e);
        return e;
    }

    Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(pink));
        return b;
    }

    void addProduct() {
        String name = productName.getText().toString().trim();

        try {
            double buy = Double.parseDouble(buyPrice.getText().toString());
            double sell = Double.parseDouble(sellPrice.getText().toString());

            if (name.isEmpty() || buy < 0 || sell < 0) {
                throw new Exception();
            }

            JSONObject item = new JSONObject();
            item.put("date", today());
            item.put("name", name);
            item.put("buy", buy);
            item.put("sale", sell);
            item.put("profit", sell - buy);
            item.put("type", "product");

            records.put(item);
            saveRecords();

            productName.setText("");
            buyPrice.setText("");
            sellPrice.setText("");

            refresh();
            toast("পণ্য যোগ হয়েছে");

        } catch (Exception e) {
            toast("পণ্যের নাম ও সঠিক দাম লিখুন");
        }
    }

    void addService() {
        String name = serviceName.getText().toString().trim();

        try {
            double price = Double.parseDouble(
                servicePrice.getText().toString());

            if (name.isEmpty() || price < 0) {
                throw new Exception();
            }

            JSONObject item = new JSONObject();
            item.put("date", today());
            item.put("name", name);
            item.put("buy", 0);
            item.put("sale", price);
            item.put("profit", price);
            item.put("type", "service");

            records.put(item);
            saveRecords();

            serviceName.setText("");
            servicePrice.setText("");

            refresh();
            toast("সার্ভিস যোগ হয়েছে");

        } catch (Exception e) {
            toast("সার্ভিসের নাম ও সঠিক মূল্য লিখুন");
        }
    }

    String today() {
        return new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    void loadRecords() {
        try {
            records = new JSONArray(
                prefs.getString("records", "[]"));
        } catch (Exception e) {
            records = new JSONArray();
        }
    }

    void saveRecords() {
        prefs.edit().putString("records", records.toString()).apply();
    }

    void refresh() {
        totalBuy = 0;
        totalSales = 0;
        totalProfit = 0;
        count = 0;

        list.removeAllViews();

        for (int i = 0; i < records.length(); i++) {
            try {
                JSONObject item = records.getJSONObject(i);

                if (!today().equals(item.getString("date"))) continue;

                totalBuy += item.getDouble("buy");
                totalSales += item.getDouble("sale");
                totalProfit += item.getDouble("profit");
                count++;

                TextView row = new TextView(this);
                row.setText(
                    item.getString("name") +
                    "\nবিক্রি: ৳" + item.getDouble("sale") +
                    " | লাভ: ৳" + item.getDouble("profit"));
                row.setTextSize(16);
                row.setPadding(12, 12, 12, 12);
                row.setBackgroundColor(Color.WHITE);
                list.addView(row);

            } catch (Exception ignored) {}
        }

        totals.setText(
            "মোট পণ্য কেনা: ৳" + totalBuy +
            "\nমোট বিক্রি: ৳" + totalSales +
            "\nমোট লাভ/আয়: ৳" + totalProfit +
            "\nমোট বিক্রি ও সার্ভিস: " + count + "টি");
    }

    void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
