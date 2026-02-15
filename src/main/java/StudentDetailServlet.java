import java.io.IOException;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/StudentDetailServlet")
public class StudentDetailServlet extends HttpServlet {

  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    res.setContentType("application/json");
    res.setCharacterEncoding("UTF-8");

    try (Connection con = DBConnection.getConnection()) {

      PreparedStatement ps = con.prepareStatement(
        "SELECT " +
        "CONCAT(s.first_name,' ',s.last_name) AS name, " +
        "u.email, s.phone, s.address, " +
        "c.course_name, sub.subject_name, " +
        "s.total_fee, s.paid_fee, s.remaining_fee, s.photo " +
        "FROM students s " +
        "JOIN users u ON s.user_id = u.id " +
        "LEFT JOIN courses c ON s.course_id = c.id " +
        "LEFT JOIN subjects sub ON s.subject_id = sub.id " +
        "WHERE s.id = ?"
      );

      ps.setInt(1, Integer.parseInt(req.getParameter("id")));
      ResultSet rs = ps.executeQuery();

      if (rs.next()) {

        // NULL SAFE
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String address = rs.getString("address");
        String course = rs.getString("course_name");
        String subject = rs.getString("subject_name");
        String photo = rs.getString("photo");

        if (address == null) address = "";
        if (photo == null || photo.trim().isEmpty()) photo = "default.png";

        // 🔥 VERY IMPORTANT → escape JSON characters
        address = address.replace("\\", "\\\\")
                         .replace("\"", "\\\"")
                         .replace("\n", "\\n")
                         .replace("\r", "");

        String json = "{"
          + "\"name\":\"" + name + "\","
          + "\"email\":\"" + email + "\","
          + "\"phone\":\"" + phone + "\","
          + "\"address\":\"" + address + "\","
          + "\"course\":\"" + course + "\","
          + "\"subject\":\"" + subject + "\","
          + "\"totalFee\":" + rs.getInt("total_fee") + ","
          + "\"paidFee\":" + rs.getInt("paid_fee") + ","
          + "\"remainingFee\":" + rs.getInt("remaining_fee") + ","
          + "\"photo\":\"" + photo + "\""
          + "}";

        res.getWriter().print(json);
      }

    } catch (Exception e) {
      e.printStackTrace();
      res.setStatus(500);
    }
  }
}
