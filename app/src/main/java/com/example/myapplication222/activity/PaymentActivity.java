package com.example.myapplication222.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication222.R;
import com.example.myapplication222.api.ApiClient;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.util.AppUtils;
import com.example.myapplication222.util.SessionManager;
import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class PaymentActivity extends AppCompatActivity implements PaymentResultWithDataListener {

    private String orderId;
    private long amount;
    private String keyId;
    private String resumeId;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        sessionManager = new SessionManager(this);

        orderId  = getIntent().getStringExtra("orderId");
        amount   = getIntent().getLongExtra("amount", 900);
        keyId    = getIntent().getStringExtra("keyId");
        resumeId = getIntent().getStringExtra("resumeId");

        Checkout.preload(getApplicationContext());
        startRazorpayCheckout();
    }

    private void startRazorpayCheckout() {
        try {
            Checkout checkout = new Checkout();
            checkout.setKeyID(keyId);
            checkout.setImage(R.mipmap.ic_launcher);

            JSONObject options = new JSONObject();
            options.put("name", "Resume Builder AI");
            options.put("description", "Resume creation - 1 resume");
            options.put("order_id", orderId);
            options.put("amount", amount);
            options.put("currency", "INR");
            options.put("prefill.email", sessionManager.getUserEmail());
            options.put("prefill.contact", sessionManager.getUserPhone());
            options.put("theme.color", "#1A3A5C");

            checkout.open(this, options);
        } catch (JSONException e) {
            AppUtils.showToast(this, "Payment initialization error.");
            finish();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentId, PaymentData paymentData) {
        // Verify payment on server
        Map<String, String> body = new HashMap<>();
        body.put("razorpayOrderId",   orderId);
        body.put("razorpayPaymentId", razorpayPaymentId);
        body.put("razorpaySignature", paymentData.getSignature());
        if (resumeId!=null) body.put("resumeId", resumeId);


    }

    @Override
    public void onPaymentError(int code, String response, PaymentData paymentData) {
        AppUtils.showToast(this, "Payment failed. No amount deducted.");
        setResult(RESULT_CANCELED);
        finish();
    }
}

