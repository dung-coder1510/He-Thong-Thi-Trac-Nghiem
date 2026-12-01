(() => {
    document.querySelectorAll("[data-import-catalog]").forEach(picker => {
        const subject = picker.querySelector("[data-import-subject]");
        const topic = picker.querySelector("[data-import-topic]");
        const showAllWithoutSubject = picker.hasAttribute("data-topics-without-subject");
        const unmatchedTopic = topic.querySelector("[data-unmatched]");
        function updateTopics() {
            for (const option of topic.options) {
                if (!option.dataset.subjectCode) continue;
                const visible = (!subject.value && showAllWithoutSubject) || option.dataset.subjectCode === subject.value;
                option.hidden = !visible;
                option.disabled = !visible;
            }
        }
        subject.addEventListener("change", () => {
            topic.selectedIndex = 0;
            if (unmatchedTopic) unmatchedTopic.remove();
            updateTopics();
        });
        updateTopics();
    });

    const master = document.querySelector("[data-select-import]");
    if (!master) return;
    const selectable = [...document.querySelectorAll("input[name=rows]:not(:disabled)")];
    master.disabled = selectable.length === 0;

    master.addEventListener("change", () => {
        selectable.forEach(input => { input.checked = master.checked; });
        master.indeterminate = false;
    });
    selectable.forEach(input => input.addEventListener("change", () => {
        const checked = selectable.filter(row => row.checked).length;
        master.checked = checked === selectable.length;
        master.indeterminate = checked > 0 && checked < selectable.length;
    }));
})();
