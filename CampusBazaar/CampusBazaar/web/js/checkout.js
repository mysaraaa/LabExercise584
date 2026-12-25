(function () {
    'use strict';

    var form = document.getElementById('checkoutForm');
    if (!form) return;

    var subtotal = parseFloat(form.getAttribute('data-subtotal')) || 0;
    var shippingBaseFee = parseFloat(form.getAttribute('data-shipping-fee')) || 8;
    var threshold = parseFloat(form.getAttribute('data-shipping-threshold')) || 100;

    var shippingFields = document.getElementById('shippingFields');
    var meetupBox = document.getElementById('meetupChatBox');
    var deliveryFeeEl = document.getElementById('deliveryFeeDisplay');
    var grandTotalEl = document.getElementById('grandTotalDisplay');
    var shippingHintEl = document.getElementById('shippingHint');
    var meetupPayOpt = document.getElementById('payMeetupOption');
    var meetupPayRadio = document.getElementById('payMeetupRadio');
    var fpxPayRadio = document.getElementById('payFpxRadio');

    var addressInput = document.getElementById('shippingAddress');
    var cityInput = document.getElementById('shippingCity');
    var postcodeInput = document.getElementById('shippingPostcode');

    function selectedValue(name) {
        var checked = form.querySelector('input[name="' + name + '"]:checked');
        return checked ? checked.value : '';
    }

    function formatMyr(amount) {
        return amount.toFixed(2);
    }

    function syncCheckoutState() {
        var method = selectedValue('deliveryMethod');
        var isShip = method === 'SHIPPING';

        if (shippingFields) {
            shippingFields.classList.toggle('hidden', !isShip);
        }
        if (meetupBox) {
            meetupBox.classList.toggle('hidden', isShip);
        }
        if (addressInput) addressInput.required = isShip;
        if (cityInput) cityInput.required = isShip;
        if (postcodeInput) postcodeInput.required = isShip;

        if (meetupPayRadio && meetupPayOpt) {
            meetupPayRadio.disabled = isShip;
            meetupPayOpt.classList.toggle('disabled', isShip);
            if (isShip && meetupPayRadio.checked && fpxPayRadio) {
                fpxPayRadio.checked = true;
            }
        }

        var fee = isShip ? (subtotal >= threshold ? 0 : shippingBaseFee) : 0;
        var total = subtotal + fee;

        if (deliveryFeeEl) {
            deliveryFeeEl.textContent = fee === 0 ? 'Free (0.00 MYR)' : formatMyr(fee) + ' MYR';
        }
        if (grandTotalEl) {
            grandTotalEl.innerHTML = formatMyr(total) + ' <small>MYR</small>';
        }
        if (shippingHintEl) {
            if (!isShip) {
                shippingHintEl.textContent = 'Meet on campus is free. Coordinate pickup directly with the seller after placing your order.';
            } else if (subtotal >= threshold) {
                shippingHintEl.textContent = 'Free domestic shipping unlocked for this order.';
            } else {
                shippingHintEl.textContent = 'Only ' + formatMyr(threshold - subtotal) + ' MYR more for free domestic shipping.';
            }
        }
    }

    form.querySelectorAll('input[name="deliveryMethod"]').forEach(function (radio) {
        radio.addEventListener('change', syncCheckoutState);
    });

    syncCheckoutState();
}());
