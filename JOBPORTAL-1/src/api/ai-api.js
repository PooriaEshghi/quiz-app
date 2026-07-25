import axios from "axios";

// Stesso stile di posts-api (CRA: niente import.meta.env)
const API_BASE_URL = "http://localhost:8080";

/**
 * Genera una job description da profilo/stack/anni.
 * Backend: POST /ai/jobs/describe → { description }
 */
export const generateJobDescription = async (profile, techStack, years) => {
  const response = await axios.post(`${API_BASE_URL}/ai/jobs/describe`, {
    profile,
    techStack,
    years,
  });
  return response.data?.description ?? response.data;
};

/**
 * Riassume un job esistente.
 * Backend: GET /ai/jobs/{id}/summary → { summary }
 */
export const generateJobDescriptionFromJobPost = async (postId) => {
  const response = await axios.get(
    `${API_BASE_URL}/ai/jobs/${postId}/summary`
  );
  return response.data?.summary ?? "";
};


// Student semantic API: vedi students-api.js (path corretti /students/semantic)
