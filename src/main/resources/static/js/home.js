const todayLink = document.getElementById("today-study-link");
const studyStatus = document.getElementById("study-status");

if (todayLink.dataset.recorded === "false") {
    const links = document.querySelectorAll('#today-study-link, .day.today a');
    let loading = false;

    function setLoading(active) {
        loading = active;
        for (const link of links) {
            if (active) {
                link.setAttribute("aria-disabled", "true");
            } else {
                link.removeAttribute("aria-disabled");
            }
        }
    }

    async function prepareStudy(event) {
        event.preventDefault();
        if (loading) {
            return;
        }

        setLoading(true);
        studyStatus.textContent = "오늘의 학습 자료를 준비 중입니다.";
        studyStatus.scrollIntoView({ block: "nearest" });

        try {
            const response = await fetch(todayLink.dataset.prepareUrl, {
                method: "POST"
            });

            if (response.status !== 204) {
                throw new Error("학습 자료 준비에 실패했습니다.");
            }

            window.location.assign(todayLink.href);
        } catch {
            setLoading(false);
            studyStatus.textContent =
                "학습 자료를 준비하지 못했습니다. 다시 시도해 주세요.";
        }
    }

    for (const link of links) {
        link.addEventListener("click", prepareStudy);
    }

    window.addEventListener("pageshow", (event) => {
        if (event.persisted) {
            setLoading(false);
            studyStatus.textContent = "";
        }
    });
}
