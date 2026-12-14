package com.soniyasajghor.hisab;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    LinearLayout root, list;
    TextView totals, selectedDateText;
    EditText productName, buyPrice, sellPrice;
    EditText serviceName, servicePrice;

    JSONArray records;
    android.content.SharedPreferences prefs;

    String selectedDate;

    int pink = Color.rgb(230, 70, 140);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences("hisab", MODE_PRIVATE);
        loadRecords();
        selectedDate = today();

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

        selectedDateText = new TextView(this);
        selectedDateText.setTextSize(18);
        selectedDateText.setGravity(Gravity.CENTER);
        selectedDateText.setTextColor(Color.DKGRAY);
        root.addView(selectedDateText);

        Button dateButton = button("📅 তারিখ নির্বাচন করুন");
        root.addView(dateButton);
        dateButton.setOnClickListener(v -> chooseDate());

        Button historyButton = button("📖 আগের দিনের হিসাব দেখুন");
        root.addView(historyButton);
        historyButton.setOnClickListener(v -> showHistory());

        heading("📦 পণ্য বিক্রির হিসাব");

        productName = input("পণ্যের নাম লিখুন");
        buyPrice = input("কেনা দাম");
        sellPrice = input("বিক্রির দাম");

        Button addProduct = button("পণ্য যোগ করুন");
        root.addView(addProduct);
        addProduct.setOnClickListener(v -> addProduct());

        heading("💄 সার্ভিসের হিসাব");

        serviceName = input("সার্ভিসের নাম");
        servicePrice = input("সার্ভিসের মূল্য");

        Button addService = button("সার্ভিস যোগ করুন");
        root.addView(addService);
        addService.setOnClickListener(v -> addService());

        heading("📊 নির্বাচিত দিনের মোট হিসাব");

        totals = new TextView(this);
        totals.setTextSize(17);
        totals.setTextColor(Color.DKGRAY);
        totals.setPadding(12, 15, 12, 15);
        totals.setBackgroundColor(Color.WHITE);
        root.addView(totals);

        heading("🧾 এই দিনের বিক্রির তালিকা");

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        refresh();
    }

    String today() {
        return new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    String displayDate(String date) {
        try {
            Date d = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault()).parse(date);

            return new SimpleDateFormat(
                "dd-MM-yyyy", Locale.getDefault()).format(d);
        } catch (Exception e) {
            return date;
        }
    }

    void chooseDate() {
        Calendar c = Calendar.getInstance();

        try {
            c.setTime(new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault()).parse(selectedDate));
        } catch (Exception ignored) {}

        DatePickerDialog dialog = new DatePickerDialog(
            this,
            (view, year, month, day) -> {
                Calendar chosen = Calendar.getInstance();
                chosen.set(year, month, day);
                selectedDate = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault())
                    .format(chosen.getTime());
                refresh();
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    void showHistory() {
        TreeSet<String> dates = new TreeSet<>(
            Collections.reverseOrder());

        for (int i = 0; i < records.length(); i++) {
            try {
                dates.add(records.getJSONObject(i).getString("date"));
            } catch (Exception ignored) {}
        }

        if (dates.isEmpty()) {
            toast("এখনো কোনো হিসাব জমা হয়নি");
            return;
        }

        String[] options = dates.toArray(new String[0]);

        for (int i = 0; i < options.length; i++) {
            options[i] = displayDate(options[i]);
        }

        new AlertDialog.Builder(this)
            .setTitle("📖 আগের দিনের হিসাব")
            .setItems(options, (dialog, which) -> {
                selectedDate = new ArrayList<>(dates).get(which);
                refresh();
            })
            .setNegativeButton("বন্ধ", null)
            .show();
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
        e.setInputType(8194);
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
            double buy = Double.parseDouble(
                buyPrice.getText().toString());
            double sell = Double.parseDouble(
                sellPrice.getText().toString());

            if (name.isEmpty() || buy < 0 || sell < 0)
                throw new Exception();

            JSONObject item = new JSONObject();
            item.put("date", selectedDate);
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
            toast("নাম ও সঠিক দাম লিখুন");
        }
    }

    void addService() {
        String name = serviceName.getText().toString().trim();

        try {
            double price = Double.parseDouble(
                servicePrice.getText().toString());

            if (name.isEmpty() || price < 0)
                throw new Exception();

            JSONObject item = new JSONObject();
            item.put("date", selectedDate);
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
            toast("সার্ভিসের নাম ও মূল্য লিখুন");
        }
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
        prefs.edit().putString(
            "records", records.toString()).apply();
    }

    void refresh() {
        selectedDateText.setText(
            "📅 তারিখ: " + displayDate(selectedDate));

        double totalBuy = 0;
        double totalSales = 0;
        double totalProfit = 0;
        int count = 0;

        list.removeAllViews();

        for (int i = 0; i < records.length(); i++) {
            try {
                JSONObject item = records.getJSONObject(i);

                if (!selectedDate.equals(item.getString("date")))
                    continue;

                totalBuy += item.getDouble("buy");
                totalSales += item.getDouble("sale");
                totalProfit += item.getDouble("profit");
                count++;

                TextView row = new TextView(this);
                row.setText(
                    item.getString("name") +
                    "\nধরন: " +
                    (item.getString("type").equals("service")
                        ? "সার্ভিস" : "পণ্য") +
                    "\nকেনা: ৳" + item.getDouble("buy") +
                    " | বিক্রি: ৳" + item.getDouble("sale") +
                    "\nলাভ: ৳" + item.getDouble("profit"));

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
            "\nমোট পণ্য ও সার্ভিস: " + count + "টি"
        );
    }

    void toast(String message) {
        Toast.makeText(
            this, message, Toast.LENGTH_SHORT).show();
    }
}

