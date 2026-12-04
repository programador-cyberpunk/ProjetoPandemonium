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