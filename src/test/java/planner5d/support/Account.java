package planner5d.support;

import com.microsoft.playwright.options.Cookie;
import planner5d.framework.browser.Cookies;

import java.util.List;
import java.util.Map;

public record Account(String email, List<Cookie> cookies) {

    public Account {
        cookies = List.copyOf(cookies);
    }

    public Map<String, String> cookieMap() {
        return Cookies.toMap(cookies);
    }
}
