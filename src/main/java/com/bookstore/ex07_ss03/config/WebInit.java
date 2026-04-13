package com.bookstore.ex07_ss03.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;   // thêm dòng này
import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import java.io.File;

public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {
    private final Long MAX_FILE_SIZE = 1024L * 1024 * 5; // 5MB
    // Request size set to 10MB as required
    private final Long MAX_REQUEST_SIZE = 1024L * 1024 * 10; // 10MB
    // Temporary location for multipart handling (also where we'll save uploaded files)
    private final String TMP_LOCATION = "C:/RikkeiFood_Temp/";
    private final Integer FILE_SIZE_THRESHOLD = 0;

    @Override
    protected Class<?> @Nullable [] getRootConfigClasses() {
        return new Class[0];
    }

    @Override
    protected Class<?> @Nullable [] getServletConfigClasses() {
        return new Class[] { com.bookstore.ex07_ss03.config.WebConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        // Ensure the temp/upload directory exists and is writable. If it can't be created, fail fast with a clear message.
        File tmp = new File(TMP_LOCATION);
        if (!tmp.exists()) {
            boolean created = tmp.mkdirs();
            if (!created) {
                throw new RuntimeException("Could not create upload temp directory: " + TMP_LOCATION);
            }
        }
        if (!tmp.isDirectory() || !tmp.canWrite()) {
            throw new RuntimeException("Upload temp location is not a writable directory: " + TMP_LOCATION);
        }

        registration.setMultipartConfig(
                new MultipartConfigElement(TMP_LOCATION, MAX_FILE_SIZE, MAX_REQUEST_SIZE, FILE_SIZE_THRESHOLD)
        );
    }
}
