(() => {
    document.querySelectorAll("[data-topic-picker]").forEach(picker => {
        const subject = picker.querySelector("[data-subject]");
        const topic = picker.querySelector("[data-topic]");

        function filterTopics() {
            for (const option of topic.options) {
                const matches = !option.value || !subject.value || option.dataset.subjectId === subject.value;
                option.hidden = !matches;
                option.disabled = !matches;
                if (!matches && option.selected) topic.value = "";
            }
        }

        subject.addEventListener("change", filterTopics);
        filterTopics();
    });

    const list = document.querySelector("[data-options]");
    if (!list) return;

    const add = document.querySelector("[data-add-option]");
    const template = document.querySelector("[data-option-template]");
    const type = document.querySelector("[data-question-type]");
    const hint = document.querySelector("[data-option-hint]");

    function syncRows() {
        const multiple = type.value === "MULTIPLE_CHOICE";
        const rows = [...list.children];
        const marked = rows.map(row => row.querySelector("[name=correct]"))
            .filter(input => input.checked);
        hint.textContent = multiple
            ? "Nhập phương án và đánh dấu ít nhất hai đáp án đúng."
            : "Nhập ít nhất hai phương án và đánh dấu đúng một đáp án.";

        rows.forEach((row, index) => {
            const order = index + 1;
            const correct = row.querySelector("[name=correct]");
            const content = row.querySelector("[name=option]");
            const remove = row.querySelector("[data-remove-option]");
            correct.type = multiple ? "checkbox" : "radio";
            correct.id = "correct-" + order;
            correct.value = order;
            correct.setAttribute("aria-label", "Phương án " + order + " là đáp án đúng");
            row.querySelector("label").htmlFor = correct.id;
            content.placeholder = "Phương án " + order;
            content.setAttribute("aria-label", content.placeholder);
            remove.disabled = rows.length <= 2;
            remove.setAttribute("aria-label", "Xóa phương án " + order);
        });

        rows.forEach(row => {
            const correct = row.querySelector("[name=correct]");
            correct.checked = multiple ? marked.includes(correct) : marked[0] === correct;
        });
    }

    type.addEventListener("change", syncRows);
    add.addEventListener("click", () => {
        list.append(template.content.cloneNode(true));
        syncRows();
        list.lastElementChild.querySelector("[name=option]").focus();
    });
    list.addEventListener("click", event => {
        const remove = event.target.closest("[data-remove-option]");
        if (!remove || list.children.length <= 2) return;

        const row = remove.closest("[data-option-row]");
        const neighbor = row.nextElementSibling || row.previousElementSibling;
        row.remove();
        syncRows();
        neighbor.querySelector("[name=option]").focus();
    });

    syncRows();
})();
