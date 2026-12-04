const apiUrlInput =document.getElementById("apiUrl");
const btnCarregar = document.getElementById("btnCarregar");
const listaFaixas = document.getElementById("btnCarregar");
const player = document.getElementById("player");
const statusEl = document.getElementById("status");

function setStatus(texto, tipo){
    statusEl.textContent = texto;
    statusEl.className = `status ${tipo || ""}`;
}
async function carregarAudios() {
    const url = apiUrlInput.value.trim();
    if(!url) return;
    setStatus("Conectando, guentai....", "");
    listaFaixas.innerHTML = "";
    try{
        const resp = await fetch(url);
        if(!resp.ok){
            throw new Error(`HTTP ${resp.status}`);
        }
        const dados = await resp.json();
        setStatus("Conectando, deu bom");
        if(!Array.isArray(dados) || dados.length === 0){
            listaFaixas.innerHTML = '<li class="item">Nenhuma faixa retornada,se fudeu....</li>';
            return;
        }
        dados.forEach((faixa)=>{
            const li = document.createElement("li");
            li.className = "item";
            const titulo = faixa.titulo || faixa.nome || `Faixa #${faixa.id ?? "?"}`;
            const audioUrl = faixa.urlAudio || faixa.streamUrl || "";
            const span = document.createElement("span");
            span.textContent = titulo;

            const btnPlay = document.createElement("button");
            btnPlay.type = "button";
            btnPlay.textContent = "Tocar";
            btnPlay.disable = !audioUrl;
            btnPlay.addEventListener("click", ()  =>{
                player.src = audioUrl;
                player.play();
            });
            li.append(span, btnPlay);
            listaFaixas.appendChild(li);
        });
    } catch (err){
        console.error(err);
        setStatus(`Erro: ${err.message}`, "Deu bosta");
        listarFaixas.innerHTML =  `<li class="item">Falha ao consultar o Spring Boot.</li>`;
    }
}
btnCarregar.addEventListener("click",carregarAudios);

window.onJavaFxEvent = (msg) =>{
    console.log("Essa porra veio do JAVAFX, vamo torce pra dar certo: ",msg);
};

const API_DEFAULT = window.location.startsWith("ifsp.edu.br.pandemonium_api")
    ? `${window.location.origin}/api`: "http//localhost:8080/api";

    function getApiBase(){
        return localStorage.getItem("ifsp.edu.br.pandemonium_api") || API_DEFAULT;
    }

    function setApiBase(novaUrl){
        const limpa = (novaUrl || "").trim().replace(/\/+$/, "");
        localStorage.setItem("ifsp.edu.br.pandemonium_api", limpa || API_DEFAULT);
    }

    function notificaJavaFX(acao, payload = {}){
            if(window.javaBridge && typeof window.javaBridge.recebEvento === "function"){
                window.javaBridge.recebEvento(acao, JSON.stringify(payload));
                return true;
            }
         return false;
    }

    window.onJavaFxEvent = (evento, dados) =>{
        console.log("[JavaFX -> Front]:", evento, dados);
        const banner = document.getElementById("javafxBanner");
            if(banner){
                banner.textContent = `Desktop JAVAFX conectado, deu certo essa pora!: ${evento}${dados ? `(${dados})` : ""}`;
                banner.classList.remove("hidden");
            }
    };