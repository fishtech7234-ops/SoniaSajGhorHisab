package com.soniyasajghor.hisab;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root, list;
    private TextView totals, selectedDateText;
    private JSONArray records, products, services;
    private SharedPreferences prefs;
    private String selectedDate;
    private final int pink = Color.rgb(230, 70, 140);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("hisab", MODE_PRIVATE);
        loadData();
        selectedDate = today();
        buildHome();
    }

    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 25);
        root.setBackgroundColor(Color.rgb(255, 245, 250));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("🌸 সোনিয়া সাজঘর 🌸\nঅ্যান্ড বিউটি পার্লার\nদৈনিক হিসাব");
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

        addButton("📅 তারিখ নির্বাচন করুন", this::chooseDate);
        addButton("📖 আগের দিনের হিসাব দেখুন", this::showHistory);

        heading("📦 পণ্য ব্যবস্থাপনা");
        addButton("➕ পণ্য যোগ / সম্পাদনা / মুছুন", this::manageProducts);
        addButton("🛍️ পণ্য বিক্রি করুন", this::sellProduct);

        heading("💄 সার্ভিস ব্যবস্থাপনা");
        addButton("➕ সার্ভিস যোগ / সম্পাদনা / মুছুন", this::manageServices);
        addButton("💅 সার্ভিস বিক্রি করুন", this::sellService);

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

    private void addButton(String text, Runnable action) {
        Button b = button(text);
        root.addView(b);
        b.setOnClickListener(v -> action.run());
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private String displayDate(String date) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date);
            return new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(d);
        } catch (Exception e) {
            return date;
        }
    }

    private void chooseDate() {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate));
        } catch (Exception ignored) {}
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(chosen.getTime());
            refresh();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showHistory() {
        TreeSet<String> dates = new TreeSet<>(Collections.reverseOrder());
        for (int i = 0; i < records.length(); i++) {
            JSONObject item = records.optJSONObject(i);
            if (item != null) dates.add(item.optString("date", ""));
        }
        dates.remove("");
        if (dates.isEmpty()) {
            toast("এখনো কোনো হিসাব জমা হয়নি");
            return;
        }
        ArrayList<String> dateList = new ArrayList<>(dates);
        String[] options = new String[dateList.size()];
        for (int i = 0; i < options.length; i++) options[i] = displayDate(dateList.get(i));
        new AlertDialog.Builder(this).setTitle("📖 আগের দিনের হিসাব")
            .setItems(options, (dialog, which) -> {
                selectedDate = dateList.get(which);
                refresh();
            }).setNegativeButton("বন্ধ", null).show();
    }

    private void manageProducts() {
        String[] names = new String[products.length() + 1];
        names[0] = "➕ নতুন পণ্য যোগ করুন";
        for (int i = 0; i < products.length(); i++) {
            JSONObject p = products.optJSONObject(i);
            names[i + 1] = p == null ? "" : p.optString("name") + " — কেনা ৳" + money(p.optDouble("buy"));
        }
        new AlertDialog.Builder(this).setTitle("📦 পণ্য তালিকা")
            .setItems(names, (d, which) -> {
                if (which == 0) editProduct(-1);
                else editProduct(which - 1);
            }).setNegativeButton("বন্ধ", null).show();
    }

    private void editProduct(int index) {
        JSONObject old = index >= 0 ? products.optJSONObject(index) : null;
        LinearLayout box = dialogBox();
        EditText name = dialogInput("পণ্যের নাম");
        EditText buy = dialogInput("কেনা দাম");
        if (old != null) {
            name.setText(old.optString("name"));
            buy.setText(String.valueOf(old.optDouble("buy")));
        }
        box.addView(name);
        box.addView(buy);
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle(old == null ? "নতুন পণ্য" : "পণ্য সম্পাদনা")
            .setView(box)
            .setPositiveButton("সংরক্ষণ", null)
            .setNegativeButton("বাতিল", null);
        if (old != null) builder.setNeutralButton("মুছে ফেলুন", (d, w) -> {
            products.remove(index);
            saveProducts();
            toast("পণ্য তালিকা থেকে মুছে ফেলা হয়েছে");
        });
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v2 -> {
            String n = name.getText().toString().trim();
            double amount;
            try { amount = Double.parseDouble(buy.getText().toString().trim()); }
            catch (Exception e) { toast("সঠিক কেনা দাম লিখুন"); return; }
            if (n.isEmpty() || amount < 0) { toast("পণ্যের নাম ও সঠিক দাম লিখুন"); return; }
            if (duplicateName(products, n, index)) { toast("এই নামের পণ্য আগে থেকেই আছে"); return; }
            JSONObject item = old == null ? new JSONObject() : old;
            try { item.put("name", n); item.put("buy", amount); }
            catch (Exception ignored) {}
            if (old == null) products.put(item);
            saveProducts();
            dialog.dismiss();
            toast("পণ্য সংরক্ষণ হয়েছে");
        }));
        dialog.show();
    }

    private void sellProduct() {
        if (products.length() == 0) { toast("আগে পণ্য তালিকায় পণ্য যোগ করুন"); return; }
        String[] names = new String[products.length()];
        for (int i = 0; i < products.length(); i++) {
            JSONObject p = products.optJSONObject(i);
            names[i] = p == null ? "" : p.optString("name") + " (কেনা ৳" + money(p.optDouble("buy")) + ")";
        }
        new AlertDialog.Builder(this).setTitle("বিক্রির জন্য পণ্য নির্বাচন করুন")
            .setItems(names, (d, which) -> {
                JSONObject p = products.optJSONObject(which);
                if (p != null) enterProductSale(p);
            }).setNegativeButton("বন্ধ", null).show();
    }

    private void enterProductSale(JSONObject product) {
        LinearLayout box = dialogBox();
        TextView info = new TextView(this);
        double buy = product.optDouble("buy");
        info.setText("পণ্য: " + product.optString("name") + "\nসংরক্ষিত কেনা দাম: ৳" + money(buy));
        info.setTextSize(17);
        box.addView(info);
        EditText sale = dialogInput("বিক্রির দাম লিখুন");
        box.addView(sale);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("পণ্য বিক্রি")
            .setView(box).setPositiveButton("বিক্রি সংরক্ষণ", null)
            .setNegativeButton("বাতিল", null).create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v2 -> {
            double amount;
            try { amount = Double.parseDouble(sale.getText().toString().trim()); }
            catch (Exception e) { toast("সঠিক বিক্রির দাম লিখুন"); return; }
            if (amount < 0) { toast("দাম ঋণাত্মক হতে পারে না"); return; }
            addRecord(product.optString("name"), buy, amount, "product");
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void manageServices() {
        String[] names = new String[services.length() + 1];
        names[0] = "➕ নতুন সার্ভিস যোগ করুন";
        for (int i = 0; i < services.length(); i++) {
            JSONObject s = services.optJSONObject(i);
            names[i + 1] = s == null ? "" : s.optString("name") + " — মূল্য ৳" + money(s.optDouble("price"));
        }
        new AlertDialog.Builder(this).setTitle("💄 সার্ভিস তালিকা")
            .setItems(names, (d, which) -> {
                if (which == 0) editService(-1);
                else editService(which - 1);
            }).setNegativeButton("বন্ধ", null).show();
    }

    private void editService(int index) {
        JSONObject old = index >= 0 ? services.optJSONObject(index) : null;
        LinearLayout box = dialogBox();
        EditText name = dialogInput("সার্ভিসের নাম");
        EditText price = dialogInput("সার্ভিসের মূল্য");
        if (old != null) {
            name.setText(old.optString("name"));
            price.setText(String.valueOf(old.optDouble("price")));
        }
        box.addView(name);
        box.addView(price);
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle(old == null ? "নতুন সার্ভিস" : "সার্ভিস সম্পাদনা")
            .setView(box).setPositiveButton("সংরক্ষণ", null).setNegativeButton("বাতিল", null);
        if (old != null) builder.setNeutralButton("মুছে ফেলুন", (d, w) -> {
            services.remove(index);
            saveServices();
            toast("সার্ভিস তালিকা থেকে মুছে ফেলা হয়েছে");
        });
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v2 -> {
            String n = name.getText().toString().trim();
            double amount;
            try { amount = Double.parseDouble(price.getText().toString().trim()); }
            catch (Exception e) { toast("সঠিক সার্ভিস মূল্য লিখুন"); return; }
            if (n.isEmpty() || amount < 0) { toast("সার্ভিসের নাম ও সঠিক মূল্য লিখুন"); return; }
            if (duplicateName(services, n, index)) { toast("এই নামের সার্ভিস আগে থেকেই আছে"); return; }
            JSONObject item = old == null ? new JSONObject() : old;
            try { item.put("name", n); item.put("price", amount); }
            catch (Exception ignored) {}
            if (old == null) services.put(item);
            saveServices();
            dialog.dismiss();
            toast("সার্ভিস সংরক্ষণ হয়েছে");
        }));
        dialog.show();
    }

    private void sellService() {
        if (services.length() == 0) { toast("আগে সার্ভিস তালিকায় সার্ভিস যোগ করুন"); return; }
        String[] names = new String[services.length()];
        for (int i = 0; i < services.length(); i++) {
            JSONObject s = services.optJSONObject(i);
            names[i] = s == null ? "" : s.optString("name") + " (৳" + money(s.optDouble("price")) + ")";
        }
        new AlertDialog.Builder(this).setTitle("বিক্রির জন্য সার্ভিস নির্বাচন করুন")
            .setItems(names, (d, which) -> {
                JSONObject s = services.optJSONObject(which);
                if (s != null) enterServiceSale(s);
            }).setNegativeButton("বন্ধ", null).show();
    }

    private void enterServiceSale(JSONObject service) {
        double price = service.optDouble("price");
        new AlertDialog.Builder(this)
            .setTitle("সার্ভিস বিক্রি")
            .setMessage("সার্ভিস: " + service.optString("name") + "\nমূল্য: ৳" + money(price))
            .setPositiveButton("বিক্রি সংরক্ষণ", (d, w) ->
                addRecord(service.optString("name"), 0, price, "service"))
            .setNegativeButton("বাতিল", null).show();
    }

    private boolean duplicateName(JSONArray array, String name, int exceptIndex) {
        for (int i = 0; i < array.length(); i++) {
            if (i == exceptIndex) continue;
            JSONObject item = array.optJSONObject(i);
            if (item != null && item.optString("name").equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private void addRecord(String name, double buy, double sale, String type) {
        JSONObject item = new JSONObject();
        try {
            item.put("date", selectedDate);
            item.put("name", name);
            item.put("buy", buy);
            item.put("sale", sale);
            item.put("profit", sale - buy);
            item.put("type", type);
            records.put(item);
            saveRecords();
            refresh();
            toast("বিক্রির হিসাব সংরক্ষণ হয়েছে");
        } catch (Exception e) {
            toast("হিসাব সংরক্ষণ করা যায়নি");
        }
    }

    private void loadData() {
        try { records = new JSONArray(prefs.getString("records", "[]")); }
        catch (Exception e) { records = new JSONArray(); }
        try { products = new JSONArray(prefs.getString("products", "[]")); }
        catch (Exception e) { products = new JSONArray(); }
        try { services = new JSONArray(prefs.getString("services", "[]")); }
        catch (Exception e) { services = new JSONArray(); }
    }

    private void saveRecords() {
        prefs.edit().putString("records", records.toString()).apply();
    }
    private void saveProducts() {
        prefs.edit().putString("products", products.toString()).apply();
    }
    private void saveServices() {
        prefs.edit().putString("services", services.toString()).apply();
    }

    private void refresh() {
        selectedDateText.setText("📅 তারিখ: " + displayDate(selectedDate));
        double totalBuy = 0, totalSales = 0, totalProfit = 0;
        int count = 0;
        list.removeAllViews();
        for (int i = 0; i < records.length(); i++) {
            JSONObject item = records.optJSONObject(i);
            if (item == null || !selectedDate.equals(item.optString("date"))) continue;
            double buy = item.optDouble("buy");
            double sale = item.optDouble("sale");
            double profit = item.has("profit") ? item.optDouble("profit") : sale - buy;
            totalBuy += buy;
            totalSales += sale;
            totalProfit += profit;
            count++;
            TextView row = new TextView(this);
            String type = "service".equals(item.optString("type")) ? "সার্ভিস" : "পণ্য";
            row.setText(item.optString("name") + "\nধরন: " + type +
                "\nকেনা: ৳" + money(buy) + " | বিক্রি: ৳" + money(sale) +
                "\nলাভ: ৳" + money(profit));
            row.setTextSize(16);
            row.setTextColor(Color.DKGRAY);
            row.setPadding(12, 12, 12, 12);
            row.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 10;
            list.addView(row, lp);
        }
        totals.setText("মোট কেনা দাম: ৳" + money(totalBuy) +
            "\nমোট বিক্রি দাম: ৳" + money(totalSales) +
            "\nমোট লাভ: ৳" + money(totalProfit) +
            "\nমোট বিক্রি: " + count + "টি");
    }

    private String money(double value) {
        if (value == Math.rint(value)) return String.format(Locale.getDefault(), "%.0f", value);
        return String.format(Locale.getDefault(), "%.2f", value);
    }

    private void heading(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(20);
        t.setTextColor(pink);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(5, 22, 5, 10);
        root.addView(t);
    }

    private LinearLayout dialogBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(24, 8, 24, 0);
        return box;
    }

    private EditText dialogInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setInputType(8194);
        return e;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(pink));
        return b;
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
