
import axios from "axios";

const API_URL = "http://localhost:8080/leilao";

const getAuthConfig = () => {
  const token = localStorage.getItem("token");

  return {
    headers: {
      Authorization: `Bearer ${token}`
    }
  };
};

const AuctionService = {
  list: (page = 0, size = 10) =>
    axios
      .get(`${API_URL}?page=${page}&size=${size}`)
      .then((res) => res.data.content),

  buscarPorId: (id) =>
    axios.get(`${API_URL}/${id}`, getAuthConfig()),

  insert: (formData) =>
    axios.post(API_URL, formData, getAuthConfig()),

  update: (formData) =>
    axios.put(API_URL, formData, getAuthConfig()),

  delete: (id) =>
    axios.delete(`${API_URL}/${id}`, getAuthConfig()),
};

export default AuctionService;
