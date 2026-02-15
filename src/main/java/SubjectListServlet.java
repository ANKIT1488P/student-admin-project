import java.io.IOException;
import java.sql.*;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/SubjectListServlet")
public class SubjectListServlet extends HttpServlet {

  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    res.setContentType("application/json");
    int courseId = Integer.parseInt(req.getParameter("courseId"));

    try (Connection con = DBConnection.getConnection()) {

      PreparedStatement ps = con.prepareStatement(
        "SELECT id, subject_name FROM subjects WHERE course_id=?");
      ps.setInt(1, courseId);

      ResultSet rs = ps.executeQuery();

      StringBuilder json = new StringBuilder("[");
      while (rs.next()) {
        json.append("{")
            .append("\"id\":").append(rs.getInt("id")).append(",")
            .append("\"name\":\"").append(rs.getString("subject_name")).append("\"")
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