(function () {
    'use strict';

    var currentStatus = { signedIn: false, admin: false, role: '' };
    var loginUrl = 'login.jsp?required=1';
    var scriptElement = document.currentScript;
    var scriptPath = scriptElement ? new URL(scriptElement.src, window.location.href).pathname : '';
    var appContext = scriptPath.replace(/\/js\/navigation\.js$/, '');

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
        if (!visible) element.setAttribute('aria-hidden', 'true');
        else element.removeAttribute('aria-hidden');
    }

    function guardAction(element, type) {
        element.setAttribute('data-cb-action', type);
        var signedIn = currentStatus.signedIn;
        var role = String(currentStatus.role || '').toUpperCase();
        var allowed = signedIn && (currentStatus.admin ||
            (type === 'buy' && (role === 'BUYER' || role === 'BOTH')) ||
            (type === 'sell' && (role === 'SELLER' || role === 'BOTH')));
        setVisible(element, !signedIn || allowed);
    }

    function applyNavigation(status) {
        currentStatus = status || currentStatus;
        var signedIn = !!currentStatus.signedIn;
        var admin = !!currentStatus.admin;
        var role = String(currentStatus.role || '').toUpperCase();
        var canBuy = admin || role === 'BUYER' || role === 'BOTH';
        var canSell = admin || role === 'SELLER' || role === 'BOTH';

        document.querySelectorAll('.nav a, .bar a').forEach(function (link) {
            var page = fileName(link.getAttribute('href'));
            if (page === 'create-item.html' || page === 'create-item.jsp') {
                setVisible(link, canSell);
            } else if (['cart.html', 'cart.jsp', 'checkout.html', 'checkout.jsp',
                        'purchase.html', 'purchase.jsp'].indexOf(page) !== -1) {
                setVisible(link, canBuy);
            } else if (['profile.html', 'profile.jsp', 'chat.html', 'chat.jsp',
                        'trading-posts.html', 'trading-posts.jsp'].indexOf(page) !== -1) {
                setVisible(link, signedIn);
            } else if (page.indexOf('admin') === 0) {
                setVisible(link, admin);
            }

            if (page === 'login.jsp' || page === 'login.html') {
                if (signedIn) {
                    link.textContent = 'Log out';
                    link.setAttribute('href', 'logout');
                } else {
                    link.textContent = 'Log in';
                }
            }
        });

        // Protect common action buttons/links, including actions that are not in navigation.
        document.querySelectorAll('a, button, input[type="submit"]').forEach(function (el) {
            var label = textOf(el);
            var href = (el.getAttribute('href') || '').toLowerCase();
            if (/add to cart|\bbuy now\b|\bcheckout\b|add to collection|add to favourites|add to favorites|\bfavourite\b|\bfavorite\b/.test(label)
                    || /cart\.html|checkout\.html|purchase\.html/.test(href)) {
                guardAction(el, 'buy');
            } else if (/create listing|create item|\bsell item\b|\bmy listings\b/.test(label)
                    || /create-item\.html/.test(href)) {
                guardAction(el, 'sell');
            } else if (/\bpost\b/.test(label) && (el.closest('.pt') || el.closest('form'))) {
                // Creating a trading post requires an account, regardless of buyer/seller role.
                el.setAttribute('data-cb-login-required', 'true');
                setVisible(el, signedIn);
            }
        });
    }

    document.addEventListener('click', function (event) {
        var action = event.target.closest('[data-cb-action], [data-cb-login-required="true"]');
        if (!action) return;
        var type = action.getAttribute('data-cb-action');
        var role = String(currentStatus.role || '').toUpperCase();
        var allowed = currentStatus.signedIn && (currentStatus.admin ||
            (type === 'buy' && (role === 'BUYER' || role === 'BOTH')) ||
            (type === 'sell' && (role === 'SELLER' || role === 'BOTH')));
        if (!currentStatus.signedIn) {
            event.preventDefault();
            event.stopImmediatePropagation();
            window.location.href = loginUrl;
        } else if (type && !allowed) {
            event.preventDefault();
            event.stopImmediatePropagation();
            window.alert(type === 'buy' ? 'Buyer access is required for this action.'
                : 'Seller access is required for this action.');
        }
    }, true);

    function loadStatus() {
        loginUrl = appContext + '/login.jsp?required=1';
        fetch(appContext + '/session-status', {
            credentials: 'same-origin', cache: 'no-store'
        }).then(function (response) {
            if (!response.ok) throw new Error('Unable to read session status');
            return response.json();
        }).then(applyNavigation).catch(function () {
            applyNavigation({ signedIn: false, admin: false, role: '' });
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', loadStatus);
    } else {
        loadStatus();
    }
}());
