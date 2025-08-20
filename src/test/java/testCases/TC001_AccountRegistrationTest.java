package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import pageObjects.AccountRegistrationPage;
import pageObjects.HomePage;
import testBase.BaseClass;

public class TC001_AccountRegistrationTest extends BaseClass {

		
	@Test(groups={"Regression","Master"})
	public void verify_Account_registration() throws InterruptedException {
		
		logger.info("***** Starting TC001_AccountRegistrationTest *****");
		logger.debug("This is a debug log message");
		try 
		{
		HomePage hp = new HomePage(driver);
		hp.clickMyAccount();
		logger.info("clicked on MyAccount link ...");
		hp.clickRegister();
		logger.info("clicked on Register link ...");
		
		
		AccountRegistrationPage regpage = new AccountRegistrationPage(driver);
		logger.info("Providing Customer Details ...");
		//regpage.setFirstName("David");
		regpage.setFirstName(randomString().toUpperCase());//Randomly generated name and convert to uppercase
		regpage.setLastName(randomString().toUpperCase());
		regpage.setEmai(randomString()+"@gmail.com");
		regpage.setTelephone(randomNumber());
		
		
		String password = randomAlphaNumeric();
		regpage.setPassword(password);
		regpage.setConfirmPassword(password);
		
		regpage.clickPrivacyPolicy();
		regpage.clickContinue();
		
		logger.info("Validation expected Message ...");
		String confmsg = regpage.getConfirmationMsg();
		
		if(confmsg.equals("Your Account Has Been Created!"))
		{
			Assert.assertTrue(true);
		}
		
		else
		{
			logger.error("Test Failed ... ");
			logger.debug("Debug Logs ... ");
			Assert.assertTrue(false);
		}
		//Assert.assertEquals(confmsg, "Your Account Has Been Created!");
		}
		catch(Exception e) {
			
			Assert.fail();
		}
		logger.info("***** Finished TC001_AccountRegistrationTest *****");
	}
	
	
	
	
	
	

}
