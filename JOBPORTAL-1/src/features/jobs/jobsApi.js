import { http } from "../../api/httpClient";

export const fetchJobs = () => http.get("/jobs");
export const createJob = (body) => http.post("/jobs/insert", body);