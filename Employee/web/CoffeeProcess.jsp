<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Customer Order</title>
</head>
<body>
    <h2>Javabeans in JSP</h2>
    <h3>Customer Order</h3>

    <jsp:useBean id="coffee" class="person.bean.CoffeeBean" scope="request" />
    <jsp:setProperty name="coffee" property="*" />

    <table>
        <tr>
            <td>Type of Coffee</td>
            <td><jsp:getProperty name="coffee" property="typeCoffee" /></td>
        </tr>
        <tr>
            <td>Number of sugar</td>
            <td><jsp:getProperty name="coffee" property="numSugar" /> spoon</td>
        </tr>
        <tr>
            <td>Price</td>
            <td>RM <%= String.format("%.2f", coffee.getPrice()) %></td>
        </tr>
    </table>
</body>
</html>