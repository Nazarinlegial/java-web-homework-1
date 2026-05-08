package nk;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String timezone = req.getParameter("timezone");

        if (timezone == null || timezone.isEmpty()) {
            timezone = "UTC";
        }

        String normalized = normalizeTimezone(timezone);
        TimeZone tz = TimeZone.getTimeZone(normalized);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(tz);
        String time = sdf.format(new Date()) + " " + timezone;

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();
        out.println("<html><body>");
        out.println("<h1>" + time + "</h1>");
        out.println("</body></html>");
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
