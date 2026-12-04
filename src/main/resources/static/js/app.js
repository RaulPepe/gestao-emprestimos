/**
 * Comportamento global do Sistema de Gestão de Empréstimos (htmx 1.9).
 *
 * - CSRF: envia o token do Spring Security em toda requisição htmx que não seja GET
 *   e atualiza o token a cada resposta (cabeçalho X-CSRF-TOKEN).
 * - Erros: respostas 4xx/5xx também são trocadas no #main, exibindo as páginas de erro.
 * - Notificações: o servidor envia o evento "exibirNotificacao" (HX-Trigger) e aqui
 *   ele vira um toast do SweetAlert2.
 * - Confirmações: elementos com data-confirmar="mensagem" pedem confirmação com
 *   SweetAlert2 antes de disparar a requisição htmx.
 * - Componentes: campos .js-data recebem o seletor de datas Flatpickr (pt-BR).
 */
class AppGestao {

    static csrf = { header: "X-CSRF-TOKEN", token: null };

    static Toast = null;

    static init() {
        this.lerCsrfDaPagina();
        this.criarToast();
        this.registrarEventosHtmx();
        this.registrarMenuMobile();

        if (typeof htmx !== "undefined") {
            htmx.onLoad((elemento) => this.prepararComponentes(elemento));
        } else {
            this.prepararComponentes(document);
        }
    }

    // ------------------------------------------------------------------ CSRF

    static lerCsrfDaPagina() {
        const token = document.querySelector('meta[name="_csrf"]');
        const header = document.querySelector('meta[name="_csrf_header"]');
        if (token && token.content) {
            this.csrf.token = token.content;
        }
        if (header && header.content) {
            this.csrf.header = header.content;
        }
    }

    static registrarEventosHtmx() {
        const body = document.body;

        body.addEventListener("htmx:configRequest", (evt) => {
            const verbo = (evt.detail.verb || "").toLowerCase();
            if (verbo !== "get" && this.csrf.token) {
                evt.detail.headers[this.csrf.header] = this.csrf.token;
            }
        });

        body.addEventListener("htmx:afterRequest", (evt) => {
            const xhr = evt.detail.xhr;
            if (!xhr) {
                return;
            }
            const novoToken = xhr.getResponseHeader(this.csrf.header);
            if (novoToken) {
                this.csrf.token = novoToken;
            }
        });

        // Por padrão o htmx 1.9 não troca o conteúdo quando a resposta é 4xx/5xx.
        // As páginas de erro da aplicação devem aparecer no #main.
        body.addEventListener("htmx:beforeSwap", (evt) => {
            const status = evt.detail.xhr ? evt.detail.xhr.status : 200;
            if (status >= 400) {
                evt.detail.shouldSwap = true;
                evt.detail.isError = false;
            }
        });

        body.addEventListener("htmx:sendError", () => {
            this.notificar("error", "Não foi possível falar com o servidor. Verifique a conexão.", 6000);
        });

        body.addEventListener("htmx:confirm", (evt) => this.confirmar(evt));

        body.addEventListener("exibirNotificacao", (evt) => {
            const dados = evt.detail || {};
            this.notificar(dados.icone, dados.mensagem, dados.duracao);
        });

        // Depois de cada troca de página, leva a rolagem para o topo
        body.addEventListener("htmx:afterSwap", (evt) => {
            if (evt.detail.target && evt.detail.target.id === "main") {
                window.scrollTo({ top: 0, behavior: "smooth" });
            }
        });
    }

    // ---------------------------------------------------------- Confirmação

    static confirmar(evt) {
        const elemento = evt.detail.elt;
        if (!elemento || !elemento.hasAttribute("data-confirmar")) {
            return;
        }
        evt.preventDefault();

        Swal.fire({
            title: elemento.getAttribute("data-confirmar-titulo") || "Confirma a operação?",
            text: elemento.getAttribute("data-confirmar"),
            icon: "warning",
            showCancelButton: true,
            confirmButtonText: elemento.getAttribute("data-confirmar-botao") || "Confirmar",
            cancelButtonText: "Cancelar",
            confirmButtonColor: elemento.getAttribute("data-confirmar-cor") || "#1d4ed8",
            cancelButtonColor: "#6b7280",
            reverseButtons: true,
            focusCancel: true,
        }).then((resultado) => {
            if (resultado.isConfirmed) {
                evt.detail.issueRequest(true);
            }
        });
    }

    // --------------------------------------------------------- Notificações

    static criarToast() {
        if (typeof Swal === "undefined") {
            return;
        }
        this.Toast = Swal.mixin({
            toast: true,
            position: "top-end",
            showConfirmButton: false,
            timer: 4000,
            timerProgressBar: true,
            didOpen: (toast) => {
                toast.addEventListener("mouseenter", Swal.stopTimer);
                toast.addEventListener("mouseleave", Swal.resumeTimer);
            },
        });
    }

    static notificar(icone, mensagem, duracao) {
        if (!mensagem) {
            return;
        }
        if (!this.Toast) {
            this.criarToast();
        }
        if (!this.Toast) {
            alert(mensagem);
            return;
        }
        this.Toast.fire({ icon: icone || "info", title: mensagem, timer: duracao || 4000 });
    }

    // ---------------------------------------------------------- Componentes

    static prepararComponentes(raiz) {
        this.prepararDatas(raiz);
    }

    static prepararDatas(raiz) {
        if (typeof flatpickr === "undefined") {
            return;
        }
        const campos = [];
        if (raiz.matches && raiz.matches("input.js-data")) {
            campos.push(raiz);
        }
        raiz.querySelectorAll("input.js-data").forEach((campo) => campos.push(campo));

        campos.forEach((campo) => {
            if (campo._flatpickr) {
                return;
            }
            flatpickr(campo, {
                locale: "pt",
                dateFormat: "Y-m-d",      // valor enviado ao servidor (ISO)
                altInput: true,
                altFormat: "d/m/Y",       // valor exibido ao usuário
                allowInput: true,
                disableMobile: true,
                minDate: campo.dataset.dataMinima || null,
                maxDate: campo.dataset.dataMaxima || null,
            });
        });
    }

    // ----------------------------------------------------------- Menu mobile

    static registrarMenuMobile() {
        document.addEventListener("click", (evt) => {
            const botao = evt.target.closest("[data-alternar-menu]");
            const menu = document.getElementById("menu-mobile");
            if (!menu) {
                return;
            }
            if (botao) {
                menu.classList.toggle("hidden");
            } else if (evt.target.closest("#menu-mobile a")) {
                menu.classList.add("hidden");
            }
        });
    }
}

document.addEventListener("DOMContentLoaded", () => AppGestao.init());
