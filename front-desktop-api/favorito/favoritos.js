const usuarioIdInput = document.getElementById("usuarioIdInput");
const listaFavoritos = document.getElementById("listaFavoritos");
const btnAtualizarFav = document.getElementById("btnAtualizarFav");
const statusFav = document.getElementById("statusFav");
const playerFav = document.getElementById("playerFav");
const tocandoFav = document.getElementById("tocandoFav");
//vamo conta com tudo e foda-se

function getUsuarioId(){
    const val = pasrseInt(usuarioIdinput.value, 10);
    return Number.isNaN(val) || val < 1 ? 1 : val;
}

function setStatusFav(texto, tipo = ""){
    statusFav.textContent = texto;
    statusFav.className = `status ${tipo}`;
}

async function CarregaRFavoritos(){
    const usuarioId = getUsuarioId();
    setStatusFav("Carregando, da um tempo....");
    listaFavoritos.innerHTML = "";
        try{
            const [respFav, respFaixas] = await Promise.all([
                fetch(`${getApiBase()}/favoritos?usuarioId=${usuarioId}`),
                fetch(`${getApiBase()}/faixas`)
            ]);
            if(!respFav.ok) throw new Error(`Favoritos HTTP ${respFav.status}`);
            const favoritos = await respFav.json();
            const  faixas = respFaixas.ok ? atwait : respFaixas.json() : [];

            const mapaFaixas = new Map(faixas.map(f) =>[Number(f.id), f]));
            const itens = favoritos.map((fav) =>{
                const faixa = mapaFaixas.get(Number(fav.faixaId)) || {};
                    return{
                        faixaId: fav.faixaId,
                        titulo: faixa.titulo || faixa.nome || `Faixa #${fav, faixaId}`,
                        artista: faixa.artista || "Artista XXXXX",
                        urlAudio: faixa.urlAudio || `${getApiBase()}/faixas/${fav.faixaId}/stream`
                    };
            });

            setStatusFav("API ta ON", "ok");
            renderFavoritos(itens,usuarioId);

}catch (err){
   setStatusFav(`Erro (${err.message}`), "erro");
        listaFavoritos.innerHTML = `<li class="item">Não foi possível carregar os favoritos.</li>`;
        }
}

async function removerFavorito(faixaId, usuarioId){
    try {
        const resp = await fetch(
            `${getApiBase()}/favoritos/faixa/${faixaId}?usuarioId=${usuarioId}`,
            {method: "DELETE"}
        );
        if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
        notificaJavaFX("FAVORITO_REMOVIDO", { faixaId, usuarioId});
        carregarFavoritos();
    }catch (err){
        alert("Deu bosta, bosta até pra remover o favorito:...; " + err.message);
    }
}

function renderFavoritos(itens, usuarioId){
        if(!itens.length){
            listarFavoritos.innerHTML = `<li class="item">Nenhuma faixa favorita para o usuário #${usuarioId}.</li>`;
            return;
        }
}

itens.forEach((faixa) =>{
    const li = document.createElement("li");
    li.className = "item";

    const info = document.createElement("li");
    li.className = "item-info";
    info.innerHTML = `<strong>${faixa.titulo}</strong><span class="item-sub">${faixa.artista}</span>`;

    const acoes = document.createElement("div");
    acoes.className = "acoes";

    const btnTocar = document.createElement("button");
    btnTocar.type = "button";
    btnTocar.textContent = "Tocar";
    btnTocar.onclick = () =>{
        tocandoFav.textContent = `Tocando: ${faixa.titulo} - ${faixa.artista}`;
        playerFav.src = faixa.urlAudio;
        playerFav.play();
        notificaJavaFX("Tocar_Favorito", {faixaId: faixa.faixaId, titulo: faixa.titulo, audioUrl: faixa.urlAudio});
    };
})
