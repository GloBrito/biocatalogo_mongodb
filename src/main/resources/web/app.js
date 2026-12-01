"use strict";

// Interface web do BioCatálogo: consome a própria API REST com fetch.
// Os dados vindos do banco são sempre inseridos com textContent, nunca como HTML.

const dados = { organismos: [], sequencias: [], estudos: [] };
const emEdicao = { organismos: null, sequencias: null, estudos: null };
let estudoSelecionado = null;

// O que muda de um cadastro para outro; o restante do fluxo é igual para todos.
const cadastros = {
    organismos: {
        nome: "organismo",
        rotulo: (organismo) => organismo.nomeCientifico,
        colunas: (organismo) => [organismo.nomeCientifico, organismo.nomeComum, organismo.grupo],
        lerFormulario: (campos) => campos,
        preencherFormulario: (organismo) => organismo,
    },
    sequencias: {
        nome: "sequência",
        rotulo: (sequencia) => sequencia.codigoAcesso,
        colunas: (sequencia) => [
            sequencia.codigoAcesso,
            sequencia.tipo,
            nomeDoOrganismo(sequencia.organismoId),
            sequencia.metricas.comprimento,
            metricaPrincipal(sequencia.metricas),
        ],
        lerFormulario: (campos) => ({
            ...campos,
            atributos: lerAtributos(campos.atributos),
            anotacoes: lerAnotacoes(campos.anotacoes),
        }),
        preencherFormulario: (sequencia) => ({
            ...sequencia,
            atributos: escreverAtributos(sequencia.atributos),
            anotacoes: escreverAnotacoes(sequencia.anotacoes),
        }),
    },
    estudos: {
        nome: "estudo",
        rotulo: (estudo) => estudo.titulo,
        colunas: (estudo) => [estudo.titulo, estudo.pesquisadorResponsavel, formatarData(estudo.dataInicio)],
        lerFormulario: (campos) => campos,
        preencherFormulario: (estudo) => estudo,
        acoesExtras: (estudo) => [botao("Sequências", () => abrirVinculos(estudo))],
    },
};

// ---------- Comunicação com a API ----------

async function api(metodo, caminho, corpo) {
    const resposta = await fetch(caminho, {
        method: metodo,
        headers: corpo ? { "Content-Type": "application/json" } : {},
        body: corpo ? JSON.stringify(corpo) : undefined,
    });
    if (resposta.status === 204) {
        return null;
    }
    const conteudo = await resposta.json();
    if (!resposta.ok) {
        throw new Error(conteudo.mensagem);
    }
    return conteudo;
}

/** Executa uma ação, atualiza a tela e informa o resultado ao usuário. */
async function executar(acao, mensagemDeSucesso) {
    try {
        await acao();
        await carregar();
        mostrarMensagem(mensagemDeSucesso, "sucesso");
    } catch (erro) {
        mostrarMensagem(erro.message, "erro");
    }
}

/** Busca os dados de novo e redesenha a tela. */
function recarregar() {
    return executar(async () => {}, "");
}

async function carregar() {
    const [organismos, sequencias, estudos, estatisticas] = await Promise.all([
        api("GET", "/organismos"),
        api("GET", "/sequencias"),
        api("GET", "/estudos"),
        api("GET", "/estatisticas"),
    ]);
    Object.assign(dados, { organismos, sequencias, estudos });

    preencherOpcoes(elemento("form-sequencias").elements.organismoId, organismos,
        cadastros.organismos.rotulo);
    Object.keys(cadastros).forEach(desenharTabela);
    desenharEstatisticas(estatisticas);
    await desenharVinculos();
}

// ---------- Tabelas ----------

function desenharTabela(recurso) {
    const cadastro = cadastros[recurso];
    const linhas = dados[recurso].map((item) => [
        ...cadastro.colunas(item),
        grupoDeBotoes(
            ...(cadastro.acoesExtras ? cadastro.acoesExtras(item) : []),
            botao("Editar", () => editar(recurso, item)),
            botao("Ver JSON", () => mostrarJson(item)),
            botao("Excluir", () => excluir(recurso, item), "perigo"),
        ),
    ]);
    preencherTabela(`tabela-${recurso}`, linhas);
}

function desenharEstatisticas(estatisticas) {
    const paraLinha = (contagem) => [contagem.nome, contagem.total];
    preencherTabela("tabela-por-tipo", estatisticas.porTipo.map(paraLinha));
    preencherTabela("tabela-por-organismo", estatisticas.porOrganismo.map(paraLinha));
}

