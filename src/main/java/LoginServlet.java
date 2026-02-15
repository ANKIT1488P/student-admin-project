import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    try (Connection con = DBConnection.getConnection()) {

      String email = req.getParameter("email");
      String password = req.getParameter("password");
      String loginRole = req.getParameter("loginRole");

      PreparedStatement ps = con.prepareStatement(
        "SELECT id, role, password FROM users WHERE email=?");
      ps.setString(1, email);

      ResultSet rs = ps.executeQuery();

      if (!rs.next()) {
        res.getWriter().println("Invalid email or password");
        return;
      }

      int userId = rs.getInt("id");
      String dbRole = rs.getString("role");
      String dbPassword = rs.getString("password");

      // 🔥 ROLE CHECK
      if (!dbRole.equals(loginRole)) {
        res.getWriter().println("Unauthorized role access");
        return;
      }

      // 🔥 PASSWORD CHECK
      if (!BCrypt.checkpw(password, dbPassword)) {
        res.getWriter().println("Invalid email or password");
        return;
      }

      // 🔥 SESSION
      HttpSession session = req.getSession(true);
      session.setAttribute("userId", userId);
      session.setAttribute("role", dbRole);

      // 🔥 REDIRECT
      if ("admin".equals(dbRole)) {
        res.sendRedirect("admin-dashboard.html");
      } else {
        res.sendRedirect("student-form.html");
      }

    } catch (Exception e) {
      e.printStackTrace();
      res.getWriter().println("Server Error");
    }
  }
}
