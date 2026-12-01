
(() => {
    "use strict";

    const screen = document.querySelector("[data-live-exam]");
    if (!screen) return;

    const form = screen.querySelector("[data-answer-form]");
    const choices = Array.from(form.querySelectorAll("[name=option]"));
    const clear = screen.querySelector("[data-clear]");
    const warning = screen.querySelector("[data-network]");
    const saveState = screen.querySelector("[data-save-state]");
    const progress = screen.querySelector("[data-progress]");
    const progressText = screen.querySelector("[data-answered]");
    const position = screen.dataset.position;
    const attempt = screen.dataset.attempt;
    const total = Number(screen.dataset.total);
    const storagePrefix = "studentquiz.answer." + attempt + ".";
    const token = form.elements._csrf.value;
    const resultUrl = screen.dataset.result;
    const timer = document.querySelector("[data-timer]");
    const timerPanel = document.querySelector("[data-timer-panel]");
    const timeNotice = screen.querySelector("[data-time-notice]");
    const dialog = screen.querySelector("[data-confirm]");
    const submitForm = screen.querySelector("[data-submit-form]");
    const submitState = screen.querySelector("[data-submit-state]");
    const confirmation = screen.querySelector("[data-confirm-summary]");
    const pending = new Map();
    let base = Array.from(form.querySelectorAll("[name=previous]"), input => input.value);
    let answered = Number(screen.dataset.answeredCount);
    let inFlight = null;
    let finished = false;
    let checking = false;
    let blocked = false;
    let conflict = false;
    let submitting = false;

    const requestHeaders = {"Accept": "application/json"};
    const resumeOffset = Math.max(0, Number(screen.dataset.deadline) - Number(screen.dataset.serverTime));
    const wallStart = Date.now();
    const monotonicStart = performance.now();

    function showWarning(message) {
        warning.textContent = message;
        warning.hidden = !message;
    }

    function equalChoices(left, right) {
        return left.length === right.length && left.every(value => right.includes(value));
    }

    function loadPending() {
        try {
            for (let index = 0; index < localStorage.length; index++) {
                const key = localStorage.key(index);
                if (!key || !key.startsWith(storagePrefix)) continue;
                const question = key.slice(storagePrefix.length);
                if (!/^[1-9][0-9]{0,4}$/.test(question) || Number(question) > total) continue;
                const raw = localStorage.getItem(key);
                try {
                    const entry = JSON.parse(raw);
                    if (entry && Array.isArray(entry.previous) && Array.isArray(entry.next)
                            && entry.previous.concat(entry.next).every(value => typeof value === "string" && /^[0-9]{1,20}$/.test(value))) {
                        pending.set(question, entry);
                    }
                } catch (error) {
                    // A malformed browser value is ignored; the server copy remains available.
                }
            }
        } catch (error) {
            // Storage can be disabled. Pending changes still work in the current tab.
        }
    }

    function retain(question, entry) {
        try {
            localStorage.setItem(storagePrefix + question, JSON.stringify(entry));
            return true;
        } catch (error) {
            return false;
        }
    }

    function forget(question, entry) {
        try {
            const key = storagePrefix + question;
            if (localStorage.getItem(key) === JSON.stringify(entry)) localStorage.removeItem(key);
        } catch (error) {
            // The server has already handled the response.
        }
    }

    function applySelection(selection) {
        for (const input of choices) input.checked = selection.includes(input.value);
        clear.hidden = selection.length === 0;
    }

    function updateProgress(question, next, savedCount) {
        answered = savedCount;
        progress.value = answered;
        progressText.textContent = "Đã lưu " + answered + " / " + total + " câu";
        const link = screen.querySelector('[data-position-link="' + question + '"]');
        if (link) {
            link.classList.toggle("sq-position-answered", next.length > 0);
            link.setAttribute("aria-label", "Câu " + question + (next.length > 0 ? ", đã lưu" : ""));
        }
    }

    function respondToConflict(question, entry) {
        pending.delete(question);
        forget(question, entry);
        conflict = true;
        blocked = true;
        showWarning("Đáp án đã thay đổi ở tab khác. Hãy tải lại trang để xem lựa chọn đã lưu.");
    }

    async function sendPending() {
        while (pending.size > 0 && !finished && !blocked) {
            const [question, entry] = pending.entries().next().value;
            const body = new URLSearchParams({_csrf: token, id: attempt, position: question});
            for (const item of entry.previous) body.append("previous", item);
            for (const item of entry.next) body.append("option", item);
            let result;
            try {
                const response = await fetch(form.action, {
                    method: "POST", headers: requestHeaders, body, keepalive: true
                });
                result = await response.json();
            } catch (error) {
                saveState.textContent = "Đáp án đang chờ lưu.";
                showWarning("Mất kết nối với máy chủ. Hệ thống sẽ gửi lại đáp án đang chờ khi kết nối trở lại.");
                return false;
            }

            if (result.state === "SAVED") {
                const latest = pending.get(question);
                if (latest === entry) {
                    pending.delete(question);
                    forget(question, entry);
                } else if (latest) {
                    latest.previous = entry.next;
                    retain(question, latest);
                }
                if (question === position) base = entry.next;
                updateProgress(question, entry.next, result.answered);
                continue;
            }
            if (result.state === "COMPLETE") {
                openResult();
                return false;
            }
            if (result.state === "CONFLICT") {
                respondToConflict(question, entry);
                return false;
            }
            if (result.state === "SESSION" || result.state === "MISSING") {
                blocked = true;
                showWarning("Phiên làm bài chưa được nhận diện. Hãy tải lại trang hoặc đăng nhập lại để tiếp tục.");
                return false;
            }
            if (result.state === "INVALID") {
                blocked = true;
                pending.delete(question);
                forget(question, entry);
                showWarning("Không lưu được phương án hiện tại. Hãy tải lại trang và chọn đáp án.");
                return false;
            }
            showWarning("Máy chủ chưa xác nhận lưu đáp án. Hệ thống sẽ thử lại.");
            return false;
        }
        if (finished || blocked) return false;
        saveState.textContent = "Đã lưu đáp án.";
        showWarning("");
        return true;
    }

    function flush() {
        if (inFlight) return inFlight;
        if (finished || blocked) return Promise.resolve(false);
        if (pending.size === 0) return Promise.resolve(true);
        inFlight = sendPending().finally(() => { inFlight = null; });
        return inFlight;
    }

    function queueChoice() {
        if (finished || blocked || submitting) return;
        const next = choices.filter(input => input.checked).map(input => input.value);
        clear.hidden = next.length === 0;
        const existing = pending.get(position);
        if (!existing && equalChoices(base, next)) return;
        const entry = {previous: existing ? existing.previous : base, next};
        pending.set(position, entry);
        const retained = retain(position, entry);
        saveState.textContent = retained ? "Đang gửi đáp án…" : "Đang gửi đáp án. Hãy giữ tab này mở đến khi lưu xong.";
        flush();
    }

    function openResult() {
        for (const [question, entry] of pending) forget(question, entry);
        finished = true;
        window.location.replace(resultUrl);
    }

    async function checkResult() {
        if (checking) return;
        checking = true;
        try {
            const response = await fetch(resultUrl, {redirect: "manual"});
            if (response.ok) openResult();
            else if (response.status === 404) {
                showWarning("Đã đến hạn. Hãy đăng nhập lại hoặc mở bài trên trình duyệt đã dùng để xem kết quả.");
            }
        } catch (error) {
            showWarning("Đã đến hạn. Kết quả sẽ hiển thị khi có kết nối.");
        } finally {
            checking = false;
        }
    }

    function tick() {
        const elapsed = Math.max(Date.now() - wallStart, performance.now() - monotonicStart);
        const seconds = Math.max(0, Math.ceil((resumeOffset - elapsed) / 1000));
        const hours = Math.floor(seconds / 3600);
        const minutes = Math.floor(seconds / 60) % 60;
        const padded = value => String(value).padStart(2, "0");
        timer.textContent = (hours > 0 ? hours + ":" : "") + padded(minutes) + ":" + padded(seconds % 60);
        timerPanel.classList.toggle("sq-time-low", seconds <= 300);
        timeNotice.hidden = seconds === 0 || seconds > 300;

        if (seconds === 0 && !finished) {
            finished = true;
            for (const input of choices) input.disabled = true;
            if (dialog.open) dialog.close();
            showWarning("Đã đến hạn. Đang lấy kết quả theo các đáp án máy chủ đã lưu.");
            checkResult();
        }
    }

    screen.querySelector("[data-manual-save]").hidden = true;
    loadPending();
    if (pending.has(position)) applySelection(pending.get(position).next);
    else applySelection(base);
    form.addEventListener("change", queueChoice);
    form.addEventListener("submit", event => {
        event.preventDefault();
        queueChoice();
    });
    clear.addEventListener("click", () => {
        applySelection([]);
        queueChoice();
    });
    const submitButton = screen.querySelector("[data-submit]");
    submitButton.hidden = false;
    submitButton.addEventListener("click", () => {
        if (finished) return;
        confirmation.textContent = "Máy chủ đã lưu " + answered + "/" + total + " câu. Còn " + (total - answered) + " câu chưa có đáp án được lưu.";
        submitState.textContent = "";
        dialog.showModal();
    });
    screen.querySelector("[data-cancel]").addEventListener("click", () => dialog.close());
    submitForm.addEventListener("submit", async event => {
        event.preventDefault();
        if (finished || submitting) return;
        submitting = true;
        submitState.textContent = "Đang kiểm tra các đáp án chờ lưu…";
        try {
            if (!(await flush())) {
                submitState.textContent = conflict ? "Hãy tải lại trang để kiểm tra lựa chọn đã lưu."
                    : "Chưa lưu được tất cả đáp án. Hãy thử lại khi có kết nối.";
                return;
            }
            const response = await fetch(submitForm.action, {
                method: "POST", headers: requestHeaders, body: new URLSearchParams(new FormData(submitForm))
            });
            const result = await response.json();
            if (result.state === "COMPLETE") {
                openResult();
            } else {
                submitState.textContent = "Chưa xác nhận được việc nộp bài. Hãy thử lại.";
            }
        } catch (error) {
            submitState.textContent = "Chưa xác nhận được việc nộp bài. Hãy kiểm tra kết nối và thử lại.";
        } finally {
            submitting = false;
        }
    });

    window.addEventListener("offline", () => showWarning(
        "Mất kết nối. Đồng hồ vẫn chạy và đáp án chưa đồng bộ sẽ được gửi lại khi có kết nối."));
    window.addEventListener("online", () => {
        if (finished) checkResult();
        else if (pending.size === 0 && !blocked) showWarning("");
        else flush();
    });
    tick();
    flush();
    window.setInterval(tick, 250);
    window.setInterval(() => {
        if (finished) checkResult();
        else flush();
    }, 5000);
})();
