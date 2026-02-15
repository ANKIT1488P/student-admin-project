import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/CourseListServlet")
public class CourseListServlet extends HttpServlet {

  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    res.setContentType("application/json");

    try (Connection con = DBConnection.getConnection()) {

      ResultSet rs = con.createStatement()
        .executeQuery("SELECT id, course_name, fee FROM courses");

      StringBuilder json = new StringBuilder("[");
      while (rs.next()) {
        json.append("{")
            .append("\"id\":").append(rs.getInt("id")).append(",")
            .append("\"name\":\"").append(rs.getString("course_name")).append("\",")
            .append("\"fee\":").append(rs.getInt("fee"))
            .append("},");
      }

      if (json.charAt(json.length() - 1) == ',')
        json.deleteCharAt(json.length() - 1);

      json.append("]");
      res.getWriter().print(json.toString());

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}