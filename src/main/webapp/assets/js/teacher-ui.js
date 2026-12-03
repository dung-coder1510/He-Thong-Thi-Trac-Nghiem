(() => {
    "use strict";

    const toggle = document.querySelector("[data-teacher-toggle-sidebar]");
    if (!toggle) return;
    const sidebar = document.getElementById(toggle.getAttribute("aria-controls"));
    const storageKey = "tc_sidebar_collapsed";
    let collapsed = false;
    try { collapsed = localStorage.getItem(storageKey) === "1"; } catch (_) { }

    function updateSidebar() {
        document.body.classList.toggle("sidebar-collapsed", collapsed);
        sidebar.inert = collapsed;
        toggle.setAttribute("aria-expanded", String(!collapsed));
        toggle.setAttribute("aria-label", collapsed ? "Mở menu" : "Thu gọn menu");
    }

    toggle.addEventListener("click", () => {
        collapsed = !collapsed;
        updateSidebar();
        try { localStorage.setItem(storageKey, collapsed ? "1" : "0"); } catch (_) { }
    });
    updateSidebar();
})();
