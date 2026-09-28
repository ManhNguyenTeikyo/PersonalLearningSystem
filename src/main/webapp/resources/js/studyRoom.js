console.log("studyRoom.js loaded");


window.addEventListener("load", function() {
	const statusSwitch = document.getElementById("statusSwitch");
	const studyButton = document.getElementById("studyButton");
	const breakButton = document.getElementById("breakButton");

	studyButton.addEventListener("click", function() {

		statusSwitch.classList.remove("break");

		studyButton.classList.add("active");
		breakButton.classList.remove("active");

		console.log("Study");
	});

	breakButton.addEventListener("click", function() {

		statusSwitch.classList.add("break");

		breakButton.classList.add("active");
		studyButton.classList.remove("active");

		console.log("Break");
	});

	const drawerButton = document.getElementById("drawerButton");
	const closeDrawer = document.getElementById("closeDrawer");
	const drawer = document.getElementById("memberDrawer");
	const overlay = document.getElementById("drawerOverlay");


	console.log({
		drawerButton,
		closeDrawer,
		drawer,
		overlay
	});



	if (!drawerButton) {
		console.error("drawerButton not found");
		return;
	}


	drawerButton.addEventListener("click", function() {

		console.log("hamburger clicked");


		drawer.classList.add("active");

		overlay.classList.add("active");


	});



	closeDrawer.addEventListener("click", function() {

		drawer.classList.remove("active");

		overlay.classList.remove("active");

	});



	overlay.addEventListener("click", function() {

		drawer.classList.remove("active");

		overlay.classList.remove("active");

	});



});