import React, { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import Sidebar from "../components/SideBar/SideBar";
import AuctionService from "../services/AuctionService";
import CategoryService from "../services/CategoriaService";
import { toast } from "react-toastify";
import "../css/auctionForm.css";

const AuctionForm = () => {
  const navigate = useNavigate();
  const location = useLocation();

  const leilaoEdicao = location.state?.leilao;

  const [categories, setCategories] = useState([]);

  // Arquivo da imagem selecionada
  const [imagem, setImagem] = useState(null);

  // URL temporária para mostrar o preview
  const [previewImagem, setPreviewImagem] = useState(null);

  const [formData, setFormData] = useState({
    id: leilaoEdicao?.id || null,
    title: leilaoEdicao?.title || "",
    description: leilaoEdicao?.description || "",

    startDateTime: leilaoEdicao?.startDateTime
      ? leilaoEdicao.startDateTime.replace(" ", "T").slice(0, 16)
      : "",

    endDateTime: leilaoEdicao?.endDateTime
      ? leilaoEdicao.endDateTime.replace(" ", "T").slice(0, 16)
      : "",

    status: leilaoEdicao?.status || "",
    observation: leilaoEdicao?.observation || "",
    incrementValue: leilaoEdicao?.incrementValue || 0,

    category: leilaoEdicao?.category?.id || "",
  });

  const [loading, setLoading] = useState(false);

  // =========================================================
  // CARREGAR CATEGORIAS
  // =========================================================

  useEffect(() => {
    carregarCategorias();
  }, []);

  const carregarCategorias = async () => {
    try {
      const res = await CategoryService.listar();

      setCategories(res.data.content || []);
    } catch (err) {
      console.error(err);
      toast.error("Erro ao carregar categorias");
    }
  };

  // =========================================================
  // ALTERAÇÃO DOS CAMPOS
  // =========================================================

  const handleChange = (e) => {
    const { name, value } = e.target;

    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  // =========================================================
  // SELEÇÃO DA IMAGEM
  // =========================================================

  const handleImagemChange = (e) => {
    const arquivo = e.target.files?.[0];

    if (!arquivo) {
      return;
    }

    console.log("Imagem selecionada:", arquivo);
    console.log("Nome:", arquivo.name);
    console.log("Tamanho:", arquivo.size);
    console.log("Tipo:", arquivo.type);

    // Salva o arquivo para enviar ao backend
    setImagem(arquivo);

    // Cria preview
    const url = URL.createObjectURL(arquivo);
    setPreviewImagem(url);
  };

  // =========================================================
  // SALVAR LEILÃO
  // =========================================================

  const handleSalvar = async () => {
    // Validação do título
    if (!formData.title.trim()) {
      toast.error("Título é obrigatório!");
      return;
    }

    // Validação da categoria
    if (!formData.category) {
      toast.error("Selecione uma categoria!");
      return;
    }

    // =======================================================
    // OBJETO DO LEILÃO
    // =======================================================

    const leilao = {
      id: formData.id || null,

      title: formData.title,

      description: formData.description,

      startDateTime: formData.startDateTime
        ? formData.startDateTime + ":00"
        : null,

      endDateTime: formData.endDateTime
        ? formData.endDateTime + ":00"
        : null,

      status: formData.status,

      observation: formData.observation,

      incrementValue: Number(formData.incrementValue),

      category: {
        id: Number(formData.category),
      },
    };

    // =======================================================
    // FORMDATA
    // =======================================================

    const dados = new FormData();

    // Envia o objeto Leilao como JSON
    dados.append(
      "leilao",
      new Blob([JSON.stringify(leilao)], {
        type: "application/json",
      })
    );

    // Envia a imagem
    if (imagem) {
      console.log("Enviando imagem:", imagem.name);

      dados.append("imagem", imagem);
    } else {
      console.log("Nenhuma imagem selecionada");
    }

    // =======================================================
    // DEBUG - MOSTRAR O QUE ESTÁ SENDO ENVIADO
    // =======================================================

    console.log("========== DADOS DO LEILÃO ==========");
    console.log(leilao);

    console.log("========== FORMDATA ==========");

    for (const [chave, valor] of dados.entries()) {
      console.log(chave, valor);
    }

    // =======================================================
    // SALVAR
    // =======================================================

    setLoading(true);

    try {
      if (formData.id) {
        // EDITAR
        await AuctionService.update(dados);
      } else {
        // CADASTRAR
        await AuctionService.insert(dados);
      }

      toast.success("Leilão salvo com sucesso!");

      navigate(-1);
    } catch (err) {
      console.error("Erro ao salvar leilão:", err);

      console.error(
        "Resposta do servidor:",
        err.response?.data
      );

      toast.error(
        err.response?.data?.message ||
          "Erro ao salvar leilão"
      );
    } finally {
      setLoading(false);
    }
  };

  // =========================================================
  // INTERFACE
  // =========================================================

  return (
    <div className="auction-form-container">

      <Sidebar />

      <div className="auction-form-content">

        {/* VOLTAR */}

        <button
          className="auction-form-btn-voltar"
          onClick={() => navigate(-1)}
          disabled={loading}
        >
          ← Voltar
        </button>

        {/* TÍTULO */}

        <h2 className="auction-form-title">
          {formData.id
            ? "Editar Leilão"
            : "Novo Leilão"}
        </h2>

        <div className="auction-form-grid">

          {/* =================================================
              TÍTULO
          ================================================= */}

          <div className="auction-form-field">

            <label>Título *</label>

            <input
              type="text"
              name="title"
              value={formData.title}
              onChange={handleChange}
              disabled={loading}
            />

          </div>

          {/* =================================================
              DESCRIÇÃO
          ================================================= */}

          <div className="auction-form-field">

            <label>Descrição</label>

            <input
              type="text"
              name="description"
              value={formData.description}
              onChange={handleChange}
              disabled={loading}
            />

          </div>

          {/* =================================================
              DATA DE INÍCIO
          ================================================= */}

          <div className="auction-form-field">

            <label>Data de Início *</label>

            <input
              type="datetime-local"
              name="startDateTime"
              value={formData.startDateTime}
              onChange={handleChange}
              disabled={loading}
            />

          </div>

          {/* =================================================
              DATA DE ENCERRAMENTO
          ================================================= */}

          <div className="auction-form-field">

            <label>Data de Encerramento *</label>

            <input
              type="datetime-local"
              name="endDateTime"
              value={formData.endDateTime}
              onChange={handleChange}
              disabled={loading}
            />

          </div>

          {/* =================================================
              INCREMENTO
          ================================================= */}

          <div className="auction-form-field">

            <label>Incremento</label>

            <input
              type="number"
              name="incrementValue"
              value={formData.incrementValue}
              onChange={handleChange}
              disabled={loading}
            />

          </div>

          {/* =================================================
              STATUS
          ================================================= */}

          <div className="auction-form-field">

            <label>Status</label>

            <select
              name="status"
              value={formData.status}
              onChange={handleChange}
              disabled={loading}
            >

              <option value="">
                Selecione
              </option>

              <option value="ACTIVE">
                Ativo
              </option>

              <option value="CLOSED">
                Encerrado
              </option>

            </select>

          </div>

          {/* =================================================
              CATEGORIA
          ================================================= */}

          <div className="auction-form-field">

            <label>Categoria *</label>

            <select
              name="category"
              value={formData.category}
              onChange={handleChange}
              disabled={loading}
            >

              <option value="">
                Selecione
              </option>

              {categories.map((c) => (

                <option
                  key={c.id}
                  value={c.id}
                >
                  {c.nome}
                </option>

              ))}

            </select>

          </div>

          {/* =================================================
              IMAGEM
          ================================================= */}

          <div className="auction-form-field full">

            <label>
              Imagem do Leilão
            </label>

            <input
              type="file"
              accept="image/*"
              onChange={handleImagemChange}
              disabled={loading}
            />

            {/* PREVIEW */}

            {previewImagem && (

              <img
                src={previewImagem}
                alt="Prévia do leilão"
                style={{
                  width: "300px",
                  maxHeight: "250px",
                  objectFit: "cover",
                  marginTop: "10px",
                  borderRadius: "8px",
                  display: "block",
                }}
              />

            )}

            {/* MOSTRA A IMAGEM ANTIGA AO EDITAR */}

            {!previewImagem &&
              leilaoEdicao?.imagemUrl && (

                <img
                  src={`http://localhost:8080${leilaoEdicao.imagemUrl}`}
                  alt="Imagem atual do leilão"
                  style={{
                    width: "300px",
                    maxHeight: "250px",
                    objectFit: "cover",
                    marginTop: "10px",
                    borderRadius: "8px",
                    display: "block",
                  }}
                />

              )}

          </div>

          {/* =================================================
              OBSERVAÇÃO
          ================================================= */}

          <div className="auction-form-field full">

            <label>Observação</label>

            <input
              type="text"
              name="observation"
              value={formData.observation}
              onChange={handleChange}
              disabled={loading}
            />

          </div>

        </div>

        {/* ===================================================
            BOTÃO SALVAR
        =================================================== */}

        <button
          className="auction-form-btn-save"
          onClick={handleSalvar}
          disabled={loading}
        >

          {loading
            ? "Salvando..."
            : "Salvar"}

        </button>

      </div>

    </div>
  );
};

export default AuctionForm;
