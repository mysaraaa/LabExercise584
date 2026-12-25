<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Your Cart | CampusBazaar</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/listings.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/checkout.css">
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
                <a href="${pageContext.request.contextPath}/listings">Listings</a>
                <a href="${pageContext.request.contextPath}/trading-posts.html">Posts</a>
                <a href="${pageContext.request.contextPath}/create-item.html">Sell</a>
                <a href="${pageContext.request.contextPath}/profile.html">Profile</a>
                <a href="${pageContext.request.contextPath}/admin.html" style="display:none">Admin</a>
                <a href="${pageContext.request.contextPath}/login.jsp">Log in</a>
                <a href="${pageContext.request.contextPath}/cart" class="ib" aria-label="Cart" style="background:#d6e0cf">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M3 4h2l2.4 11.2a1 1 0 0 0 1 .8h8.8a1 1 0 0 0 1-.8L20 8H6"></path>
                        <circle cx="9" cy="20" r="1.3"></circle>
                        <circle cx="18" cy="20" r="1.3"></circle>
                    </svg>
                    <span data-cb-cart-badge="" class="cart-badge" style="display:none">0</span>
                </a>
            </div>
        </div>

        <div class="stp">
            <b>Cart</b><span>›</span><span>Checkout</span><span>›</span><span>Order placed</span>
        </div>

        <div class="page-head">
            <h1 class="page-title">Your cart</h1>
            <span class="page-sub"><c:out value="${itemCount}"/> <c:choose><c:when test="${itemCount == 1}">item</c:when><c:otherwise>items</c:otherwise></c:choose></span>
        </div>

        <c:if test="${not empty sessionScope.cartMessage}">
            <div class="notice-success" role="status"><c:out value="${sessionScope.cartMessage}"/></div>
            <c:remove var="cartMessage" scope="session"/>
        </c:if>
        <c:if test="${not empty sessionScope.cartError}">
            <div class="notice-error" role="alert"><c:out value="${sessionScope.cartError}"/></div>
            <c:remove var="cartError" scope="session"/>
        </c:if>
        <c:if test="${not empty cartError}">
            <div class="notice-error" role="alert"><c:out value="${cartError}"/></div>
        </c:if>
        <c:forEach var="w" items="${warnings}">
            <div class="notice-error" role="alert"><c:out value="${w}"/></div>
        </c:forEach>

        <c:choose>
            <c:when test="${empty cartItems}">
                <div class="card center">
                    <h2>Your cart is empty</h2>
                    <p class="page-sub">Browse pre-loved textbooks and campus equipment to add items to your cart.</p>
                    <a href="${pageContext.request.contextPath}/listings" class="btn">Browse listings</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="split">
                    <div class="col-main">
                        <div class="card" style="padding:8px 28px;gap:0">
                            <c:forEach var="item" items="${cartItems}">
                                <div class="cart-row">
                                    <div class="thumb">
                                        <c:choose>
                                            <c:when test="${item.hasPhoto}">
                                                <div class="mini-bk" style="background:<c:out value='${item.coverBg}'/>;color:<c:out value='${item.coverFg}'/>">
                                                    <c:out value="${item.itemName}"/>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="mini-bk np">NO PHOTO</div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="item-info">
                                        <b class="item-title"><c:out value="${item.itemName}"/></b>
                                        <span class="sm"><c:out value="${item.sellerName}"/> · <c:out value="${item.quantityAvailable}"/> in stock</span>
                                        <span class="sm"><fmt:formatNumber value="${item.unitPrice}" minFractionDigits="2" maxFractionDigits="2"/> MYR each</span>
                                        <form method="post" action="${pageContext.request.contextPath}/update-cart" class="qty-form">
                                            <input type="hidden" name="itemID" value="${item.itemID}">
                                            <button type="submit" name="action" value="dec" aria-label="Decrease quantity">−</button>
                                            <span><c:out value="${item.quantity}"/></span>
                                            <button type="submit" name="action" value="inc" aria-label="Increase quantity" <c:if test="${item.quantity >= item.quantityAvailable}">disabled</c:if>>+</button>
                                        </form>
                                    </div>
                                    <div class="item-right">
                                        <div class="price-lg"><fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2"/> <small>MYR</small></div>
                                        <form method="post" action="${pageContext.request.contextPath}/remove-from-cart" class="inline-form">
                                            <input type="hidden" name="itemID" value="${item.itemID}">
                                            <button type="submit" class="btn r" style="height:40px">Remove</button>
                                        </form>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                    <div class="col-side">
                        <div class="card">
                            <h2>Summary</h2>
                            <div class="ln2">
                                <span>Subtotal</span>
                                <b><fmt:formatNumber value="${subtotal}" minFractionDigits="2" maxFractionDigits="2"/> MYR</b>
                            </div>
                            <div class="ln2">
                                <span>Delivery (if shipping)</span>
                                <b>
                                    <c:choose>
                                        <c:when test="${shippingFee == 0}">Free</c:when>
                                        <c:otherwise><fmt:formatNumber value="${shippingFee}" minFractionDigits="2" maxFractionDigits="2"/> MYR</c:otherwise>
                                    </c:choose>
                                </b>
                            </div>
                            <hr class="divider">
                            <div class="ln2" style="align-items:baseline">
                                <span style="font-size:15px;color:#141413">Estimated total</span>
                                <div class="price-xl"><fmt:formatNumber value="${subtotal}" minFractionDigits="2" maxFractionDigits="2"/> <small>MYR</small></div>
                            </div>
                            <p class="page-sub">
                                <c:choose>
                                    <c:when test="${freeShippingRemaining == 0}">
                                        Free domestic shipping unlocked! Meet on campus is always free.
                                    </c:when>
                                    <c:otherwise>
                                        Meet on campus is free. Add <fmt:formatNumber value="${freeShippingRemaining}" minFractionDigits="2" maxFractionDigits="2"/> MYR more for free domestic shipping.
                                    </c:otherwise>
                                </c:choose>
                            </p>
                            <a href="${pageContext.request.contextPath}/checkout" class="btn full-btn">Check out</a>
                            <a href="${pageContext.request.contextPath}/listings" class="text-link">Continue shopping</a>
                        </div>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/navigation.js" defer></script>
</body>
</html>
