<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="training.Patient" %>
<%
  // VIEW only — data already prepared by PatientServlet
  List patients = (List) request.getAttribute("patients");
  String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Patients — Training CRUD</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
  <div class="wrap">
    <h1>Patients</h1>
    <p class="muted">
      VIEW = this JSP &nbsp;|&nbsp;
      CONTROLLER = <code>PatientServlet</code> &nbsp;|&nbsp;
      MODEL/JDBC = <code>PatientDAO</code>
    </p>

    <p>
      <a class="btn" href="<%= ctx %>/patients?action=new">+ New patient</a>
    </p>

    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Gender</th>
          <th>Birth date</th>
          <th>Phone</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
      <%
        if (patients == null || patients.isEmpty()) {
      %>
        <tr><td colspan="6">No patients found.</td></tr>
      <%
        } else {
          for (int i = 0; i < patients.size(); i++) {
            Patient p = (Patient) patients.get(i);
      %>
        <tr>
          <td><%= p.getId() %></td>
          <td><b><%= p.getLastName() %> <%= p.getFirstName() %></b></td>
          <td><%= p.getGender() %></td>
          <td><%= p.getBirthDate() == null ? "" : p.getBirthDate() %></td>
          <td><%= p.getPhone() == null ? "" : p.getPhone() %></td>
          <td class="actions">
            <a href="<%= ctx %>/patients?action=edit&amp;id=<%= p.getId() %>">Edit</a>
            <form method="post" action="<%= ctx %>/patients" style="display:inline"
                  onsubmit="return confirm('Delete this patient?');">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="<%= p.getId() %>">
              <button type="submit" class="linkish">Delete</button>
            </form>
          </td>
        </tr>
      <%
          }
        }
      %>
      </tbody>
    </table>
  </div>
</body>
</html>
