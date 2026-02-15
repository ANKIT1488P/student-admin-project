import java.io.IOException;
import java.sql.Connection;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/DeleteCourseServlet")
public class DeleteCourseServlet extends HttpServlet {

  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    int id = Integer.parseInt(req.getParameter("id"));

    try (Connection con = DBConnection.getConnection()) {

      con.createStatement().executeUpdate(
        "DELETE FROM subjects WHERE course_id="+id);

      con.createStatement().executeUpdate(
        "DELETE FROM courses WHERE id="+id);

      res.sendRedirect("admin-manage.html");

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}