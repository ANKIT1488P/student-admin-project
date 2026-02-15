import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

@WebFilter("/*")
public class AuthFilter implements Filter {

  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest request = (HttpServletRequest) req;
    HttpServletResponse response = (HttpServletResponse) res;

    String uri = request.getRequestURI();
    HttpSession session = request.getSession(false);
    boolean loggedIn = session != null && session.getAttribute("role") != null;

    // ===== PUBLIC PAGES =====
    if (uri.contains("index.html") ||
        uri.contains("signup.html") ||
        uri.contains("student-login.html") ||
        uri.contains("admin-login.html") ||
        uri.contains("forgot-password.html") ||
        uri.contains("LoginServlet") ||
        uri.contains("SignupServlet") ||
        uri.contains("css") ||
        uri.contains("js") ||
        uri.contains("images")) {

      chain.doFilter(req, res);
      return;
    }

    // ===== NOT LOGGED IN =====
    if (!loggedIn) {
      response.sendRedirect("index.html");
      return;
    }

    String role = (String) session.getAttribute("role");

    // ===== STUDENT PAGES =====
    if (uri.contains("student-form") && !"student".equals(role)) {
      response.sendRedirect("index.html");
      return;
    }

    // ===== ADMIN ONLY PAGES =====
    if ((uri.contains("admin-dashboard") ||
         uri.contains("admin-manage") ||
         uri.contains("AdminServlet") ||
         uri.contains("DeleteStudentServlet") ||
         uri.contains("CourseSubjectServlet") ||
         uri.contains("DeleteCourseServlet") ||
         uri.contains("StudentDetailServlet") ||
         uri.contains("UpdateFeeServlet") ||
         uri.contains("FeeAlertServlet"))
         && !"admin".equals(role)) {

      response.getWriter().println("Unauthorized role access");
      return;
    }

    chain.doFilter(req, res);
  }
}
