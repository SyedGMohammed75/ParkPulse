(() => {
  const state = {
    view: "map",
    floor: 1,
    allSlots: [],
    floorSlots: [],
    rentals: [],
    history: [],
    mapSearch: "",
    dbFloor: "all",
    dbStatus: "all",
    dbSearch: "",
    historySearch: "",
    selectedSlotId: null,
    leafletMap: null,
    leafletMarker: null,
  };

  // ---------------- Utilities ----------------

  async function api(url, options = {}) {
    const res = await fetch(url, {
      headers: { "Content-Type": "application/json" },
      ...options,
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      throw new Error(data.error || `Request failed (${res.status})`);
    }
    return data;
  }

  function toast(message, type = "success") {
    const el = document.createElement("div");
    el.className = `toast ${type}`;
    el.textContent = message;
    document.getElementById("toastContainer").appendChild(el);
    setTimeout(() => el.remove(), 3800);
  }

  function escapeHtml(value) {
    return String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  // ---------------- Data Fetching ----------------

  async function refreshAll() {
    try {
      const [summaryRes, allSlotsRes, rentalsRes, historyRes] = await Promise.all([
        api("/api/floors/summary"),
        api("/api/slots?floor=all"),
        api("/api/rentals"),
        api(`/api/history?q=${encodeURIComponent(state.historySearch)}`),
      ]);

      state.allSlots = allSlotsRes.slots || [];
      state.floorSlots = state.allSlots.filter((s) => s.floor === state.floor);
      state.rentals = rentalsRes.rentals || [];
      state.history = historyRes.history || [];

      renderSummary(summaryRes);
      renderFloorMap();
      renderRentals();
      renderDatabase();
      renderHistory();

      if (state.selectedSlotId !== null) {
        const updated = state.allSlots.find((s) => s.slotId === state.selectedSlotId);
        if (updated) renderSlotModalBody(updated);
      }
    } catch (err) {
      toast(err.message, "error");
    }
  }

  // ---------------- Rendering ----------------

  function renderSummary(summary) {
    const t = summary.totals || {};
    document.getElementById("totTotal").textContent = t.total ?? 168;
    document.getElementById("totFree").textContent = t.free ?? 0;
    document.getElementById("totOccupied").textContent = t.occupied ?? 0;
    document.getElementById("totReserved").textContent = t.reserved ?? 0;
    document.getElementById("totRentals").textContent = t.rentals ?? 0;
    document.getElementById("totEv").textContent = t.charging ?? 0;

    (summary.floors || []).forEach((f) => {
      const badge = document.getElementById(`f${f.floor}-free`);
      if (badge) badge.textContent = `${f.free} free`;
    });
  }

  function slotMatchesSearch(slot, q) {
    if (!q) return true;
    const low = q.toLowerCase();
    return (
      (slot.code || "").toLowerCase().includes(low) ||
      (slot.slotName || "").toLowerCase().includes(low) ||
      (slot.vehicleNumber || "").toLowerCase().includes(low) ||
      (slot.ticketId || "").toLowerCase().includes(low) ||
      (slot.reserver || "").toLowerCase().includes(low) ||
      (slot.rentalOwner || "").toLowerCase().includes(low)
    );
  }

  function renderSlotCard(slot) {
    let statusClass = `status-${slot.status}`;
    if (slot.status === "FREE" && slot.slotType === "CHARGING") {
      statusClass = "status-CHARGING";
    }
    const q = state.mapSearch.trim();
    const matched = slotMatchesSearch(slot, q);
    const searchClass = q ? (matched ? "highlighted" : "dimmed") : "";

    const icon =
      slot.status === "OCCUPIED"
        ? "🚗"
        : slot.slotType === "CHARGING"
        ? "⚡"
        : slot.slotType === "RENTAL"
        ? "🏠"
        : "";

    let meta = slot.status;
    if (slot.status === "OCCUPIED") {
      meta = `${slot.vehicleNumber || ""} • ${slot.ticketId || ""}`;
    } else if (slot.status === "RESERVED") {
      meta = `By ${slot.reserver || "-"}`;
    } else if (slot.status === "RENTAL" || slot.slotType === "RENTAL") {
      meta = `$${Number(slot.rentalPrice || 0).toFixed(2)}/hr`;
    } else if (slot.slotType === "CHARGING") {
      meta = "EV Charging";
    }

    return `
      <button class="slot-card ${statusClass} ${searchClass}" data-slot-id="${slot.slotId}" title="${escapeHtml(slot.code)} — ${escapeHtml(slot.status)}">
        <div class="slot-top">
          <span>${escapeHtml(slot.code)}</span>
          <span>${icon}</span>
        </div>
        <div class="slot-meta">${escapeHtml(meta)}</div>
      </button>
    `;
  }

  function renderFloorMap() {
    const container = document.getElementById("floorBays");
    const slots = state.floorSlots;
    // 6 rows of 7 slots = 42 slots, grouped in 3 double-row bays with 2 driving lanes
    const bay1 = slots.slice(0, 14);
    const bay2 = slots.slice(14, 28);
    const bay3 = slots.slice(28);

    const laneHtml = (label) => `
      <div class="driving-lane">
        <span>➜</span>
        <span>${label}</span>
        <span>➜</span>
      </div>
    `;

    container.innerHTML = `
      <div class="bay-grid">${bay1.map(renderSlotCard).join("")}</div>
      ${laneHtml(`FLOOR ${state.floor} — NORTH DRIVING AISLE`)}
      <div class="bay-grid">${bay2.map(renderSlotCard).join("")}</div>
      ${laneHtml(`FLOOR ${state.floor} — SOUTH DRIVING AISLE`)}
      <div class="bay-grid">${bay3.map(renderSlotCard).join("")}</div>
    `;

    container.querySelectorAll(".slot-card").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = Number(btn.dataset.slotId);
        openSlotModal(id);
      });
    });
  }

  function renderRentals() {
    const select = document.getElementById("rentalSlotSelect");
    const freeSlots = state.allSlots.filter((s) => s.status === "FREE");
    const currentVal = select.value;
    select.innerHTML = freeSlots.length
      ? freeSlots
          .map(
            (s) =>
              `<option value="${s.slotId}">${escapeHtml(s.slotName)} (Floor ${s.floor})</option>`
          )
          .join("")
      : `<option value="">No free slots available</option>`;
    if (currentVal && freeSlots.some((s) => String(s.slotId) === currentVal)) {
      select.value = currentVal;
    }

    const tbody = document.getElementById("rentalsTableBody");
    if (!state.rentals.length) {
      tbody.innerHTML = `<tr><td colspan="7" style="color:var(--muted);text-align:center;">No active rental spaces yet.</td></tr>`;
      return;
    }

    tbody.innerHTML = state.rentals
      .map((r) => {
        const coords =
          r.latitude !== 0 || r.longitude !== 0
            ? `${Number(r.latitude).toFixed(4)}, ${Number(r.longitude).toFixed(4)}`
            : "Not set";
        return `
          <tr>
            <td><strong>${escapeHtml(r.slotName)}</strong></td>
            <td>Floor ${r.floor}</td>
            <td>${escapeHtml(r.rentalOwner || "-")}</td>
            <td>$${Number(r.rentalPrice || 0).toFixed(2)}/hr</td>
            <td>${escapeHtml(coords)}</td>
            <td><span class="pill pill-${escapeHtml(r.status)}">${escapeHtml(r.status)}</span></td>
            <td>
              <button class="btn btn-danger btn-sm remove-rental-btn" data-slot-id="${r.slotId}">Remove</button>
            </td>
          </tr>
        `;
      })
      .join("");

    tbody.querySelectorAll(".remove-rental-btn").forEach((btn) => {
      btn.addEventListener("click", async () => {
        try {
          await api(`/api/rentals/${btn.dataset.slotId}`, { method: "DELETE" });
          toast("Rental space removed");
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    });
  }

  function renderDatabase() {
    const tbody = document.getElementById("dbTableBody");
    const rows = state.allSlots.filter((s) => {
      if (state.dbFloor !== "all" && String(s.floor) !== state.dbFloor) return false;
      if (state.dbStatus !== "all" && s.status !== state.dbStatus) return false;
      return slotMatchesSearch(s, state.dbSearch.trim());
    });

    tbody.innerHTML = rows
      .map(
        (s) => `
        <tr class="clickable" data-slot-id="${s.slotId}">
          <td>${s.slotId}</td>
          <td>F${s.floor}</td>
          <td><strong>${escapeHtml(s.code)}</strong></td>
          <td><span class="pill pill-${escapeHtml(s.slotType)}">${escapeHtml(s.slotType)}</span></td>
          <td><span class="pill pill-${escapeHtml(s.status)}">${escapeHtml(s.status)}</span></td>
          <td>${escapeHtml(s.vehicleNumber || "-")}</td>
          <td>${escapeHtml(s.ticketId || "-")}</td>
          <td>${escapeHtml(s.reserver || "-")}</td>
          <td>${escapeHtml(s.paymentStatus || "-")}</td>
        </tr>
      `
      )
      .join("");

    tbody.querySelectorAll("tr.clickable").forEach((row) => {
      row.addEventListener("click", () => openSlotModal(Number(row.dataset.slotId)));
    });
  }

  function renderHistory() {
    const tbody = document.getElementById("historyTableBody");
    if (!state.history.length) {
      tbody.innerHTML = `<tr><td colspan="6" style="color:var(--muted);text-align:center;">No history records match the filter.</td></tr>`;
      return;
    }

    tbody.innerHTML = state.history
      .map(
        (h) => `
        <tr>
          <td>${escapeHtml(h.id)}</td>
          <td>#${escapeHtml(h.slotId)}</td>
          <td>${escapeHtml(h.vehicleNumber || "-")}</td>
          <td>${escapeHtml(h.ticketId || "-")}</td>
          <td><strong>${escapeHtml(h.action)}</strong></td>
          <td>${escapeHtml(h.timestamp)}</td>
        </tr>
      `
      )
      .join("");
  }

  // ---------------- Slot Action Modal ----------------

  function openSlotModal(slotId) {
    const slot = state.allSlots.find((s) => s.slotId === slotId);
    if (!slot) return;
    state.selectedSlotId = slotId;
    renderSlotModalBody(slot);
    document.getElementById("slotModalBackdrop").classList.remove("hidden");
  }

  function closeSlotModal() {
    state.selectedSlotId = null;
    document.getElementById("slotModalBackdrop").classList.add("hidden");
  }

  function renderSlotModalBody(slot) {
    document.getElementById("modalSlotTitle").textContent = `Slot ${slot.slotName}`;
    document.getElementById("modalSlotSubtitle").textContent =
      `Floor ${slot.floor} • ${slot.slotType} • ID #${slot.slotId}`;

    const body = document.getElementById("modalSlotBody");
    body.innerHTML = `
      <div class="detail-grid">
        <div><span>Status</span><strong>${escapeHtml(slot.status)}</strong></div>
        <div><span>Payment</span><strong>${escapeHtml(slot.paymentStatus || "PENDING")}</strong></div>
        <div><span>Vehicle</span><strong>${escapeHtml(slot.vehicleNumber || "-")}</strong></div>
        <div><span>Ticket ID</span><strong>${escapeHtml(slot.ticketId || "-")}</strong></div>
        <div><span>Reserver</span><strong>${escapeHtml(slot.reserver || "-")}</strong></div>
        <div><span>Rental Owner</span><strong>${escapeHtml(slot.rentalOwner || "-")}</strong></div>
      </div>

      ${
        !slot.status || slot.status === "FREE" || slot.status === "RESERVED"
          ? `
        <div class="action-box">
          <strong>Vehicle Entry</strong>
          <div class="action-inline">
            <input type="text" id="modalVehicleInput" placeholder="Vehicle number (e.g. KA01AB1234)">
            <button class="btn btn-success" id="btnEntry">Park</button>
          </div>
        </div>`
          : ""
      }

      ${
        slot.status === "OCCUPIED"
          ? `
        <div class="action-box">
          <strong>Vehicle Exit</strong>
          <div class="action-inline">
            <input type="text" id="modalTicketInput" placeholder="Ticket ID (e.g. ${escapeHtml(slot.ticketId || "")})">
            <button class="btn btn-danger" id="btnExit">Exit</button>
          </div>
          <div class="action-inline" style="margin-top:6px;">
            <button class="btn btn-ghost btn-sm" data-pay="PAID">Mark Paid</button>
            <button class="btn btn-ghost btn-sm" data-pay="LATER">Pay Later</button>
            <button class="btn btn-ghost btn-sm" data-pay="PENDING">Reset Pending</button>
          </div>
        </div>`
          : ""
      }

      ${
        slot.status === "FREE"
          ? `
        <div class="action-box">
          <strong>Reserve Slot</strong>
          <div class="action-inline">
            <input type="text" id="modalReserverInput" placeholder="Reserver name">
            <button class="btn btn-warning" id="btnReserve">Reserve</button>
          </div>
        </div>`
          : ""
      }

      ${
        slot.status === "RESERVED"
          ? `
        <div class="action-box">
          <button class="btn btn-ghost" id="btnRelease">Release Reservation</button>
        </div>`
          : ""
      }

      ${
        slot.status === "RENTAL"
          ? `
        <div class="action-box">
          <p style="margin:0;font-size:12px;color:var(--muted);">
            Listed for rent at <strong>$${Number(slot.rentalPrice || 0).toFixed(2)}/hr</strong> by <strong>${escapeHtml(slot.rentalOwner || "-")}</strong>.
          </p>
          <button class="btn btn-danger" id="btnRemoveRentalModal">Remove Rental Listing</button>
        </div>`
          : ""
      }
    `;

    const btnEntry = document.getElementById("btnEntry");
    if (btnEntry) {
      btnEntry.addEventListener("click", async () => {
        const vehicleNumber = document.getElementById("modalVehicleInput").value.trim();
        if (!vehicleNumber) return toast("Please enter a vehicle number", "error");
        try {
          const res = await api(`/api/slots/${slot.slotId}/entry`, {
            method: "POST",
            body: JSON.stringify({ vehicleNumber }),
          });
          toast(`Parked ${vehicleNumber} — Ticket: ${res.ticketId}`);
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    }

    const btnExit = document.getElementById("btnExit");
    if (btnExit) {
      btnExit.addEventListener("click", async () => {
        const ticketId = document.getElementById("modalTicketInput").value.trim();
        if (!ticketId) return toast("Please enter the ticket ID", "error");
        try {
          await api(`/api/slots/${slot.slotId}/exit`, {
            method: "POST",
            body: JSON.stringify({ ticketId }),
          });
          toast(`Slot ${slot.code} is now FREE`);
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    }

    body.querySelectorAll("[data-pay]").forEach((btn) => {
      btn.addEventListener("click", async () => {
        try {
          await api(`/api/slots/${slot.slotId}/payment`, {
            method: "POST",
            body: JSON.stringify({ paymentStatus: btn.dataset.pay }),
          });
          toast(`Payment updated to ${btn.dataset.pay}`);
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    });

    const btnReserve = document.getElementById("btnReserve");
    if (btnReserve) {
      btnReserve.addEventListener("click", async () => {
        const reserver = document.getElementById("modalReserverInput").value.trim();
        if (!reserver) return toast("Please enter a reserver name", "error");
        try {
          await api(`/api/slots/${slot.slotId}/reserve`, {
            method: "POST",
            body: JSON.stringify({ reserver }),
          });
          toast(`Reserved ${slot.code} for ${reserver}`);
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    }

    const btnRelease = document.getElementById("btnRelease");
    if (btnRelease) {
      btnRelease.addEventListener("click", async () => {
        try {
          await api(`/api/slots/${slot.slotId}/release`, { method: "POST", body: "{}" });
          toast(`Reservation released for ${slot.code}`);
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    }

    const btnRemoveRentalModal = document.getElementById("btnRemoveRentalModal");
    if (btnRemoveRentalModal) {
      btnRemoveRentalModal.addEventListener("click", async () => {
        try {
          await api(`/api/rentals/${slot.slotId}`, { method: "DELETE" });
          toast(`Removed rental listing for ${slot.code}`);
          refreshAll();
        } catch (err) {
          toast(err.message, "error");
        }
      });
    }
  }

  // ---------------- Leaflet Map Picker ----------------

  function initRentalMap() {
    if (state.leafletMap || typeof L === "undefined") return;
    const lat = Number(document.getElementById("rentalLat").value) || 28.6139;
    const lon = Number(document.getElementById("rentalLon").value) || 77.2090;

    state.leafletMap = L.map("rentalMap").setView([lat, lon], 11);
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
      attribution: "© OpenStreetMap contributors",
      maxZoom: 19,
    }).addTo(state.leafletMap);

    state.leafletMarker = L.marker([lat, lon]).addTo(state.leafletMap);
    state.leafletMap.on("click", (e) => {
      const clickedLat = e.latlng.lat.toFixed(4);
      const clickedLon = e.latlng.lng.toFixed(4);
      document.getElementById("rentalLat").value = clickedLat;
      document.getElementById("rentalLon").value = clickedLon;
      state.leafletMarker.setLatLng([e.latlng.lat, e.latlng.lng]);
    });
  }

  function updateRentalMapCoords(lat, lon) {
    document.getElementById("rentalLat").value = lat;
    document.getElementById("rentalLon").value = lon;
    if (state.leafletMap && state.leafletMarker) {
      state.leafletMap.setView([lat, lon], 12);
      state.leafletMarker.setLatLng([lat, lon]);
    }
  }

  // ---------------- Event Wiring ----------------

  document.querySelectorAll(".nav-tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      state.view = tab.dataset.view;
      document.querySelectorAll(".nav-tab").forEach((t) => t.classList.toggle("active", t === tab));
      document.querySelectorAll(".view").forEach((v) => v.classList.toggle("active", v.id === `view-${state.view}`));
      if (state.view === "rentals") {
        initRentalMap();
        setTimeout(() => state.leafletMap && state.leafletMap.invalidateSize(), 100);
      }
    });
  });

  document.querySelectorAll(".floor-pill").forEach((pill) => {
    pill.addEventListener("click", () => {
      state.floor = Number(pill.dataset.floor);
      document.querySelectorAll(".floor-pill").forEach((p) => p.classList.toggle("active", p === pill));
      state.floorSlots = state.allSlots.filter((s) => s.floor === state.floor);
      renderFloorMap();
    });
  });

  document.getElementById("mapSearch").addEventListener("input", (e) => {
    state.mapSearch = e.target.value;
    renderFloorMap();
  });

  document.getElementById("dbFloorFilter").addEventListener("change", (e) => {
    state.dbFloor = e.target.value;
    renderDatabase();
  });

  document.getElementById("dbStatusFilter").addEventListener("change", (e) => {
    state.dbStatus = e.target.value;
    renderDatabase();
  });

  document.getElementById("dbSearch").addEventListener("input", (e) => {
    state.dbSearch = e.target.value;
    renderDatabase();
  });

  let histTimer = null;
  document.getElementById("historySearch").addEventListener("input", (e) => {
    state.historySearch = e.target.value;
    clearTimeout(histTimer);
    histTimer = setTimeout(refreshAll, 200);
  });

  document.querySelectorAll(".quick-cities .chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      updateRentalMapCoords(Number(chip.dataset.lat), Number(chip.dataset.lon));
    });
  });

  document.getElementById("rentalForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const slotId = Number(document.getElementById("rentalSlotSelect").value);
    const owner = document.getElementById("rentalOwner").value.trim();
    const price = Number(document.getElementById("rentalPrice").value);
    const latitude = Number(document.getElementById("rentalLat").value);
    const longitude = Number(document.getElementById("rentalLon").value);
    if (!slotId || !owner) return toast("Please select a slot and enter an owner name", "error");
    try {
      await api("/api/rentals", {
        method: "POST",
        body: JSON.stringify({ slotId, owner, price, latitude, longitude }),
      });
      toast("Rental listing created");
      document.getElementById("rentalOwner").value = "";
      refreshAll();
    } catch (err) {
      toast(err.message, "error");
    }
  });

  document.getElementById("refreshBtn").addEventListener("click", refreshAll);
  document.getElementById("closeModalBtn").addEventListener("click", closeSlotModal);
  document.getElementById("slotModalBackdrop").addEventListener("click", (e) => {
    if (e.target.id === "slotModalBackdrop") closeSlotModal();
  });

  refreshAll();
  setInterval(refreshAll, 10000);
})();
