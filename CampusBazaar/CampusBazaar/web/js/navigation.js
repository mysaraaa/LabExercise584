(function () {
    'use strict';

    var currentStatus = { signedIn: false, admin: false, role: '', username: '', cartCount: 0 };
    var scriptElement = document.currentScript;
    var scriptPath = scriptElement ? new URL(scriptElement.src, window.location.href).pathname : '';
    var appContext = scriptPath.replace(/\/js\/navigation\.js$/, '');
    var loginUrl = appContext + '/login.jsp?required=1';
    var isApplying = false;
    var observer = null;
    var pendingFrame = null;

    function fileName(href) {
        if (!href) return '';
        var clean = href.split('?')[0].split('#')[0];
        return clean.substring(clean.lastIndexOf('/') + 1).toLowerCase();
    }

    function textOf(element) {
        return String(element.getAttribute('aria-label') || element.textContent || '')
            .replace(/\s+/g, ' ').trim().toLowerCase();
    }

    function setVisible(element, visible) {
        if (!element) return;
        element.style.display = visible ? '' : 'none';
        if (!visible) {
            element.setAttribute('aria-hidden', 'true');
        } else {
            element.removeAttribute('aria-hidden');
        }
    }

    function isInsideNav(element) {
        return !!(element && element.closest('.nav, .bar, .main-nav'));
    }

    function computePermissions(status) {
        var signedIn = !!(status && status.signedIn);
        var admin = !!(signedIn && status.admin);
        var role = signedIn && status.role ? String(status.role).trim().toUpperCase() : '';
        var canBuy = signedIn && !admin && (role === 'BUYER' || role === 'BOTH');
        var canSell = signedIn && !admin && (role === 'SELLER' || role === 'BOTH');
        return {
            signedIn: signedIn,
            admin: admin,
            role: role,
            canBuy: canBuy,
            canSell: canSell
        };
    }

    function guardAction(element, type, perms) {
        element.setAttribute('data-cb-action', type);
        var allowed = perms.signedIn && (
            (type === 'buy' && perms.canBuy) ||
            (type === 'sell' && perms.canSell) ||
            (type === 'admin' && perms.admin)
        );
        if (!perms.signedIn && (type === 'buy' || type === 'sell')) {
            setVisible(element, true);
        } else {
            setVisible(element, allowed);
        }
    }

    function updateCartBadges(root, perms, status) {
        var count = Number(status && status.cartCount) || 0;
        var show = perms.canBuy && count > 0;
        var label = count > 99 ? '99+' : String(count);

        root.querySelectorAll('[data-cb-cart-badge]').forEach(function (badge) {
            badge.textContent = label;
            badge.style.display = show ? 'flex' : 'none';
            if (show) {
                badge.removeAttribute('aria-hidden');
            } else {
                badge.setAttribute('aria-hidden', 'true');
            }
        });

        root.querySelectorAll('a[href*="cart"]').forEach(function (link) {
            if (link.classList.contains('ib') || link.classList.contains('cart-link')) {
                link.setAttribute('aria-label', show
                    ? 'Cart, ' + count + (count === 1 ? ' item' : ' items')
                    : 'Cart');
            }
        });
    }

    function applyNavigation(status) {
        if (isApplying) return;
        isApplying = true;
        try {
            currentStatus = status || currentStatus;
            var root = document.getElementById('dc-root') || document;
            var perms = computePermissions(currentStatus);

            root.querySelectorAll('.nav a, .bar a, .main-nav a').forEach(function (link) {
                var page = fileName(link.getAttribute('href'));
                var rawHref = (link.getAttribute('href') || '').toLowerCase();
                var text = textOf(link);

                if (page === 'create-item.html' || page === 'create-item.jsp'
                        || page === 'create-item' || page === 'my-listings.html'
                        || page === 'my-listings.jsp' || page === 'my-listings') {
                    setVisible(link, perms.canSell);
                } else if (page === 'cart.html' || page === 'cart.jsp' || page === 'cart'
                        || page === 'checkout.html' || page === 'checkout.jsp' || page === 'checkout'
                        || page === 'purchase.html' || page === 'purchase.jsp' || page === 'purchase'
                        || page === 'order-placed.html' || page === 'order-placed.jsp' || page === 'order-placed') {
                    setVisible(link, perms.canBuy);
                } else if (page === 'profile.html' || page === 'profile.jsp' || page === 'profile'
                        || page === 'chat.html' || page === 'chat.jsp' || page === 'chat'
                        || page === 'trading-posts.html' || page === 'trading-posts.jsp' || page === 'trading-posts') {
                    setVisible(link, perms.signedIn && !perms.admin);
                } else if (page.indexOf('admin') === 0) {
                    setVisible(link, perms.admin);
                }

                if (page === 'login.jsp' || page === 'login.html' || page === 'logout'
                        || rawHref.indexOf('/logout') !== -1) {
                    if (perms.signedIn) {
                        link.textContent = 'Log out';
                        link.setAttribute('href', appContext + '/logout');
                        setVisible(link, true);
                    } else if (text !== 'log out') {
                        link.textContent = 'Log in';
                        link.setAttribute('href', appContext + '/login.jsp');
                        setVisible(link, true);
                    } else {
                        // On admin pages the static link reads "Log out" even before session resolves.
                        link.setAttribute('href', appContext + '/logout');
                    }
                }
            });

            // Declarative role visibility for page sections outside navigation bars.
            root.querySelectorAll('[data-cb-role]').forEach(function (el) {
                var required = String(el.getAttribute('data-cb-role') || '').toLowerCase();
                var visible = false;
                if (required === 'buyer') visible = perms.canBuy;
                else if (required === 'seller') visible = perms.canSell;
                else if (required === 'admin') visible = perms.admin;
                else if (required === 'account') visible = perms.signedIn && !perms.admin;
                else if (required === 'signed-in') visible = perms.signedIn;
                else if (required === 'guest') visible = !perms.signedIn;
                setVisible(el, visible);
            });

            // Protect common action buttons/links outside navigation bars so hidden nav links stay hidden.
            root.querySelectorAll('a, button, input[type="submit"]').forEach(function (el) {
                if (isInsideNav(el) || el.hasAttribute('data-cb-skip-guard')) return;
                var label = textOf(el);
                var href = (el.getAttribute('href') || '').toLowerCase();
                if (/add to cart|\bbuy now\b|\bcheckout\b|add to collection|add to favourites|add to favorites|\bfavourite\b|\bfavorite\b/.test(label)
                        || /cart\.html|cart\.jsp|checkout\.html|checkout\.jsp|purchase\.html|purchase\.jsp/.test(href)) {
                    guardAction(el, 'buy', perms);
                } else if (/create listing|create item|\bsell item\b|\bmy listings\b/.test(label)
                        || /create-item\.html|create-item\.jsp/.test(href)) {
                    guardAction(el, 'sell', perms);
                } else if (/\bpost\b/.test(label) && (el.closest('.pt') || el.closest('form'))) {
                    el.setAttribute('data-cb-login-required', 'true');
                    setVisible(el, perms.signedIn && !perms.admin);
                }
            });

            updateCartBadges(root, perms, currentStatus);
        } finally {
            isApplying = false;
        }
    }

    function scheduleApply() {
        if (pendingFrame !== null) return;
        pendingFrame = window.requestAnimationFrame(function () {
            pendingFrame = null;
            applyNavigation(currentStatus);
        });
    }

    function startObserver() {
        if (observer || !window.MutationObserver || !document.body) return;
        observer = new MutationObserver(function (mutations) {
            if (isApplying) return;
            for (var i = 0; i < mutations.length; i++) {
                if (mutations[i].type === 'childList'
                        && (mutations[i].addedNodes.length > 0 || mutations[i].removedNodes.length > 0)) {
                    scheduleApply();
                    break;
                }
            }
        });
        observer.observe(document.body, { childList: true, subtree: true });
    }

    document.addEventListener('click', function (event) {
        var action = event.target.closest('[data-cb-action], [data-cb-login-required="true"]');
        if (!action) return;
        var type = action.getAttribute('data-cb-action');
        var perms = computePermissions(currentStatus);
        var allowed = perms.signedIn && (
            (!type && !perms.admin) ||
            (type === 'buy' && perms.canBuy) ||
            (type === 'sell' && perms.canSell) ||
            (type === 'admin' && perms.admin)
        );
        if (!perms.signedIn) {
            event.preventDefault();
            event.stopImmediatePropagation();
            window.location.href = loginUrl;
        } else if (!allowed) {
            event.preventDefault();
            event.stopImmediatePropagation();
            window.alert(type === 'buy' ? 'Buyer access is required for this action.'
                : type === 'sell' ? 'Seller access is required for this action.'
                : 'You do not have permission for this action.');
        }
    }, true);

    function loadStatus() {
        loginUrl = appContext + '/login.jsp?required=1';
        startObserver();
        applyNavigation(currentStatus);
        fetch(appContext + '/session-status', {
            credentials: 'same-origin',
            cache: 'no-store'
        }).then(function (response) {
            if (!response.ok) throw new Error('Unable to read session status');
            return response.json();
        }).then(function (status) {
            applyNavigation(status);
        }).catch(function () {
            applyNavigation({ signedIn: false, admin: false, role: '', username: '', cartCount: 0 });
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', loadStatus);
    } else {
        loadStatus();
    }
}());
