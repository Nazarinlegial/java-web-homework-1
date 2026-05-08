package nk;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.TimeZone;

@WebFilter("/time")
public class TimezoneValidateFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String timezone = req.getParameter("timezone");

        if (timezone != null && !timezone.isEmpty() && !isValidTimezone(timezone)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("text/html");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write("<html><body><h1>Invalid timezone</h1></body></html>");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isValidTimezone(String timezone) {
        if (timezone.equals("UTC")) return true;

        if (timezone.startsWith("UTC")) {
            String offset = timezone.substring(3);
            return offset.matches("^[+-]\\d{1,2}$");
        }

        TimeZone tz = TimeZone.getTimeZone(timezone);
        return tz.getID().equals(timezone);
    }

    @Override
    public void destroy() {
    }
}
