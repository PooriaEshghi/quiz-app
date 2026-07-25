import axios from "axios";

const baseurl = "http://localhost:8080/jobs";

const fetchInitialPosts = async () => {
    const response = await axios.get(baseurl);
    console.log(response);
    return response.data;
};

const fetchPostsBySearch = async (searchTerm) => {
    const response = await axios.get(`${baseurl}/search?query=${searchTerm}`);
    console.log(response);
    return response.data;
};

const fetchPostsByFilter = async (filter) => {
    const response = await axios.get(`${baseurl}/filter?filter=${filter}`);
    console.log(response);
    return response.data;
};

const fetchPostById = async (id) => {
    const response = await axios.get(`${baseurl}/${id}`);
    console.log(response);
    return response.data;
};

const createJobPost = async (jobPost) => {
  const response = await axios.post(`${baseurl}/insert`, jobPost);
  return response.data;
};

const deleteJobPost = async (id) => {
  const response = await axios.delete(`${baseurl}/delete/${id}`);
  return response.data;
}

const updateJobPost = async (id, updatedJobPost) => {
  const response = await axios.put(`${baseurl}/update/${id}`, updatedJobPost);
  return response.data;
};

const fetchPostsByKeyword = async (keyword) => {
  const response = await axios.get(`${baseurl}/keyword/${encodeURIComponent(keyword)}`);
  return response.data;
};

/** Ricerca semantica (embedding + cosine). Query in linguaggio naturale. */
const fetchPostsBySemantic = async (query, topK = 10) => {
  const response = await axios.get(`${baseurl}/semantic`, {
    params: { q: query, topK },
  });
  return response.data;
};

/** Reindicizza tutti i job (dopo ollama pull nomic-embed-text). */
const reindexJobEmbeddings = async () => {
  const response = await axios.post(`${baseurl}/semantic/reindex`);
  return response.data;
};

export {
  fetchInitialPosts,
  fetchPostsBySearch,
  fetchPostsByFilter,
  fetchPostById,
  createJobPost,
  deleteJobPost,
  updateJobPost,
  fetchPostsByKeyword,
  fetchPostsBySemantic,
  reindexJobEmbeddings,
};

export default fetchInitialPosts;