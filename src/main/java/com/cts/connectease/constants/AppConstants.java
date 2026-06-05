package com.cts.connectease.constants;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConstants {

    private static final Properties props = new Properties();

    static {
        
        InputStream in = null;
        try {
            ClassLoader ctx = Thread.currentThread().getContextClassLoader();
            if (ctx != null) in = ctx.getResourceAsStream("config.properties");
            if (in == null) in = AppConstants.class.getClassLoader().getResourceAsStream("config.properties");
            if (in == null) in = AppConstants.class.getResourceAsStream("/config.properties");

            if (in == null) {
                throw new ExceptionInInitializerError(
                    "config.properties not found on classpath. " +
                    "Ensure src/main/resources/config.properties exists and the project has been built.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Cannot load config.properties: " + e.getMessage());
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) {}
            }
        }
    }

    private AppConstants() {
        
    }

    public static final String CUSTOMER_EMAIL     = props.getProperty("customer.email");
    public static final String CUSTOMER_PASSWORD  = props.getProperty("customer.password");
    public static final String VENDOR_EMAIL       = props.getProperty("vendor.email");
    public static final String VENDOR_PASSWORD    = props.getProperty("vendor.password");

    public static final String BASE_URL = "https://connect-ease-nu.vercel.app";

    public static final int IMPLICIT_WAIT     = 10;
    public static final int EXPLICIT_WAIT     = 60;
    public static final int PAGE_LOAD_TIMEOUT = 30;

    public static final String VALID_EMAIL    = "navya@gmail.com";
    public static final String VALID_PASSWORD = "123";

    public static final String INVALID_EMAIL    = "wronguser@example.com";
    public static final String INVALID_PASSWORD = "WrongPass@000";

    public static final String SIGNUP_NAME     = "Navya";
    public static final String SIGNUP_PHONE    = "9876543210";
    public static final String SIGNUP_PASSWORD = "navya@test.com";

    public static final String EXISTING_EMAIL = resolveExistingEmail();

    private static String resolveExistingEmail() {
        String fromConfig = props.getProperty("signup.existing.email");
        if (fromConfig != null && !fromConfig.isEmpty()) return fromConfig;
        if (CUSTOMER_EMAIL != null && !CUSTOMER_EMAIL.isEmpty()) return CUSTOMER_EMAIL;
        return "existing_user@example.com";
    }
}
