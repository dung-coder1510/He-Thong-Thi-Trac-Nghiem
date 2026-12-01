(() => {
    const preview = document.querySelector("[data-exam-preview]");
    const questions = [...preview.querySelectorAll("[data-question]")];
    const jumps = [...preview.querySelectorAll("[data-jump]")];
    const position = preview.querySelector("[data-position]");
    const answered = preview.querySelector("[data-answered]");
    const progress = preview.querySelector("[data-progress]");
    const savedState = preview.querySelector("[data-save-state]");
    const workspace = preview.querySelector("[data-exam-workspace]");
    const examControls = document.querySelector("[data-exam-controls]");
    const timerPanel = document.querySelector("[data-timer-panel]");
    const timer = timerPanel.querySelector("[data-timer]");
    const previous = preview.querySelector("[data-prev]");
    const next = preview.querySelector("[data-next]");
    const confirmation = preview.querySelector("[data-confirm]");
    const result = preview.querySelector("[data-result]");
    const count = questions.length;
    const storageKey = "studentquiz.exam-preview.v1." + preview.dataset.previewOwner;
    const duration = 20 * 60000;

    function newAttempt() {
        return { deadline: Date.now() + duration, question: 0, answers: Array(count).fill(null), status: "active" };
    }

    function readAttempt() {
        try {
            const saved = JSON.parse(sessionStorage.getItem(storageKey));
            if (saved && Number.isFinite(saved.deadline) && Number.isInteger(saved.question)
                    && saved.question >= 0 && saved.question < count && ["active", "submitted", "expired"].includes(saved.status)
                    && Array.isArray(saved.answers) && saved.answers.length === count
                    && saved.answers.every(answer => answer === null || (Number.isInteger(answer) && answer >= 0 && answer <= 3))) {
                return saved;
            }
        } catch (error) {
            // The preview remains usable when browser storage is disabled.
        }

        return newAttempt();
    }

    let attempt = readAttempt();

    function persist() {
        try {
            sessionStorage.setItem(storageKey, JSON.stringify(attempt));
            return true;
        } catch (error) {
            return false;
        }
    }

    let stored = persist();

    function countAnswered() {
        return attempt.answers.filter(answer => answer !== null).length;
    }

    function renderStatus() {
        let message = countAnswered() === 0 ? "Chưa chọn đáp án" : "Đã ghi nhận đáp án";
        if (stored && countAnswered() > 0) message = "Đã lưu trong tab này";
        if (!navigator.onLine) message = stored ? "Mất kết nối · Bản mẫu vẫn lưu trong tab" : "Mất kết nối · Bản mẫu chỉ giữ tạm";
        savedState.textContent = message;
        savedState.classList.toggle("text-warning", !navigator.onLine);
    }

    function render() {
        const active = attempt.status === "active";
        workspace.hidden = !active;
        result.hidden = active;
        examControls.hidden = !active;

        if (!active) {
            const correct = questions.filter((question, i) => Number(question.dataset.correct) === attempt.answers[i]).length;
            result.querySelector("[data-result-status]").textContent = attempt.status === "expired" ? "Đã hết giờ" : "Đã nộp";
            result.querySelector("[data-score]").textContent = (correct * 10 / count).toLocaleString("vi-VN", {
                maximumFractionDigits: 2
            }) + " / 10";
            result.querySelector("[data-result-detail]").textContent = correct + " / " + count
                + " câu đúng · " + (count - countAnswered()) + " câu bỏ trống";
            return;
        }

        const completed = countAnswered();
        position.textContent = "Câu " + (attempt.question + 1) + " / " + count;
        answered.textContent = "Đã trả lời " + completed + " / " + count + " câu";
        progress.value = completed;
        previous.disabled = attempt.question === 0;
        next.disabled = attempt.question === count - 1;
        questions.forEach((question, i) => {
            question.hidden = i !== attempt.question;
            question.querySelectorAll("input").forEach(input => {
                input.checked = Number(input.value) === attempt.answers[i];
            });

            const selected = i === attempt.question;
            const answeredQuestion = attempt.answers[i] !== null;
            jumps[i].classList.toggle("sq-jump-answered", answeredQuestion);
            if (selected) jumps[i].setAttribute("aria-current", "step");
            else jumps[i].removeAttribute("aria-current");
            jumps[i].setAttribute("aria-label", "Câu " + (i + 1) + (answeredQuestion ? ", đã trả lời" : ", chưa trả lời"));
        });
        renderStatus();
    }

    function finish(status) {
        attempt.status = status;
        stored = persist();
        if (confirmation.open) confirmation.close();
        render();
        result.querySelector("h2").focus();
    }

    function tick() {
        if (attempt.status !== "active") return;
        const seconds = Math.max(0, Math.ceil((attempt.deadline - Date.now()) / 1000));
        const value = [Math.floor(seconds / 60), seconds % 60].map(part => String(part).padStart(2, "0")).join(":");
        if (timer.textContent !== value) timer.textContent = value;
        timerPanel.classList.toggle("sq-time-low", seconds <= 180);
        if (seconds === 0) finish("expired");
    }

    function showQuestion(index) {
        if (index < 0 || index >= count || attempt.status !== "active") return;
        attempt.question = index;
        stored = persist();
        render();
        position.focus();
    }

    questions.forEach((question, index) => {
        question.addEventListener("change", event => {
            tick();
            if (attempt.status !== "active") return;
            attempt.answers[index] = Number(event.target.value);
            stored = persist();
            render();
        });
    });
    jumps.forEach((button, index) => button.addEventListener("click", () => showQuestion(index)));
    previous.addEventListener("click", () => showQuestion(attempt.question - 1));
    next.addEventListener("click", () => showQuestion(attempt.question + 1));
    function confirmSubmission() {
        tick();
        if (attempt.status !== "active") return;
        const remaining = count - countAnswered();
        preview.querySelector("[data-submit-detail]").textContent = remaining > 0
            ? "Bạn còn " + remaining + " câu chưa trả lời." : "Bạn đã trả lời tất cả câu hỏi.";
        confirmation.showModal();
    }

    document.querySelectorAll("[data-submit]").forEach(button => button.addEventListener("click", confirmSubmission));
    preview.querySelector("[data-cancel]").addEventListener("click", () => confirmation.close());
    preview.querySelector("[data-confirm-submit]").addEventListener("click", () => {
        tick();
        if (attempt.status === "active") finish("submitted");
    });
    preview.querySelector("[data-restart]").addEventListener("click", () => {
        attempt = newAttempt();
        stored = persist();
        render();
        tick();
        position.focus();
    });
    window.addEventListener("offline", renderStatus);
    window.addEventListener("online", renderStatus);
    document.addEventListener("visibilitychange", tick);

    render();
    tick();
    window.setInterval(tick, 1000);
})();
