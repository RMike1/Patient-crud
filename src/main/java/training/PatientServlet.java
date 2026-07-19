package training;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class PatientServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final PatientDAO dao = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = param(request, "action", "list");
        try {
            if ("new".equals(action)) {
                request.setAttribute("patient", new Patient());
                request.setAttribute("formAction", "create");
                forward(request, response, "/WEB-INF/views/patient-form.jsp");
            } else if ("edit".equals(action)) {
                int id = Integer.parseInt(param(request, "id", "0"));
                Patient patient = dao.findById(id);
                if (patient == null) {
                    response.sendRedirect(request.getContextPath() + "/patients?action=list");
                    return;
                }
                request.setAttribute("patient", patient);
                request.setAttribute("formAction", "update");
                forward(request, response, "/WEB-INF/views/patient-form.jsp");
            } else {
                // default: list
                List<Patient> patients = dao.findAll();
                // Pass data to the VIEW (same idea as request.setAttribute in HelloServlet)
                request.setAttribute("patients", patients);
                forward(request, response, "/WEB-INF/views/patient-list.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error while loading patients", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = param(request, "action", "");
        try {
            if ("create".equals(action)) {
                dao.insert(readPatient(request));
            } else if ("update".equals(action)) {
                Patient patient = readPatient(request);
                patient.setId(Integer.parseInt(param(request, "id", "0")));
                dao.update(patient);
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(param(request, "id", "0"));
                dao.delete(id);
            }
            // After write operations, redirect to list (Post/Redirect/Get)
            response.sendRedirect(request.getContextPath() + "/patients?action=list");
        } catch (SQLException e) {
            throw new ServletException("Database error while saving patient", e);
        }
    }

    /** Read form fields from the browser (like findName / findFirstname in OpenClinic). */
    private Patient readPatient(HttpServletRequest request) {
        Patient p = new Patient();
        p.setFirstName(param(request, "firstName", "").trim());
        p.setLastName(param(request, "lastName", "").trim());
        p.setGender(param(request, "gender", "M").trim());
        p.setPhone(param(request, "phone", "").trim());
        p.setBirthDate(parseDate(param(request, "birthDate", "")));
        return p;
    }

    private Date parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            java.util.Date d = new SimpleDateFormat("yyyy-MM-dd").parse(value.trim());
            return new Date(d.getTime());
        } catch (ParseException e) {
            return null;
        }
    }

    private void forward(HttpServletRequest request, HttpServletResponse response, String path)
            throws ServletException, IOException {
        request.getRequestDispatcher(path).forward(request, response);
    }

    private String param(HttpServletRequest request, String name, String defaultValue) {
        String value = request.getParameter(name);
        return value == null ? defaultValue : value;
    }
}
