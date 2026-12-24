<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="sql" uri="http://java.sun.com/jsp/jstl/sql"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<sql:setDataSource var="myDatasource"
    driver="org.apache.derby.jdbc.ClientDriver"
    url="jdbc:derby://localhost:1527/StudentDB"
    user="app" password="app"/>

<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        <c:set var="id" value="${param.id}"/>
        <c:set var="name" value="${param.name}"/>
        <c:set var="branch" value="${param.branch}"/>

        <c:if test="${not empty id and not empty name and not empty branch}">
            <sql:update var="result" dataSource="${myDatasource}">
                INSERT INTO STUDENT VALUES (?,?,?)
                <sql:param value="${id}"/>
                <sql:param value="${name}"/>
                <sql:param value="${branch}"/>
            </sql:update>
        </c:if>
        <form action="Insert.jsp" method="post">
            <table>
                <tr>
                    <td>Student ID:</td>
                    <td><input type="text" name="id"></td>
                </tr>

                <tr>
                    <td>Student Name:</td>
                    <td><input type="text" name="name"></td>
                </tr>

                <tr>
                    <td>Branch:</td>
                    <td><input type="text" name="branch"></td>
                </tr>

                <tr>
                    <td></td>
                    <td><input type="submit" value="Submit"></td>
                </tr>
            </table>
        </form>

        <br>
        <sql:query var="students" dataSource="${myDatasource}">
            SELECT * FROM APP.STUDENT
        </sql:query>

        <table border="1">
            <tr>
                <c:forEach var="col" items="${students.columnNames}">
                    <th><c:out value="${col}"/></th>
                </c:forEach>
            </tr>
            <c:forEach var="row" items="${students.rowsByIndex}">
                <tr>
                    <c:forEach var="cell" items="${row}">
                        <td><c:out value="${cell}"/></td>
                    </c:forEach>
                </tr>
            </c:forEach>
        </table>
            
        <br>
        <a href="index.jsp">Back to Main Page</a>

    </body>
</html>