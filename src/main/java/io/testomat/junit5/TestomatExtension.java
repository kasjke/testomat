package io.testomat.junit5;

import io.testomat.junit5.annotation.TestId;
import io.testomat.junit5.annotation.Title;
import io.testomat.junit5.api.TestData;
import io.testomat.junit5.api.TestomatApiClient;
import io.testomat.junit5.api.TestomatApiException;
import org.junit.jupiter.api.extension.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestomatExtension implements TestWatcher, BeforeAllCallback, AfterAllCallback, InvocationInterceptor  {
    private static final Logger logger = LoggerFactory.getLogger(TestomatExtension.class);
    private static final String API_KEY_ENV = "TESTOMATIO";
    
    private TestomatApiClient apiClient;
    private String runUid;
    private Instant runStartTime;
    private final Map<String, Instant> testStartTimes = new ConcurrentHashMap<>();

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        String apiKey = System.getenv(API_KEY_ENV);
        
        if (apiKey == null || apiKey.isBlank()) {
            logger.warn("TESTOMATIO environment variable is not set. Test results will not be reported to Testomat.io.");
            return;
        }

        if (!apiKey.startsWith("tstmt_") && !apiKey.startsWith("testomat_")) {
            logger.warn("TESTOMATIO API key should start with 'tstmt_' or 'testomat_'. Test results may not be reported correctly.");
        }

        try {
            apiClient = new TestomatApiClient(apiKey);
            String runTitle = generateRunTitle(context);
            runUid = apiClient.createTestRun(runTitle);
            runStartTime = Instant.now();
            logger.info("Testomat.io test run created: {}", runUid);
        } catch (TestomatApiException e) {
            logger.error("Failed to create Testomat.io test run: {}", e.getMessage(), e);
        }
    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        if (!isReportingEnabled()) {
            return;
        }

        try {
            double duration = Duration.between(runStartTime, Instant.now()).getSeconds();
            apiClient.finishTestRun(runUid, duration);
            logger.info("Testomat.io test run finished: {}", runUid);
        } catch (TestomatApiException e) {
            logger.error("Failed to finish Testomat.io test run: {}", e.getMessage(), e);
        } finally {
            apiClient.close();
        }
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        reportTest(context, "passed", null);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String message = cause.getMessage();
        String stack = getStackTrace(cause);
        reportTest(context, "failed", message, stack);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        reportTest(context, "skipped", cause != null ? cause.getMessage() : null);
    }

    public void testDisabled(ExtensionContext context, Object reason) {
        reportTest(context, "skipped", reason != null ? reason.toString() : null);
    }

    private void reportTest(ExtensionContext context, String status, String message) {
        reportTest(context, status, message, null);
    }

    private void reportTest(ExtensionContext context, String status, String message, String stack) {
        if (!isReportingEnabled()) {
            return;
        }

        try {
            TestData testData = createTestData(context, status, message, stack);
            apiClient.reportTest(runUid, testData);
        } catch (Exception e) {
            logger.warn("Failed to report test result to Testomat.io: {}", e.getMessage(), e);
        }
    }

    private boolean isReportingEnabled() {
        return apiClient != null && runUid != null;
    }

    private TestData createTestData(ExtensionContext context, String status, String message, String stack) {
        Method method = context.getRequiredTestMethod();
        String testKey = context.getUniqueId();

        Double runTime = Optional.ofNullable(testStartTimes.get(testKey))
                .map(start -> (double) Duration.between(start, Instant.now()).getSeconds())
                .orElse(null);

        Title titleAnnotation = method.getAnnotation(Title.class);
        String title = titleAnnotation != null ? titleAnnotation.value() : method.getName();

        TestId testIdAnnotation = method.getAnnotation(TestId.class);
        String testId = testIdAnnotation != null ? testIdAnnotation.value() : null;

        return new TestData(
                title,
                status,
                testId,
                context.getRequiredTestClass().getSimpleName(),
                getTestFile(context),
                runTime,
                message,
                stack
        );
    }

    private String getTestFile(ExtensionContext context) {
        Class<?> testClass = context.getRequiredTestClass();
        return testClass.getName().replace('.', '/') + ".java";
    }

    private String generateRunTitle(ExtensionContext context) {
        String className = context.getRequiredTestClass().getSimpleName();
        return String.format("JUnit Test Run - %s - %s", className, Instant.now());
    }

    private String getStackTrace(Throwable throwable) {
        if (throwable == null) {
            return null;
        }
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }

    @Override
    public void interceptTestMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext,
                                     ExtensionContext extensionContext) throws Throwable {
        testStartTimes.put(extensionContext.getUniqueId(), Instant.now());
        invocation.proceed();
    }
}