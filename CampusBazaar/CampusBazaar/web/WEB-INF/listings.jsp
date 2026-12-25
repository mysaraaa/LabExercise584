<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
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
                <img src="${pageContext.request.contextPath}/assets/images/logo.png" alt="CampusBazaar" height="56">
            </a>
            <div class="nav">
                <a href="${pageContext.request.contextPath}/index.html">Dashboard</a>
                <a href="${pageContext.request.contextPath}/listings" class="on">Listings</a>
                <a href="${pageContext.request.contextPath}/trading-posts.html">Posts</a>
                <a href="${pageContext.request.contextPath}/create-item.html">Sell</a>
                <a href="${pageContext.request.contextPath}/profile.html">Profile</a>
                <a href="${pageContext.request.contextPath}/admin.html" style="display:none">Admin</a>
                <a href="${pageContext.request.contextPath}/login.jsp">Log in</a>
                <a href="${pageContext.request.contextPath}/cart.html" class="ib" aria-label="Cart" style="display:none">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M3 4h2l2.4 11.2a1 1 0 0 0 1 .8h8.8a1 1 0 0 0 1-.8L20 8H6"></path>
                        <circle cx="9" cy="20" r="1.3"></circle>
                        <circle cx="18" cy="20" r="1.3"></circle>
                    </svg>
                    <span data-cb-cart-badge="" class="cart-badge" style="display:none">0</span>
                </a>
            </div>
        </div>

        <h1 class="h1">Textbooks and equipment</h1>

        <form id="listingsFilterForm" method="get" action="${pageContext.request.contextPath}/listings" class="row">
            <div class="srch">
                <input type="search" name="q" value="<c:out value='${searchQuery}'/>" placeholder="Search textbooks, equipment, or others…" aria-label="Search textbooks, equipment, or others">
                <button type="submit" class="srch-btn" aria-label="Search">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <circle cx="11" cy="11" r="7"></circle>
                        <path d="m20 20-4-4"></path>
                    </svg>
                </button>
            </div>

            <select name="type" id="typeFilter" class="pill" aria-label="Type">
                <option value="">All types</option>
                <c:forEach var="t" items="${types}">
                    <option value="<c:out value='${t.typeName}'/>" data-type-id="${t.typeID}" <c:if test="${selectedType eq t.typeName}">selected</c:if>>
                        <c:out value="${t.typeName}"/>
                    </option>
                </c:forEach>
            </select>

            <select name="subject" id="subjectFilter" class="pill" aria-label="Subject" onchange="this.form.submit()">
                <option value="">All subjects</option>
                <c:forEach var="s" items="${subjects}">
                    <option value="<c:out value='${s.subjectName}'/>" data-type-id="${s.typeID}" <c:if test="${selectedSubject eq s.subjectName}">selected</c:if>>
                        <c:out value="${s.subjectName}"/>
                    </option>
                </c:forEach>
            </select>
        </form>

        <div class="res">
            <div class="tb">
                <div class="r">
                    <span class="sm popular-label">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="#f5b301" stroke="#b8860b" stroke-width="1.5" stroke-linejoin="round" aria-hidden="true">
                            <path d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z"></path>
                        </svg>
                        Popular (most sold)
                    </span>
                </div>
                <div class="r">
                    <span>Sort by</span>
                    <select name="sort" form="listingsFilterForm" class="ul" aria-label="Sort by" onchange="this.form.submit()">
                        <option value="best_selling" <c:if test="${selectedSort eq 'best_selling'}">selected</c:if>>Best selling</option>
                        <option value="price_asc" <c:if test="${selectedSort eq 'price_asc'}">selected</c:if>>Price: Low to High</option>
                        <option value="price_desc" <c:if test="${selectedSort eq 'price_desc'}">selected</c:if>>Price: High to Low</option>
                    </select>
                    <span>Display</span>
                    <select name="display" form="listingsFilterForm" class="ul" aria-label="Display" onchange="this.form.submit()">
                        <c:forEach var="limit" items="${displayLimits}">
                            <option value="${limit}" <c:if test="${selectedDisplay eq limit}">selected</c:if>>${limit}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <c:choose>
                <c:when test="${not empty dbError}">
                    <div class="notice-error" role="alert"><c:out value="${dbError}"/></div>
                </c:when>
                <c:when test="${empty listings}">
                    <div class="empty-state">
                        <h2>No matching items found</h2>
                        <p>Try a different keyword, type, or subject filter to browse CampusBazaar listings.</p>
                        <a href="${pageContext.request.contextPath}/listings" class="btn o">Reset filters</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <c:if test="${not empty sessionScope.cartMessage}">
                        <div class="notice-success" role="status"><c:out value="${sessionScope.cartMessage}"/></div>
                        <c:remove var="cartMessage" scope="session"/>
                    </c:if>
                    <c:if test="${not empty sessionScope.cartError}">
                        <div class="notice-error" role="alert"><c:out value="${sessionScope.cartError}"/></div>
                        <c:remove var="cartError" scope="session"/>
                    </c:if>
                    <div class="gr4">
                        <c:forEach var="item" items="${listings}">
                            <div class="it">
                                <div class="tile">
                                    <c:choose>
                                        <c:when test="${item.hasPhoto}">
                                            <div class="img">
                                                <div class="bk" style="background:<c:out value='${item.coverBg}'/>;color:<c:out value='${item.coverFg}'/>">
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

                                <div class="row item-actions">
                                    <c:choose>
                                        <c:when test="${not item.available}">
                                            <button type="button" class="btn" disabled>Sold out</button>
                                        </c:when>
                                        <c:when test="${not empty currentUserId and currentUserId eq item.userID}">
                                            <button type="button" class="btn" disabled>Your listing</button>
                                        </c:when>
                                        <c:when test="${not isSignedIn}">
                                            <a href="${pageContext.request.contextPath}/login.jsp?required=1" class="btn" data-cb-skip-guard="">Log in to buy</a>
                                        </c:when>
                                        <c:when test="${canBuy}">
                                            <form method="post" action="${pageContext.request.contextPath}/add-to-cart">
                                                <input type="hidden" name="itemID" value="${item.itemID}">
                                                <input type="hidden" name="quantity" value="1">
                                                <button type="submit" class="btn" data-cb-skip-guard="">Add to cart</button>
                                                <button type="submit" name="buyNow" value="1" class="btn o compact" data-cb-skip-guard="">Buy</button>
                                            </form>
                                        </c:when>
                                    </c:choose>
                                    <button type="button" class="btn r" title="Reporting coming soon" disabled>Report</button>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>
<script>
(function () {
    var typeSelect = document.getElementById('typeFilter');
    var subjectSelect = document.getElementById('subjectFilter');
    if (!typeSelect || !subjectSelect) return;

    function syncSubjects(resetIfHidden) {
        var opt = typeSelect.options[typeSelect.selectedIndex];
        var activeTypeId = opt ? (opt.getAttribute('data-type-id') || '') : '';
        var selectedHidden = false;
        for (var i = 1; i < subjectSelect.options.length; i++) {
            var sOpt = subjectSelect.options[i];
            var match = !activeTypeId || sOpt.getAttribute('data-type-id') === activeTypeId;
            sOpt.hidden = !match;
            sOpt.disabled = !match;
            if (!match && sOpt.selected) {
                selectedHidden = true;
            }
        }
        if (resetIfHidden && selectedHidden) {
            subjectSelect.value = '';
        }
    }

    syncSubjects(false);
    typeSelect.addEventListener('change', function () {
        syncSubjects(true);
        typeSelect.form.submit();
    });
}());
</script>
<script src="${pageContext.request.contextPath}/js/navigation.js" defer></script>
</body>
</html>
