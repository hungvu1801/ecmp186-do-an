(function () {
    "use strict";

    const form = document.getElementById("epForm");
    if (!form) return;

    const toastEl = document.getElementById("epToast");
    let toastTimer = null;

    function showToast(message, isError) {
        if (!toastEl) return;
        toastEl.textContent = message;
        toastEl.classList.toggle("is-error", Boolean(isError));
        toastEl.hidden = false;
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () {
            toastEl.hidden = true;
        }, 3200);
    }

    // Snapshot initial form state for Cancel / Reset
    const initialState = captureState();

    function captureState() {
        const nameInput = document.getElementById("epName");
        const emailInput = document.getElementById("epEmail");
        const daySel = document.getElementById("epBirthDay");
        const monthSel = document.getElementById("epBirthMonth");
        const yearSel = document.getElementById("epBirthYear");
        const selectedGroups = {};
        form.querySelectorAll("[data-ep-single]").forEach(function (group) {
            const active = group.querySelector(".is-selected");
            selectedGroups[group.dataset.epSingle] = active ? active.dataset.value : null;
        });
        const tagsHtml = document.getElementById("epTags")?.innerHTML || "";
        const photosHtml = document.getElementById("epPhotoGrid")?.innerHTML || "";
        return {
            name: nameInput ? nameInput.value : "",
            email: emailInput ? emailInput.value : "",
            day: daySel ? daySel.value : "",
            month: monthSel ? monthSel.value : "",
            year: yearSel ? yearSel.value : "",
            groups: selectedGroups,
            tagsHtml: tagsHtml,
            photosHtml: photosHtml
        };
    }

    function restoreState(state) {
        const nameInput = document.getElementById("epName");
        const emailInput = document.getElementById("epEmail");
        const daySel = document.getElementById("epBirthDay");
        const monthSel = document.getElementById("epBirthMonth");
        const yearSel = document.getElementById("epBirthYear");
        if (nameInput) nameInput.value = state.name;
        if (emailInput) emailInput.value = state.email;
        if (daySel) daySel.value = state.day;
        if (monthSel) monthSel.value = state.month;
        if (yearSel) yearSel.value = state.year;

        form.querySelectorAll("[data-ep-single]").forEach(function (group) {
            const key = group.dataset.epSingle;
            const target = state.groups[key];
            group.querySelectorAll("button").forEach(function (btn) {
                const on = btn.dataset.value === target;
                btn.classList.toggle("is-selected", on);
                btn.setAttribute("aria-pressed", String(on));
            });
        });

        const tagsContainer = document.getElementById("epTags");
        if (tagsContainer) tagsContainer.innerHTML = state.tagsHtml;
        const photoGrid = document.getElementById("epPhotoGrid");
        if (photoGrid) photoGrid.innerHTML = state.photosHtml;
        updatePhotoHint();
    }

    // 1. Generic toast triggers (info icon, nav tools, placeholders)
    document.addEventListener("click", function (event) {
        const trigger = event.target.closest("[data-ep-toast]");
        if (!trigger) return;
        event.preventDefault();
        showToast(trigger.getAttribute("data-ep-toast"));
    });

    // 2. Single-select pills & Looking for goal cards
    form.addEventListener("click", function (event) {
        const btn = event.target.closest("[data-ep-single] button");
        if (!btn) return;
        const group = btn.closest("[data-ep-single]");
        group.querySelectorAll("button").forEach(function (item) {
            const selected = item === btn;
            item.classList.toggle("is-selected", selected);
            item.setAttribute("aria-pressed", String(selected));
        });
    });

    // 3. Modals helper (Choose Interests & Premium Benefits)
    function openModal(id) {
        const modal = document.getElementById(id);
        if (!modal) return;
        modal.classList.add("is-open");
        modal.setAttribute("aria-hidden", "false");
        document.body.style.overflow = "hidden";
    }

    function closeModal(id) {
        const modal = document.getElementById(id);
        if (!modal) return;
        modal.classList.remove("is-open");
        modal.setAttribute("aria-hidden", "true");
        if (!document.querySelector(".ep-modal.is-open")) {
            document.body.style.overflow = "";
        }
    }

    document.addEventListener("click", function (event) {
        const closer = event.target.closest("[data-ep-close]");
        if (closer) {
            closeModal(closer.getAttribute("data-ep-close"));
        }
    });

    document.addEventListener("keydown", function (event) {
        if (event.key !== "Escape") return;
        document.querySelectorAll(".ep-modal.is-open").forEach(function (modal) {
            closeModal(modal.id);
        });
    });

    // 4. Interests tags & Choose Interests Modal (2:5975)
    const tagsContainer = document.getElementById("epTags");
    const modalTagGrid = document.getElementById("epModalTagGrid");
    const modalCount = document.getElementById("epModalSelectedCount");
    const interestSearch = document.getElementById("epInterestSearch");
    const applyInterestsBtn = document.getElementById("epApplyInterests");

    function updateModalCount() {
        if (!modalTagGrid || !modalCount) return;
        const count = modalTagGrid.querySelectorAll(".ep-modal-tag.is-selected").length;
        modalCount.textContent = count + (count === 1 ? " interest selected" : " interests selected");
    }

    if (tagsContainer) {
        tagsContainer.addEventListener("click", function (event) {
            if (event.target.closest("#epOpenInterests")) {
                updateModalCount();
                openModal("epInterestsModal");
                if (interestSearch) {
                    interestSearch.value = "";
                    filterModalTags("");
                    interestSearch.focus();
                }
                return;
            }
            const removeBtn = event.target.closest(".ep-tag-x");
            if (removeBtn) {
                const tag = removeBtn.closest(".ep-tag");
                if (tag) {
                    const label = tag.getAttribute("data-interest-label");
                    tag.remove();
                    if (modalTagGrid && label) {
                        const match = modalTagGrid.querySelector('.ep-modal-tag[data-label="' + CSS.escape(label) + '"]');
                        if (match) {
                            match.classList.remove("is-selected");
                            match.setAttribute("aria-pressed", "false");
                        }
                    }
                    showToast("Removed " + (label || "interest"));
                }
            }
        });
    }

    if (modalTagGrid) {
        modalTagGrid.addEventListener("click", function (event) {
            const tagBtn = event.target.closest(".ep-modal-tag");
            if (!tagBtn) return;
            const next = !tagBtn.classList.contains("is-selected");
            tagBtn.classList.toggle("is-selected", next);
            tagBtn.setAttribute("aria-pressed", String(next));
            updateModalCount();
        });
    }

    function filterModalTags(query) {
        if (!modalTagGrid) return;
        const q = query.trim().toLowerCase();
        modalTagGrid.querySelectorAll(".ep-modal-tag").forEach(function (btn) {
            const label = (btn.dataset.label || "").toLowerCase();
            btn.hidden = q.length > 0 && label.indexOf(q) === -1;
        });
    }

    if (interestSearch) {
        interestSearch.addEventListener("input", function () {
            filterModalTags(interestSearch.value);
        });
    }

    if (applyInterestsBtn && tagsContainer && modalTagGrid) {
        applyInterestsBtn.addEventListener("click", function () {
            const addBtn = tagsContainer.querySelector("#epOpenInterests");
            const existingLabels = new Set();
            tagsContainer.querySelectorAll(".ep-tag").forEach(function (el) {
                existingLabels.add((el.getAttribute("data-interest-label") || "").toLowerCase());
            });

            let added = 0;
            modalTagGrid.querySelectorAll(".ep-modal-tag.is-selected").forEach(function (btn) {
                const label = btn.dataset.label;
                if (!label || existingLabels.has(label.toLowerCase())) return;
                const imgEl = btn.querySelector("img");
                const icon = imgEl ? imgEl.getAttribute("src") : btn.dataset.icon;
                const chip = document.createElement("span");
                chip.className = "ep-tag";
                chip.setAttribute("data-interest-label", label);

                const img = document.createElement("img");
                img.src = icon;
                img.alt = "";
                chip.appendChild(img);

                const text = document.createElement("span");
                text.textContent = label;
                chip.appendChild(text);

                const remove = document.createElement("button");
                remove.type = "button";
                remove.className = "ep-tag-x";
                remove.setAttribute("aria-label", "Remove " + label);
                const xImg = document.createElement("img");
                xImg.src = "/img/edit-profile/interest-close.svg";
                xImg.setAttribute("width", "8.17");
                xImg.setAttribute("height", "8.17");
                xImg.alt = "";
                remove.appendChild(xImg);
                chip.appendChild(remove);

                tagsContainer.insertBefore(chip, addBtn);
                added += 1;
            });

            closeModal("epInterestsModal");
            showToast(added > 0 ? "Added " + added + " interest" + (added > 1 ? "s" : "") : "Interests updated");
        });
    }

    // 5. Photos 6-slot grid preview (add & remove locally)
    const photoGrid = document.getElementById("epPhotoGrid");
    const photoInput = document.getElementById("epPhotoInput");
    const photoHint = document.getElementById("epPhotoHint");
    let pendingSlot = null;

    function updatePhotoHint() {
        if (!photoGrid || !photoHint) return;
        const filled = photoGrid.querySelectorAll(".ep-slot.is-filled").length;
        if (filled < 2) {
            photoHint.textContent = "Add at least 2 photos to stand out.";
        } else {
            photoHint.textContent = filled + " of 6 photos uploaded.";
        }
    }

    if (photoGrid && photoInput) {
        photoGrid.addEventListener("click", function (event) {
            const addBtn = event.target.closest(".ep-photo-add");
            if (addBtn) {
                pendingSlot = addBtn.closest(".ep-slot");
                photoInput.value = "";
                photoInput.click();
                return;
            }
            const removeBtn = event.target.closest(".ep-photo-remove");
            if (removeBtn) {
                const slot = removeBtn.closest(".ep-slot");
                if (!slot) return;
                slot.classList.remove("is-filled");
                slot.innerHTML =
                    '<button type="button" class="ep-photo-add" aria-label="Add photo">' +
                    '<img src="/img/edit-profile/photo-add.svg" width="17.5" height="17.5" alt="">' +
                    "</button>";
                updatePhotoHint();
                showToast("Photo removed");
            }
        });

        photoInput.addEventListener("change", function () {
            const file = photoInput.files && photoInput.files[0];
            if (!file || !pendingSlot) return;
            const reader = new FileReader();
            reader.onload = function (loadEvent) {
                pendingSlot.classList.add("is-filled");
                pendingSlot.innerHTML = "";

                const img = document.createElement("img");
                img.className = "ep-photo";
                img.src = String(loadEvent.target.result);
                img.alt = "Uploaded profile photo";
                pendingSlot.appendChild(img);

                const remove = document.createElement("button");
                remove.type = "button";
                remove.className = "ep-photo-remove";
                remove.setAttribute("aria-label", "Remove photo");
                const xImg = document.createElement("img");
                xImg.src = "/img/edit-profile/photo-remove.svg";
                xImg.setAttribute("width", "24.17");
                xImg.setAttribute("height", "24.17");
                xImg.alt = "";
                remove.appendChild(xImg);
                pendingSlot.appendChild(remove);

                pendingSlot = null;
                updatePhotoHint();
                showToast("Photo added (local preview)");
            };
            reader.readAsDataURL(file);
        });
    }

    // 6. Premium plan cards & Benefits modal (2:6097)
    const plansContainer = document.getElementById("epPlans");
    const openBenefitsBtn = document.getElementById("epOpenBenefits");

    function selectPlan(variant, notify) {
        if (!plansContainer) return;
        let selectedName = variant;
        plansContainer.querySelectorAll(".ep-plan").forEach(function (card) {
            const match = card.dataset.planVariant === variant;
            card.classList.toggle("is-selected", match);
            card.setAttribute("aria-pressed", String(match));
            if (match && card.dataset.planName) {
                selectedName = card.dataset.planName;
            }
        });
        if (notify) {
            showToast("Selected plan: " + selectedName);
        }
    }

    if (plansContainer) {
        plansContainer.addEventListener("click", function (event) {
            const card = event.target.closest(".ep-plan");
            if (!card) return;
            selectPlan(card.dataset.planVariant, true);
        });
    }

    if (openBenefitsBtn) {
        openBenefitsBtn.addEventListener("click", function () {
            openModal("epBenefitsModal");
        });
    }

    document.querySelectorAll("[data-select-plan]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const variant = btn.getAttribute("data-select-plan");
            selectPlan(variant, true);
            closeModal("epBenefitsModal");
        });
    });

    // 7. Form Submit (Save Changes) & Cancel
    form.addEventListener("submit", function (event) {
        event.preventDefault();
        const nameInput = document.getElementById("epName");
        const emailInput = document.getElementById("epEmail");
        const name = nameInput ? nameInput.value.trim() : "";
        const email = emailInput ? emailInput.value.trim() : "";

        if (!name) {
            showToast("Please enter your name.", true);
            if (nameInput) nameInput.focus();
            return;
        }
        if (!email || email.indexOf("@") === -1) {
            showToast("Please enter a valid email address.", true);
            if (emailInput) emailInput.focus();
            return;
        }
        showToast("Profile changes saved (preview mode — backend unchanged).");
    });

    const cancelBtn = document.getElementById("epCancelBtn");
    if (cancelBtn) {
        cancelBtn.addEventListener("click", function () {
            restoreState(initialState);
            showToast("Changes discarded.");
        });
    }
})();