function preencherTabela(id, linhas) {
    const corpo = elemento(id);
    corpo.replaceChildren(...linhas.map((celulas) => {
        const linha = document.createElement("tr");
        linha.append(...celulas.map((conteudo) => {
            const celula = document.createElement("td");
            celula.append(conteudo ?? "—");
            return celula;
        }));
        return linha;
    }));
    if (linhas.length === 0) {
        const celula = document.createElement("td");
        celula.colSpan = corpo.closest("table").querySelectorAll("th").length;
        celula.textContent = "Nenhum registro.";
        celula.className = "vazio";
        corpo.insertRow().append(celula);
    }
}

// ---------- Formulários de cadastro ----------

function salvar(recurso) {
    const formulario = elemento(`form-${recurso}`);
    const id = emEdicao[recurso];
    executar(async () => {
        const campos = Object.fromEntries(new FormData(formulario));
        const corpo = cadastros[recurso].lerFormulario(campos);
        await api(id ? "PUT" : "POST", id ? `/${recurso}/${id}` : `/${recurso}`, corpo);
        limparFormulario(recurso);
    }, id ? "Alterações salvas." : "Registro criado.");
}

function editar(recurso, item) {
    const formulario = elemento(`form-${recurso}`);
    const valores = cadastros[recurso].preencherFormulario(item);
    for (const campo of formulario.querySelectorAll("[name]")) {
        campo.value = valores[campo.name] ?? "";
    }
    emEdicao[recurso] = item.id;
    atualizarCabecalhoDoFormulario(recurso);
    formulario.scrollIntoView({ behavior: "smooth" });
}

function excluir(recurso, item) {
    const cadastro = cadastros[recurso];
    if (!confirm(`Excluir ${cadastro.nome} "${cadastro.rotulo(item)}"?`)) {
        return;
    }
    executar(async () => {
        await api("DELETE", `/${recurso}/${item.id}`);
        if (emEdicao[recurso] === item.id) {
            limparFormulario(recurso);
        }
    }, "Registro excluído.");
}

function limparFormulario(recurso) {
    elemento(`form-${recurso}`).reset();
    emEdicao[recurso] = null;
    atualizarCabecalhoDoFormulario(recurso);
}

function atualizarCabecalhoDoFormulario(recurso) {
    const formulario = elemento(`form-${recurso}`);
    const editando = emEdicao[recurso] !== null;
    const acao = editando ? "Editar" : "Cadastrar";
    formulario.querySelector("h2").textContent = `${acao} ${cadastros[recurso].nome}`;
    formulario.querySelector("[data-cancelar]").hidden = !editando;
}

// ---------- Relacionamento N..N entre estudos e sequências ----------

async function abrirVinculos(estudo) {
    estudoSelecionado = estudo;
    await recarregar();
    elemento("vinculos").scrollIntoView({ behavior: "smooth" });
}

async function desenharVinculos() {
    // Usa a versão mais recente do estudo, que pode ter sido editado
    estudoSelecionado = dados.estudos.find((estudo) => estudo.id === estudoSelecionado?.id) ?? null;
    elemento("vinculos").hidden = estudoSelecionado === null;
    if (estudoSelecionado === null) {
        return;
    }
    const caminho = `/estudos/${estudoSelecionado.id}/sequencias`;
    const vinculadas = await api("GET", caminho);
    const idsVinculados = new Set(vinculadas.map((sequencia) => sequencia.id));
    const disponiveis = dados.sequencias.filter((sequencia) => !idsVinculados.has(sequencia.id));

    elemento("titulo-vinculos").textContent = `Sequências do estudo "${estudoSelecionado.titulo}"`;
    preencherOpcoes(elemento("form-vinculo").elements.sequenciaId, disponiveis,
        cadastros.sequencias.rotulo);
    preencherTabela("tabela-vinculos", vinculadas.map((sequencia) => [
        sequencia.codigoAcesso,
        sequencia.tipo,
        nomeDoOrganismo(sequencia.organismoId),
        botao("Desvincular", () => executar(
            () => api("DELETE", `${caminho}/${sequencia.id}`), "Vínculo removido."), "perigo"),
    ]));
}

function vincular() {
    const sequenciaId = elemento("form-vinculo").elements.sequenciaId.value;
    executar(() => api("PUT", `/estudos/${estudoSelecionado.id}/sequencias/${sequenciaId}`),
        "Sequência vinculada.");
}

// ---------- Conversão dos campos de texto livre ----------

function linhasPreenchidas(texto) {
    return texto.split("\n").map((linha) => linha.trim()).filter((linha) => linha !== "");
}

