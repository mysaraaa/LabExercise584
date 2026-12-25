<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Checkout | CampusBazaar</title>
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

        <div class="stp">
            <a href="${pageContext.request.contextPath}/cart">Cart</a><span>›</span><b>Checkout</b><span>›</span><span>Order placed</span>
        </div>

        <h1 class="page-title">Checkout</h1>

        <c:if test="${not empty checkoutError}">
            <div class="notice-error" role="alert"><c:out value="${checkoutError}"/></div>
        </c:if>
        <c:forEach var="w" items="${warnings}">
            <div class="notice-error" role="alert"><c:out value="${w}"/></div>
        </c:forEach>

        <form id="checkoutForm" method="post" action="${pageContext.request.contextPath}/place-order"
              data-subtotal="${subtotal}"
              data-shipping-fee="${shippingFee}"
              data-shipping-threshold="${shippingThreshold}">
            <div class="split">
                <div class="col-main">
                    <div class="card">
                        <h2>Delivery details</h2>
                        <div class="two">
                            <label class="f">Full name
                                <input type="text" name="recipientName" value="<c:out value='${recipientName}'/>" maxlength="100" required>
                            </label>
                            <label class="f">Contact number
                                <input type="tel" name="contactPhone" value="<c:out value='${contactPhone}'/>" maxlength="30" required>
                            </label>
                        </div>
                        <label class="f">Email
                            <input type="email" name="contactEmail" value="<c:out value='${contactEmail}'/>" maxlength="120" required>
                        </label>
                        <div id="shippingFields" class="${deliveryMethod eq 'SHIPPING' ? '' : 'hidden'}" style="display:flex;flex-direction:column;gap:16px">
                            <label class="f">Address
                                <input type="text" id="shippingAddress" name="address" value="<c:out value='${address}'/>" maxlength="255">
                            </label>
                            <div class="two">
                                <label class="f">City
                                    <input type="text" id="shippingCity" name="city" value="<c:out value='${city}'/>" maxlength="60">
                                </label>
                                <label class="f">Postcode
                                    <input type="text" id="shippingPostcode" name="postcode" value="<c:out value='${postcode}'/>" maxlength="15">
                                </label>
                            </div>
                        </div>
                    </div>

                    <div class="card">
                        <h2>Delivery method</h2>
                        <div class="row">
                            <label class="opt">
                                <input type="radio" name="deliveryMethod" value="MEETUP" <c:if test="${deliveryMethod ne 'SHIPPING'}">checked</c:if>>
                                <div>
                                    <b>Meet on campus</b>
                                    <span>Free · agree a spot with the seller</span>
                                </div>
                            </label>
                            <label class="opt">
                                <input type="radio" name="deliveryMethod" value="SHIPPING" <c:if test="${deliveryMethod eq 'SHIPPING'}">checked</c:if>>
                                <div>
                                    <b>Ship to address</b>
                                    <span>
                                        <c:choose>
                                            <c:when test="${freeShippingRemaining == 0}">Free domestic shipping</c:when>
                                            <c:otherwise>RM <fmt:formatNumber value="${shippingFee}" minFractionDigits="2" maxFractionDigits="2"/> · 3–5 business days</c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                            </label>
                        </div>
                    </div>

                    <div id="meetupChatBox" class="card tint ${deliveryMethod eq 'SHIPPING' ? 'hidden' : ''}">
                        <h2>Meet on campus</h2>
                        <p class="page-sub" style="color:#3a3f36">After placing your order, arrange a meeting spot and time with the seller in chat.</p>
                        <c:forEach var="item" items="${cartItems}">
                            <div class="attach-card">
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
                                <span class="bd">Ready for pickup</span>
                            </div>
                        </c:forEach>
                    </div>

                    <div class="card">
                        <h2>Payment</h2>
                        <div class="row">
                            <label class="opt">
                                <input type="radio" id="payFpxRadio" name="paymentMethod" value="FPX" <c:if test="${paymentMethod eq 'FPX' or empty paymentMethod}">checked</c:if>>
                                <div>
                                    <b>Online banking</b>
                                    <span>FPX (simulated)</span>
                                </div>
                            </label>
                            <label class="opt">
                                <input type="radio" name="paymentMethod" value="CARD" <c:if test="${paymentMethod eq 'CARD'}">checked</c:if>>
                                <div>
                                    <b>Card</b>
                                    <span>Credit or debit (simulated)</span>
                                </div>
                            </label>
                            <label class="opt" id="payMeetupOption">
                                <input type="radio" id="payMeetupRadio" name="paymentMethod" value="MEETUP" <c:if test="${paymentMethod eq 'MEETUP'}">checked</c:if>>
                                <div>
                                    <b>Pay on meetup</b>
                                    <span>Cash or QR</span>
                                </div>
                            </label>
                        </div>
                        <label class="f">Notes to seller
                            <textarea name="buyerNotes" maxlength="1000" placeholder="Preferred meetup time, spot, or delivery note"><c:out value="${buyerNotes}"/></textarea>
                        </label>
                    </div>
                </div>

                <div class="col-side">
                    <div class="card">
                        <h2>Your order (<c:out value="${itemCount}"/>)</h2>
                        <c:forEach var="item" items="${cartItems}">
                            <div class="row" style="flex-wrap:nowrap;align-items:center;gap:12px">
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
                                    <b class="item-title" style="display:block;font-size:14px"><c:out value="${item.itemName}"/></b>
                                    <span class="sm"><c:out value="${item.sellerName}"/> · Qty <c:out value="${item.quantity}"/></span>
                                </div>
                                <b style="font-size:14px;white-space:nowrap"><fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2"/></b>
                            </div>
                        </c:forEach>
                        <hr class="divider">
                        <div class="ln2">
                            <span>Subtotal</span>
                            <b><fmt:formatNumber value="${subtotal}" minFractionDigits="2" maxFractionDigits="2"/> MYR</b>
                        </div>
                        <div class="ln2">
                            <span>Delivery</span>
                            <b id="deliveryFeeDisplay">
                                <c:choose>
                                    <c:when test="${deliveryFee == 0}">Free (0.00 MYR)</c:when>
                                    <c:otherwise><fmt:formatNumber value="${deliveryFee}" minFractionDigits="2" maxFractionDigits="2"/> MYR</c:otherwise>
                                </c:choose>
                            </b>
                        </div>
                        <div class="ln2" style="align-items:baseline">
                            <span style="font-size:15px;color:#141413">Total</span>
                            <div id="grandTotalDisplay" class="price-xl"><fmt:formatNumber value="${grandTotal}" minFractionDigits="2" maxFractionDigits="2"/> <small>MYR</small></div>
                        </div>
                        <p id="shippingHint" class="page-sub">Meet on campus is free. Coordinate pickup directly with the seller after placing your order.</p>
                        <button type="submit" class="btn full-btn" data-cb-skip-guard="">Place order</button>
                        <a href="${pageContext.request.contextPath}/cart" class="text-link">Back to cart</a>
                        <a href="${pageContext.request.contextPath}/listings" class="text-link">Continue shopping</a>
                    </div>
                </div>
            </div>
        </form>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/checkout.js" defer></script>
<script src="${pageContext.request.contextPath}/js/navigation.js" defer></script>
</body>
</html>
