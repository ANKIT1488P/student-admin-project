import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/SignupServlet")
public class SignupServlet extends HttpServlet {

  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    try (Connection con = DBConnection.getConnection()) {

      String role = req.getParameter("role");
      String name = req.getParameter("name");
      String email = req.getParameter("email");
      String password = req.getParameter("password");

      System.out.println("ROLE RECEIVED = " + role);

      if(role==null || role.isEmpty()){
        res.getWriter().println("Role missing");
        return;
      }

      String hashed = BCrypt.hashpw(password, BCrypt.gensalt());

      PreparedStatement ps = con.prepareStatement(
        "INSERT INTO users(role,name,email,password) VALUES (?,?,?,?)");

      ps.setString(1, role);
      ps.setString(2, name);
      ps.setString(3, email);
      ps.setString(4, hashed);

      ps.executeUpdate();

      // 🔥 redirect to correct login
      if("admin".equals(role)){
    	    res.sendRedirect("admin-login.html?signup=success");
    	} else {
    	    res.sendRedirect("student-login.html?signup=success");
    	}


    } catch (Exception e) {
      e.printStackTrace();
      res.getWriter().println("Signup error");
    }
  }
}
