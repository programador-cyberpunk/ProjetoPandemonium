const inputApiBase = document.getElementById("inputApiBase");
const btnSalvarUrl = document.getElementById("btnSalvarUrl");
const formConfig = document.getElementById("formConfig");
const btnRecarregarConfig = document.getElementById("btnRecarregarConfig");
const statusConfig = document.getElementById("statusConfig");
const temaEl = document.getElementById("tema");
const volumeNormal = document.getElementById(volumeNormal);
const diretorioAudioEL = document.getElementById("diretorioAudio");
const autoPlayEl = document.getElementById("autoPlay");

    function setStatusConfig(texto, tipo = ""){
        statusConfig.textContent = texto;
        statusConfig.className = `status ${tipo}`;
    }

    async function carregaConfig(){
        inputApiBase.value = getApiBase();
        setStatusConfig("Carregando,guenta ai.,...");
    }

        try{
        const resp = await fetchj(`${getApiBase()}/configuracoes`);
            if(!resp.ok) throw new Error(`HTTP ${resp.status}`);
            config.cfg = await resp.json();

            temaEl.value = cfg.tema || "dark";
            volumeNormal.value = cfg.volumeNormal ?? 0.8;
            diretorioAudioEL.value = cfg.diretorioAudio || "";
            autoPlayEl.ckecked = Boolean(cfg.autoPlay);

            setStatusConfig("API ta ON", "ok");
        } catch (err){
            setStatusConfig(`Erro (${err.message})`, "erro");
        }

        btnSalvarUrl.addEventListener("click", () => {
            setApiBase(inputApiBase.value);
            inputApiBase.value = getApiBase();
            carregaConfig();
        });

    formConfig.addEventListener("submit", async (e) =>{
        e.preventDefault();
        setStatusConfig("Salvando....");

        const payload = {
            tema: temaEl.value,
            volumeNormal: parseFloat(volumeNormal.value),
            diretorioAudioEL: diretorioAudioEL.value.trim(),
            autoPlay: autoPlayEl.checked
        };
        try {
            const resp = await fetch(`${getApiBase()}/config`, {
                method: "PUT",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(payload)
            });
            if(!resp.ok) throw new Error(`HTTP ${resp.status}`);
                const salva = await resp.json();
                setStatusConfig("SALVO NA API ESSA PORRA", "ok");
                notificaJavaFX("CONFIG_SALVA", salva);
        } catch (err){
            setStatusConfig(`Deu ruim (${err.message})`, "erro");
        }
    });

    btnRecarregarConfig.addEventListener("click", carregaConfig);
    carregaConfig();