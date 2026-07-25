import axios from "axios";

const baseurl = "http://localhost:8080/students";

const fetchInitialStudents = async (page = 0, size = 5) => {
  const response = await axios.get(`${baseurl}/all`, {
    params: { page, size },
  });
  return response.data; // Page: { content, totalElements, totalPages, ... }
};

const createStudent = async (student) => {
  const response = await axios.post(`${baseurl}/create`, student);
  return response.data;
};

const updateStudent = async (rollNo, changes) => {
  const response = await axios.patch(`${baseurl}/${rollNo}`, changes);
  return response.data;
};

const deleteStudent = async (rollNo) => {
  const response = await axios.delete(`${baseurl}/${rollNo}`);
  return response.data;
};

/** Dati per grafico: [{ rollNo, name, marks }, ...] */
const fetchStudentsForChart = async () => {
  const response = await axios.get(`${baseurl}/chart`);
  return response.data;
};

/** Ricerca semantica (embedding + cosine). */
const searchStudentsSemantic = async (q, topK = 10) => {
  const response = await axios.get(`${baseurl}/semantic`, {
    params: { q, topK },
  });
  return response.data;
};

/** Reindicizza embedding di tutti gli studenti. */
const reindexStudentEmbeddings = async () => {
  const response = await axios.post(`${baseurl}/semantic/reindex`);
  return response.data;
};

export {
  fetchInitialStudents,
  createStudent,
  updateStudent,
  deleteStudent,
  fetchStudentsForChart,
  searchStudentsSemantic,
  reindexStudentEmbeddings,
};

export default fetchInitialStudents;
