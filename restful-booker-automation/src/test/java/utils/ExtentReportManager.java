package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager is a singleton that creates and configures
 * the ExtentReports instance and the SparkReporter (HTML output).
 *
 * Report is saved to: target/extent-reports/ExtentReport.html
 */
public class ExtentReportManager {

    private static ExtentReports extent;
    private static final String REPORT_DIR  = "target/extent-reports/";
    private static final String REPORT_FILE = REPORT_DIR + "ExtentReport.html";

    /**
     * Returns the singleton ExtentReports instance.
     * Creates it on first call.
     */
    public static ExtentReports getInstance() {
        if (extent == null) {
            createInstance();
        }
        return extent;
    }

    private static void createInstance() {
        // Ensure output directory exists
        new File(REPORT_DIR).mkdirs();

        // Configure the Spark (HTML) reporter
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(REPORT_FILE);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle("Restful Booker API Test Report");
        sparkReporter.config().setReportName("API Automation Test Results");
        sparkReporter.config().setEncoding("utf-8");
        sparkReporter.config().setTimeStampFormat("dd-MM-yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // System/environment info shown in report dashboard
        extent.setSystemInfo("Application",  "Restful Booker API");
        extent.setSystemInfo("Base URL",     "https://restful-booker.herokuapp.com");
        extent.setSystemInfo("Environment",  "Production (Heroku)");
        extent.setSystemInfo("Framework",    "Java + RestAssured + TestNG");
        extent.setSystemInfo("Executed By",  System.getProperty("user.name"));
        extent.setSystemInfo("Executed On",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
    }

    /**
     * Returns the absolute path of the generated HTML report.
     */
    public static String getReportPath() {
        return new File(REPORT_FILE).getAbsolutePath();
    }
}
