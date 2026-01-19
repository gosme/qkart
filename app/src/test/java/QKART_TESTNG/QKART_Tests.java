package QKART_TESTNG;

import QKART_TESTNG.pages.Checkout;
import QKART_TESTNG.pages.Home;
import QKART_TESTNG.pages.Login;
import QKART_TESTNG.pages.Register;
import QKART_TESTNG.pages.SearchResult;

import static org.testng.Assert.*;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.JavascriptExecutor;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.BrowserType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class QKART_Tests {

    public static RemoteWebDriver driver;
    public static String lastGeneratedUserName;
    public static WebDriverWait wait;

    @BeforeSuite(alwaysRun = true)
    public static void createDriver() throws MalformedURLException {
        // Launch Browser using Zalenium
        final DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName(BrowserType.CHROME);
        driver = new RemoteWebDriver(new URL("http://localhost:8082/wd/hub"), capabilities);
        wait = new WebDriverWait(driver, 30);
        System.out.println("createDriver()");
    }

    /*
    * Testcase01: Verify a new user can successfully register
    */
        @Test(priority = 1, groups = {"sanity"}, description = "Verify registration happens correctly")
        @Parameters({"TC1_Username", "TC1_Password"})
        public void TestCase01(@Optional("testUser")String TC1_Username, @Optional("abc@123")String TC1_Password) throws InterruptedException {
        Boolean status;
         

        // Visit the Registration page and register a new user
        Register registration = new Register(driver);
        registration.navigateToRegisterPage();
        status = registration.registerUser(TC1_Username, TC1_Password, true);
        assertTrue(status, "Failed to register new user");

        // Save the last generated username
        lastGeneratedUserName = registration.lastGeneratedUsername;

        // Visit the login page and login with the previuosly registered user
        Login login = new Login(driver);
        login.navigateToLoginPage();
        status = login.PerformLogin(lastGeneratedUserName, TC1_Password);
        assertTrue(status, "Failed to login with registered user");

        // Visit the home page and log out the logged in user
        Home home = new Home(driver);
        status = home.PerformLogout();
    }

    /*
    * Testcase02: Verify that an existing user is not allowed to re-register on QKart
    */
    @Test(priority = 2, groups = {"sanity"}, description = "Verify re-registering an already registered user fails")
    public void TestCase02() throws InterruptedException {
        Boolean status;
        

        // Visit the Registration page and register a new user
        Register registration = new Register(driver);
        registration.navigateToRegisterPage();
        status = registration.registerUser("testUser", "abc@123", true);
        assertTrue(status, "Failed to register new user");

        // Save the last generated username
        lastGeneratedUserName = registration.lastGeneratedUsername;

        // Visit the Registration page and try to register using the previously
        // registered user's credentials
        registration.navigateToRegisterPage();
        status = registration.registerUser(lastGeneratedUserName, "abc@123", false);
        assertTrue(!status,"Registered using the previously registered user's credentials");
    }

    @Test(priority = 3, groups = {"sanity"}, description = "Verify the functionality of search text box")
    public void TestCase03() throws InterruptedException {
        Boolean status;

        // Visit the home page
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // Search for the "yonex" product
        status = homePage.searchForProduct("YONEX");
        assertTrue(status,"Test Case Failure. Unable to search for given product");

        // Fetch the search results
        List<WebElement> searchResults = homePage.getSearchResults();

        // Verify the search results are available
        assertTrue(searchResults.size() != 0,"Test Case Failure. There were no results for the given search string");

        for (WebElement webElement : searchResults) {
            // Create a SearchResult object from the parent element
            SearchResult resultelement = new SearchResult(webElement);

            // Verify that all results contain the searched text
            String elementText = resultelement.getTitleofResult();
            assertTrue(elementText.toUpperCase().contains("YONEX"),"Test Case Failure. Test Results contains un-expected values.");
        }

        // Search for product
        status = homePage.searchForProduct("Gesundheit");
        assertFalse(status,"Test Case Failure. Invalid keyword returned results");

        // Verify no search results are found
        searchResults = homePage.getSearchResults();
        assertTrue(searchResults.size() == 0,"Test Case Fail. Expected: no results. Actual: Results were available");
        assertTrue(homePage.isNoResultFound());
    }

    @Test(priority = 4, groups = {"regression"}, description = "Verify the existence of size chart for certain items and validate contents of size chart")
    public void TestCase04() throws InterruptedException {
        Boolean status;

        // Visit home page
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // Search for product and get card content element of search results
        status = homePage.searchForProduct("Running Shoes");
        List<WebElement> searchResults = homePage.getSearchResults();

        // Create expected values
        List<String> expectedTableHeaders = Arrays.asList("Size", "UK/INDIA", "EU", "HEEL TO TOE");
        List<List<String>> expectedTableBody = Arrays.asList(Arrays.asList("6", "6", "40", "9.8"),
                Arrays.asList("7", "7", "41", "10.2"), Arrays.asList("8", "8", "42", "10.6"),
                Arrays.asList("9", "9", "43", "11"), Arrays.asList("10", "10", "44", "11.5"),
                Arrays.asList("11", "11", "45", "12.2"), Arrays.asList("12", "12", "46", "12.6"));

        // Verify size chart presence and content matching for each search result
        for (WebElement webElement : searchResults) {
            SearchResult result = new SearchResult(webElement);

            // Verify if the size chart exists for the search result
            assertTrue(result.verifySizeChartExists(),"Test Case Fail. Size Chart Link does not exist");
            
            // Verify if size dropdown exists
            assertTrue(result.verifyExistenceofSizeDropdown(driver));

            // Open the size chart
            assertTrue(result.openSizechart(),"Test Case Fail. Failure to open Size Chart");
            
            // Verify if the size chart contents matches the expected values
            assertTrue(result.validateSizeChartContents(expectedTableHeaders, expectedTableBody, driver), "Failure while validating contents of Size Chart Link");

            // Close the size chart modal
            assertTrue(result.closeSizeChart(driver));
        }
    }

    @Test(priority = 5, groups = {"sanity"}, description = "Verify that a new user can add multiple products in to the cart and Checkout")
    @Parameters({"TC5_ProductNameToSearchFor", "TC5_ProductNameToSearchFor2", "TC5_AddressDetails"})
    public void TestCase05(String TC5_ProductNameToSearchFor, String TC5_ProductNameToSearchFor2, String TC5_AddressDetails) throws InterruptedException {
        Boolean status;
        SoftAssert softAssert = new SoftAssert();

        // Go to the Register page
        Register registration = new Register(driver);
        registration.navigateToRegisterPage();

        // Register a new user
        assertTrue(registration.registerUser("testUser", "abc@123", true), "Test Case Failure. Happy Flow Test Failed");

        // Save the username of the newly registered user
        lastGeneratedUserName = registration.lastGeneratedUsername;

        // Go to the login page
        Login login = new Login(driver);
        login.navigateToLoginPage();

        // Login with the newly registered user's credentials
        assertTrue(login.PerformLogin(lastGeneratedUserName, "abc@123"), "User Perform Login Failed");

        // Go to the home page
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // Find required products by searching and add them to the user's cart
        assertTrue(homePage.searchForProduct("YONEX"),"Test Case Failure. Unable to search for given product");
        homePage.addProductToCart(TC5_ProductNameToSearchFor);
        assertTrue(homePage.searchForProduct("Tan"),"Test Case Failure. Unable to search for given product");
        homePage.addProductToCart(TC5_ProductNameToSearchFor2);

        // Click on the checkout button
        homePage.clickCheckout();

        // Add a new address on the Checkout page and select it
        Checkout checkoutPage = new Checkout(driver);
        softAssert.assertTrue(checkoutPage.addNewAddress(TC5_AddressDetails));
        softAssert.assertTrue(checkoutPage.selectAddress(TC5_AddressDetails));

        // Place the order
        checkoutPage.placeOrder();

        wait.until(ExpectedConditions.urlToBe("https://crio-qkart-frontend-qa.vercel.app/thanks"));

        // Check if placing order redirected to the Thansk page
        assertTrue(driver.getCurrentUrl().endsWith("/thanks"));

        // Go to the home page
        homePage.navigateToHome();

        // Log out the user
        homePage.PerformLogout();
    }

    @Test(priority = 6, groups = {"regression"}, description = "Verify that the contents of the cart can be edited")
    @Parameters({"TC6_ProductNameToSearch1", "TC6_ProductNameToSearch2"})
    public void TestCase06(String TC6_ProductNameToSearch1, String TC6_ProductNameToSearch2) throws InterruptedException {
        Boolean status;
        SoftAssert softAssert = new SoftAssert();

        Home homePage = new Home(driver);
        Register registration = new Register(driver);
        Login login = new Login(driver);
        registration.navigateToRegisterPage();

        assertTrue(registration.registerUser("testUser", "abc@123", true), "User Perform Register Failed");
        lastGeneratedUserName = registration.lastGeneratedUsername;
        
        login.navigateToLoginPage();
        assertTrue(login.PerformLogin(lastGeneratedUserName, "abc@123"), "User Perform Login Failed");

        homePage.navigateToHome();

        assertTrue(homePage.searchForProduct("Xtend"));
        homePage.addProductToCart(TC6_ProductNameToSearch1);

        assertTrue(homePage.searchForProduct("Yarine"));
        homePage.addProductToCart(TC6_ProductNameToSearch2);

        // update watch quantity to 2
        softAssert.assertTrue(homePage.changeProductQuantityinCart(TC6_ProductNameToSearch1, 2),"Failure in changing product quantity");

        // update table lamp quantity to 0
        softAssert.assertTrue(homePage.changeProductQuantityinCart(TC6_ProductNameToSearch2, 0),"Failure in changing product quantity");

        // update watch quantity again to 1
        softAssert.assertTrue(homePage.changeProductQuantityinCart(TC6_ProductNameToSearch1, 1),"Failure in changing product quantity");

        homePage.clickCheckout();

        Checkout checkoutPage = new Checkout(driver);
        softAssert.assertTrue(checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3"),"Failure in adding new address");
        softAssert.assertTrue(checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3"),"Failure in selecting address");

        checkoutPage.placeOrder();

        wait.until(ExpectedConditions.urlToBe("https://crio-qkart-frontend-qa.vercel.app/thanks"));

        assertTrue(driver.getCurrentUrl().endsWith("/thanks"),"Failure in navigating to Thanks page.");

        homePage.navigateToHome();
        homePage.PerformLogout();

        softAssert.assertAll();
    }

    @Test(priority = 7, groups = {"sanity"}, description = "Verify that insufficient balance error is thrown when the wallet balance is not enough")
    @Parameters({"TC7_ProductName", "TC7_Qty"})
    public void TestCase07(String TC7_ProductName, Integer TC7_Qty) throws InterruptedException {
        Boolean status;
        SoftAssert softAssert = new SoftAssert();

        Home homePage = new Home(driver);
        Register registration = new Register(driver);
        Login login = new Login(driver);
        registration.navigateToRegisterPage();

        assertTrue(registration.registerUser("testUser", "abc@123", true), "User Perform Register Failed");
        lastGeneratedUserName = registration.lastGeneratedUsername;
        
        login.navigateToLoginPage();
        assertTrue(login.PerformLogin(lastGeneratedUserName, "abc@123"), "User Perform Login Failed");

        homePage.navigateToHome();

        assertTrue(homePage.searchForProduct("Stylecon"));
        assertTrue(homePage.addProductToCart(TC7_ProductName));

        softAssert.assertTrue(homePage.changeProductQuantityinCart("Stylecon 9 Seater RHS Sofa Set", TC7_Qty),"Failure in changing product quantity");
        
        homePage.clickCheckout();

        Checkout checkoutPage = new Checkout(driver);
        softAssert.assertTrue(checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3"),"Failure in adding new address");
        softAssert.assertTrue(checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3"),"Failure in selecting address");

        checkoutPage.placeOrder();

        assertTrue(checkoutPage.verifyInsufficientBalanceMessage());
        softAssert.assertAll();
    }

    @Test(priority = 8, groups = {"regression"}, description = "Verify that a product added to a cart is available when a new tab is added")
    public void TestCase08() throws InterruptedException {
        Boolean status;
        SoftAssert softAssert = new SoftAssert();

        Home homePage = new Home(driver);
        Register registration = new Register(driver);
        Login login = new Login(driver);
        registration.navigateToRegisterPage();

        assertTrue(registration.registerUser("testUser", "abc@123", true), "User Perform Register Failed");
        lastGeneratedUserName = registration.lastGeneratedUsername;
        
        login.navigateToLoginPage();
        assertTrue(login.PerformLogin(lastGeneratedUserName, "abc@123"), "User Perform Login Failed");

        homePage.navigateToHome();

        softAssert.assertTrue(homePage.searchForProduct("YONEX"));
        softAssert.assertTrue(homePage.addProductToCart("YONEX Smash Badminton Racquet"));

        softAssert.assertAll();

        ((JavascriptExecutor) driver).executeScript("window.open('https://crio-qkart-frontend-qa.vercel.app/ ','_blank');");
        ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(tabs.get(1));

        List<String> expectedCartContents = Arrays.asList("YONEX Smash Badminton Racquet");
        assertTrue(homePage.verifyCartContents(expectedCartContents),"Test Case Failure. Products added to cart in one tab are not reflected in a new tab.");
    }

    @Test(priority = 9, groups = {"regression"}, description = "Verify that privacy policy and about us links are working fine")
    public void TestCase09() throws InterruptedException {
        Boolean status;
        SoftAssert softAssert = new SoftAssert();
        List<WebElement> link;
        List<WebElement> heading;
        ArrayList<String> tabs = new ArrayList<>();
        ArrayList<String> newTabs = new ArrayList<>();

        tabs.addAll(driver.getWindowHandles());
        for (int i = 1; i < tabs.size(); i++) {
            driver.switchTo().window(tabs.get(i)); 
            driver.close(); 
        }
        driver.switchTo().window(tabs.get(0));
        tabs= new ArrayList<>(driver.getWindowHandles());
        Home homePage = new Home(driver);
        homePage.navigateToHome();

        // Verify Privacy Policy link and page

        link = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//a[contains(text(),'Privacy')]")));
        softAssert.assertFalse(link.isEmpty(), "Privacy policy link not found");
        link.get(0).click();

        softAssert.assertTrue(driver.getCurrentUrl().matches("https://crio-qkart-frontend-qa.vercel.app/"), "Step Failure. URL of the current tab changed");

        newTabs = new ArrayList<>(driver.getWindowHandles());
        newTabs.removeAll(tabs);
        if (!newTabs.isEmpty()) {
            driver.switchTo().window(newTabs.get(0));
            tabs.add(newTabs.get(0));
        }

        softAssert.assertTrue(driver.getCurrentUrl().endsWith("privacy-policy"), "Step Failure. URL of the new tab does not contain privacy-policy");

        heading = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//h2[contains(text(),'Privacy')]")));
        softAssert.assertTrue(!heading.isEmpty(), "Step Failure. Privacy policy content is not available on the newly opened tab");
        driver.switchTo().window(tabs.get(0));

        // Verify Terms Of Service link and page

        link = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//a[contains(text(),'Terms of Service')]")));
        softAssert.assertFalse(link.isEmpty(), "Terms of Service link not found");
        link.get(0).click();

        softAssert.assertTrue(driver.getCurrentUrl().matches("https://crio-qkart-frontend-qa.vercel.app/"), "Step Failure. URL of the current tab changed");

        newTabs = new ArrayList<>(driver.getWindowHandles());
        newTabs.removeAll(tabs);
        if (!newTabs.isEmpty()) {
            driver.switchTo().window(newTabs.get(0));
            tabs.add(newTabs.get(0));
        }

        softAssert.assertTrue(driver.getCurrentUrl().endsWith("terms-of-service"), "Step Failure. URL of the new tab does not contain terms-of-service");

        heading = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//h2[contains(text(),'Terms')]")));
        softAssert.assertTrue(!heading.isEmpty(), "Step Failure. Terms of Service content is not available on the newly opened tab");
        driver.switchTo().window(tabs.get(0));

        // Verify About us link and page

        link = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//a[contains(text(),'About us')]")));
        softAssert.assertFalse(link.isEmpty(), "About us link not found");
        link.get(0).click();

        softAssert.assertTrue(driver.getCurrentUrl().matches("https://crio-qkart-frontend-qa.vercel.app/"), "Step Failure. URL of the current tab changed");

        newTabs = new ArrayList<>(driver.getWindowHandles());
        newTabs.removeAll(tabs);
        if (!newTabs.isEmpty()) {
            driver.switchTo().window(newTabs.get(0));
            tabs.add(newTabs.get(0));
        }

        softAssert.assertTrue(driver.getCurrentUrl().endsWith("aboutus"), "Step Failure. URL of the new tab does not contain aboutus");

        heading = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//h2[contains(text(),'About')]")));
        softAssert.assertTrue(!heading.isEmpty(), "Step Failure. About us content is not available on the newly opened tab");
        driver.switchTo().window(tabs.get(0));

        for (int i = 1; i < tabs.size(); i++) { driver.switchTo().window(tabs.get(i)); driver.close(); }
        driver.switchTo().window(tabs.get(0));
        newTabs = new ArrayList<>(driver.getWindowHandles());
        softAssert.assertTrue(newTabs.size()==1, "Step Failure. More than one tab is still open.");

        softAssert.assertAll();
    }

    @Test(priority = 10, groups = {"regression"}, description = "Verify that the contact us dialog works fine")
    public void TestCase10() throws InterruptedException {
        Boolean status;
        List<WebElement> formInputs;
        SoftAssert softAssert = new SoftAssert();

        Home homePage = new Home(driver);
        homePage.navigateToHome();

        driver.findElement(By.xpath("//*[text()='Contact us']")).click();

        formInputs = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//form[contains(@class,'md-float-material')]//input")));

        softAssert.assertFalse(formInputs.isEmpty(), "Step Failure. Input elements in the Contact us form is not visible.");

        formInputs.get(0).sendKeys("crio user");
        formInputs.get(1).sendKeys("criouser@gmail.com");
        formInputs.get(2).sendKeys("Testing the contact us page");

        List<WebElement> submit = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//form[contains(@class,'md-float-material')]//button")));
        softAssert.assertFalse(submit.isEmpty(), "Step Failure. Submit button not found");
        submit.get(0).click();

        softAssert.assertTrue(wait.until(ExpectedConditions.invisibilityOfAllElements(formInputs)), "Step Failure. Contact us dialog is not closed.");

        softAssert.assertAll();
    }

    @Test(priority = 11, groups = {"sanity"}, description = "Ensure that the Advertisement Links on the QKART page are clickable")
    public void TestCase11() throws InterruptedException {
        boolean status;
        SoftAssert softAssert = new SoftAssert();

        Home homePage = new Home(driver);
        Register registration = new Register(driver);
        Login login = new Login(driver);
        registration.navigateToRegisterPage();

        assertTrue(registration.registerUser("testUser", "abc@123", true), "User Perform Register Failed");
        lastGeneratedUserName = registration.lastGeneratedUsername;
        
        login.navigateToLoginPage();
        assertTrue(login.PerformLogin(lastGeneratedUserName, "abc@123"), "User Perform Login Failed");

        homePage.navigateToHome();

        softAssert.assertTrue(homePage.searchForProduct("YONEX Smash Badminton Racquet"));
        softAssert.assertTrue(homePage.addProductToCart("YONEX Smash Badminton Racquet"));

        homePage.clickCheckout();

        Checkout checkoutPage = new Checkout(driver);
        softAssert.assertTrue(checkoutPage.addNewAddress("Addr line 1 addr Line 2 addr line 3"),"Failure in adding new address");
        softAssert.assertTrue(checkoutPage.selectAddress("Addr line 1 addr Line 2 addr line 3"),"Failure in selecting address");

        checkoutPage.placeOrder();

        wait.until(ExpectedConditions.urlToBe("https://crio-qkart-frontend-qa.vercel.app/thanks"));

        assertTrue(driver.getCurrentUrl().endsWith("/thanks"),"Failure in navigating to Thanks page.");

        List<WebElement> Advertisements = driver.findElements(By.xpath("//iframe"));
        softAssert.assertTrue(Advertisements.size() == 3, "Step Failure. Advertisements not found");

        WebElement Advertisement1 = driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/div/iframe[1]"));
        driver.switchTo().frame(Advertisement1);
        driver.findElement(By.xpath("//button[text()='Buy Now']")).click();
        driver.switchTo().parentFrame();
        softAssert.assertFalse(driver.getCurrentUrl().endsWith("/thanks"),"Step Failure. Buy Now butoon not clickable.");

        driver.navigate().back();

        assertTrue(driver.getCurrentUrl().endsWith("/thanks"),"Failure in navigating to Thanks page.");

        WebElement Advertisement2 = driver.findElement(By.xpath("//*[@id=\"root\"]/div/div[2]/div/iframe[2]"));
        driver.switchTo().frame(Advertisement2);
        driver.findElement(By.xpath("//button[text()='Buy Now']")).click();
        driver.switchTo().parentFrame();
        softAssert.assertFalse(driver.getCurrentUrl().endsWith("/thanks"),"Step Failure. Buy Now butoon not clickable.");

        driver.navigate().back();

        assertTrue(driver.getCurrentUrl().endsWith("/thanks"),"Failure in navigating to Thanks page.");
        
        softAssert.assertAll();
    }

    @AfterSuite(alwaysRun = true)
    public static void quitDriver() {
        System.out.println("quit()");
        driver.quit();
    }

    public static void logStatus(String type, String message, String status) {

        System.out.println(String.format("%s |  %s  |  %s | %s", String.valueOf(java.time.LocalDateTime.now()), type,
                message, status));
    }

    public static void takeScreenshot(WebDriver driver, String screenshotType, String description) {
        try {
            File theDir = new File("/screenshots");
            if (!theDir.exists()) {
                theDir.mkdirs();
            }
            String timestamp = String.valueOf(java.time.LocalDateTime.now());
            String fileName = String.format("screenshot_%s_%s_%s.png", timestamp, screenshotType, description);
            TakesScreenshot scrShot = ((TakesScreenshot) driver);
            File SrcFile = scrShot.getScreenshotAs(OutputType.FILE);
            File DestFile = new File("screenshots/" + fileName);
            FileUtils.copyFile(SrcFile, DestFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

