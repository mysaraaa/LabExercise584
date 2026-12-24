<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><title>Login</title></head>
<body>
    <center>
        <h1>Login using MVC-DAO</h1>
        <form action="LoginServlet" method="post">
            <table>
                <tr>
                    <td>Username</td>
                    <td><input type="text" name="username" required /></td>
                </tr>
                <tr>
                    <td>Password</td>
                    <td><input type="password" name="password" required /></td>
                </tr>
                <tr>
                    <td></td>
                    <td>
                        <input type="submit" value="Login" />
                        <input type="reset" value="Reset" />
                    </td>
                </tr>
            </table>
        </form>
        <p style="color:red;">
            <%= (request.getAttribute("errMessage") == null) ? "" : request.getAttribute("errMessage") %>
        </p>
    </center>
</body>
</html>
