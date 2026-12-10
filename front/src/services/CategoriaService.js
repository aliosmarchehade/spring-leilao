
import axios from "axios";

const API_URL = "http://localhost:8080/categoria";

const getAuthConfig = () => {
  const token = localStorage.getItem("token");

  return {
    headers: {
      Authorization: `Bearer ${token}`
    }
  };
};

const CategoriaService = {
  listar: (page = 0, size = 10) =>
    axios.get(`${API_URL}?page=${page}&size=${size}`),

  buscarPorId: (id) =>
    axios.get(`${API_URL}/${id}`, getAuthConfig()),

  salvar: (categoria) =>
    axios.post(API_URL, categoria, getAuthConfig()),

  atualizar: (categoria) =>
    axios.put(`${API_URL}/${categoria.id}`, categoria, getAuthConfig()),

  excluir: (id) =>
    axios.delete(`${API_URL}/${id}`, getAuthConfig())
};

export default CategoriaService;
