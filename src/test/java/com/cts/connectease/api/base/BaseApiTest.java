package com.cts.connectease.api.base;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.specification.RequestSpecification;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import static io.restassured.RestAssured.given;

public class BaseApiTest {

    private static volatile boolean serverAvailable = false;

    private static final int HEALTH_CHECK_TIMEOUT_MS = 180_000;

    protected static volatile String customerUid;
    protected static volatile String vendorUid;
    protected static volatile String customerCookie;   
    protected static volatile String vendorCookie;
    protected static volatile String testSid;          
    protected static volatile String testRid;          
    protected static volatile String testPostId;       
    protected static volatile String testSessionId;    
    protected static volatile String testCategoryId;   

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        RestAssured.baseURI = ApiConstants.BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        RestAssured.config = RestAssuredConfig.config()
                .sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation())
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", HEALTH_CHECK_TIMEOUT_MS)
                        .setParam("http.socket.timeout",     HEALTH_CHECK_TIMEOUT_MS));

        System.out.println("\n[BaseApiTest] Checking if backend is reachable (up to 180 s for Render cold start)...");
        serverAvailable = isServerReachable(ApiConstants.BASE_URL, HEALTH_CHECK_TIMEOUT_MS);

        if (serverAvailable) {
            System.out.println("✔ Backend server is reachable at " + ApiConstants.BASE_URL);
        } else {
            System.err.println("\n");
            System.err.println("╔══════════════════════════════════════════════════════════════════╗");
            System.err.println("║          BACKEND SERVER IS NOT REACHABLE                         ║");
            System.err.println("╠══════════════════════════════════════════════════════════════════╣");
            System.err.println("║  URL     : " + ApiConstants.BASE_URL);
            System.err.println("║  Hosting : Render free tier (spins down after inactivity)        ║");
            System.err.println("║  Waited  : 180 seconds — server did not respond                  ║");
            System.err.println("║  Fix     : Open the URL in a browser, wait for it to load,       ║");
            System.err.println("║            then re-run the API tests.                            ║");
            System.err.println("╚══════════════════════════════════════════════════════════════════╝");
            System.err.println();
        }
    }

    @BeforeClass(alwaysRun = true)
    public void requireServerRunning() {
        if (!serverAvailable) {
            throw new SkipException(
                    "SKIPPED — backend server not reachable at " + ApiConstants.BASE_URL
                    + ". Start the Spring Boot application and re-run.");
        }
    }

    protected static RequestSpecification noAuth() {
        return given().contentType("application/json");
    }

    protected static RequestSpecification asCustomer() {
        if (customerCookie == null) {
            throw new SkipException(
                    "customerCookie is null — AuthApiTest.loginCustomer() must run first.");
        }
        return given().contentType("application/json").cookie("jwt", customerCookie);
    }

    protected static RequestSpecification asVendor() {
        if (vendorCookie == null) {
            throw new SkipException(
                    "vendorCookie is null — AuthApiTest.loginVendor() must run first.");
        }
        return given().contentType("application/json").cookie("jwt", vendorCookie);
    }

    protected static int status(io.restassured.response.Response r) {
        return r.getStatusCode();
    }

    private static boolean isServerReachable(String baseUrl, int timeoutMs) {
        
        String healthUrl = baseUrl.replaceAll("/+$", "") + "/api/categories";
        try {
            
            TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers()                          { return new X509Certificate[0]; }
                    public void checkClientTrusted(X509Certificate[] c, String a)          {}
                    public void checkServerTrusted(X509Certificate[] c, String a)          {}
                }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAll, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);

            System.out.println("[BaseApiTest] Health-check → GET " + healthUrl);
            HttpURLConnection conn = (HttpURLConnection) new URL(healthUrl).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setInstanceFollowRedirects(true);
            int status = conn.getResponseCode();    
            System.out.println("[BaseApiTest] Health-check HTTP status: " + status);
            return status > 0;                      
        } catch (Exception e) {
            System.err.println("[BaseApiTest] Health-check failed: " + e.getMessage());
            return false;
        }
    }
}
