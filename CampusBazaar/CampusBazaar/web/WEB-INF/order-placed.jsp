<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Order Placed | CampusBazaar</title>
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
                <a href="${pageContext.request.contextPath}/cart" class="ib" aria-label="Cart">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M3 4h2l2.4 11.2a1 1 0 0 0 1 .8h8.8a1 1 0 0 0 1-.8L20 8H6"></path>
                        <circle cx="9" cy="20" r="1.3"></circle>
                        <circle cx="18" cy="20" r="1.3"></circle>
                    </svg>
                    <span data-cb-cart-badge="" class="cart-badge" style="display:none">0</span>
                </a>
            </div>
        </div>

        <div class="stp" style="justify-content:center">
            <span>Cart</span><span>›</span><span>Checkout</span><span>›</span><b>Order placed</b>
        </div>

        <div class="card center">
            <div class="check-circle">
                <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="m5 12 5 5 9-10"></path>
                </svg>
            </div>
            <h1 class="page-title" style="font-size:44px">Order placed</h1>
            <p class="page-sub" style="max-width:440px">
                Reference <b><c:out value="${order.orderGroup}"/></b>.
                <c:choose>
                    <c:when test="${order.deliveryMethod eq 'SHIPPING'}">
                        Your shipping order has been recorded and will be delivered to <b><c:out value="${order.shippingAddress}"/></b>.
                    </c:when>
                    <c:otherwise>
                        Your pickup order has been recorded. Arrange your campus meetup with the seller in chat.
                    </c:otherwise>
                </c:choose>
            </p>

            <div class="order-meta">
                <div class="ln2">
                    <span>Recipient</span>
                    <b><c:out value="${order.recipientName}"/> (<c:out value="${order.contactPhone}"/>)</b>
                </div>
                <div class="ln2">
                    <span>Delivery</span>
                    <span class="bd">
                        <c:choose>
                            <c:when test="${order.deliveryMethod eq 'SHIPPING'}">Ship to address</c:when>
                            <c:otherwise>Meet on campus</c:otherwise>
                        </c:choose>
                    </span>
                </div>
                <div class="ln2">
                    <span>Payment</span>
                    <b>
                        <c:choose>
                            <c:when test="${order.paymentMethod eq 'FPX'}">Online banking (FPX)</c:when>
                            <c:when test="${order.paymentMethod eq 'CARD'}">Credit / Debit card</c:when>
                            <c:otherwise>Pay on meetup</c:otherwise>
                        </c:choose>
                    </b>
                </div>
                <c:if test="${not empty order.buyerNotes}">
                    <div class="ln2">
                        <span>Notes</span>
                        <b><c:out value="${order.buyerNotes}"/></b>
                    </div>
                </c:if>
                <hr class="divider">
                <c:forEach var="item" items="${order.items}">
                    <div class="order-item">
                        <div class="thumb sm">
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
                        <div style="min-width:0;flex:1">
                            <b class="item-title" style="display:block"><c:out value="${item.itemName}"/></b>
                            <span class="sm"><c:out value="${item.sellerName}"/> · Qty <c:out value="${item.quantity}"/></span>
                        </div>
                        <b style="white-space:nowrap"><fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2"/> MYR</b>
                    </div>
                </c:forEach>
                <hr class="divider">
                <div class="ln2">
                    <span>Subtotal</span>
                    <b><fmt:formatNumber value="${order.subtotal}" minFractionDigits="2" maxFractionDigits="2"/> MYR</b>
                </div>
                <div class="ln2">
                    <span>Delivery fee</span>
                    <b><fmt:formatNumber value="${order.deliveryFee}" minFractionDigits="2" maxFractionDigits="2"/> MYR</b>
                </div>
                <div class="ln2" style="align-items:baseline">
                    <span style="color:#141413;font-size:15px">Total</span>
                    <div class="price-lg"><fmt:formatNumber value="${order.grandTotal}" minFractionDigits="2" maxFractionDigits="2"/> <small>MYR</small></div>
                </div>
            </div>

            <div class="row" style="justify-content:center">
                <c:if test="${order.deliveryMethod ne 'SHIPPING'}">
                    <a href="${pageContext.request.contextPath}/chat.html" class="btn">Chat with seller</a>
                </c:if>
                <a href="${pageContext.request.contextPath}/listings" class="btn ${order.deliveryMethod eq 'SHIPPING' ? '' : 'o'}">Continue shopping</a>
                <a href="${pageContext.request.contextPath}/index.html" class="btn o">Back to dashboard</a>
            </div>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/navigation.js" defer></script>
</body>
</html>
