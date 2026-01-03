package QKART_SANITY_LOGIN.Module1;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Home {
    RemoteWebDriver driver;
    String url = "https://crio-qkart-frontend-qa.vercel.app";
    private WebDriverWait wait;

    public Home(RemoteWebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, 20);
    }

    public void navigateToHome() {
        if (!this.driver.getCurrentUrl().equals(this.url)) {
            this.driver.get(this.url);
        }
    }

    public Boolean PerformLogout() throws InterruptedException {
        try {
            // Find and click on the Logout Button
            WebElement logout_button = driver.findElement(By.className("MuiButton-text"));
            logout_button.click();

            // SLEEP_STMT_10: Wait for Logout to complete
            // Wait for Logout to Complete
            Thread.sleep(3000);

            return true;
        } catch (Exception e) {
            // Error while logout
            return false;
        }
    }

    /*
     * Returns Boolean if searching for the given product name occurs without any
     * errors
     */
    public Boolean searchForProduct(String product) {
        try {
            // : CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 03: MILESTONE 1
            // Clear the contents of the search box and Enter the product name in the search
            // box
            WebElement searchBox = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("MuiOutlinedInput-input")));
            searchBox.clear();
            wait.until(ExpectedConditions.attributeToBe(searchBox, "value", ""));
            searchBox.sendKeys(product);
            wait.until(ExpectedConditions.attributeToBe(searchBox, "value", product));
            Thread.sleep(3000);

            return true;
        } catch (Exception e) {
            System.out.println("Error while searching for a product: " + e.getMessage());
            return false;
        }
    }

    /*
     * Returns Array of Web Elements that are search results and return the same
     */
    public List<WebElement> getSearchResults() {
        List<WebElement> searchResults = new ArrayList<WebElement>() {
        };
        try {
            // : CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 03: MILESTONE 1
            // Find all webelements corresponding to the card content section of each of
            // search results
            //Thread.sleep(3000);
            searchResults = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("MuiCardMedia-root")));
        } catch (Exception e) {
            System.out.println("There were no search results. ");
        }
        return searchResults;
    }

    /*
     * Returns Boolean based on if the "No products found" text is displayed
     */
    public Boolean isNoResultFound() {
        Boolean status = false;
        try {
            // : CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 03: MILESTONE 1
            // Check the presence of "No products found" text in the web page. Assign status
            // = true if the element is *displayed* else set status = false
            status = driver.findElement(By.xpath("//h4[contains(text(),'No products found')]")).isDisplayed();
            return status;
        } catch (Exception e) {
            return status;
        }
    }

    /*
     * Return Boolean if add product to cart is successful
     */
    public Boolean addProductToCart(String productName) {
        try {
            // : CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            /*
             * Iterate through each product on the page to find the WebElement corresponding
             * to the matching productName
             * 
             * Click on the "ADD TO CART" button for that element
             * 
             * Return true if these operations succeeds
             */
            List<WebElement> titleElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("MuiTypography-root")));
            for (WebElement titleElement : titleElements)
            {
                if (titleElement.getText().trim().equals(productName)) {
                    titleElement.findElement(By.xpath("./ancestor::div[contains(@class,'MuiCard-root')]//button[contains(@class,'MuiButton-root')]")).click();
                    return true;
                }
            }
            System.out.println("Unable to find the given product");
            return false;
        } catch (Exception e) {
            System.out.println("Exception while performing add to cart: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting the status of clicking on the checkout button
     */
    public Boolean clickCheckout() {
        Boolean status = false;
        try {
            // : CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 05: MILESTONE 4
            // Find and click on the the Checkout button
            WebElement checkout = driver.findElement(By.className("checkout-btn"));
            //System.out.println(checkout.getText().trim());
            if (checkout.isDisplayed()) {
                checkout.click();
                return true;
            }
            return status;
        } catch (Exception e) {
            System.out.println("Exception while clicking on Checkout: " + e.getMessage());
            return status;
        }
    }

    /*
     * Return Boolean denoting the status of change quantity of product in cart
     * operation
     */
    public Boolean changeProductQuantityinCart(String productName, int quantity) {
        try {
            // CRIO_TASK_MODULE_TEST_AUTOMATION - TEST CASE 06: MILESTONE 5

            // Find the item on the cart with the matching productName

            // Increment or decrement the quantity of the matching product until the current
            // quantity is reached (Note: Keep a look out when then input quantity is 0,
            // here we need to remove the item completely from the cart)
            JavascriptExecutor js = (JavascriptExecutor) driver;
            List<WebElement> productsInCart = driver.findElements(By.cssSelector("div.MuiBox-root.css-zgtx0t"));
            for (WebElement cartItem : productsInCart)
            {
                if (cartItem.getText().contains(productName)) {

                    WebElement increaseBtn = (WebElement) js.executeScript( "return Array.from(document.querySelectorAll(\"div.MuiBox-root.css-zgtx0t\"))" + ".find(el => el.innerText.includes('"+productName+"'))" + ".querySelector('svg[data-testid=\"AddOutlinedIcon\"]').parentElement;" );

                    WebElement decreaseBtn = (WebElement) js.executeScript( "return Array.from(document.querySelectorAll(\"div.MuiBox-root.css-zgtx0t\"))" + ".find(el => el.innerText.includes('"+productName+"'))" + ".querySelector('svg[data-testid=\"RemoveOutlinedIcon\"]').parentElement;" );

                    //WebElement quantityDiv = cartItem.findElement(By.xpath(".//div[@data-testid='item-qty']"));
                    int cartQuantity = Integer.parseInt(cartItem.findElement(By.xpath(".//div[@data-testid='item-qty']")).getText().trim());

                    if (cartQuantity < quantity) {
                        for (int i = 0; i < (quantity - cartQuantity); i++) {
                            increaseBtn.click();
                        }
                    } else if (cartQuantity > quantity && quantity > 0) {
                        for (int i = 0; i < (cartQuantity - quantity); i++) {
                            decreaseBtn.click();
                        }
                    }
                    else if (quantity == 0) {
                        while (true) {
                            try {
                                decreaseBtn.click(); 
                            } catch (Exception e) {
                               break;
                            } 
                        } 
                    }
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            if (quantity == 0)
                return true;
            System.out.println("exception occurred when updating cart: " + e.getMessage());
            return false;
        }
    }

    /*
     * Return Boolean denoting if the cart contains items as expected
     */
    public Boolean verifyCartContents(List<String> expectedCartContents) {
        try {
            WebElement cartParent = driver.findElement(By.className("cart"));
            List<WebElement> cartContents = cartParent.findElements(By.className("css-zgtx0t"));

            ArrayList<String> actualCartContents = new ArrayList<String>() {
            };
            for (WebElement cartItem : cartContents) {
                actualCartContents.add(cartItem.findElement(By.className("css-1gjj37g")).getText().split("\n")[0]);
            }

            for (String expected : expectedCartContents) {
                if (!actualCartContents.contains(expected)) {
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            System.out.println("Exception while verifying cart contents: " + e.getMessage());
            return false;
        }
    }
}
