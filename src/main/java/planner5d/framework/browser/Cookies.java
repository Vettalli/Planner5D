package planner5d.framework.browser;

import com.microsoft.playwright.options.Cookie;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Cookies {
    private Cookies() {
    }

    public static Map<String, String> toMap(List<Cookie> cookies) {
        return cookies.stream().collect(Collectors.toMap(c -> c.name, c -> c.value, (first, second) -> second));
    }
}
