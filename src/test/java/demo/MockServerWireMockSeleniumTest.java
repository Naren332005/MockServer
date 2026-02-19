package demo;
 
 
 
import com.github.tomakehurst.wiremock.WireMockServer;
 
import org.openqa.selenium.By;
 
import org.openqa.selenium.WebDriver;
 
import org.openqa.selenium.chrome.ChromeDriver;
 
import org.openqa.selenium.support.ui.WebDriverWait;
 
import org.testng.Assert;
 
import org.testng.annotations.*;
 
 
 
import java.time.Duration;
 
 
 
import static com.github.tomakehurst.wiremock.client.WireMock.*;
 
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
 
 
 
public class MockServerWireMockSeleniumTest {
 
 
 
    private static WireMockServer mockServer;
 
    private WebDriver driver;
 
 
 
    @BeforeClass
 
    public void startMockServer() {
 
        // 1) Start WireMock (Mock Server) on localhost:8089
 
        mockServer = new WireMockServer(options().port(8089));
 
        mockServer.start();
 
 
 
        // Tell WireMock we will stub on this port
 
        configureFor("localhost", 8089);
 
 
 
        // 2) Stub API endpoint (Fake Backend)
 
        // GET http://localhost:8089/api/user/101 -> returns fixed JSON
 
        stubFor(get(urlEqualTo("/api/user/101"))
 
                .willReturn(aResponse()
 
                        .withStatus(200)
 
                        .withHeader("Content-Type", "application/json")
 
                        .withBody("{\"id\":101,\"name\":\"Amlan\",\"role\":\"QA Fresher\"}")));
 
 
 
        // 3) Stub a UI page that calls our mock API (same server => no CORS problems)
 
        String htmlPage =
 
                "<html><head><title>Mock Server UI</title></head>" +
 
                "<body style='font-family:Arial;'>" +
 
                "<h2>Mock Server Demo (WireMock + Selenium)</h2>" +
 
                "<div>Id: <span id='id'>Loading...</span></div>" +
 
                "<div>Name: <span id='name'>Loading...</span></div>" +
 
                "<div>Role: <span id='role'>Loading...</span></div>" +
 
                "<script>" +
 
                "fetch('/api/user/101')" +
 
                "  .then(r => r.json())" +
 
                "  .then(d => {" +
 
                "     document.getElementById('id').innerText = d.id;" +
 
                "     document.getElementById('name').innerText = d.name;" +
 
                "     document.getElementById('role').innerText = d.role;" +
 
                "  })" +
 
                "  .catch(e => {" +
 
                "     document.getElementById('name').innerText = 'ERROR';" +
 
                "  });" +
 
                "</script>" +
 
                "</body></html>";
 
 
 
        stubFor(get(urlEqualTo("/ui"))
 
                .willReturn(aResponse()
 
                        .withStatus(200)
 
                        .withHeader("Content-Type", "text/html")
 
                        .withBody(htmlPage)));
 
 
 
        System.out.println("Mock Server started: http://localhost:8089");
 
        System.out.println("Open UI manually (optional): http://localhost:8089/ui");
 
    }
 
 
 
    @BeforeMethod
 
    public void setupBrowser() {
 
        // Selenium Manager will auto-manage driver
 
        driver = new ChromeDriver();
 
        driver.manage().window().maximize();
 
    }
 
 
 
    @Test
 
    public void demo_MockServer_UIshowsMockedAPIData() {
 
        // 4) Open the mock UI page (served by our mock server)
 
        driver.get("http://localhost:8089/ui");
 
 
 
        // 5) Wait until JS fetch finishes and UI updates
 
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
 
        wait.until(d -> d.findElement(By.id("name")).getText().equals("Amlan"));
 
 
 
        // 6) Assertions (prove mock data is shown)
 
        Assert.assertEquals(driver.getTitle(), "Mock Server UI");
 
        Assert.assertEquals(driver.findElement(By.id("id")).getText(), "101");
 
        Assert.assertEquals(driver.findElement(By.id("name")).getText(), "Amlan");
 
        Assert.assertEquals(driver.findElement(By.id("role")).getText(), "QA Fresher");
 
 
 
        // 7) Print what happened (trainer-friendly)
 
        System.out.println("Selenium verified UI shows mocked API response from WireMock");
 
    }
 
 
 
    @AfterMethod(alwaysRun = true)
 
    public void closeBrowser() {
 
        if (driver != null) driver.quit();
 
    }
 
 
 
    @AfterClass(alwaysRun = true)
 
    public void stopMockServer() {
 
        if (mockServer != null) mockServer.stop();
 
        System.out.println("🛑 Mock Server stopped.");
 
    }
 
}