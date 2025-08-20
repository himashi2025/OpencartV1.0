package utilities;

import java.io.IOException;

import org.testng.annotations.DataProvider;

public class DataProviders {

	// ---------- DataProvider #1 ----------
    @DataProvider(name = "LoginData")
    public String[][] getData() throws IOException {

        // Path to the Excel file containing login test data (inside testData folder)
        String path = ".\\testData\\Opencart_LoginData.xlsx";
    	
    	     


        // Create an ExcelUtility object to work with the Excel file
        ExcelUtility xlutil = new ExcelUtility(path);

        // Get the total number of rows in Sheet1
        int totalrows = xlutil.getRowCount("Sheet1");

        // Get the total number of columns in row 1 (index 1)
        int totalcols = xlutil.getCellCount("Sheet1", 1);

        // Create a 2D String array to store all login data from Excel
        String loginData[][] = new String[totalrows][totalcols];

        // Outer loop: iterate through rows (starting from 1 because row 0 is usually header)
        for (int i = 1; i <= totalrows; i++) {

            // Inner loop: iterate through columns
            for (int j = 0; j < totalcols; j++) {

                // Read data from Excel and store it in the 2D array
                loginData[i - 1][j] = xlutil.getCellData("Sheet1", i, j);
            }
        }

        // Return the 2D array to TestNG, so it can run the test with each row as a dataset
        return loginData;
    }

    
    //DataProvider 2
    
    //DataProvider 3
    
    //DataProvider 4
}
