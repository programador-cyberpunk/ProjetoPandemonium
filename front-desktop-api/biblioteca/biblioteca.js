    const listaFaixas = document.getElementById("listaFaixas");
    const campoBusca = document.getElementById("campoBusca");
    const btnAtualizar = document.getElementById("btnAtualizar");
    const player = document.getElementById("player");
    const tocandoAgora = document.getElementById("tocandoAgora");
    const statusBib = document.getElementById("statusBib");

    let cacheFaixas = [];

    function setStatusBib(texto, tipo = "") {
        statusBib.textContent = texto;
        statusBib.className = `status ${tipo}`;
    }

    async function favoritarFaixa(faixaId, titulo) {
        try {
            const resp = await fetch(`${getApiBase()}/favoritos`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ usuarioId: 1, faixaId })
            });

            if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
            notificarJavaFX("FAVORITO_ADICIONADO", { faixaId, titulo });
            alert(`"${titulo}" adicionado aos seus favoritos.`);
        } catch (err) {
            alert("Erro ao favoritar: " + err.message);
        }
    }

    function renderizarFaixas(faixas) {
        listaFaixas.innerHTML = "";

        if (!Array.isArray(faixas) || faixas.length === 0) {
            listaFaixas.innerHTML = `<li class="item">Nenhuma faixa encontrada.</li>`;
            return;
        }

        faixas.forEach((faixa) => {
            const li = document.createElement("li");
            li.className = "item";

            const titulo = faixa.titulo || faixa.nome || `Faixa #${faixa.id}`;
            const artista = faixa.artista || "Artista";
            const audioUrl = faixa.urlAudio || `${getApiBase()}/faixas/${faixa.id}/stream`;

            const info = document.createElement("div");
            info.className = "item-info";
            info.innerHTML = `<strong>${titulo}</strong><span class="item-sub">${artista}</span>`;

            const acoes = document.createElement("div");
            acoes.className = "acoes";

            const btnTocar = document.createElement("button");
            btnTocar.type = "button";
            btnTocar.textContent = "Tocar";
            btnTocar.onclick = () => {
                tocandoAgora.textContent = `Tocando: ${titulo} - ${artista}`;
                player.src = audioUrl;
                player.play();
                notificarJavaFX("TOCAR_FAIXA", { id: faixa.id, titulo, audioUrl });
            };

            const btnFavoritar = document.createElement("button");
            btnFavoritar.type = "button";
            btnFavoritar.textContent = "Favoritar";
            btnFavoritar.className = "secundario";
            btnFavoritar.onclick = () => favoritarFaixa(faixa.id, titulo);

            acoes.append(btnTocar, btnFavoritar);
            li.append(info, acoes);
            listaFaixas.appendChild(li);
        });
    }

    async function carregarFaixas() {
        setStatusBib("Carregando, aguenta aí...");
        try {
            const resp = await fetch(`${getApiBase()}/faixas`);
            if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
            cacheFaixas = await resp.json();
            setStatusBib("API ON", "ok");
            aplicarFiltro();
        } catch (err) {
            setStatusBib("API OFFLINE", "erro");
            listaFaixas.innerHTML = `<li class="item">Erro ao buscar ${getApiBase()}/faixas (${err.message}).</li>`;
        }
    }

    function aplicarFiltro() {
        const termo = campoBusca.value.toLowerCase().trim();
        const filtradas = cacheFaixas.filter((f) => {
            const t = (f.titulo || f.nome || "").toLowerCase();
            const a = (f.artista || "").toLowerCase();
            return t.includes(termo) || a.includes(termo);
        });
        renderizarFaixas(filtradas);
    }

    campoBusca.addEventListener("input", aplicarFiltro);
    btnAtualizar.addEventListener("click", carregarFaixas);
    carregarFaixas();