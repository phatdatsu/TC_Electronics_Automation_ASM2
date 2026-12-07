package poly.edu.base;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static ExtentReports extent;
    protected ExtentTest testLogger;
    protected static final String BASE_URL = System.getProperty("baseUrl", "https://www.saucedemo.com");

    @BeforeSuite(alwaysRun = true)
    public void initReport() {
        new File("target/extent-reports").mkdirs();
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/ExtentReport.html");
        spark.config().setReportName("TC Electronics - Smoke & Regression Report");
        spark.config().setDocumentTitle("Automation Test Report");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if ("true".equalsIgnoreCase(System.getenv("CI"))) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        if (extent != null) {
            testLogger = extent.createTest(method.getName());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (testLogger != null) {
            if (result.getStatus() == ITestResult.SUCCESS) {
                testLogger.pass("Test case dat ket qua PASS");
            } else if (result.getStatus() == ITestResult.FAILURE) {
                testLogger.fail(result.getThrowable());
            }
        }
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }
}
