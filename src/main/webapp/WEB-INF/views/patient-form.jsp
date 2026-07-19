<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="training.Patient" %>
<%
  Patient patient = (Patient) request.getAttribute("patient");
  String formAction = (String) request.getAttribute("formAction");
  String ctx = request.getContextPath();
  boolean isEdit = "update".equals(formAction);
%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title><%= isEdit ? "Edit" : "New" %> patient</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
  <div class="wrap">
    <h1><%= isEdit ? "Edit patient" : "New patient" %></h1>
    <p><a href="<%= ctx %>/patients?action=list">&larr; Back to list</a></p>

    <form method="post" action="<%= ctx %>/patients" class="card">
      <input type="hidden" name="action" value="<%= formAction %>">
      <% if (isEdit) { %>
        <input type="hidden" name="id" value="<%= patient.getId() %>">
      <% } %>

      <label>Last name
        <input type="text" name="lastName" required
               value="<%= patient.getLastName() == null ? "" : patient.getLastName() %>">
      </label>

      <label>First name
        <input type="text" name="firstName" required
               value="<%= patient.getFirstName() == null ? "" : patient.getFirstName() %>">
      </label>

      <label>Gender
        <select name="gender">
          <option value="M" <%= "M".equals(patient.getGender()) ? "selected" : "" %>>M</option>
          <option value="F" <%= "F".equals(patient.getGender()) ? "selected" : "" %>>F</option>
        </select>
      </label>

      <label>Birth date
        <input type="date" name="birthDate"
               value="<%= patient.getBirthDate() == null ? "" : patient.getBirthDate() %>">
      </label>

      <label>Phone
        <input type="text" name="phone"
               value="<%= patient.getPhone() == null ? "" : patient.getPhone() %>">
      </label>

      <button type="submit" class="btn"><%= isEdit ? "Save changes" : "Create patient" %></button>
    </form>
  </div>
</body>
</html>
