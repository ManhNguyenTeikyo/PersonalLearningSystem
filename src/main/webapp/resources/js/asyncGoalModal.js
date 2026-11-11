/* ============================
Goal Selection Modal
============================ */

function openGoalModal(roomId = "", roomType = "sync") {
    const modal = document.getElementById("goalModal");
    const roomIdInput = document.getElementById("selectedRoomId");
    const goalSelectionForm = document.getElementById("goalSelectionForm");

    if (!modal || !roomIdInput || !goalSelectionForm) {
        console.error("Goal selection modal elements were not found.");
        return;
    }

    if (roomType === "async") {
        goalSelectionForm.action = goalSelectionForm.dataset.asyncAction;
        roomIdInput.disabled = true; // /joinAsyncRoom gets the room from the server.
    } else {
        goalSelectionForm.action = goalSelectionForm.dataset.syncAction;
        roomIdInput.disabled = false; // /joinRoom requires the selected room ID.
    }

    roomIdInput.value = roomId;

    goalSelectionForm.querySelectorAll('input[name="goalId"]').forEach((input) => {
        input.checked = false;
    });

    modal.classList.add("show");
    document.body.classList.add("modal-open");
}

function closeGoalModal() {
    const modal = document.getElementById("goalModal");
    if (modal) {
        modal.classList.remove("show");
        document.body.classList.remove("modal-open");
    }
}