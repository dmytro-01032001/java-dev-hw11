package hw11;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.IWebApplication;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;


@WebServlet(value = "/time")
public class TimeServlet extends HttpServlet {
    private TemplateEngine templateEngine;

    @Override
    public void init() {
        ServletContext servletContext = getServletContext();
        IWebApplication webApplication = JakartaServletWebApplication.buildApplication(servletContext);
        WebApplicationTemplateResolver templateResolver = new WebApplicationTemplateResolver(webApplication);
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setPrefix("/WEB-INF/templates/");
        templateResolver.setSuffix(".html");
        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
    }

    private void returnWithTemplate(HttpServletRequest req, HttpServletResponse resp, String templateName, String formattedDate) throws IOException {
        IWebExchange webExchange = JakartaServletWebApplication
                                    .buildApplication(getServletContext())
                                    .buildExchange(req, resp);
        WebContext context = new WebContext(webExchange);
        context.setVariable("timeString", formattedDate);
        templateEngine.process(templateName, context, resp.getWriter());
    }

    private String readCookie(HttpServletRequest req, String name) {
        String value = null;
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    value = cookie.getValue();
                    break;
                }
            }
        }
        return value;
    }

    private void addCookie(HttpServletRequest req, HttpServletResponse resp, String cookieName, String cookieValue) {
        deleteCookie(req, resp, cookieName);
        Cookie newCookie = new Cookie(cookieName, cookieValue);
        resp.addCookie(newCookie);
    }

    private void deleteCookie(HttpServletRequest req, HttpServletResponse resp, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    cookie.setMaxAge(0);
                    resp.addCookie(cookie);
                    return;
                }
            }
        }
    }

    private TimeZone getTimeZone(HttpServletRequest req, HttpServletResponse resp) {
        String cookieName = "lastTimezone";
        String timezoneString = req.getParameter("timezone");
        if (timezoneString == null) {
            timezoneString = readCookie(req, cookieName);
        } else {
            addCookie(req, resp, cookieName, timezoneString);
        }
        if (timezoneString == null) {
            return TimeZone.getTimeZone("UTC");
        }
        return TimeZone.getTimeZone(ZoneId.of(timezoneString));
    }

    private String getTimeString(HttpServletRequest req, HttpServletResponse resp) {
        Date now = new Date();
        TimeZone timezone = getTimeZone(req, resp);
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
        formatter.setTimeZone(timezone);
        return formatter.format(now);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html; charset=utf-8");
        String formattedTime = getTimeString(req, resp);
        returnWithTemplate(req, resp, "showTime", formattedTime);
    }
}

