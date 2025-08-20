package utilities;


import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import testBase.BaseClass;   // <-- your BaseClass with captureScreen()

	public class ExtentReportManager implements ITestListener {

	    public ExtentSparkReporter sparkReporter;   // HTML reporter (UI & theme)
	    public ExtentReports extent;                // Main Extent object (report context)
	    public ExtentTest test;                     // One node per test in the report

	    String repName;                             // final HTML file name (timestamped)
	    public static WebDriver driver;

	    // ========================= Suite start =========================
	
	    public void onStart(ITestContext testContext) {

	        // Create a timestamp so each run generates a unique report file
	        String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());

	        // Report file name, e.g., Test-Report-2025.08.17.15.03.22.html
	        repName = "Test-Report-" + timeStamp + ".html";

	        // Where the report will be written (./reports/<file>.html)
	        sparkReporter = new ExtentSparkReporter(".\\reports\\" + repName);

	        // Report meta (title, name, theme)
	        sparkReporter.config().setDocumentTitle("opencart Automation Report");      // browser tab title
	        sparkReporter.config().setReportName("opencart Functional Testing");        // report header
	        sparkReporter.config().setTheme(Theme.DARK);                                // DARK/LIGHT

	        // Create the Extent context and attach the spark reporter
	        extent = new ExtentReports();
	        extent.attachReporter(sparkReporter);

	        // Static/system info shown in the report’s dashboard
	        extent.setSystemInfo("Application", "opencart");
	        extent.setSystemInfo("Module", "Admin");
	        extent.setSystemInfo("Sub Module", "Customers");
	        extent.setSystemInfo("User Name", System.getProperty("user.name"));
	        extent.setSystemInfo("Environment", "QA");

	        // Read parameters from testng.xml (e.g., <parameter name="os" .../>)
	        String os = testContext.getCurrentXmlTest().getParameter("os");
	        extent.setSystemInfo("Operating System", os);

	        String browser = testContext.getCurrentXmlTest().getParameter("browser");
	        extent.setSystemInfo("Browser", browser);

	        // If the suite is running specific groups, show them in the report
	        List<String> includedGroups = testContext.getCurrentXmlTest().getIncludedGroups();
	        if (!includedGroups.isEmpty()) {
	            extent.setSystemInfo("Groups", includedGroups.toString());
	        }
	    }

	    // ========================= Test success =========================
	   
	    public void onTestSuccess(ITestResult result) {
	        // Create a node for this test (named with the class)
	        test = extent.createTest(result.getTestClass().getName());
	        // Show group badges for this test
	        test.assignCategory(result.getMethod().getGroups());
	        // Mark as PASS and log the method name
	        test.log(Status.PASS, result.getName() + " got successfully executed");
	    }

	    // ========================= Test failure =========================
	
	    public void onTestFailure(ITestResult result) {
	        // Create a node for this test (named with the class)
	        test = extent.createTest(result.getTestClass().getName());
	        // Show group badges
	        test.assignCategory(result.getMethod().getGroups());

	        // Mark as FAIL and log the failing method name + error message
	        test.log(Status.FAIL, result.getName() + " got failed");
	        test.log(Status.INFO, result.getThrowable().getMessage());

	        // >>> Capture and attach a screenshot <<<
	        try {
	          
				// captureScreen() returns the full file path of the saved PNG
	            String imgPath = new BaseClass().captureScreen(result.getName());
	            test.addScreenCaptureFromPath(imgPath); // embed image in the report
	        } catch (IOException e1) {
	            e1.printStackTrace();
	        }
	    }

	    // ========================= Test skipped =========================
	  
	    public void onTestSkipped(ITestResult result) {
	        test = extent.createTest(result.getTestClass().getName());
	        test.assignCategory(result.getMethod().getGroups());
	        test.log(Status.SKIP, result.getName() + " got skipped");
	        if (result.getThrowable() != null) {
	            test.log(Status.INFO, result.getThrowable().getMessage());
	        }
	    }

	    // ========================= Suite finish =========================
	  
	    public void onFinish(ITestContext testContext) {
	        // Write everything to disk
	        extent.flush();

	        // Open the HTML report automatically
	        String pathOfExtentReport = System.getProperty("user.dir") + "\\reports\\" + repName;
	        File extentReport = new File(pathOfExtentReport);
	        try {
	            Desktop.getDesktop().browse(extentReport.toURI());
	        } catch (IOException e) {
	            e.printStackTrace();
	        }

	     /*
	         //(Optional) Email the report using Apache Commons Email:
	        try {
	          URL url = new URL("file:///" + System.getProperty("user.dir") + "\\reports\\" + repName);
	          
	          //Create the email message
	         ImageHtmlEmail email = new ImageHtmlEmail();
	         email.setDataSourceResolver(new DataSourceUrlResolver(url));
	         email.setHostName("smtp.googlemail.com"); // will work only for gmail
	         email.setSmtpPort(465);
	         email.setAuthenticator(new DefaultAuthenticator("himashi.fhs@gmail.com", "password"));
	         email.setSSLOnConnect(true);
	         email.setFrom("himashi.fhs@gmail.com");//senders email
	         email.setSubject("Test Results");
	         email.setMsg("Please find attached report...");
	         email.addTo("shimash2021@gmail.com");//recipient email
	         email.attach(url, "extent report", "please check report...");
	         email.send(); // Send the email
	         
	    }
	        catch(Exception e)
	        {
	        	e.printStackTrace();
	        }
	        */
	    }

	    // (Other ITestListener methods inherit default empty bodies)
	}


