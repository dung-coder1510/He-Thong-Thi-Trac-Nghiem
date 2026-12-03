(() => {
    "use strict";

    document.querySelectorAll("[data-catalog-filter]").forEach((select) => {
        select.addEventListener("change", () => select.form.requestSubmit());
    });

    document.querySelectorAll("[data-password-toggle]").forEach((button) => {
        const input = document.getElementById(button.dataset.passwordTarget);
        if (!input) return;
        button.addEventListener("click", () => {
            const visible = input.type === "password";
            input.type = visible ? "text" : "password";
            button.textContent = visible ? "Ẩn" : "Hiện";
            button.setAttribute("aria-pressed", String(visible));
            button.setAttribute("aria-label", (visible ? "Ẩn " : "Hiện ")
                + (input.id === "confirmPassword" ? "mật khẩu nhập lại" : "mật khẩu"));
        });
    });

    const confirm = document.querySelector("[data-password-confirm]");
    if (!confirm) return;
    const password = document.getElementById(confirm.dataset.passwordConfirm);
    const message = document.getElementById("confirm-password-error");
    function validatePasswords() {
        password.setCustomValidity(password.value && !password.value.trim()
            ? "Mật khẩu không được chỉ gồm khoảng trắng." : "");
        const mismatch = confirm.value.length > 0 && confirm.value !== password.value;
        confirm.setCustomValidity(mismatch ? "Mật khẩu nhập lại chưa khớp." : "");
        if (mismatch) confirm.setAttribute("aria-invalid", "true");
        else confirm.removeAttribute("aria-invalid");
        confirm.closest(".guest-password-wrap").classList.toggle("is-invalid", mismatch);
        message.hidden = !mismatch;
        message.textContent = mismatch ? "Mật khẩu nhập lại chưa khớp." : "";
    }
    password.addEventListener("input", validatePasswords);
    confirm.addEventListener("input", validatePasswords);
    password.addEventListener("change", validatePasswords);
    confirm.addEventListener("change", validatePasswords);
    window.addEventListener("pageshow", validatePasswords);
    validatePasswords();
})();
