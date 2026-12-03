(() => {
    "use strict";

    // 1. Sidebar collapse toggle
    const storageKey = "st_sidebar_collapsed";
    if (localStorage.getItem(storageKey) === "1") {
        document.body.classList.add("sidebar-collapsed");
    }

    document.querySelectorAll("[data-toggle-sidebar]").forEach((btn) => {
        btn.addEventListener("click", () => {
            document.body.classList.toggle("sidebar-collapsed");
            localStorage.setItem(
                storageKey,
                document.body.classList.contains("sidebar-collapsed") ? "1" : "0"
            );
        });
    });

    // 2. Sidebar submenu accordion
    document.querySelectorAll("[data-submenu-toggle]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-submenu-toggle");
            const menu = document.getElementById(targetId);
            if (!menu) return;
            const open = menu.classList.toggle("open");
            btn.classList.toggle("is-open", open);
            btn.setAttribute("aria-expanded", open ? "true" : "false");
        });
    });

    // 3. Interactive Student Exam Calendar
    const calRoot = document.getElementById("student-calendar");
    if (!calRoot) return;

    const events = Array.from(document.querySelectorAll("[data-cal-event]")).map((el) => {
        const startStr = el.dataset.start || "";
        const endStr = el.dataset.end || startStr;
        return {
            title: el.dataset.title || "",
            maLop: el.dataset.class || "",
            start: parseLocal(startStr),
            end: parseLocal(endStr),
            url: el.dataset.url || "#",
            isOpen: el.dataset.open === "true"
        };
    }).filter((ev) => ev.start !== null);

    let viewMode = "month"; // month | week | day | agenda
    let cursor = new Date();
    cursor.setHours(0, 0, 0, 0);

    const titleEl = calRoot.querySelector("[data-cal-title]");
    const bodyEl = calRoot.querySelector("[data-cal-body]");

    calRoot.querySelector("[data-cal-prev]").addEventListener("click", () => shift(-1));
    calRoot.querySelector("[data-cal-next]").addEventListener("click", () => shift(1));
    calRoot.querySelector("[data-cal-today]").addEventListener("click", () => {
        cursor = new Date();
        cursor.setHours(0, 0, 0, 0);
        render();
    });

    calRoot.querySelectorAll("[data-cal-view]").forEach((btn) => {
        btn.setAttribute("aria-pressed", String(btn.dataset.calView === viewMode));
        btn.addEventListener("click", () => {
            viewMode = btn.dataset.calView;
            calRoot.querySelectorAll("[data-cal-view]").forEach((b) => {
                b.classList.toggle("active", b === btn);
                b.setAttribute("aria-pressed", String(b === btn));
            });
            render();
        });
    });

    function parseLocal(raw) {
        if (!raw) return null;
        const m = raw.match(/^(\d{4})-(\d{2})-(\d{2})/);
        if (!m) return null;
        return new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]));
    }

    function sameDay(a, b) {
        return a.getFullYear() === b.getFullYear()
            && a.getMonth() === b.getMonth()
            && a.getDate() === b.getDate();
    }

    function eventsOnDay(day) {
        return events.filter((ev) => {
            const end = ev.end || ev.start;
            return day >= ev.start && day <= end;
        });
    }

    function shift(dir) {
        if (viewMode === "month") {
            cursor = new Date(cursor.getFullYear(), cursor.getMonth() + dir, 1);
        } else if (viewMode === "week") {
            cursor = new Date(cursor.getFullYear(), cursor.getMonth(), cursor.getDate() + dir * 7);
        } else {
            cursor = new Date(cursor.getFullYear(), cursor.getMonth(), cursor.getDate() + dir);
        }
        render();
    }

    function formatEventRange(ev, includeYear = false) {
        const end = ev.end || ev.start;
        const showYear = includeYear || ev.start.getFullYear() !== end.getFullYear();
        const formatDate = (date) => String(date.getDate()).padStart(2, "0")
            + "/" + String(date.getMonth() + 1).padStart(2, "0")
            + (showYear ? "/" + date.getFullYear() : "");
        return "Mở bài " + formatDate(ev.start)
            + (sameDay(ev.start, end) ? "" : " – " + formatDate(end));
    }

    function createAgendaSummary(ev) {
        const summary = document.createElement("div");
        const title = document.createElement("div");
        title.className = "st-cal-agenda-title";
        title.textContent = "[" + ev.maLop + "] " + ev.title;
        const meta = document.createElement("div");
        meta.className = "st-cal-agenda-meta";
        meta.textContent = formatEventRange(ev, true) + " · "
            + (ev.isOpen ? "Đang mở" : "Ngoài giờ mở");
        summary.appendChild(title);
        summary.appendChild(meta);
        return summary;
    }

    function createWeekBar(ev, segStart, segEnd, startCol, span) {
        const evEnd = ev.end || ev.start;
        const classes = ["st-cal-bar"];
        if (!ev.isOpen) classes.push("is-closed");
        if (sameDay(segStart, ev.start)) classes.push("is-start");
        if (sameDay(segEnd, evEnd)) classes.push("is-end");

        const range = formatEventRange(ev);
        const status = ev.isOpen ? "Đang mở" : "Ngoài giờ mở";
        const fullLabel = ev.maLop + " - " + ev.title + ". " + range + ". " + status;
        const a = document.createElement("a");
        a.href = ev.url;
        a.className = classes.join(" ");
        a.style.gridColumn = startCol + " / span " + span;
        a.textContent = ev.title;
        a.title = fullLabel;
        a.setAttribute("aria-label", fullLabel);
        return a;
    }

    function renderGrid(days, currentMonth) {
        const wrap = document.createElement("div");
        wrap.className = "st-cal-wrap";

        const weekdays = document.createElement("div");
        weekdays.className = "st-cal-weekdays";
        ["T2", "T3", "T4", "T5", "T6", "T7", "CN"].forEach((d) => {
            const cell = document.createElement("div");
            cell.textContent = d;
            weekdays.appendChild(cell);
        });
        wrap.appendChild(weekdays);

        const weeks = document.createElement("div");
        weeks.className = "st-cal-weeks";
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        const dayMs = 86400000;

        for (let i = 0; i < days.length; i += 7) {
            const weekRow = document.createElement("div");
            weekRow.className = "st-cal-week";

            const dayBg = document.createElement("div");
            dayBg.className = "st-cal-day-bg";

            for (let j = 0; j < 7; j++) {
                const day = days[i + j];
                const cell = document.createElement("div");
                cell.className = "st-cal-cell";
                if (currentMonth !== null && day.getMonth() !== currentMonth) {
                    cell.classList.add("is-other");
                }
                if (sameDay(day, today)) {
                    cell.classList.add("is-today");
                }
                const num = document.createElement("div");
                num.className = "st-cal-daynum";
                const badge = document.createElement("span");
                badge.className = "st-cal-daybadge";
                badge.textContent = String(day.getDate());
                num.appendChild(badge);
                cell.appendChild(num);
                dayBg.appendChild(cell);
            }
            weekRow.appendChild(dayBg);

            const weekStart = days[i];
            const weekEnd = days[i + 6];
            const evLayer = document.createElement("div");
            evLayer.className = "st-cal-events";

            events.filter((ev) => {
                const evEnd = ev.end || ev.start;
                return ev.start <= weekEnd && evEnd >= weekStart;
            }).slice(0, 3).forEach((ev) => {
                const evEnd = ev.end || ev.start;
                const segStart = ev.start > weekStart ? ev.start : weekStart;
                const segEnd = evEnd < weekEnd ? evEnd : weekEnd;
                const rawStart = Math.round((segStart - weekStart) / dayMs) + 1;
                const startCol = Math.max(1, Math.min(7, rawStart));
                const rawSpan = Math.round((segEnd - segStart) / dayMs) + 1;
                const span = Math.max(1, Math.min(8 - startCol, rawSpan));
                evLayer.appendChild(createWeekBar(ev, segStart, segEnd, startCol, span));
            });

            weekRow.appendChild(evLayer);
            weeks.appendChild(weekRow);
        }

        wrap.appendChild(weeks);
        bodyEl.replaceChildren(wrap);
    }

    function render() {
        const year = cursor.getFullYear();
        const month = cursor.getMonth();

        if (viewMode === "month") {
            titleEl.textContent = "Tháng " + (month + 1) + " / " + year;
            const first = new Date(year, month, 1);
            const offset = (first.getDay() + 6) % 7; // Monday = 0
            const daysInMonth = new Date(year, month + 1, 0).getDate();
            const totalCells = (offset + daysInMonth <= 35) ? 35 : 42;
            const start = new Date(year, month, 1 - offset);
            const days = [];
            for (let i = 0; i < totalCells; i++) {
                days.push(new Date(start.getFullYear(), start.getMonth(), start.getDate() + i));
            }
            renderGrid(days, month);
        } else if (viewMode === "week") {
            const offset = (cursor.getDay() + 6) % 7;
            const start = new Date(year, month, cursor.getDate() - offset);
            const end = new Date(start.getFullYear(), start.getMonth(), start.getDate() + 6);
            titleEl.textContent = "Tuần " + start.getDate() + "/" + (start.getMonth() + 1)
                + " - " + end.getDate() + "/" + (end.getMonth() + 1) + "/" + end.getFullYear();
            const days = [];
            for (let i = 0; i < 7; i++) {
                days.push(new Date(start.getFullYear(), start.getMonth(), start.getDate() + i));
            }
            renderGrid(days, null);
        } else if (viewMode === "day") {
            titleEl.textContent = "Ngày " + cursor.getDate() + "/" + (month + 1) + "/" + year;
            const list = document.createElement("ul");
            list.className = "st-cal-agenda";
            const dayEvents = eventsOnDay(cursor);
            if (dayEvents.length === 0) {
                const li = document.createElement("li");
                li.className = "st-muted";
                li.textContent = "Không có kỳ thi nào trong ngày này.";
                list.appendChild(li);
            } else {
                dayEvents.forEach((ev) => {
                    const li = document.createElement("li");
                    const left = createAgendaSummary(ev);
                    const link = document.createElement("a");
                    link.href = ev.url;
                    link.className = "st-btn st-btn-sm st-btn-primary";
                    link.textContent = "Vào lớp";
                    li.appendChild(left);
                    li.appendChild(link);
                    list.appendChild(li);
                });
            }
            bodyEl.replaceChildren(list);
        } else {
            titleEl.textContent = "Lịch biểu kỳ thi";
            const list = document.createElement("ul");
            list.className = "st-cal-agenda";
            if (events.length === 0) {
                const li = document.createElement("li");
                li.className = "st-muted";
                li.textContent = "Chưa có lịch kỳ thi nào.";
                list.appendChild(li);
            } else {
                events.forEach((ev) => {
                    const li = document.createElement("li");
                    const left = createAgendaSummary(ev);
                    const link = document.createElement("a");
                    link.href = ev.url;
                    link.className = "st-btn st-btn-sm";
                    link.textContent = ev.isOpen ? "Đang mở" : "Xem lớp";
                    li.appendChild(left);
                    li.appendChild(link);
                    list.appendChild(li);
                });
            }
            bodyEl.replaceChildren(list);
        }
    }

    render();
})();
