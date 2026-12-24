(function(){
    "use strict";
    var card=document.getElementById("authCard");
    if(!card)return;

    function setMode(mode){
        var register=(mode==="register");
        card.classList.toggle("is-register",register);
        card.querySelectorAll(".overlay-copy").forEach(function(panel){
            panel.setAttribute("aria-hidden", String(
                (register && panel.classList.contains("overlay-left")) ||
                (!register && panel.classList.contains("overlay-right"))
            ));
        });
    }

    document.querySelectorAll("[data-show]").forEach(function(button){
        button.addEventListener("click",function(){
            setMode(button.getAttribute("data-show"));
        });
    });

    document.querySelectorAll(".password-toggle").forEach(function(button){
        button.addEventListener("click",function(){
            var input=document.getElementById(button.getAttribute("data-target"));
            if(!input)return;
            var show=input.type==="password";
            input.type=show?"text":"password";
            button.textContent=show?"Hide":"Show";
        });
    });

    var password=document.getElementById("registerPassword");
    var confirmPassword=document.getElementById("confirmPassword");
    var requirements=document.getElementById("requirements");
    var matchMessage=document.getElementById("matchMessage");

    function updateMatch(){
        if(!password||!confirmPassword||!matchMessage)return;
        if(!confirmPassword.value){
            matchMessage.textContent="";
            matchMessage.className="match-message";
        }else if(password.value===confirmPassword.value){
            matchMessage.textContent="Passwords match.";
            matchMessage.className="match-message good";
        }else{
            matchMessage.textContent="Passwords do not match.";
            matchMessage.className="match-message bad";
        }
    }

    function updatePassword(){
        if(!password||!requirements)return;
        var value=password.value;
        var checks={
            length:value.length>=8,
            upper:/[A-Z]/.test(value),
            lower:/[a-z]/.test(value),
            number:/[0-9]/.test(value),
            special:/[^A-Za-z0-9]/.test(value)
        };
        Object.keys(checks).forEach(function(key){
            var item=requirements.querySelector('[data-rule="'+key+'"]');
            if(item)item.classList.toggle("valid",checks[key]);
        });
        updateMatch();
    }

    if(password)password.addEventListener("input",updatePassword);
    if(confirmPassword)confirmPassword.addEventListener("input",updateMatch);

    var registerForm=document.getElementById("registerForm");
    if(registerForm){
        registerForm.addEventListener("submit",function(event){
            updatePassword();
            var valid=password&&/^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$/.test(password.value);
            var matched=password&&confirmPassword&&password.value===confirmPassword.value;
            if(!valid||!matched){
                event.preventDefault();
                setMode("register");
                if(matchMessage&&!matched){
                    matchMessage.textContent="Please make sure both passwords match and meet all requirements.";
                    matchMessage.className="match-message bad";
                }
            }
        });
    }
}());