function lerAtributos(texto) {
    const pares = linhasPreenchidas(texto).map((linha) => {
        const separador = linha.indexOf("=");
        if (separador < 1) {
            throw new Error(`Atributo inválido: "${linha}". Use o formato chave=valor.`);
        }
        return [linha.slice(0, separador).trim(), linha.slice(separador + 1).trim()];
    });
    if (new Set(pares.map(([chave]) => chave)).size < pares.length) {
        throw new Error("Há atributos repetidos.");
    }
    return Object.fromEntries(pares);
}

function lerAnotacoes(texto) {
    return linhasPreenchidas(texto).map((linha) => {
        const [nome, inicio, fim, ...descricao] = linha.split(";");
        return {
            nome: nome.trim(),
            inicio: lerPosicao(inicio, linha),
            fim: lerPosicao(fim, linha),
            descricao: descricao.join(";").trim(),
        };
    });
}

function lerPosicao(valor, linha) {
    if (!/^\s*\d{1,6}\s*$/.test(valor ?? "")) {
        throw new Error(`Anotação inválida: "${linha}". Use o formato nome;início;fim;descrição.`);
    }
    return Number(valor);
}

function escreverAtributos(atributos) {
    return Object.entries(atributos)
        .map(([chave, valor]) => `${chave}=${emUmaLinha(valor)}`)
        .join("\n");
}

function escreverAnotacoes(anotacoes) {
    return anotacoes
        .map((a) => [a.nome, a.inicio, a.fim, a.descricao]
            .filter((parte) => parte !== null)
            .map(emUmaLinha)
            .join(";"))
        .join("\n");
}

function emUmaLinha(valor) {
    return String(valor).replace(/\s*[\r\n]+\s*/g, " ");
}

// ---------- Utilidades da tela ----------

function elemento(id) {
    return document.getElementById(id);
}

function botao(texto, aoClicar, classe = "secundario") {
    const novo = document.createElement("button");
    novo.type = "button";
    novo.textContent = texto;
    novo.className = classe;
    novo.addEventListener("click", aoClicar);
    return novo;
}

function grupoDeBotoes(...botoes) {
    const grupo = document.createElement("div");
    grupo.className = "acoes";
    grupo.append(...botoes);
    return grupo;
}

/** Recria as opções de uma lista, mantendo a escolha atual quando ela ainda existe. */
function preencherOpcoes(lista, itens, rotulo) {
    const escolhido = lista.value;
    lista.replaceChildren(
        new Option("Selecione...", ""),
        ...itens.map((item) => new Option(rotulo(item), item.id)),
    );
    lista.value = itens.some((item) => item.id === escolhido) ? escolhido : "";
}

function nomeDoOrganismo(id) {
    return dados.organismos.find((organismo) => organismo.id === id)?.nomeCientifico;
}

function metricaPrincipal(metricas) {
    return metricas.massaMolecularDaltons !== undefined
        ? `Massa: ${metricas.massaMolecularDaltons.toLocaleString("pt-BR")} Da`
        : `GC: ${metricas.conteudoGcPercentual.toLocaleString("pt-BR")}%`;
}

/** Converte AAAA-MM-DD em DD/MM/AAAA sem depender do fuso horário do navegador. */
function formatarData(data) {
    return data.split("-").reverse().join("/");
}

function mostrarMensagem(texto, tipo) {
    const mensagem = elemento("mensagem");
    mensagem.textContent = texto;
    mensagem.className = tipo;
    mensagem.hidden = texto === "";
    if (!mensagem.hidden) {
        mensagem.scrollIntoView({ block: "nearest" });
    }
}

function mostrarJson(item) {
    elemento("conteudo-json").textContent = JSON.stringify(item, null, 2);
    elemento("dialogo-json").showModal();
}

function abrirAba(nome) {
    for (const aba of document.querySelectorAll("nav [data-aba]")) {
        const ativa = aba.dataset.aba === nome;
        aba.setAttribute("aria-current", ativa ? "page" : "false");
        elemento(`aba-${aba.dataset.aba}`).hidden = !ativa;
    }
    recarregar();
}

// ---------- Inicialização ----------

for (const aba of document.querySelectorAll("nav [data-aba]")) {
    aba.addEventListener("click", () => abrirAba(aba.dataset.aba));
}

for (const recurso of Object.keys(cadastros)) {
    const formulario = elemento(`form-${recurso}`);
    formulario.addEventListener("submit", (evento) => {
        evento.preventDefault();
        salvar(recurso);
    });
    formulario.querySelector("[data-cancelar]").addEventListener("click", () => limparFormulario(recurso));
    atualizarCabecalhoDoFormulario(recurso);
}

elemento("form-vinculo").addEventListener("submit", (evento) => {
    evento.preventDefault();
    vincular();
});

abrirAba("visao");
