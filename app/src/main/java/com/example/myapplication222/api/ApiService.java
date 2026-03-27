package com.example.myapplication222.api;

import com.example.myapplication222.model.AdWatchResponseModel;
import com.example.myapplication222.model.AdminDashboardModel;
import com.example.myapplication222.model.ApiResponse;
import com.example.myapplication222.model.AtsScoreModel;
import com.example.myapplication222.model.AuthResponse;
import com.example.myapplication222.model.PaymentOrderModel;
import com.example.myapplication222.model.QuotaModel;
import com.example.myapplication222.model.ResumeModel;
import com.example.myapplication222.model.UserModel;
import com.example.myapplication222.model.UserSummaryModel;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ===== AUTH =====
    @POST("auth/login")
    Call<ApiResponse<AuthResponse>> login(@Body Map<String, String> body);

    @POST("auth/google")
    Call<ApiResponse<AuthResponse>> googleLogin(@Body Map<String, String> body);

    @POST("auth/refresh")
    Call<ApiResponse<AuthResponse>> refreshToken(@Header("Authorization") String bearerToken);

    @POST("auth/send-otp")
    Call<ApiResponse<Void>> sendOtp(@Body Map<String, String> body);

    @POST("auth/register-otp")
    Call<ApiResponse<AuthResponse>> registerWithOtp(@Body Map<String, String> body);
    // ===== USER =====
    @GET("users/me")
    Call<ApiResponse<UserModel>> getProfile();


    @PUT("users/me")
    Call<ApiResponse<UserModel>> updateProfile(@Body Map<String, String> body);

    // ===== RESUMES =====
    @GET("resumes")
    Call<ApiResponse<List<ResumeModel>>> getAllResumes();

    @GET("resumes/{id}")
    Call<ApiResponse<ResumeModel>> getResume(@Path("id") String id);

    @POST("resumes")
    Call<ApiResponse<ResumeModel>> createResume(@Body Map<String, String> body);

    @POST("resumes/paid")
    Call<ApiResponse<ResumeModel>> createResumePaid(@Body Map<String, String> body);

    @POST("resumes/ad-unlock")
    Call<ApiResponse<ResumeModel>> createResumeAdUnlock(@Body Map<String, String> body);

    @PUT("resumes/{id}")
    Call<ApiResponse<ResumeModel>> updateResume(@Path("id") String id, @Body Map<String, String> body);

    @DELETE("resumes/{id}")
    Call<ApiResponse<Void>> deleteResume(@Path("id") String id);

    // Upload existing PDF resume — ALWAYS FREE
    @Multipart
    @POST("resumes/upload")
    Call<ApiResponse<ResumeModel>> uploadResume(
            @Part MultipartBody.Part file,
            @Part("jobDescription") RequestBody jobDescription,
            @Part("experienceLevel") RequestBody experienceLevel
    );

    // Upload PDF as template to edit — consumes quota
    @Multipart
    @POST("resumes/upload-template")
    Call<ApiResponse<ResumeModel>> uploadResumePaid(
            @Part MultipartBody.Part file,
            @Query("paid") boolean paid,
            @Query("adUnlocked") boolean adUnlocked
    );
  


    @Streaming
    @GET("resumes/{id}/download")
    Call<ResponseBody> downloadResume(@Path("id") String id, @Query("filename") String filename);

    @Headers("Content-Type: application/json")
    @POST("resumes/{id}/ats-score")
    Call<ApiResponse<AtsScoreModel>> getAtsScore(@Path("id") String id, @Body Map<String, String> body);

    @GET("resumes/quota")
    Call<ApiResponse<QuotaModel>> getQuota();

    // ===== ADS =====
    @POST("ads/watched")
    Call<ApiResponse<AdWatchResponseModel>> recordAdWatch(@Body Map<String, String> body);

    @GET("ads/credits")
    Call<ApiResponse<Map<String, Object>>> getAdCredits();

    // ===== PAYMENTS =====
    @POST("payments/create-order")
    Call<ApiResponse<PaymentOrderModel>> createPaymentOrder(@Body Map<String, String> body);

    @POST("payments/verify")
    Call<ApiResponse<Void>> verifyPayment(@Body Map<String, String> body);

    // ===== ADMIN =====
    @GET("admin/dashboard")
    Call<ApiResponse<AdminDashboardModel>> getAdminDashboard();


    @GET("admin/users")
    Call<ApiResponse<List<UserSummaryModel>>> getAdminUsers(
            @Query("page") int page, @Query("size") int size);

    @PATCH("admin/users/{id}/toggle")
    Call<ApiResponse<Void>> toggleUserActive(@Path("id") String id);
//    @Multipart
//    @POST("resumes/upload")
//    Call<ApiResponse<ResumeModel>> uploadResume(
//            @Part MultipartBody.Part file,
//            @Part("jobDescription") RequestBody jobDescription);

//    Call<ApiResponse<ResumeModel>> uploadResumePaid(MultipartBody.Part filePart, RequestBody jdBody);



//    Call<ApiResponse<ResumeModel>> uploadResumePaid(MultipartBody.Part filePart, RequestBody jdBody);
//    Call<ApiResponse<ResumeModel>> uploadResume(MultipartBody.Part filePart, RequestBody jdBody);
}
