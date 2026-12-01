package com.mostafa.statscalc;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    EditText input;
    TextView out;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Statistics Calculator", "حاسبة الإحصاء"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        TextView hint = new TextView(this);
        hint.setText(t("Enter numbers separated by spaces, commas or new lines.", "اكتب الأرقام بينها مسافة أو فاصلة أو سطر جديد."));
        root.addView(hint, new LinearLayout.LayoutParams(-1, -2));
        input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);
        input.setGravity(Gravity.TOP);
        input.setHint("5 8 12 12 20");
        root.addView(input, new LinearLayout.LayoutParams(-1, -2));
        Button go = new Button(this);
        go.setText(t("Calculate", "احسب"));
        go.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(go, new LinearLayout.LayoutParams(-1, -2));
        out = new TextView(this);
        out.setTextSize(18);
        out.setTextIsSelectable(true);
        out.setPadding(0, dp(16), 0, 0);
        root.addView(out, new LinearLayout.LayoutParams(-1, -2));
        setContentView(sv);
    }

    String f(double v) {
        if (Math.abs(v) < 1e-12) v = 0;
        if (v == Math.rint(v) && Math.abs(v) < 1e12) return String.valueOf((long) v);
        String s = String.format(Locale.US, "%.4f", v);
        while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }

    void calc() {
        String raw = input.getText().toString().replace(',', ' ').replace(';', ' ').replace((char) 1548, ' ');
        String[] parts = raw.trim().split("\\s+");
        List<Double> list = new ArrayList<Double>();
        for (String p : parts) {
            if (p.length() == 0) continue;
            try {
                list.add(Double.parseDouble(p));
            } catch (Exception e) {
                out.setText(t("Not a number: ", "مش رقم: ") + p);
                return;
            }
        }
        int n = list.size();
        if (n == 0) {
            out.setText(t("Enter at least one number.", "اكتب رقم واحد على الأقل."));
            return;
        }
        double[] a = new double[n];
        double sum = 0;
        for (int i = 0; i < n; i++) { a[i] = list.get(i); sum += a[i]; }
        Arrays.sort(a);
        double mean = sum / n;
        double median = n % 2 == 1 ? a[n / 2] : (a[n / 2 - 1] + a[n / 2]) / 2;
        int bestCount = 0;
        StringBuilder modes = new StringBuilder();
        int i = 0;
        while (i < n) {
            int j = i;
            while (j < n && a[j] == a[i]) j++;
            int cnt = j - i;
            if (cnt > bestCount) { bestCount = cnt; modes.setLength(0); modes.append(f(a[i])); }
            else if (cnt == bestCount) modes.append(", ").append(f(a[i]));
            i = j;
        }
        double ss = 0;
        for (double x : a) ss += (x - mean) * (x - mean);
        double varP = ss / n;
        StringBuilder sb = new StringBuilder();
        sb.append(t("Count: ", "العدد: ")).append(n).append("\n");
        sb.append(t("Sum: ", "المجموع: ")).append(f(sum)).append("\n");
        sb.append(t("Mean: ", "المتوسط: ")).append(f(mean)).append("\n");
        sb.append(t("Median: ", "الوسيط: ")).append(f(median)).append("\n");
        if (bestCount > 1) sb.append(t("Mode: ", "المنوال: ")).append(modes).append("\n");
        else sb.append(t("Mode: none (no repeated value)", "المنوال: مفيش (مفيش قيمة متكررة)")).append("\n");
        sb.append(t("Min: ", "الأصغر: ")).append(f(a[0])).append("   ").append(t("Max: ", "الأكبر: ")).append(f(a[n - 1])).append("\n");
        sb.append(t("Range: ", "المدى: ")).append(f(a[n - 1] - a[0])).append("\n");
        sb.append(t("Population variance: ", "التباين (مجتمع): ")).append(f(varP)).append("\n");
        sb.append(t("Population std dev: ", "الانحراف المعياري (مجتمع): ")).append(f(Math.sqrt(varP))).append("\n");
        if (n > 1) {
            double varS = ss / (n - 1);
            sb.append(t("Sample variance: ", "التباين (عينة): ")).append(f(varS)).append("\n");
            sb.append(t("Sample std dev: ", "الانحراف المعياري (عينة): ")).append(f(Math.sqrt(varS)));
        }
        out.setText(sb.toString());
    }
}
