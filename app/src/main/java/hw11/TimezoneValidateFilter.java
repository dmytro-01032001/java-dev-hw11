package hw11;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.TimeZone;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.Filter;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.FilterChain;


@WebFilter(urlPatterns = "/time")
public class TimezoneValidateFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String utcString = req.getParameter("timezone");
        if (utcString != null) {
            String offsetId = utcString.replace("UTC", "").trim();
            if (offsetId.isEmpty()) {
                offsetId = "Z"; // "UTC" by itself refers to Zulu time (zero offset)
            }
            
            try {
                ZoneOffset.of(offsetId);
            } catch ( Exception e) {
                HttpServletResponse httpResponse = (HttpServletResponse) res;
                httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write("{\"error\": \"Invalid timezone\"}");

                return;
            }
        }
        chain.doFilter(req, res);
    }
}
