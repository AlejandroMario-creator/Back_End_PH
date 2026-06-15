package com.example.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import io.github.bonigarcia.wdm.WebDriverManager;

class LoginTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {

        WebDriverManager.chromedriver().setup();

        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @Test
    void flujoRegistroYLogin() throws Exception {

        // Generar credenciales dinámicas y únicas para evitar conflictos en la base de datos
        long suffix = System.currentTimeMillis() % 10000000;
        // Convertir el sufijo numérico a letras para cumplir con la validación de nombre (solo letras)
        StringBuilder nameSuffix = new StringBuilder();
        for (char c : String.valueOf(suffix).toCharArray()) {
            nameSuffix.append((char) ('a' + (c - '0')));
        }
        String nombre = "Mario Perez " + nameSuffix.toString();
        String telefono = String.valueOf(900000000L + suffix);
        String correo = "m" + suffix + "@t.com";
        String password = "Benito123";

        // =====================
        // HOME
        // =====================

        driver.get("http://localhost:4200");
        Thread.sleep(2000);

        // =====================
        // IR A REGISTRO
        // =====================

        driver.findElement(By.className("user-menu-button")).click();
        Thread.sleep(1000);

        driver.findElement(By.xpath("//span[text()='Crear cuenta']")).click();
        Thread.sleep(2000);

        Assertions.assertTrue(driver.getCurrentUrl().contains("/register"));

        // =====================
        // REGISTRO
        // =====================

        driver.findElement(By.id("name")).sendKeys(nombre);
        driver.findElement(By.id("phone")).sendKeys(telefono);
        driver.findElement(By.id("email")).sendKeys(correo);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("confirmPassword")).sendKeys(password);
        driver.findElement(By.cssSelector("button.btn-register")).click();
        Thread.sleep(4000); // Esperar que se registre en la base de datos

        // Diagnóstico de Registro
        String registerText = driver.findElement(By.tagName("body")).getText();
        System.out.println("--- DIAGNÓSTICO REGISTRO ---");
        System.out.println("Texto visible: " + registerText);

        // =====================
        // IR A LOGIN
        // =====================

        driver.get("http://localhost:4200");
        Thread.sleep(2000);

        driver.findElement(By.className("user-menu-button")).click();
        Thread.sleep(1000);

        driver.findElement(By.xpath("//span[text()='Identificarse']")).click();
        Thread.sleep(2000);

        Assertions.assertTrue(driver.getCurrentUrl().contains("/join"));

        // =====================
        // LOGIN
        // =====================

