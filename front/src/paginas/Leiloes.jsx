
import whats from "../assets/whatsapp.jpg";
import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../configs/axiosConfig";

const Leiloes = () => {
  const [leiloes, setLeiloes] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [busca, setBusca] = useState("");
  const [categoria, setCategoria] = useState("Todos");
  const [ordenacao, setOrdenacao] = useState("padrao");

  // Estados da paginação
  const [pagina, setPagina] = useState(0);
  const [totalPaginas, setTotalPaginas] = useState(0);
  const [totalElementos, setTotalElementos] = useState(0);
  const tamanhoPagina = 4

  const navigate = useNavigate();

  const usuario = JSON.parse(localStorage.getItem("usuario"));

  const handleAcessarConta = () => {
    if (!usuario) {
      navigate("/login");
      return;
    }

    if (usuario.email === "admin@example.com") {
      navigate("/admin/veiculos");
    } else {
      navigate("/conta");
    }
  };

  // Buscar leilões sempre que mudar de página
  useEffect(() => {
    api
      .get(`/leilao?page=${pagina}&size=${tamanhoPagina}`)
      .then((response) => {
        setLeiloes(response.data.content || []);
        setTotalPaginas(response.data.totalPages || 0);
        setTotalElementos(response.data.totalElements || 0);
      })
      .catch((error) => {
        console.error("Erro ao buscar leilões:", error);
        setLeiloes([]);
      });
  }, [pagina]);

  useEffect(() => {
    api
      .get("/categoria?size=100")
      .then((res) => setCategorias(res.data.content || []))
      .catch(() => setCategorias([]));
  }, []);

  const todasCategorias = [
    { id: "Todos", nome: "Todas categorias" },
    ...categorias.map((c) => ({ id: c.nome, nome: c.nome })),
  ];

  const leiloesFiltrados = leiloes
    .filter((l) =>
      l.title?.toLowerCase().includes(busca.toLowerCase())
    )
    .filter((l) =>
      categoria === "Todos" ? true : l.category?.nome === categoria
    )
    .sort((a, b) => {
      if (ordenacao === "data") {
        return new Date(a.endDateTime) - new Date(b.endDateTime);
      }
      return 0;
    });

  // Navegação da paginação
  const paginaAnterior = () => {
    if (pagina > 0) {
      setPagina(pagina - 1);
    }
  };

  const proximaPagina = () => {
    if (pagina < totalPaginas - 1) {
      setPagina(pagina + 1);
    }
  };

  return (
    <div className="leiloes-container">
      <header className="leiloes-header">
        <h1>Chehade Leilões</h1>

        <div className="dropdown">
          <button className="logout-button">Minha Conta ⌄</button>
          <div className="dropdown-content">
            <button onClick={handleAcessarConta}>Acessar Conta</button>
            <button onClick={() => navigate("/login")}>Sair</button>
          </div>
        </div>
      </header>

      {/* Filtros */}
      <div className="filtros">
        <input
          type="text"
          placeholder="Buscar leilão..."
          value={busca}
          onChange={(e) => {
            setBusca(e.target.value);
            setPagina(0);
          }}
        />

        <select
          value={categoria}
          onChange={(e) => {
            setCategoria(e.target.value);
            setPagina(0);
          }}
        >
          {todasCategorias.map((cat) => (
            <option key={cat.id} value={cat.id}>
              {cat.nome}
            </option>
          ))}
        </select>

        <select
          value={ordenacao}
          onChange={(e) => {
            setOrdenacao(e.target.value);
            setPagina(0);
          }}
        >
          <option value="padrao">Ordenar por</option>
          <option value="data">Encerra antes</option>
        </select>
      </div>

      {/* Lista de Leilões */}
      <div className="leiloes-lista">
        {leiloesFiltrados.length === 0 ? (
          <p className="sem-resultados">
            Nenhum leilão encontrado 🚧
          </p>
        ) : (
          leiloesFiltrados.map((l) => (
            <div key={l.id} className="leilao-card">
              <img
                src={
                  l.imagemUrl
                    ? `http://localhost:8080${l.imagemUrl}`
                    : "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&w=600"
                }
                alt={l.title}
              />

              <h2>{l.title}</h2>
              <p>Categoria: {l.category?.nome || "Não informada"}</p>

              <p>
                Início:{" "}
                {l.startDateTime
                  ? new Date(l.startDateTime).toLocaleString("pt-BR")
                  : "-"}
              </p>

              <p>
                Fim:{" "}
                {l.endDateTime
                  ? new Date(l.endDateTime).toLocaleString("pt-BR")
                  : "-"}
              </p>

              <p>Incremento: R$ {l.incrementValue}</p>
              <p>Status: {l.status}</p>

              <button onClick={() => navigate(`/leilao/${l.id}`)}>
                Ver Detalhes
              </button>
            </div>
          ))
        )}
      </div>

      {/* PAGINAÇÃO */}
      {totalPaginas > 1 && (
        <div className="paginacao">
          <button
            onClick={paginaAnterior}
            disabled={pagina === 0}
          >
            Anterior
          </button>

          <span>
            Página {pagina + 1} de {totalPaginas}
          </span>

          <button
            onClick={proximaPagina}
            disabled={pagina >= totalPaginas - 1}
          >
            Próxima
          </button>
        </div>
      )}

      <p className="total-leiloes">
        Total de leilões: {totalElementos}
      </p>

      <a
        href="https://wa.me/5544998705279"
        className="whatsapp-button"
        target="_blank"
        rel="noopener noreferrer"
      >
        <img src={whats} alt="WhatsApp" />
      </a>
    </div>
  );
};

export default Leiloes;
