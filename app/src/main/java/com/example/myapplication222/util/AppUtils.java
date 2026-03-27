package com.example.myapplication222.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AppUtils {

    public static void showToast(Context ctx, String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }

    public static void showSnackbar(View view, String msg) {
        Snackbar.make(view, msg, Snackbar.LENGTH_LONG).show();
    }

    public static void showErrorSnackbar(View view, String msg) {
        Snackbar snackbar = Snackbar.make(view, msg, Snackbar.LENGTH_LONG);
        snackbar.getView().setBackgroundColor(0xFFE74C3C);
        snackbar.show();
    }

    public static void hideKeyboard(Activity activity) {
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public static String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "";
        try {
            SimpleDateFormat input  = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            Date date = input.parse(isoDate);
            return date != null ? output.format(date) : isoDate;
        } catch (ParseException e) {
            return isoDate.substring(0, Math.min(10, isoDate.length()));
        }
    }

    public static String getAtsGradeColor(double score) {
        if (score >= 80) return "#27AE60";
        if (score >= 60) return "#F39C12";
        return "#E74C3C";
    }

    public static int getAtsGradeColorRes(double score) {
        if (score >= 80) return 0xFF27AE60;
        if (score >= 60) return 0xFFF39C12;
        return 0xFFE74C3C;
    }

    public static File savePdfToDownloads(Context context, byte[] pdfBytes, String filename) throws IOException {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!downloadsDir.exists()) downloadsDir.mkdirs();

        String safeName = filename.replaceAll("[^a-zA-Z0-9_\\-\\s]", "").trim();
        if (!safeName.endsWith(".pdf")) safeName += ".pdf";

        File file = new File(downloadsDir, safeName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(pdfBytes);
        }
        return file;
    }

    public static File savePdfToCache(Context context, byte[] pdfBytes, String filename) throws IOException {
        File cacheDir = new File(context.getCacheDir(), "resumes");
        if (!cacheDir.exists()) cacheDir.mkdirs();

        String safeName = filename.replaceAll("[^a-zA-Z0-9_\\-\\s]", "").trim();
        if (!safeName.endsWith(".pdf")) safeName += ".pdf";

        File file = new File(cacheDir, safeName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(pdfBytes);
        }
        return file;
    }

    public static void openPdf(Activity activity, File file) {
        Uri uri = FileProvider.getUriForFile(activity,
                activity.getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        activity.startActivity(Intent.createChooser(intent, "Open PDF"));
    }

    public static boolean isValidEmail(String email) {
        return email != null && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("[6-9]\\d{9}");
    }

    public static String sanitizeFilename(String name) {
        if (name == null || name.trim().isEmpty()) return "my_resume";
        return name.trim().replaceAll("[^a-zA-Z0-9_\\-\\s]", "").replace(" ", "_").toLowerCase();
    }
}