        driver.findElement(By.id("email")).sendKeys(correo);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.cssSelector("button.btn-login")).click();
        Thread.sleep(4000); // Dar suficiente tiempo para completar la autenticación y guardar token

        // Diagnóstico de Login
        String loginText = driver.findElement(By.tagName("body")).getText();
        System.out.println("--- DIAGNÓSTICO LOGIN ---");
        System.out.println("URL actual: " + driver.getCurrentUrl());
        System.out.println("Texto visible: " + loginText);

        // =====================
        // MENU
        // =====================

        // Si no redirigió automáticamente, forzar la navegación al menú
        if (!driver.getCurrentUrl().contains("/menu")) {
            driver.findElement(By.linkText("Menú")).click();
            Thread.sleep(2000);
        }

        Assertions.assertTrue(driver.getCurrentUrl().contains("/menu"));
        System.out.println("URL después del login: " + driver.getCurrentUrl());

        // =====================
        // SELECCIONAR PIZZA Y PERSONALIZAR
        // =====================

        // Esperar a que carguen las pizzas en el menú
        Thread.sleep(3000);

        // Hacer clic en el botón de agregar al carrito de la primera pizza
        driver.findElement(By.cssSelector("div[id^='pizza-'] button[aria-label='Agregar al carrito']")).click();
        Thread.sleep(2000); // Esperar a que abra el modal

        // Seleccionar el primer tamaño disponible
        driver.findElement(By.cssSelector("div[aria-labelledby='sizes-label-personalizacion'] div[role='button']")).click();
        Thread.sleep(1000);

        // Hacer clic en "Agregar al Carrito"
        driver.findElement(By.xpath("//button[contains(., 'Agregar al Carrito')]")).click();
        Thread.sleep(2000); // Esperar a que se agregue al carrito y cierre el modal

        // =====================
        // IR AL CARRITO
        // =====================

        driver.findElement(By.cssSelector(".cart-link a")).click();
        Thread.sleep(2000);
        Assertions.assertTrue(driver.getCurrentUrl().contains("/cart"));

        // =====================
        // DETALLES DE ENTREGA (DELIVERY)
        // =====================

        // Seleccionar la opción de agregar nueva dirección
        driver.findElement(By.xpath("//input[@value='new']")).click();
        Thread.sleep(1000);

        // Llenar campos de la nueva dirección
        driver.findElement(By.id("addressLine1")).sendKeys("Av. Alfredo Benavides 1234");
        driver.findElement(By.id("addressCity")).sendKeys("Lima");
        driver.findElement(By.id("addressDistrict")).sendKeys("Miraflores");
        driver.findElement(By.id("addressReference")).sendKeys("Frente al parque Reducto");
        Thread.sleep(1000);

        // =====================
        // DETALLES DE PAGO
        // =====================

        // Seleccionar método de pago (primer elemento por defecto)
        org.openqa.selenium.support.ui.Select paymentSelect = new org.openqa.selenium.support.ui.Select(driver.findElement(By.id("paymentMethod")));
        if (!paymentSelect.getOptions().isEmpty()) {
            paymentSelect.selectByIndex(0);
            Thread.sleep(1000);
        }

        // Llenar campos dinámicamente según el método de pago
        if (!driver.findElements(By.id("cardHolder")).isEmpty() && driver.findElement(By.id("cardHolder")).isDisplayed()) {
            driver.findElement(By.id("cardHolder")).sendKeys(nombre);
            driver.findElement(By.id("cardNumber")).sendKeys("1234567812345678");
            driver.findElement(By.id("cardExpiry")).sendKeys("12/28");
            driver.findElement(By.id("cardCvv")).sendKeys("123");
        } else if (!driver.findElements(By.id("mobilePhone")).isEmpty() && driver.findElement(By.id("mobilePhone")).isDisplayed()) {
            driver.findElement(By.id("mobilePhone")).sendKeys(telefono);
            driver.findElement(By.id("mobileReference")).sendKeys("REF987654");
        }
        Thread.sleep(1000);

        // =====================
        // REALIZAR PEDIDO (CHECKOUT)
        // =====================

        try {
            driver.findElement(By.xpath("//button[contains(., 'Proceder con mi pedido')]")).click();
            System.out.println("Proceder con mi pedido clickeado.");
        } catch (Exception e) {
            System.out.println("Error al hacer clic en proceder con mi pedido: " + e.getMessage());
        }

        // =====================
        // VERIFICAR ÉXITO
        // =====================

        try {
            // Esperar dinámicamente hasta 20 segundos a que la confirmación de pedido sea visible
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            org.openqa.selenium.WebElement successHeader = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[text()='¡Pedido Confirmado!']"))
            );
            Assertions.assertTrue(successHeader.isDisplayed());
            System.out.println("Pedido confirmado con éxito en Selenium.");

            // Aceptar confirmación y volver al menú
            driver.findElement(By.xpath("//button[contains(text(), 'Aceptar')]")).click();
            Thread.sleep(2000);
            Assertions.assertTrue(driver.getCurrentUrl().contains("/menu"));
        } catch (Throwable t) {
            System.err.println("--- ERROR DE VERIFICACIÓN ---");
            System.err.println("URL Actual: " + driver.getCurrentUrl());
            
            // Buscar si hay alertas de error visibles en la página
            java.util.List<org.openqa.selenium.WebElement> errors = driver.findElements(By.className("alert-danger"));
            if (!errors.isEmpty()) {
                for (org.openqa.selenium.WebElement err : errors) {
                    System.err.println("Alerta de error visible: " + err.getText());
                }
            } else {
                System.err.println("No se encontró alerta de error por className 'alert-danger'.");
            }
            
            // Buscar cualquier elemento alert
            java.util.List<org.openqa.selenium.WebElement> alerts = driver.findElements(By.className("alert"));
            for (org.openqa.selenium.WebElement alert : alerts) {
                System.err.println("Alerta visible: " + alert.getText());
            }
            
            // También imprimir el HTML del body para depurar
            try {
                String bodyText = driver.findElement(By.tagName("body")).getText();
                System.err.println("Texto visible en pantalla: " + bodyText);
            } catch (Exception e) {
                System.err.println("No se pudo obtener el texto del body: " + e.getMessage());
            }
            
            throw t; // Relanzar para que falle el test
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
