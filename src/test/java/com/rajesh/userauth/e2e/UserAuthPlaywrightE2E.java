package com.rajesh.userauth.e2e;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Paths;
import java.util.UUID;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserAuthPlaywrightE2E {
  static Playwright playwright;
  static Browser browser;
  static BrowserContext context;
  static Page page;
  static String email;
  static String password;

  @BeforeAll static void setUp() {
    playwright=Playwright.create();
    BrowserType browserType=switch (System.getProperty("user.auth.browser","chromium")) {
      case "firefox" -> playwright.firefox();
      case "webkit" -> playwright.webkit();
      default -> playwright.chromium();
    };
    browser=browserType.launch(new BrowserType.LaunchOptions().setHeadless(true));
    context=browser.newContext(new Browser.NewContextOptions().setViewportSize(1280,800));
    page=context.newPage();
    page.setDefaultTimeout(8000);
    email="e2e-"+UUID.randomUUID()+"@example.invalid";
    password="synthetic-e2e-"+UUID.randomUUID();
  }

  @AfterAll static void tearDown() {
    if(context!=null) context.close();
    if(browser!=null) browser.close();
    if(playwright!=null) playwright.close();
  }

  @Test @Order(1) void registrationAndPasswordMismatchValidation() {
    page.navigate(base()+"/register.html");
    page.getByLabel("Full name").fill("Synthetic Playwright User");
    page.getByLabel("Email address").fill(email);
    page.getByLabel("Password",new Page.GetByLabelOptions().setExact(true)).fill(password);
    page.getByLabel("Confirm password").fill(password+"-mismatch");
    page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Create account")).click();
    page.getByText("Passwords do not match.").waitFor();
    assertTrue(page.getByText("Passwords do not match.").isVisible());
    capture("registration-validation");
    page.getByLabel("Confirm password").fill(password);
    page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Create account")).click();
    page.getByText("Account created. You can now sign in.").waitFor();
    assertTrue(page.getByText("Account created. You can now sign in.").isVisible());
    capture("registration-success");
  }

  @Test @Order(2) void invalidLoginShowsGenericError() {
    page.navigate(base()+"/login.html");
    page.getByLabel("Email address").fill(email);
    page.getByLabel("Password",new Page.GetByLabelOptions().setExact(true)).fill("wrong-"+password);
    page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Sign in")).click();
    page.getByText("Invalid email or password.").waitFor();
    assertTrue(page.getByText("Invalid email or password.").isVisible());
    assertEquals(base()+"/login.html",page.url());
    capture("login-invalid");
  }

  @Test @Order(3) void loginProfileReloadAndLogout() {
    page.getByLabel("Email address").fill(email);
    page.getByLabel("Password",new Page.GetByLabelOptions().setExact(true)).fill(password);
    page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Sign in")).click();
    page.waitForURL("**/dashboard.html");
    page.getByText("Synthetic Playwright User").waitFor();
    assertTrue(page.getByText("Synthetic Playwright User").isVisible());
    assertTrue(page.getByText(email).isVisible());
    page.reload();
    page.getByText(email).waitFor();
    assertTrue(page.getByText(email).isVisible());
    capture("dashboard-profile");
    page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Log out")).click();
    page.waitForURL("**/login.html");
    page.navigate(base()+"/dashboard.html");
    page.waitForURL("**/login.html");
    assertTrue(page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Sign in")).isVisible());
  }

  @Test @Order(4) void mobileLayoutHasNoHorizontalOverflow() {
    page.setViewportSize(390,844);
    page.navigate(base()+"/register.html");
    long scrollWidth=((Number)page.evaluate("document.documentElement.scrollWidth")).longValue();
    assertEquals(390,scrollWidth);
  }

  private static String base(){return System.getProperty("user.auth.baseUrl","http://127.0.0.1:8080");}
  private static void capture(String name){
    if(Boolean.getBoolean("user.auth.captureScreenshots"))
      page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("docs/screenshots",name+".png")).setFullPage(true));
  }
}
