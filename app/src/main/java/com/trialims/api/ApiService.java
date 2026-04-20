package com.trialims.api;

import com.trialims.models.AttendanceRecord;
import com.trialims.models.Configuration;
import com.trialims.models.ExamItem;
import com.trialims.models.GradeItem;
import com.trialims.models.ReportRequestItem;
import com.trialims.models.SystemConfiguration;
import com.trialims.models.User;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.PUT;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    @GET("health/")
    Call<ResponseBody> healthCheck();

    @POST("api/accounts/signup/")
    Call<ResponseBody> signup(@Body Map<String, Object> payload);

    @POST("api/accounts/login/")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/auth/token/")
    Call<LoginResponse> obtainToken(@Body LoginRequest request);

    @POST("api/token/")
    Call<LoginResponse> obtainTokenFallback(@Body LoginRequest request);

    @POST("api/auth/token/refresh/")
    Call<ResponseBody> refreshToken(@Body Map<String, String> requestBody);

    @POST("api/token/refresh/")
    Call<ResponseBody> refreshTokenFallback(@Body Map<String, String> requestBody);

    @GET("api/accounts/users/")
    Call<List<User>> listUsers();

    @POST("api/accounts/users/")
    Call<User> createUser(@Body Map<String, Object> payload);

    @GET("api/accounts/users/{pk}/")
    Call<User> getUserById(@Path("pk") int userId);

    @PUT("api/accounts/users/{pk}/")
    Call<User> updateUser(@Path("pk") int userId, @Body Map<String, Object> payload);

    @PATCH("api/accounts/users/{pk}/")
    Call<User> patchUser(@Path("pk") int userId, @Body Map<String, Object> payload);

    @DELETE("api/accounts/users/{pk}/")
    Call<ResponseBody> deleteUser(@Path("pk") int userId);

    @GET("api/accounts/configurations/")
    Call<List<Configuration>> listConfigurations();

    @POST("api/accounts/configurations/")
    Call<Configuration> createConfiguration(@Body Map<String, Object> payload);

    @GET("api/accounts/configurations/{pk}/")
    Call<Configuration> getConfigurationById(@Path("pk") int configId);

    @PUT("api/accounts/configurations/{pk}/")
    Call<Configuration> updateConfiguration(@Path("pk") int configId, @Body Map<String, Object> payload);

    @PATCH("api/accounts/configurations/{pk}/")
    Call<Configuration> patchConfiguration(@Path("pk") int configId, @Body Map<String, Object> payload);

    @DELETE("api/accounts/configurations/{pk}/")
    Call<ResponseBody> deleteConfiguration(@Path("pk") int configId);

    @GET("api/accounts/system-configurations/")
    Call<List<SystemConfiguration>> listSystemConfigurations();

    @POST("api/accounts/system-configurations/")
    Call<SystemConfiguration> createSystemConfiguration(@Body Map<String, Object> payload);

    @GET("api/accounts/system-configurations/{pk}/")
    Call<SystemConfiguration> getSystemConfigurationById(@Path("pk") int configId);

    @PUT("api/accounts/system-configurations/{pk}/")
    Call<SystemConfiguration> updateSystemConfiguration(@Path("pk") int configId, @Body Map<String, Object> payload);

    @PATCH("api/accounts/system-configurations/{pk}/")
    Call<SystemConfiguration> patchSystemConfiguration(@Path("pk") int configId, @Body Map<String, Object> payload);

    @DELETE("api/accounts/system-configurations/{pk}/")
    Call<ResponseBody> deleteSystemConfiguration(@Path("pk") int configId);

    @GET("api/academics/student-categories/")
    Call<ResponseBody> listStudentCategories();

    @POST("api/academics/student-categories/")
    Call<ResponseBody> createStudentCategory(@Body Map<String, Object> payload);

    @GET("api/academics/student-categories/{pk}/")
    Call<ResponseBody> getStudentCategoryById(@Path("pk") int id);

    @PUT("api/academics/student-categories/{pk}/")
    Call<ResponseBody> updateStudentCategory(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/academics/student-categories/{pk}/")
    Call<ResponseBody> patchStudentCategory(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/academics/student-categories/{pk}/")
    Call<ResponseBody> deleteStudentCategory(@Path("pk") int id);

    @GET("api/academics/courses/")
    Call<ResponseBody> listCourses();

    @POST("api/academics/courses/")
    Call<ResponseBody> createCourse(@Body Map<String, Object> payload);

    @GET("api/academics/courses/{pk}/")
    Call<ResponseBody> getCourseById(@Path("pk") int id);

    @PUT("api/academics/courses/{pk}/")
    Call<ResponseBody> updateCourse(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/academics/courses/{pk}/")
    Call<ResponseBody> patchCourse(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/academics/courses/{pk}/")
    Call<ResponseBody> deleteCourse(@Path("pk") int id);

    @GET("api/academics/batches/")
    Call<ResponseBody> listBatches();

    @POST("api/academics/batches/")
    Call<ResponseBody> createBatch(@Body Map<String, Object> payload);

    @GET("api/academics/batches/{pk}/")
    Call<ResponseBody> getBatchById(@Path("pk") int id);

    @PUT("api/academics/batches/{pk}/")
    Call<ResponseBody> updateBatch(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/academics/batches/{pk}/")
    Call<ResponseBody> patchBatch(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/academics/batches/{pk}/")
    Call<ResponseBody> deleteBatch(@Path("pk") int id);

    @GET("api/academics/subjects/")
    Call<ResponseBody> listSubjects();

    @POST("api/academics/subjects/")
    Call<ResponseBody> createSubject(@Body Map<String, Object> payload);

    @GET("api/academics/subjects/{pk}/")
    Call<ResponseBody> getSubjectById(@Path("pk") int id);

    @PUT("api/academics/subjects/{pk}/")
    Call<ResponseBody> updateSubject(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/academics/subjects/{pk}/")
    Call<ResponseBody> patchSubject(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/academics/subjects/{pk}/")
    Call<ResponseBody> deleteSubject(@Path("pk") int id);

    @GET("api/academics/enrollments/")
    Call<ResponseBody> listEnrollments();

    @POST("api/academics/enrollments/")
    Call<ResponseBody> createEnrollment(@Body Map<String, Object> payload);

    @GET("api/academics/enrollments/{pk}/")
    Call<ResponseBody> getEnrollmentById(@Path("pk") int id);

    @PUT("api/academics/enrollments/{pk}/")
    Call<ResponseBody> updateEnrollment(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/academics/enrollments/{pk}/")
    Call<ResponseBody> patchEnrollment(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/academics/enrollments/{pk}/")
    Call<ResponseBody> deleteEnrollment(@Path("pk") int id);

    @GET("api/academics/batch-transfers/")
    Call<ResponseBody> listBatchTransfers();

    @POST("api/academics/batch-transfers/")
    Call<ResponseBody> createBatchTransfer(@Body Map<String, Object> payload);

    @GET("api/academics/batch-transfers/{pk}/")
    Call<ResponseBody> getBatchTransferById(@Path("pk") int id);

    @PUT("api/academics/batch-transfers/{pk}/")
    Call<ResponseBody> updateBatchTransfer(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/academics/batch-transfers/{pk}/")
    Call<ResponseBody> patchBatchTransfer(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/academics/batch-transfers/{pk}/")
    Call<ResponseBody> deleteBatchTransfer(@Path("pk") int id);

    @GET("api/attendance/attendance-records/")
    Call<List<AttendanceRecord>> listAttendanceRecords();

    @POST("api/attendance/attendance-records/")
    Call<ResponseBody> createAttendanceRecord(@Body Map<String, Object> payload);

    @GET("api/attendance/attendance-records/{pk}/")
    Call<AttendanceRecord> getAttendanceRecordById(@Path("pk") int id);

    @PUT("api/attendance/attendance-records/{pk}/")
    Call<ResponseBody> updateAttendanceRecord(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/attendance/attendance-records/{pk}/")
    Call<ResponseBody> patchAttendanceRecord(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/attendance/attendance-records/{pk}/")
    Call<ResponseBody> deleteAttendanceRecord(@Path("pk") int id);

    @GET("api/exams/exams/")
    Call<List<ExamItem>> listExams();

    @POST("api/exams/exams/")
    Call<ResponseBody> createExam(@Body Map<String, Object> payload);

    @GET("api/exams/exams/{pk}/")
    Call<ExamItem> getExamById(@Path("pk") int id);

    @PUT("api/exams/exams/{pk}/")
    Call<ResponseBody> updateExam(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/exams/exams/{pk}/")
    Call<ResponseBody> patchExam(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/exams/exams/{pk}/")
    Call<ResponseBody> deleteExam(@Path("pk") int id);

    @GET("api/exams/grades/")
    Call<List<GradeItem>> listGrades();

    @POST("api/exams/grades/")
    Call<ResponseBody> createGrade(@Body Map<String, Object> payload);

    @GET("api/exams/grades/{pk}/")
    Call<GradeItem> getGradeById(@Path("pk") int id);

    @PUT("api/exams/grades/{pk}/")
    Call<ResponseBody> updateGrade(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/exams/grades/{pk}/")
    Call<ResponseBody> patchGrade(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/exams/grades/{pk}/")
    Call<ResponseBody> deleteGrade(@Path("pk") int id);

    @GET("api/exams/exam-reports/")
    Call<ResponseBody> listExamReports();

    @POST("api/exams/exam-reports/")
    Call<ResponseBody> createExamReport(@Body Map<String, Object> payload);

    @GET("api/exams/exam-reports/{pk}/")
    Call<ResponseBody> getExamReportById(@Path("pk") int id);

    @PUT("api/exams/exam-reports/{pk}/")
    Call<ResponseBody> updateExamReport(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/exams/exam-reports/{pk}/")
    Call<ResponseBody> patchExamReport(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/exams/exam-reports/{pk}/")
    Call<ResponseBody> deleteExamReport(@Path("pk") int id);

    @GET("api/reports/requested-reports/")
    Call<List<ReportRequestItem>> listRequestedReports();

    @POST("api/reports/requested-reports/")
    Call<ReportRequestItem> createRequestedReport(@Body Map<String, Object> payload);

    @GET("api/reports/requested-reports/{pk}/")
    Call<ReportRequestItem> getRequestedReportById(@Path("pk") int id);

    @PUT("api/reports/requested-reports/{pk}/")
    Call<ResponseBody> updateRequestedReport(@Path("pk") int id, @Body Map<String, Object> payload);

    @PATCH("api/reports/requested-reports/{pk}/")
    Call<ResponseBody> updateRequestedReportPatch(@Path("pk") int id, @Body Map<String, Object> payload);

    @DELETE("api/reports/requested-reports/{pk}/")
    Call<ResponseBody> deleteRequestedReport(@Path("pk") int id);
}
