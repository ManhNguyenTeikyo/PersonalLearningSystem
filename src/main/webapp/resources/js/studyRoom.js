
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
			overlay.classList.add("active");
		}
    }

    function closeMemberDrawer() {
        if(drawer){
			drawer.classList.remove("active");
		}
		if(overlay){
			overlay.classList.remove("active");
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
                    parts[2] ? Number(parts[2]) : 0,
                    0
                );

                // A room whose end time is earlier than its start time crosses midnight.
                if (window.roomStartTime) {
                    const startParts = window.roomStartTime.split(":");
                    const startMinutes = Number(startParts[0]) * 60 + Number(startParts[1]);
                    const endMinutes = Number(parts[0]) * 60 + Number(parts[1]);
                    const nowMinutes = now.getHours() * 60 + now.getMinutes();
                    const joinStartMinutes = (startMinutes + 1440 - 5) % 1440;
                    const overnightRoom = endMinutes <= startMinutes;
                    const preStartWindowCrossesMidnight = joinStartMinutes > startMinutes;
                    if ((overnightRoom && nowMinutes >= endMinutes)
                            || (!overnightRoom && preStartWindowCrossesMidnight
                                && nowMinutes >= joinStartMinutes)) {
                        end.setDate(end.getDate() + 1);
                    }
                }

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
    // 4. Generate Humans and Capacity-Limited Bots
    // =====================================================
    function createStudyPeople() {
        const stage = document.getElementById("studyRoomStage");

        if (!stage) {
            console.warn("studyRoomStage not found");
            return;
        }

        // Clear the floor and any previously generated virtual roster entries.
        stage.replaceChildren();
        const memberList = document.querySelector(".member-list");
        if (memberList) {
            memberList.querySelectorAll(
                ".member-item[data-participant-type='bot']"
            ).forEach(function (botItem) {
                botItem.remove();
            });
        }

        // Only database-backed participants count as real members/capacity usage.
        const humanElements = document.querySelectorAll(
            ".member-list .member-item[data-user-id][data-participant-type='human']"
        );

        humanElements.forEach(function (member) {
            addPerson(stage, {
                type: "human",
                name: member.dataset.userId,
                icon: member.dataset.icon || "👤"
            });
        });

        // Virtual bots are only created for genuinely empty room slots.
        const capacityValue = Number(stage.dataset.roomCapacity);
        const hasKnownCapacity = Number.isFinite(capacityValue) && capacityValue >= 0;
        const remainingCapacity = hasKnownCapacity
            ? Math.max(0, Math.floor(capacityValue) - humanElements.length)
            : 0;
        const desiredBotCount = Math.floor(Math.random() * 5) + 3; // 3–7
        const botCount = Math.min(desiredBotCount, remainingCapacity);

        const candidateBotNames = [
            "yuki_07", "haruto24", "sakura_k", "aki_2026",
            "nao_study", "rin_03", "kei_18", "mio_27",
            "tomo_11", "kota_05", "hana_09", "ren_study"
        ];
        const usedNames = new Set();
        humanElements.forEach(function (member) {
            if (member.dataset.userId) {
                usedNames.add(member.dataset.userId.toLowerCase());
            }
        });

        const availableBotNames = candidateBotNames.filter(function (name) {
            return !usedNames.has(name.toLowerCase());
        });

        for (let i = 0; i < botCount; i++) {
            let botName;
            if (availableBotNames.length > 0) {
                const nameIndex = Math.floor(Math.random() * availableBotNames.length);
                botName = availableBotNames.splice(nameIndex, 1)[0];
            } else {
                do {
                    botName = "study_user_" + Math.floor(100 + Math.random() * 900);
                } while (usedNames.has(botName.toLowerCase()));
            }
            usedNames.add(botName.toLowerCase());

            addPerson(stage, {
                type: "bot",
                name: botName,
                icon: "👤"
            });

            // Add bots to the same visible roster as humans, styled identically.
            // They remain virtual participants and are not written to the database.
            if (memberList) {
                addBotToMemberList(memberList, botName);
            }
        }

        console.log(
            "Study room initialized:",
            humanElements.length,
            "human(s),",
            botCount,
            "bot(s),",
            remainingCapacity,
            "available slot(s)"
        );

        applyPersonFilter();
    }

    // Add one bot to the visible member drawer using the same DOM structure as a human.
    function addBotToMemberList(memberList, botName) {
        const emptyPlaceholder = memberList.querySelector("[data-empty-placeholder='true']");
        if (emptyPlaceholder) {
            emptyPlaceholder.remove();
        }

        const item = document.createElement("div");
        item.className = "member-item";
        item.dataset.userId = botName;
        item.dataset.participantType = "bot";
        item.dataset.icon = "👤";

        const avatar = document.createElement("div");
        avatar.className = "avatar";
        avatar.textContent = botName.substring(0, 1);

        const info = document.createElement("div");
        info.className = "member-info";

        const name = document.createElement("div");
        name.className = "member-name";
        name.dataset.baseName = botName;
        name.textContent = botName;

        const status = document.createElement("div");
        const onBreak = Math.random() < 0.2;
        status.className = "member-status " + (onBreak ? "break" : "studying");
        status.textContent = onBreak ? "● 休憩中" : "● 学習中";

        info.append(name, status);
        item.append(avatar, info);

        // Mix the bot into the roster instead of clustering all bots at the end.
        const existingParticipants = Array.from(
            memberList.querySelectorAll(".member-item[data-user-id]")
        );
        const insertionIndex = Math.floor(Math.random() * (existingParticipants.length + 1));
        if (insertionIndex >= existingParticipants.length) {
            memberList.appendChild(item);
        } else {
            memberList.insertBefore(item, existingParticipants[insertionIndex]);
        }
    }

    // =====================================================
    // 5. Create a Person on the Room Background
    // =====================================================
    function addPerson(stage, person) {
        const element = document.createElement("div");

        element.className = "study-person " + person.type;
        element.dataset.type = person.type;
        element.dataset.userId = person.userId || person.name;

        const avatar = document.createElement("div");
        avatar.className = "study-avatar";
        avatar.textContent = person.icon;

        const name = document.createElement("div");
        name.className = "study-person-name";
        name.dataset.baseName = person.name;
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

                    const name = person.querySelector(".study-person-name");
                    if (name) {
                        const baseName = name.dataset.baseName || name.textContent;
                        // The bot is disclosed only after the Bot button is pressed.
                        name.textContent = activeFilter === "bot" && person.dataset.type === "bot"
                            ? "BOT · " + baseName
                            : baseName;
                    }
                }
            );
        }

        // Match the roster filter to the room-floor filter. This avoids revealing
        // bots by comparing the floor with a drawer that contains a different set.
        document.querySelectorAll(
            ".member-list .member-item[data-participant-type]"
        ).forEach(function (item) {
            const matches = activeFilter === null || item.dataset.participantType === activeFilter;
            item.classList.toggle("hidden-member", !matches);
        });

        // Keep the roster visually natural by default. The Bot filter temporarily
        // identifies bot entries in both the room and the member drawer.
        document.querySelectorAll(
            ".member-list .member-item[data-participant-type='bot'] .member-name"
        ).forEach(function (name) {
            const currentName = name.textContent || "";
            const baseName = name.dataset.baseName || (currentName.indexOf("BOT · ") === 0
                ? currentName.substring(6)
                : currentName);
            name.dataset.baseName = baseName;
            name.textContent = activeFilter === "bot" ? "BOT · " + baseName : baseName;
        });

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

    // =====================================================
    // 8. Live room roster + heartbeat lease
    // =====================================================
    const configElement = document.getElementById("studyRoomConfig");
    if (configElement) {
        const roomId = configElement.dataset.roomId;
        const roomType = configElement.dataset.roomType;
        const currentUserId = configElement.dataset.currentUserId || "";
        const contextPath = configElement.dataset.contextPath || "";
        const membersUrl = contextPath + "/roomMembers?roomId=" + encodeURIComponent(roomId);
        const heartbeatUrl = contextPath + "/roomHeartbeat";
        let redirecting = false;

        function redirectFromRoom(reason) {
            if (redirecting) return;
            redirecting = true;
            const destination = roomType === "ASYNC" ? "/asyncRoom" : "/syncRooms";
            const suffix = reason === "ended" ? "?error=ended" : "";
            window.location.replace(contextPath + destination + suffix);
        }

        function createHumanRosterItem(member) {
            const item = document.createElement("div");
            item.className = "member-item";
            item.dataset.userId = member.userId;
            item.dataset.participantType = "human";
            item.dataset.icon = "👤";

            const avatar = document.createElement("div");
            avatar.className = "avatar";
            avatar.textContent = member.userId ? member.userId.substring(0, 1) : "?";

            const info = document.createElement("div");
            info.className = "member-info";

            const name = document.createElement("div");
            name.className = "member-name";
            name.dataset.baseName = member.userId || "";
            name.textContent = member.userId === currentUserId ? "あなた" : member.userId;

            const status = document.createElement("div");
            const onBreak = member.status === "BREAK";
            status.className = "member-status " + (onBreak ? "break" : "studying");
            status.textContent = onBreak ? "● 休憩中" : "● 学習中";

            info.append(name, status);
            item.append(avatar, info);
            return item;
        }

        function updateLiveRoster(members) {
            const memberList = document.querySelector(".member-list");
            if (memberList) {
                // Keep virtual bots unchanged; only replace database-backed members.
                const botItems = Array.from(memberList.querySelectorAll(
                    ".member-item[data-participant-type='bot']"
                ));
                memberList.replaceChildren();
                members.forEach(function (member) {
                    memberList.appendChild(createHumanRosterItem(member));
                });
                botItems.forEach(function (botItem) {
                    memberList.appendChild(botItem);
                });
                if (members.length === 0 && botItems.length === 0) {
                    const empty = document.createElement("div");
                    empty.className = "member-item";
                    empty.dataset.emptyPlaceholder = "true";
                    const info = document.createElement("div");
                    info.className = "member-info";
                    const label = document.createElement("div");
                    label.className = "member-name";
                    label.textContent = "メンバーはいません";
                    info.appendChild(label);
                    empty.appendChild(info);
                    memberList.appendChild(empty);
                }
            }

            // Keep existing human avatars in place; add newcomers and remove leavers.
            const stage = document.getElementById("studyRoomStage");
            if (stage) {
                const incoming = new Set(members.map(function (member) { return member.userId; }));
                stage.querySelectorAll(".study-person.human").forEach(function (person) {
                    if (!incoming.has(person.dataset.userId)) {
                        person.remove();
                    }
                });
                const existing = new Set();
                stage.querySelectorAll(".study-person.human").forEach(function (person) {
                    existing.add(person.dataset.userId);
                });
                members.forEach(function (member) {
                    if (!existing.has(member.userId)) {
                        addPerson(stage, {
                            type: "human",
                            userId: member.userId,
                            name: member.userId,
                            icon: "👤"
                        });
                    }
                });
            }
            applyPersonFilter();
        }

        function updateOwnStatus(status) {
            if (status !== "STUDYING" && status !== "BREAK") return;
            const switchElement = document.getElementById("statusSwitch");
            const studyButtonElement = document.getElementById("studyButton");
            const breakButtonElement = document.getElementById("breakButton");
            if (switchElement) switchElement.classList.toggle("break", status === "BREAK");
            if (studyButtonElement) studyButtonElement.classList.toggle("active", status === "STUDYING");
            if (breakButtonElement) breakButtonElement.classList.toggle("active", status === "BREAK");
        }

        function refreshRoomMembers() {
            fetch(membersUrl, {
                method: "GET",
                credentials: "same-origin",
                cache: "no-store",
                headers: { "Accept": "application/json" }
            }).then(function (response) {
                if (response.status === 401) {
                    redirectFromRoom("login");
                    return null;
                }
                if (!response.ok) throw new Error("roomMembers HTTP " + response.status);
                return response.json();
            }).then(function (data) {
                if (!data || redirecting) return;
                if (data.ended) {
                    redirectFromRoom("ended");
                    return;
                }
                if (!data.active) {
                    redirectFromRoom("inactive");
                    return;
                }
                updateLiveRoster(Array.isArray(data.members) ? data.members : []);
                updateOwnStatus(data.currentStatus);
            }).catch(function (error) {
                // A temporary network failure should not immediately eject the user.
                console.warn("Could not refresh room members:", error);
            });
        }

        function sendRoomHeartbeat() {
            const body = "roomId=" + encodeURIComponent(roomId);
            fetch(heartbeatUrl, {
                method: "POST",
                credentials: "same-origin",
                cache: "no-store",
                headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
                body: body
            }).then(function (response) {
                if (response.status === 401) {
                    redirectFromRoom("login");
                    return null;
                }
                if (!response.ok) throw new Error("roomHeartbeat HTTP " + response.status);
                return response.json();
            }).then(function (data) {
                if (data && data.active === false) {
                    redirectFromRoom("inactive");
                }
            }).catch(function (error) {
                // The server expires this membership if heartbeats stop for 60 seconds.
                console.warn("Room heartbeat failed:", error);
            });
        }

        refreshRoomMembers();
        sendRoomHeartbeat();
        window.setInterval(refreshRoomMembers, 5000);
        window.setInterval(sendRoomHeartbeat, 15000);
        document.addEventListener("visibilitychange", function () {
            if (!document.hidden) {
                sendRoomHeartbeat();
                refreshRoomMembers();
            }
        });
    }
});



