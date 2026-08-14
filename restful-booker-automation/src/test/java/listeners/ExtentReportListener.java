package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.ExtentReportManager;

/**
 * ExtentReportListener is a TestNG ITestListener that hooks into the test
 * lifecycle to build an ExtentReports HTML report automatically.
 *
 * Wired via testng.xml <listeners> tag — no changes needed in test classes.
 *
 * Report location: target/extent-reports/ExtentReport.html
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportListener.class);

    private static final ExtentReports extent = ExtentReportManager.getInstance();

    // ThreadLocal so parallel tests each get their own ExtentTest node
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    // ── Suite level ──────────────────────────────────────────────────────────

    @Override
    public void onFinish(ITestContext context) {
        log.info("Flushing Extent Report...");
        extent.flush();
        log.info("Extent Report saved at: {}", ExtentReportManager.getReportPath());
    }

    // ── Test level ───────────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();

        ExtentTest test = extent.createTest(
                testName,
                description != null ? description : ""
        );

        // Tag with class name as category
        test.assignCategory(result.getTestClass().getRealClass().getSimpleName());

        extentTest.set(test);
        log.info("Started test: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().log(Status.PASS, "✅ Test PASSED");
        log.info("PASSED: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        extentTest.get().log(Status.FAIL,
                "❌ Test FAILED: " + result.getThrowable().getMessage());
        extentTest.get().fail(result.getThrowable());
        log.error("FAILED: {} — {}", result.getMethod().getMethodName(),
                result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        extentTest.get().log(Status.SKIP,
                "⚠️ Test SKIPPED: " + result.getThrowable().getMessage());
        log.warn("SKIPPED: {}", result.getMethod().getMethodName());
    }

    /**
     * Returns the ExtentTest for the current thread.
     * Allows test classes to log custom steps if needed.
     */
    public static ExtentTest getTest() {
        return extentTest.get();
    }
}
