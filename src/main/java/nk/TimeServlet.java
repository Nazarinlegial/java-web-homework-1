package nk;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    private TemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String timezone = req.getParameter("timezone");
        if (timezone != null) {
            timezone = timezone.replace(" ", "+");
        }
        boolean saveCookie = false;

        if (timezone != null && !timezone.isEmpty()) {
            saveCookie = true;
        } else {
            timezone = getCookieValue(req, "lastTimezone");
        }

        if (timezone == null || timezone.isEmpty()) {
            timezone = "UTC";
        }

        String normalized = normalizeTimezone(timezone);
        TimeZone tz = TimeZone.getTimeZone(normalized);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(tz);
        String time = sdf.format(new Date()) + " " + timezone;

        if (saveCookie) {
            Cookie cookie = new Cookie("lastTimezone", timezone);
            cookie.setMaxAge(60 * 60 * 24 * 365);
            resp.addCookie(cookie);
        }

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        Context ctx = new Context(req.getLocale());
        ctx.setVariable("time", time);
        templateEngine.process("time", ctx, resp.getWriter());
    }

    private String getCookieValue(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (name.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    private String normalizeTimezone(String timezone) {
        if (timezone.startsWith("UTC")) {
            String suffix = timezone.substring(3);
            if (suffix.isEmpty()) {
                return "UTC";
            }
            return "GMT" + suffix;
        }
        return timezone;
    }
}
