import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/DeleteStudentServlet")
public class DeleteStudentServlet extends HttpServlet {

  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    int id = Integer.parseInt(req.getParameter("id"));

    try (Connection con = DBConnection.getConnection()) {

      PreparedStatement ps = con.prepareStatement(
        "DELETE FROM students WHERE id=?");
      ps.setInt(1, id);
      ps.executeUpdate();

      res.sendRedirect("admin-dashboard.html");

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}