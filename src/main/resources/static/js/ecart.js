// ECart interactive UI behaviors
document.addEventListener("DOMContentLoaded", () => {
    initHeroCarousel();
    initPaymentSelector();
    initAutoDismissToast();
    initCardFormatting();
});

function initHeroCarousel() {
    const slides = document.querySelectorAll(".ec-hero-slide");
    const dots = document.querySelectorAll(".ec-hero-dot");
    if (slides.length === 0) return;

    let current = 0;
    let timer = null;

    function showSlide(index) {
        current = (index + slides.length) % slides.length;
        slides.forEach((s, i) => s.classList.toggle("active", i === current));
        dots.forEach((d, i) => d.classList.toggle("active", i === current));
    }

    function startAuto() {
        stopAuto();
        timer = setInterval(() => showSlide(current + 1), 5500);
    }

    function stopAuto() {
        if (timer) clearInterval(timer);
    }

    const prev = document.querySelector(".ec-hero-prev");
    const next = document.querySelector(".ec-hero-next");
    if (prev) prev.addEventListener("click", () => { showSlide(current - 1); startAuto(); });
    if (next) next.addEventListener("click", () => { showSlide(current + 1); startAuto(); });
    dots.forEach((dot, i) => dot.addEventListener("click", () => { showSlide(i); startAuto(); }));

    startAuto();
}

function initPaymentSelector() {
    const options = document.querySelectorAll(".ec-pay-option");
    if (options.length === 0) return;

    function sync() {
        options.forEach(opt => {
            const radio = opt.querySelector("input[type='radio']");
            opt.classList.toggle("selected", radio && radio.checked);
        });
    }

    options.forEach(opt => {
        opt.addEventListener("click", () => {
            const radio = opt.querySelector("input[type='radio']");
            if (radio) {
                radio.checked = true;
                sync();
            }
        });
    });

    document.querySelectorAll(".ec-upi-chip").forEach(chip => {
        chip.addEventListener("click", (e) => {
            e.stopPropagation();
            const input = document.getElementById("upiIdInput");
            if (input) {
                const base = (input.value.split("@")[0] || "name").trim();
                input.value = base + chip.dataset.suffix;
                input.focus();
            }
        });
    });

    sync();
}

function initAutoDismissToast() {
    const toast = document.querySelector(".ec-toast");
    if (!toast) return;
    setTimeout(() => {
        toast.style.transition = "opacity 0.35s ease, transform 0.35s ease";
        toast.style.opacity = "0";
        toast.style.transform = "translateY(14px)";
        setTimeout(() => toast.remove(), 400);
    }, 4200);
}

function initCardFormatting() {
    const cardInput = document.getElementById("cardNumberInput");
    if (cardInput) {
        cardInput.addEventListener("input", () => {
            const digits = cardInput.value.replace(/\D/g, "").slice(0, 16);
            cardInput.value = digits.replace(/(\d{4})(?=\d)/g, "$1 ");
        });
    }

    const expInput = document.getElementById("cardExpiryInput");
    if (expInput) {
        expInput.addEventListener("input", () => {
            const digits = expInput.value.replace(/\D/g, "").slice(0, 4);
            expInput.value = digits.length > 2 ? digits.slice(0, 2) + "/" + digits.slice(2) : digits;
        });
    }
}

function scrollToTopSmooth() {
    window.scrollTo({ top: 0, behavior: "smooth" });
}
