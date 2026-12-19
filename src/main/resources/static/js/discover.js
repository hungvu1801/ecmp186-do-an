(function () {
    "use strict";

    var card = document.getElementById("discoverCard");
    if (!card) return;

    var body = document.body;
    var likeBtn = card.querySelector('[data-action="like"]');
    var nopeBtn = card.querySelector('[data-action="nope"]');
    var rewindBtn = card.querySelector('[data-action="rewind"]');

    var DRAG_THRESHOLD = 48;
    var CLICK_SLOP = 6;
    var startX = null;
    var baseX = 0;
    var currentState = "idle";

    function setState(next) {
        currentState = next;
        card.dataset.state = next;
        card.classList.toggle("is-like", next === "like");
        card.classList.toggle("is-nope", next === "nope");
        body.classList.toggle("is-like", next === "like");
        body.classList.toggle("is-nope", next === "nope");

        if (likeBtn) likeBtn.setAttribute("aria-pressed", String(next === "like"));
        if (nopeBtn) nopeBtn.setAttribute("aria-pressed", String(next === "nope"));
    }

    function toggleState(target) {
        setState(currentState === target ? "idle" : target);
    }

    if (likeBtn) {
        likeBtn.addEventListener("click", function () {
            toggleState("like");
        });
    }

    if (nopeBtn) {
        nopeBtn.addEventListener("click", function () {
            toggleState("nope");
        });
    }

    if (rewindBtn) {
        rewindBtn.addEventListener("click", function () {
            setState("idle");
        });
    }

    card.addEventListener("pointerdown", function (e) {
        if (e.target.closest("button")) return;
        startX = e.clientX;
        baseX = currentState === "like" ? 64 : currentState === "nope" ? -48 : 0;
        card.classList.add("is-dragging");
        card.setPointerCapture(e.pointerId);
    });

    card.addEventListener("pointermove", function (e) {
        if (startX === null) return;
        var totalX = baseX + (e.clientX - startX);
        var deg = Math.max(-12, Math.min(12, totalX / 10));
        card.style.transform = "translateX(" + totalX + "px) rotate(" + deg + "deg)";

        var preview = totalX > DRAG_THRESHOLD ? "like" : totalX < -DRAG_THRESHOLD ? "nope" : "idle";
        card.classList.toggle("is-like", preview === "like");
        card.classList.toggle("is-nope", preview === "nope");
        body.classList.toggle("is-like", preview === "like");
        body.classList.toggle("is-nope", preview === "nope");
    });

    function endDrag(e) {
        if (startX === null) return;
        var dx = e.clientX - startX;
        var totalX = baseX + dx;
        startX = null;
        card.classList.remove("is-dragging");
        card.style.transform = "";

        if (Math.abs(dx) < CLICK_SLOP) {
            setState(currentState);
            return;
        }

        if (totalX > DRAG_THRESHOLD) {
            setState("like");
        } else if (totalX < -DRAG_THRESHOLD) {
            setState("nope");
        } else {
            setState("idle");
        }
    }

    card.addEventListener("pointerup", endDrag);
    card.addEventListener("pointercancel", endDrag);

    document.addEventListener("keydown", function (e) {
        if (e.key === "ArrowRight") {
            setState("like");
        } else if (e.key === "ArrowLeft") {
            setState("nope");
        } else if (e.key === "Escape") {
            setState("idle");
        }
    });
})();
