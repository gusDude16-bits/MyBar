class AppHeader extends HTMLElement {
    connectedCallback() {
        const caminho = window.location.pathname;
        const ehContas = caminho.includes('/contas/');
        const ehCozinha = caminho.includes('/cozinha/');
        const ehEntregas = caminho.includes('/entregas/');
        const ehCardapio = caminho.includes('/itens-cardapio/');
        const ehTipoItems = caminho.includes('/tipos-item/');
        const ehUsuarios = caminho.includes('/usuarios/');
        const ehConfig = caminho.includes('/configuracoes/');
        const ehRelatorio = caminho.includes('/relatorios/');

        this.innerHTML = `
            <div class="container">
                <header class="d-flex flex-wrap align-items-center justify-content-center md:justify-content-between py-3 mb-4 border-bottom">
                    <div class="md:col-3 mb-2 md:mb-0 d-flex align-items-center gap-6">
                        <a href="../contas/index.html" class="d-inline-flex theme-inverse text-decoration-none">
                            <img src="../../img/MyBar_Logo.png" height="40" alt="MyBar Logo">
                        </a>
                        <span id="header-badge-modo" class="badge bg-secondary">...</span>
                    </div>
                    <ul class="nav col-12 md:col-auto mb-2 justify-content-center md:mb-0">
                        <li>
                            <a href="../contas/index.html" class="nav-link px-2 ${ehContas ? 'theme-warning' : 'theme-secondary'}">Contas</a>
                        </li>
                        <li>
                            <a href="../cozinha/index.html" class="nav-link px-2 ${ehCozinha ? 'theme-warning' : 'theme-secondary'}">Cozinha</a>
                        </li>
                        <li>
                            <a href="../entregas/index.html" class="nav-link px-2 ${ehEntregas ? 'theme-warning' : 'theme-secondary'}">Entregas</a>
                        </li>
                        <li>
                            <a href="../itens-cardapio/index.html" class="nav-link px-2 ${ehCardapio ? 'theme-warning' : 'theme-secondary'}">Cardápio</a>
                        </li>
                        <li>
                            <a href="../tipos-item/index.html" class="nav-link px-2 ${ehTipoItems ? 'theme-warning' : 'theme-secondary'}">Tipos de Item</a>
                        </li>
                        <li>
                            <a href="../usuarios/index.html" class="nav-link px-2 ${ehUsuarios ? 'theme-warning' : 'theme-secondary'}">Usuários</a>
                        </li>
                        <li>
                            <a href="../configuracoes/index.html" class="nav-link px-2 ${ehConfig ? 'theme-warning' : 'theme-secondary'}">Configurações</a>
                        </li>
                        <li>
                            <a href="../relatorios/index.html" class="nav-link px-2 ${ehRelatorio ? 'theme-warning' : 'theme-secondary'}">Relatório</a>
                        </li>
                    </ul>
                </header>
            </div>
        `;

        this.carregarModoSistema();
    }

    async carregarModoSistema() {
        const badge = this.querySelector('#header-badge-modo');
        if (!badge) {
            return;
        }

        try {
            const resposta = await fetch('http://localhost:8080/configuracoes');
            if (resposta.ok) {
                const config = await resposta.json();
                if (config.modoOperacao === 'ATENDIMENTO') {
                    badge.textContent = 'Atendimento';
                    badge.className = 'badge bg-success';
                } else {
                    badge.textContent = 'Gestão';
                    badge.className = 'badge bg-warning text-dark';
                }
            }
        } catch (erro) {
            badge.textContent = 'Offline';
            badge.className = 'badge bg-danger';
        }
    }
}

customElements.define('app-header', AppHeader);