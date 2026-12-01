
(() => {
    "use strict";

    const form = document.querySelector("[data-exam-settings]");
    if (!form) return;
    const mode = form.querySelector("[data-exam-mode]");
    const guests = form.querySelector("[data-exam-guests]");
    const password = form.querySelector("[data-exam-password]");
    if (!password) return;
    const opens = form.elements.opens;
    const closes = form.elements.closes;
    const duration = form.elements.duration;
    const minute = 60 * 1000;
    const vietnamOffset = 7 * 60 * minute;
    const initialElapsed = performance.now();
    const serverNow = Number(form.dataset.serverNow);

    function inputValue(timestamp) {
        return new Date(timestamp).toISOString().slice(0, 16);
    }

    function openTime() {
        const opening = opens.value || form.dataset.savedOpen;
        return opening ? Date.parse(opening + "Z") : NaN;
    }

    function suggestedClose() {
        const opening = openTime();
        const minutes = Number(duration.value);
        if (!Number.isFinite(opening) || !duration.value || !duration.validity.valid) return "";
        return inputValue(opening + minutes * minute);
    }

    let useSuggestedClose = !closes.value || closes.value === suggestedClose();

    function refreshSchedule() {
        const now = serverNow + (performance.now() - initialElapsed) + vietnamOffset;
        const currentMinute = Math.floor(now / minute) * minute;
        const opening = openTime();
        opens.min = inputValue(currentMinute);
        closes.min = inputValue(Math.max(currentMinute, Number.isFinite(opening) ? opening : currentMinute) + minute);
    }

    function updateSchedule() {
        refreshSchedule();
        const proposed = suggestedClose();
        if (proposed && proposed >= closes.min && (useSuggestedClose || closes.validity.rangeUnderflow)) {
            closes.value = proposed;
            useSuggestedClose = true;
        }
    }

    function showAccessFields() {
        const restricted = mode.value === "RESTRICTED";
        const passwordInput = password.querySelector("input");
        const guestInput = guests.querySelector("input");
        password.hidden = !restricted;
        passwordInput.disabled = !restricted;
        passwordInput.required = restricted && password.dataset.hasPassword !== "true";
        guests.hidden = restricted;
        guestInput.disabled = restricted;
    }

    mode.addEventListener("change", showAccessFields);
    showAccessFields();
    opens.addEventListener("change", updateSchedule);
    duration.addEventListener("input", updateSchedule);
    closes.addEventListener("change", () => {
        useSuggestedClose = !closes.value || closes.value === suggestedClose();
    });
    form.addEventListener("focusin", refreshSchedule);
    refreshSchedule();
})();
