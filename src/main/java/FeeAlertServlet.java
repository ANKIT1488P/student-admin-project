import java.io.IOException;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/FeeAlertServlet")
public class FeeAlertServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        
        // Set response type so the browser treats it as text
        res.setContentType("text/plain");

        try (Connection con = DBConnection.getConnection()) {

            if (req.getParameter("studentId") == null) {
                res.getWriter().println("Error: Student ID is missing");
                return;
            }

            int id = Integer.parseInt(req.getParameter("studentId"));

            PreparedStatement ps = con.prepareStatement(
                "SELECT u.email, u.name, s.remaining_fee FROM students s JOIN users u ON s.user_id=u.id WHERE s.id=?");

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                res.getWriter().println("Student not found");
                return;
            }

            String email = rs.getString("email");
            String name = rs.getString("name");
            int fee = rs.getInt("remaining_fee");

            String subject = "Fee Pending Alert";
            String message = "Hello " + name + 
                             ",\nYour pending fee is ₹" + fee + 
                             ". Please pay soon.\n\nStudent Admin System";

            // If this fails, it goes to 'catch' below
            EmailUtil.sendEmail(email, subject, message);

            res.getWriter().println("Email sent successfully");

        } catch (Exception e) {
            e.printStackTrace(); 
            // This message will now appear in your browser alert!
            res.getWriter().println("Server Error: " + e.getMessage());
        }
    }
}