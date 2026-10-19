
console.log("================================");
console.log("studyRoom.js LOADED");
console.log("================================");

window.addEventListener("load", function () {
    console.log("PAGE LOAD EVENT FIRED");

    // =====================================================
    // 1. Study / Break Status Switch
    // =====================================================
    const statusSwitch = document.getElementById("statusSwitch");
    const studyButton = document.getElementById("studyButton");
    const breakButton = document.getElementById("breakButton");

    if (statusSwitch && studyButton && breakButton) {
        studyButton.addEventListener("click", function () {
            statusSwitch.classList.remove("break");
            studyButton.classList.add("active");
            breakButton.classList.remove("active");

            console.log("Study");
        });

        breakButton.addEventListener("click", function () {
            statusSwitch.classList.add("break");
            breakButton.classList.add("active");
            studyButton.classList.remove("active");

            console.log("Break");
        });
    }

    // =====================================================
    // 2. Hamburger / Member Drawer
    // =====================================================
    const drawerButton = document.getElementById("drawerButton");
    const closeDrawer = document.getElementById("closeDrawer");
    const drawer = document.getElementById("memberDrawer");
    const overlay = document.getElementById("drawerOverlay");

    function openDrawer() {
        if(drawer){
			drawer.classList.add("active");
		}
		if(overlay){
			drawer.classList.add("active");
		}
    }

    function closeMemberDrawer() {
        if(drawer){
			drawer.classList.remove("active");
		}
		if(overlay){
			drawer.classList.remove("active");
		}
    }

    if (drawerButton) {
        drawerButton.addEventListener("click", openDrawer);
    } else {
        console.warn("drawerButton not found");
    }

    if(closeDrawer){
		closeDrawer.addEventListener("click", closeMemberDrawer);
	} 
    if(overlay){
		overlay.addEventListener("click", closeMemberDrawer);
	} 

    // =====================================================
    // 3. Room Countdown
    // =====================================================
    if (window.roomType !== "非同期部屋") {
        const remainTime = document.getElementById("remainTime");

        if (remainTime && window.roomEndTime) {
            function updateRemainingTime() {
                const now = new Date();
                const parts = window.roomEndTime.split(":");

                const end = new Date();
                end.setHours(
                    Number(parts[0]),
                    Number(parts[1]),
                    0,
                    0
                );

                let remainingSeconds = Math.floor(
                    (end.getTime() - now.getTime()) / 1000
                );

                // Do not display a negative countdown.
                if (remainingSeconds < 0) {
                    remainingSeconds = 0;
                }

                const hours = Math.floor(remainingSeconds / 3600);
                const minutes = Math.floor(
                    (remainingSeconds % 3600) / 60
                );
                const seconds = remainingSeconds % 60;

                remainTime.textContent =
                    String(hours).padStart(2, "0") + ":" +
                    String(minutes).padStart(2, "0") + ":" +
                    String(seconds).padStart(2, "0");
            }

            updateRemainingTime();
            window.setInterval(updateRemainingTime, 1000);
        }
    }

    // =====================================================
    // 4. Generate Humans and Random Bots
    // =====================================================
    function createStudyPeople() {
        const stage = document.getElementById("studyRoomStage");

        if (!stage) {
            console.warn("studyRoomStage not found");
            return;
        }

        // Clear previous characters before generating new ones.
        stage.replaceChildren();

        // Find actual human members rendered in the JSP.
        const humanElements = document.querySelectorAll(
            ".member-list .member-item[data-user-id]"
        );

        humanElements.forEach(function (member) {
            addPerson(stage, {
                type: "human",
                name: member.dataset.userId,
                icon: member.dataset.icon || "👤"
            });
        });

        // Generate 3–7 bots.
        const botCount = Math.floor(Math.random() * 5) + 3;

        const botIcons = ["🤖", "👩‍💻", "🧑‍🎓"];

        for (let i = 1; i <= botCount; i++) {
            const randomIcon =
                botIcons[Math.floor(Math.random() * botIcons.length)];

            addPerson(stage, {
                type: "bot",
                name: "Study Bot " + i,
                icon: randomIcon
            });
        }

        console.log(
            "Study room initialized:",
            humanElements.length,
            "human(s),",
            botCount,
            "bot(s)"
        );

        // Reapply the currently selected filter to newly generated people.
        applyPersonFilter();
    }

    // =====================================================
    // 5. Create a Person on the Room Background
    // =====================================================
    function addPerson(stage, person) {
        const element = document.createElement("div");

        element.className = "study-person " + person.type;
        element.dataset.type = person.type;

        const avatar = document.createElement("div");
        avatar.className = "study-avatar";
        avatar.textContent = person.icon;

        const name = document.createElement("div");
        name.className = "study-person-name";
        name.textContent = person.name;

        element.append(avatar, name);

        // Random position within the room.
        element.style.left = (8 + Math.random() * 76) + "%";
        element.style.top = (15 + Math.random() * 55) + "%";

        stage.appendChild(element);
    }

    // =====================================================
    // 6. Human / Bot Filter
    // =====================================================
    const humanButton = document.getElementById("showHumanButton");
    const botButton = document.getElementById("showBotButton");

    let activeFilter = null;

    function applyPersonFilter() {
        const stage = document.getElementById("studyRoomStage");

        if (stage) {
            stage.querySelectorAll(".study-person").forEach(
                function (person) {
                    const matches =
                        activeFilter === null ||
                        person.dataset.type === activeFilter;

                    person.classList.toggle("hidden-person", !matches);
                }
            );
        }

        // Highlight only the active button.
        if (humanButton) {
            humanButton.classList.toggle(
                "selected",
                activeFilter === "human"
            );

            humanButton.setAttribute(
                "aria-pressed",
                String(activeFilter === "human")
            );
        }

        if (botButton) {
            botButton.classList.toggle(
                "selected",
                activeFilter === "bot"
            );

            botButton.setAttribute(
                "aria-pressed",
                String(activeFilter === "bot")
            );
        }
    }

    function setPersonFilter(filter) {
        // Press the same button again to cancel the filter.
        activeFilter = activeFilter === filter ? null : filter;

        applyPersonFilter();

        console.log(
            "Current people filter:",
            activeFilter || "Everyone"
        );
    }

   if (humanButton) {
        humanButton.addEventListener("click", function () {
            setPersonFilter("human");
        });
    }

    if (botButton) {
        botButton.addEventListener("click", function () {
            setPersonFilter("bot");
        });
    }

    // =====================================================
    // 7. Initialize the Study Room
    // =====================================================
    // IMPORTANT: Call the function AFTER declaring it.
    createStudyPeople();

    // Initial state: neither Human nor Bot is selected.
    applyPersonFilter();
});



