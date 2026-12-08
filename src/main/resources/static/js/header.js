/*
    Isso aqui é só pra não ter que ficar declarando e alterando o header em TODA PÁGINA
*/

class AppHeader extends HTMLElement {
    connectedCallback() {
        const caminho = window.location.pathname;
        const ehContas = caminho.includes('/contas/');
        const ehUsuarios = caminho.includes('/usuarios/');
        const ehTipoItems = caminho.includes('/tipos-item/')

        this.innerHTML = `
            <div class="container">
                <header class="d-flex flex-wrap align-items-center justify-content-center md:justify-content-between py-3 mb-4 border-bottom">
                    <div class="md:col-3 mb-2 md:mb-0">
                        <a href="../contas/index.html" class="d-inline-flex theme-inverse text-decoration-none">
                            <img src="../../img/MyBar_Logo.png" height="40" alt="MyBar Logo">
                        </a>
                    </div>
                    <ul class="nav col-12 md:col-auto mb-2 justify-content-center md:mb-0">
                        <li>
                            <a href="../contas/index.html" class="nav-link px-2 ${ehContas ? 'theme-warning' : 'theme-secondary'}">Contas</a>
                        </li>
                        <li>
                            <a href="../usuarios/index.html" class="nav-link px-2 ${ehUsuarios ? 'theme-warning' : 'theme-secondary'}">Usuários</a>
                        </li>
                        <li>
                            <a href="../tipos-item/index.html" class="nav-link px-2 ${ehTipoItems ? 'theme-warning' : 'theme-secondary'}">Items</a>
                        </li>
                        <li>
                            <a href="#" class="nav-link px-2">FAQs</a>
                        </li>
                        <li>
                            <a href="#" class="nav-link px-2">About</a>
                        </li>
                    </ul>
                </header>
            </div>
        `;
    }
}

customElements.define('app-header', AppHeader);