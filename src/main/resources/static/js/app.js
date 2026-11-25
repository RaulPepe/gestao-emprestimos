class AppVacinacao {
    static csrfData = {
        header: "X-CSRF-TOKEN",
        token: null
    };

    static init() {
        this.lerCsrfDoHTML();
        this.registrarListenersGlobais();
    }

    static lerCsrfDoHTML() {
        const tokenMeta = document.querySelector('meta[name="_csrf"]');
        const headerMeta = document.querySelector('meta[name="_csrf_header"]');
        if (tokenMeta?.content) {
            this.csrfData.token = tokenMeta.content;
        }
        if (headerMeta?.content) {
            this.csrfData.header = headerMeta.content;
        }
    }

    static registrarListenersGlobais() {
        const atualizarToken = (evt) => {
            const headers = evt.detail?.ctx?.response?.headers;
            const xhr = evt.detail?.xhr;

            if (headers && typeof headers.get === 'function') {
                const token = headers.get("X-CSRF-TOKEN") || headers.get("X-XSRF-TOKEN");
                const header = headers.get("X-XSRF-TOKEN") && !headers.get("X-CSRF-TOKEN")
                    ? "X-XSRF-TOKEN"
                    : "X-CSRF-TOKEN";
                if (token) {
                    this.csrfData.header = header;
                    this.csrfData.token = token;
                }
            } else if (xhr && typeof xhr.getResponseHeader === 'function') {
                let header = "X-CSRF-TOKEN";
                let token = xhr.getResponseHeader(header);
                if (!token) {
                    header = "X-XSRF-TOKEN";
                    token = xhr.getResponseHeader(header);
                }
                if (token) {
                    this.csrfData.header = header;
                    this.csrfData.token = token;
                }
            }
        };

        const anexarToken = (evt) => {
            const headers = evt.detail?.headers || evt.detail?.ctx?.request?.headers;
            const verb = (evt.detail?.verb || evt.detail?.ctx?.request?.method || "").toLowerCase();

            // Se o formulário já traz um input _csrf atualizado, usa ele
            const csrfInput = evt.detail?.elt?.querySelector?.('input[name="_csrf"]');
            if (csrfInput?.value) {
                this.csrfData.token = csrfInput.value;
            }

            if (headers && verb !== "get") {
                if (this.csrfData.header && this.csrfData.token) {
                    headers[this.csrfData.header] = this.csrfData.token;
                }
            }
        };

        document.body.addEventListener("htmx:afterRequest", atualizarToken);
        document.body.addEventListener("htmx:after:request", atualizarToken);

        document.body.addEventListener("htmx:configRequest", anexarToken);
        document.body.addEventListener("htmx:config:request", anexarToken);

        document.body.addEventListener("htmx:responseError", (evt) => {
            if (evt.detail?.xhr?.status === 403) {
                window.location.reload();
            }
        });
    }
}

document.addEventListener("DOMContentLoaded", () => AppVacinacao.init());