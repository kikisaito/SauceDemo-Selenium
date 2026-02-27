package org.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;

public class SauceDemoTest {
    public static void main(String[] args) {
        // Configura el driver de Chrome automáticamente
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        String[] usuarios = {
                "standard_user", "locked_out_user", "problem_user",
                "performance_glitch_user", "error_user", "visual_user"
        };
        String password = "secret_sauce";

        System.out.println("--- INICIANDO PRUEBAS EN SAUCEDEMO ---");

        for (String usuario : usuarios) {
            try {
                System.out.println("\nProbando con el usuario: " + usuario);
                driver.get("https://www.saucedemo.com/");

                // Login
                driver.findElement(By.id("user-name")).sendKeys(usuario);
                driver.findElement(By.id("password")).sendKeys(password);
                driver.findElement(By.id("login-button")).click();

                // Validar si el usuario está bloqueado (locked_out_user)
                List<WebElement> errorElements = driver.findElements(By.cssSelector("[data-test='error']"));
                if (!errorElements.isEmpty() && errorElements.get(0).isDisplayed()) {
                    System.out.println("LOG: El usuario " + usuario + " no pudo iniciar sesión. Mensaje: " + errorElements.get(0).getText());
                    tomarCaptura(driver, usuario + "_login_error");
                    continue; // Salta al siguiente usuario
                }

                // Agregar 4 artículos al carrito
                List<WebElement> botonesAgregar = driver.findElements(By.className("btn_inventory"));
                int articulosAgregados = 0;
                for (int i = 0; i < 4 && i < botonesAgregar.size(); i++) {
                    botonesAgregar.get(i).click();
                    articulosAgregados++;
                }
                System.out.println("LOG: " + articulosAgregados + " artículos agregados al carrito exitosamente.");

                // Entrar al carrito para tomar captura de los resultados
                driver.findElement(By.className("shopping_cart_link")).click();
                tomarCaptura(driver, usuario + "_carrito");

                // Logout para limpiar la sesión para el siguiente usuario
                driver.findElement(By.id("react-burger-menu-btn")).click();
                Thread.sleep(1000); // Pequeña pausa para que la animación del menú termine
                driver.findElement(By.id("logout_sidebar_link")).click();

            } catch (Exception e) {
                System.out.println("ERROR con el usuario " + usuario + ": " + e.getMessage());
            }
        }

        System.out.println("\n--- PRUEBAS FINALIZADAS ---");
        driver.quit(); // Cierra el navegador
    }

    // Método auxiliar para tomar capturas de pantalla
    public static void tomarCaptura(WebDriver driver, String nombreArchivo) {
        try {
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destFile = new File("capturas_selenium/" + nombreArchivo + ".png");
            // Crea la carpeta si no existe
            destFile.getParentFile().mkdirs();
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("LOG: Captura de pantalla guardada -> " + destFile.getPath());
        } catch (IOException e) {
            System.out.println("No se pudo guardar la captura de pantalla.");
        }
    }
}