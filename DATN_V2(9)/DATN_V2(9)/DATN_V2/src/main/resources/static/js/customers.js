// src/main/resources/static/js/customers.js
(function () {
    const $ = (s, r = document) => r.querySelector(s);
    const $$ = (s, r = document) => Array.from(r.querySelectorAll(s));

    // ====== MODAL ======
    function ensureDialog() {
        if ($("#kh-modal")) return;
        const backdrop = document.createElement("div");
        backdrop.id = "kh-backdrop";
        backdrop.style.cssText =
            "position:fixed;inset:0;background:rgba(0,0,0,.5);display:none;z-index:9998;";

        const modal = document.createElement("div");
        modal.id = "kh-modal";
        modal.setAttribute("role", "dialog");
        modal.setAttribute("aria-modal", "true");
        modal.style.cssText =
            "position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);background:#fff;width:min(900px,94vw);max-height:85vh;overflow:auto;border-radius:12px;box-shadow:0 10px 30px rgba(0,0,0,.2);display:none;z-index:9999;";

        modal.innerHTML = `
      <header style="padding:14px 16px;border-bottom:1px solid #eee;font-weight:600;display:flex;justify-content:space-between;align-items:center">
        <span id="kh-modal-title">Form</span>
        <button id="kh-modal-close" class="btn btn--ghost">✕</button>
      </header>
      <div id="kh-modal-body" style="padding:16px"></div>
    `;
        document.body.append(backdrop, modal);

        $("#kh-modal-close").addEventListener("click", closeModal);
        backdrop.addEventListener("click", closeModal);
    }

    function openModal(title, html) {
        ensureDialog();
        $("#kh-modal-title").textContent = title;
        $("#kh-modal-body").innerHTML = html;
        $("#kh-backdrop").style.display = "block";
        $("#kh-modal").style.display = "block";
        const form = $("#kh-modal-body form");
        if (form) hookFormSubmit(form);
    }

    function closeModal() {
        const body = $("#kh-modal-body");
        if (body) body.innerHTML = "";
        const bd = $("#kh-backdrop"),
            md = $("#kh-modal");
        if (bd) bd.style.display = "none";
        if (md) md.style.display = "none";
    }

    async function openAdd() {
        const res = await fetch("/khach-hang/new", {
            headers: { "X-Requested-With": "fetch" },
        });
        openModal("Thêm khách hàng", await res.text());
    }

    async function openEdit(id) {
        const res = await fetch(`/khach-hang/${id}/edit`, {
            headers: { "X-Requested-With": "fetch" },
        });
        openModal("Sửa khách hàng", await res.text());
    }

    function hookFormSubmit(form) {
        form.addEventListener("submit", async (e) => {
            e.preventDefault();
            const action = form.getAttribute("action");
            let method = (form.getAttribute("method") || "POST").toUpperCase();
            const fd = new FormData(form);

            // Nếu có hidden _method=put thì dùng PUT thật
            const override = (
                form.querySelector('input[name="_method"]')?.value || ""
            ).toUpperCase();
            if (override === "PUT") {
                method = "PUT";
                fd.delete("_method");
            }

            const r = await fetch(action, { method, body: fd });
            if (r.ok) {
                closeModal();
                location.reload();
            } else {
                const msg = await r.text();
                alert("Lỗi: " + msg);
            }
        });
    }

    // ====== COLUMN PICKER ======
    const STORAGE_KEY = "kh_columns_v1";

    function getDefaultPrefs() {
        const prefs = {};
        $$("#columns-menu input[type=checkbox]").forEach((cb) => {
            const col = cb.getAttribute("data-col");
            prefs[col] = cb.checked;
        });
        return prefs;
    }

    function loadPrefs() {
        try {
            const raw = localStorage.getItem(STORAGE_KEY);
            if (!raw) return null;
            return JSON.parse(raw);
        } catch {
            return null;
        }
    }

    function savePrefs(prefs) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(prefs));
    }

    function applyPrefs(prefs) {
        $$("#columns-menu input[type=checkbox]").forEach((cb) => {
            const col = cb.getAttribute("data-col");
            if (col in prefs) cb.checked = !!prefs[col];
            const show = cb.checked;
            const cells = $$(".col-" + col);
            cells.forEach((el) => {
                if (show) el.classList.remove("col-hidden");
                else el.classList.add("col-hidden");
            });
        });
    }

    function initColumnPicker() {
        const menu = $("#columns-menu");
        const btn = $("#toggle-columns");
        if (!menu || !btn) return;

        // Toggle menu
        btn.addEventListener("click", () => {
            menu.classList.toggle("hidden");
        });
        document.addEventListener("click", (e) => {
            if (!menu.contains(e.target) && e.target !== btn) {
                menu.classList.add("hidden");
            }
        });

        const prefs = loadPrefs() || getDefaultPrefs();
        applyPrefs(prefs);

        $$("#columns-menu input[type=checkbox]").forEach((cb) => {
            cb.addEventListener("change", () => {
                const col = cb.getAttribute("data-col");
                prefs[col] = cb.checked;
                savePrefs(prefs);
                const cells = $$(".col-" + col);
                cells.forEach((el) => {
                    if (cb.checked) el.classList.remove("col-hidden");
                    else el.classList.add("col-hidden");
                });
            });
        });
    }

    // ====== INIT ======
    document.addEventListener("DOMContentLoaded", () => {
        const addBtn = document.getElementById("btn-open-drawer");
        if (addBtn) addBtn.addEventListener("click", openAdd);

        const rows = document.getElementById("kh-rows");
        if (rows) {
            rows.addEventListener("click", (e) => {
                const t = e.target.closest(".js-edit");
                if (t) {
                    const id =
                        t.getAttribute("data-id") || t.closest("tr")?.getAttribute("data-id");
                    if (id) openEdit(id);
                }
            });

            rows.addEventListener("submit", async (e) => {
                const form = e.target;
                if (form.classList.contains("js-delete-form")) {
                    e.preventDefault();
                    if (!confirm("Xoá khách hàng này?")) return;
                    const action = form.getAttribute("action");
                    const r = await fetch(action, { method: "POST" });
                    if (r.ok) location.reload();
                    else alert("Xoá thất bại");
                }
            });
        }

        initColumnPicker();
    });
})();
