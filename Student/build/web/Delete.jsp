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
        <title>Delete Student</title>
    </head>
    <body>

        <c:set var="id" value="${param.id}"/>

        <c:if test="${not empty id and id != 'select'}">
            <sql:update var="res" dataSource="${myDatasource}">
                DELETE FROM STUDENT WHERE ID = ?
                <sql:param value="${id}"/>
            </sql:update>
        </c:if>

        <form action="Delete.jsp" method="post">
            <table>
                <tr>
                    <td>Student ID:</td>
                    <td>
                        <select name="id">
                            <option>select</option>
                            <sql:query var="ids" dataSource="${myDatasource}">
                                SELECT ID FROM STUDENT
                            </sql:query>
                            <c:forEach var="row" items="${ids.rowsByIndex}">
                                <c:forEach var="column" items="${row}">
                                    <option><c:out value="${column}"/></option>
                                </c:forEach>
                            </c:forEach>
                        </select>
                    </td>
                </tr>
                <tr>
                    <td></td>
                    <td><input type="submit" value="Delete"></td>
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