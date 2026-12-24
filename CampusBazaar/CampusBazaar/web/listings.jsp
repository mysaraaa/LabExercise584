<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%
    if (request.getAttribute("listings") == null && request.getAttribute("dbError") == null) {
        request.getRequestDispatcher("/listings").forward(request, response);
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Listings | CampusBazaar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/listings.css">
</head>
<body>
<div class="pg">
    <div class="wrap">
        <div class="bar">
            <a href="${pageContext.request.contextPath}/index.html" class="logo">
                <img src="${pageContext.request.contextPath}/assets/images/logo.png" alt="CampusBazaar" height="56" style="display:block;height:56px;width:auto;max-width:100%">
            </a>
            <div class="nav">
                <a href="${pageContext.request.contextPath}/index.html">Dashboard</a>
                <a href="${pageContext.request.contextPath}/listings.html" class="on">Listings</a>
                <a href="${pageContext.request.contextPath}/trading-posts.html">Posts</a>
                <a href="${pageContext.request.contextPath}/create-item.html">Sell</a>
                <a href="${pageContext.request.contextPath}/profile.html">Profile</a>
                <a href="${pageContext.request.contextPath}/login.jsp">Log in</a>
                <a href="${pageContext.request.contextPath}/cart.html" class="ib" aria-label="Cart, 2 items" style="margin-left:8px;position:relative">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M3 4h2l2.4 11.2a1 1 0 0 0 1 .8h8.8a1 1 0 0 0 1-.8L20 8H6"></path>
                        <circle cx="9" cy="20" r="1.3"></circle>
                        <circle cx="18" cy="20" r="1.3"></circle>
                    </svg>
                    <span class="cart-badge">2</span>
                </a>
            </div>
        </div>

        <h1 class="h1">Textbooks and equipment</h1>

        <form id="listingsFilterForm" method="get" action="${pageContext.request.contextPath}/listings.html" class="row">
            <div class="srch">
                <input type="search" name="q" value="<c:out value='${searchQuery}'/>" placeholder="Search textbooks, equipment, or others…" aria-label="Search textbooks, equipment, or others">
                <button type="submit" class="srch-btn" aria-label="Search">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <circle cx="11" cy="11" r="7"></circle>
                        <path d="m20 20-4-4"></path>
                    </svg>
                </button>
            </div>

            <select name="type" class="pill" aria-label="Type" onchange="this.form.submit()">
                <option value="">All types</option>
                <c:forEach var="t" items="${types}">
                    <option value="<c:out value='${t.typeName}'/>" <c:if test="${selectedType eq t.typeName}">selected</c:if>>
                        <c:out value="${t.typeName}"/>
                    </option>
                </c:forEach>
            </select>

            <select name="subject" class="pill" aria-label="Subject" onchange="this.form.submit()">
                <option value="">All subjects</option>
                <c:forEach var="s" items="${subjects}">
                    <option value="<c:out value='${s.subjectName}'/>" <c:if test="${selectedSubject eq s.subjectName}">selected</c:if>>
                        <c:out value="${s.subjectName}"/>
                    </option>
                </c:forEach>
            </select>
        </form>

        <div class="res">
            <div class="tb">
                <div class="r">
                    <span class="sm" style="display:inline-flex;align-items:center;gap:6px">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="#f5b301" stroke="#b8860b" stroke-width="1.5" stroke-linejoin="round" aria-hidden="true">
                            <path d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z"></path>
                        </svg>
                        Popular (most sold)
                    </span>
                </div>
                <div class="r">
                    <span>Sort by</span>
                    <select name="sort" form="listingsFilterForm" class="ul" aria-label="Sort by" onchange="document.getElementById('listingsFilterForm').submit()">
                        <option value="best_selling" <c:if test="${selectedSort eq 'best_selling'}">selected</c:if>>Best selling</option>
                        <option value="price_asc" <c:if test="${selectedSort eq 'price_asc'}">selected</c:if>>Price: Low to High</option>
                        <option value="price_desc" <c:if test="${selectedSort eq 'price_desc'}">selected</c:if>>Price: High to Low</option>
                    </select>
                    <span>Display</span>
                    <select name="display" form="listingsFilterForm" class="ul" aria-label="Display" onchange="document.getElementById('listingsFilterForm').submit()">
                        <option value="4" <c:if test="${selectedDisplay == 4}">selected</c:if>>4</option>
                        <option value="8" <c:if test="${selectedDisplay == 8}">selected</c:if>>8</option>
                        <option value="12" <c:if test="${selectedDisplay == 12}">selected</c:if>>12</option>
                        <option value="24" <c:if test="${selectedDisplay == 24}">selected</c:if>>24</option>
                    </select>
                </div>
            </div>

            <c:if test="${not empty dbError}">
                <div class="notice-error"><c:out value="${dbError}"/></div>
            </c:if>

            <c:choose>
                <c:when test="${empty listings}">
                    <div class="empty-state">
                        <h2>No matching items found</h2>
                        <p>Try a different keyword, type, or subject filter to browse CampusBazaar listings.</p>
                        <a href="${pageContext.request.contextPath}/listings.html" class="btn o">Reset filters</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="gr4">
                        <c:forEach var="item" items="${listings}">
                            <div class="it">
                                <div class="tile">
                                    <c:choose>
                                        <c:when test="${item.hasPhoto}">
                                            <div class="img">
                                                <div class="bk" style="background:<c:out value='${item.coverBg}'/>;color:<c:out value='${item.coverFg}'/>;width:110px;height:160px">
                                                    <c:out value="${item.itemName}"/>
                                                </div>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="img np">
                                                <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                                    <path d="M4 8h3l2-3h6l2 3h3v11H4z"></path>
                                                    <circle cx="12" cy="13" r="3.5"></circle>
                                                </svg>
                                                NO PHOTO
                                            </div>
                                        </c:otherwise>
                                    </c:choose>

                                    <c:choose>
                                        <c:when test="${item.available}">
                                            <span class="bd">Available</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="bd x">Sold out</span>
                                        </c:otherwise>
                                    </c:choose>

                                    <c:if test="${item.popular}">
                                        <span class="star" title="Popular: most sold item" role="img" aria-label="Popular item">
                                            <svg width="18" height="18" viewBox="0 0 24 24" fill="#f5b301" stroke="#b8860b" stroke-width="1.5" stroke-linejoin="round" aria-hidden="true">
                                                <path d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z"></path>
                                            </svg>
                                        </span>
                                    </c:if>
                                </div>

                                <b class="tt"><c:out value="${item.itemName}"/></b>
                                <span class="sm"><c:out value="${item.sellerName}"/></span>
                                <div class="pr"><fmt:formatNumber value="${item.price}" minFractionDigits="2" maxFractionDigits="2"/> <small>MYR</small></div>
                                <span class="mem"><c:out value="${item.quantityAvailable}"/> units available</span>

                                <div class="row" style="margin-top:10px;flex-wrap:nowrap">
                                    <c:choose>
                                        <c:when test="${item.available}">
                                            <a href="${pageContext.request.contextPath}/purchase.html?itemId=${item.itemID}" class="btn" style="flex:1;height:44px">Buy</a>
                                        </c:when>
                                        <c:otherwise>
                                            <button class="btn" disabled style="flex:1;height:44px;opacity:.4;cursor:not-allowed">Buy</button>
                                        </c:otherwise>
                                    </c:choose>
                                    <button type="button" class="btn r">Report</button>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/navigation.js" defer></script>
</body>
</html>
