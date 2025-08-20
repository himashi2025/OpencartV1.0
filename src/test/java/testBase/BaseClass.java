package testBase;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager; //Log4j2
import org.apache.logging.log4j.Logger;		//Log4j2
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

//All common methods are in the Base Class
public class BaseClass {

	
public static WebDriver driver;
public Logger logger;  //Log4j2
public Properties p;
	
	@BeforeClass(groups= {"Sanity","Regression","Master"})
	@Parameters({"os","browser"})
	public void setup(String os, String br) throws IOException {
		
		//Loading config.properties file
		FileReader file =new FileReader("./src//test//resources//config.properties"); //import java.io.IOException;

		p=new Properties();
		p.load(file);
		
		logger = LogManager.getLogger(this.getClass());
		
		
		// if we want to run on Selenium Grid (remote execution)
		if(p.getProperty("execution_env").equalsIgnoreCase("remote"))
		{
			// Build a capability bundle describing the target OS + browser
			DesiredCapabilities capabilities = new DesiredCapabilities();
			
			//OS - remote
			if(os.equalsIgnoreCase("windows"))
			{
				capabilities.setPlatform(Platform.WIN11);
			}
			else if(os.equalsIgnoreCase("mac")) 
			{
				capabilities.setPlatform(Platform.MAC);
			}
			else if(os.equalsIgnoreCase("linux")) 
			{
				capabilities.setPlatform(Platform.LINUX);
			}
			else
			{
				System.out.println("No matching OS");
				return; // stop setup early if OS isn’t supported
			}
			
			//Browser - remote
			switch(br.toLowerCase())
			{
			case "chrome" : capabilities.setBrowserName("chrome");break;
			case "edge" : capabilities.setBrowserName("MicrosoftEdge");break;
			case "firefox" : capabilities.setBrowserName("firefox");break;
			default: System.out.println("No matching Browser"); return;
			
			}
			//launch URL for Remote
			driver = new RemoteWebDriver(new URL("http://localhost:4444/wd/hub"),capabilities);
		}
		
		if (p.getProperty("execution_env").equalsIgnoreCase("local"))
		{
			//Browser - Local
		switch(br.toLowerCase())
		{
		case "chrome"	:	driver =new ChromeDriver(); break;
		case "edge"		:	driver =new EdgeDriver(); break;
		case "firefox"	:	driver =new FirefoxDriver(); break;
		default			:System.out.println("Invalid Browser name ...");	return;
		}
		
		
		}
		driver.manage().deleteAllCookies();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//driver.get("https://tutorialsninja.com/demo/index.php");
		driver.get(p.getProperty("appURL1"));//reading URL from properties file
		driver.manage().window().maximize();
		
	}
	
	@AfterClass(groups= {"Sanity","Regression","Master"})
	public void teatDown() {
		
		driver.quit();
	}
	
	
	//Generate random String
		public String randomString() {
			String generatedstring = RandomStringUtils.randomAlphabetic(5); //randomAlphabetic() is already deprecated. but still can use
			
			return generatedstring;
			
		}
		
		
		//generate random numbers
		public String randomNumber() {
			String generatednumber = RandomStringUtils.randomNumeric(10);//randomNumeric() is already deprecated. but still can use
			
			return generatednumber;
		}
			
			//generate random AlphaNumeric
			public String randomAlphaNumeric() {
				String generatedstring = RandomStringUtils.randomAlphabetic(3);
				String generatednumber = RandomStringUtils.randomNumeric(3);
				
				
				return (generatedstring+generatednumber);
			
		}
			
			
	
			public String captureScreen(String tname) throws IOException {
				
			    // 1) Create a unique time stamp for the file name
			    String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());

			    // 2) Cast WebDriver to TakesScreenshot and grab a screenshot as a temp file
			    TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
			    File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

			    // 3) Build the final target path under <project>/screenshots/
			    String targetFilePath = System.getProperty("user.dir")
			            + "\\screenshots\\" + tname + "_" + timeStamp + ".png";

			    // 4) Create a File handle for the destination
			    File targetFile = new File(targetFilePath);

			    // 5) Move/rename the temp file to your destination
			    sourceFile.renameTo(targetFile);

			    // 6) Return the full path so the listener can attach it to Extent
			    return targetFilePath;
			}
			
			
			/* tried to use RandomStringGenerator() instead of randomAlphabetic(). but build(0 method is deprecated
			public String randomString1() {
				RandomStringGenerator generator = new RandomStringGenerator.Builder()
			            .withinRange('a', 'z') // lowercase letters
			            .build();

			    return generator.generate(5);
			}*/
			
			
			/* Tried to use below method. 
			 getting error The method of(char, char) is undefined for the type RandomStringGenerator eventhough Apache Commons Text v1.14.0 added.
			public String randomString() {
				RandomStringGenerator generator = RandomStringGenerator.of('a', 'z')
				        .filteredBy(CharacterPredicates.LETTERS);
			    return generator.generate(5); // length 5
			}*/
			
}
