package pages.plants;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.Color;

public record PlantStock(String label, String color, boolean buyEnabled) {
    public static PlantStock read(WebElement badge, WebElement button) {
        String background = Color.fromString(badge.getCssValue("background-color")).asHex();
        return new PlantStock(badge.getText(), background, button.isEnabled());
    }
}
