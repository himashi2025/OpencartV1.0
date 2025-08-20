package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccountPage;
import testBase.BaseClass;
import utilities.DataProviders;

public class TC003_LoginDDT extends BaseClass {

	/*Data is valid → login success → test pass → logout
	Data is valid → login failed → test fail
	Data is invalid → login success → test fail → logout
	Data is invalid → login failed → test pass */
	
    // Runs once for each row returned by DataProviders.getData("LoginData")
    @Test(dataProvider = "LoginData", dataProviderClass = DataProviders.class, groups ="Datadriven")
    public void verify_loginDDT(String email, String pwd, String exp) throws InterruptedException {   // exp = "Valid" or "Invalid"
        logger.info("***** Starting TC_003_LoginDDT *****");

        try {
            // ---------- Navigate to Login ----------
            HomePage hp = new HomePage(driver);   // create POM for home page
            hp.clickMyAccount();                  // open "My Account" menu
            hp.clickLogin();                      // click "Login" option

            // ---------- Perform Login ----------
            LoginPage lp = new LoginPage(driver); // POM for login page
            lp.setEmail(email);                   // type email from the Excel row
            lp.setPassword(pwd);                  // type password from the Excel row
            lp.clickLogin();                      // submit login

            // ---------- Landing page after login ----------
            MyAccountPage macc = new MyAccountPage(driver); // POM for post login page
            boolean targetPage = macc.isMyAccountPageExists(); // true if My Account page is present

            // ---------- Decision logic based on "expected" column ----------
            //Data is valid → login success → test pass → logout
            if (exp.equalsIgnoreCase("Valid")) {
                if (targetPage == true) {         // expected to succeed and it did
                    macc.clickLogout();           // clean up for the next dataset
                    Assert.assertTrue(true);      // test passes
                } 
                //Data is valid → login failed → test fail
                else {                          // expected success but failed
                    Assert.assertTrue(false);     // test fails
                }
            }

            //Data is invalid → login success → test fail → logout
            if (exp.equalsIgnoreCase("Invalid")) {
                if (targetPage == true) {         // unexpected success with invalid data
                    macc.clickLogout();           // clean up
                    Assert.assertTrue(false);     // test fails (security issue)
                } 
                //Data is invalid → login failed → test pass
                else {                          // expected failure and it failed
                    Assert.assertTrue(true);      // test passes
                }
            }
        } catch (Exception e) {                   // any unexpected exception = test failure
            Assert.fail();
        }
        Thread.sleep(2000);
        logger.info("***** Finished TC_003_LoginDDT *****");
    }
}