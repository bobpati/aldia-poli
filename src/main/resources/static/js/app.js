function activarMenu() {
    const boton = document.querySelector("[data-menu]");
    if (!boton) return;

    const menu = document.getElementById(boton.getAttribute("aria-controls"));
    const movil = window.matchMedia("(max-width: 860px)");

    function mostrar(abierto) {
        menu.classList.toggle("menu-abierto", abierto);
        boton.setAttribute("aria-expanded", String(abierto));
        boton.setAttribute("aria-label", abierto ? "Cerrar menú" : "Abrir menú");
    }

    menu.classList.add("menu-adaptable");
    boton.hidden = false;
    boton.addEventListener("click", () => mostrar(boton.getAttribute("aria-expanded") === "false"));
    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape" && movil.matches && boton.getAttribute("aria-expanded") === "true") {
            mostrar(false);
            boton.focus();
        }
    });
    movil.addEventListener("change", () => mostrar(false));
}

function normalizar(texto) {
    return (texto || "").normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLocaleLowerCase("es").trim();
}

function activarFiltros() {
    for (const grupo of document.querySelectorAll("[data-filtro]")) {
        const controles = grupo.querySelector("[data-filtro-controles]");
        const buscador = controles.querySelector("input[type='search']");
        const opciones = [...controles.querySelectorAll("[data-opcion]")];
        const elementos = [...grupo.querySelectorAll("[data-filtro-elemento]")];
        const contador = grupo.querySelector("[data-filtro-contador]");
        const vacio = grupo.querySelector("[data-filtro-vacio]");
        let seleccion = "todos";

        function actualizar() {
            const terminos = normalizar(buscador?.value).split(/\s+/);
            let visibles = 0;
            for (const elemento of elementos) {
                const estado = elemento.dataset.estado;
                const texto = normalizar(elemento.dataset.busqueda);
                const coincide = (seleccion === "todos" || estado === seleccion)
                    && terminos.every((termino) => texto.includes(termino));
                elemento.hidden = !coincide;
                if (coincide) visibles++;
            }
            for (const opcion of opciones) {
                opcion.setAttribute("aria-pressed", String(opcion.dataset.opcion === seleccion));
            }
            if (contador) contador.textContent = visibles === 1 ? "1 resultado" : visibles + " resultados";
            vacio.hidden = visibles !== 0;
        }

        for (const opcion of opciones) {
            opcion.addEventListener("click", () => {
                seleccion = opcion.dataset.opcion;
                actualizar();
            });
        }
        buscador?.addEventListener("input", actualizar);
        vacio.querySelector("button").addEventListener("click", () => {
            seleccion = "todos";
            if (buscador) buscador.value = "";
            actualizar();
            (buscador || opciones[0]).focus();
        });

        controles.hidden = false;
        actualizar();
    }
}

function activarVisibilidadDeClave() {
    for (const boton of document.querySelectorAll("[data-ver-clave]")) {
        const campo = document.getElementById(boton.getAttribute("aria-controls"));
        boton.hidden = false;
        boton.addEventListener("click", () => {
            const visible = campo.type === "password";
            campo.type = visible ? "text" : "password";
            boton.textContent = visible ? "Ocultar" : "Mostrar";
        });
    }
}

activarMenu();
activarFiltros();
activarVisibilidadDeClave();
