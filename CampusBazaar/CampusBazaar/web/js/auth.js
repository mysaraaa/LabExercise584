(function () {
    "use strict";

    var toggles = document.querySelectorAll(".password-toggle");
    for (var i = 0; i < toggles.length; i++) {
        toggles[i].addEventListener("click", function () {
            var targetId = this.getAttribute("data-target");
            var input = document.getElementById(targetId);
            if (!input) return;

            var show = input.type === "password";
            input.type = show ? "text" : "password";
            this.textContent = show ? "Hide" : "Show";
        });
    }

    var password = document.getElementById("registerPassword");
    var confirmPassword = document.getElementById("confirmPassword");
    var requirements = document.getElementById("requirements");
    var matchMessage = document.getElementById("matchMessage");

    function updateMatch() {
        if (!password || !confirmPassword || !matchMessage) return;

        if (!confirmPassword.value) {
            matchMessage.textContent = "";
            matchMessage.className = "password-match";
        } else if (password.value === confirmPassword.value) {
            matchMessage.textContent = "Passwords match.";
            matchMessage.className = "password-match good";
        } else {
            matchMessage.textContent = "Passwords do not match.";
            matchMessage.className = "password-match bad";
        }
    }

    function updatePassword() {
        if (!password || !requirements) return;

        var value = password.value;
        var checks = {
            length: value.length >= 8,
            upper: /[A-Z]/.test(value),
            lower: /[a-z]/.test(value),
            number: /[0-9]/.test(value),
            special: /[^A-Za-z0-9]/.test(value)
        };

        Object.keys(checks).forEach(function (key) {
            var item = requirements.querySelector('[data-rule="' + key + '"]');
            if (item) {
                if (checks[key]) item.classList.add("valid");
                else item.classList.remove("valid");
            }
        });

        updateMatch();
    }

    if (password) password.addEventListener("input", updatePassword);
    if (confirmPassword) confirmPassword.addEventListener("input", updateMatch);

    var registerForm = document.getElementById("registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", function (event) {
            updatePassword();

            var validPassword = password &&
                /^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$/.test(password.value);
            var passwordsMatch = password && confirmPassword &&
                password.value === confirmPassword.value;

            if (!validPassword || !passwordsMatch) {
                event.preventDefault();
                if (matchMessage && !passwordsMatch) {
                    matchMessage.textContent = "Please make sure both passwords match and meet all requirements.";
                    matchMessage.className = "password-match bad";
                }
            }
        });
    }
}());
