import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AdminServlet")
public class AdminServlet extends HttpServlet {

  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    res.setContentType("application/json");

    try (Connection con = DBConnection.getConnection()) {

      ResultSet rs = con.createStatement().executeQuery(
        "SELECT s.id, u.name, u.email, s.remaining_fee " +
        "FROM users u JOIN students s ON u.id=s.user_id");

      StringBuilder json = new StringBuilder("[");

      while (rs.next()) {
        json.append("{")
            .append("\"id\":").append(rs.getInt("id")).append(",")
            .append("\"name\":\"").append(rs.getString("name")).append("\",")
            .append("\"email\":\"").append(rs.getString("email")).append("\",")
            .append("\"remainingFee\":").append(rs.getInt("remaining_fee"))
            .append("},");
      }
      if (json.charAt(json.length()-1)==',')
        json.deleteCharAt(json.length()-1);

      json.append("]");
      res.getWriter().print(json);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}