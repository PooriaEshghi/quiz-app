import { useState } from "react";
import { fetchPostById } from "../api/posts-api";
import {
  TextField,
  Button,
  Card,
  CardContent,
  Typography,
  CircularProgress,
  Box,
} from "@mui/material";

const JobById = () => {
  const [id, setId] = useState("");
  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSearch = async () => {
    setLoading(true);
    setError(null);
    setJob(null);
    try {
      const data = await fetchPostById(id);
      if (data) {
        setJob(data);
      } else {
        setError(`Nessun lavoro trovato con id ${id}`);
      }
    } catch (err) {
      setError("Errore nella chiamata al server");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ p: 3, maxWidth: 500, mx: "auto" }}>
      <Box sx={{ display: "flex", gap: 1, mb: 2 }}>
        <TextField
          label="Job ID"
          type="number"
          value={id}
          onChange={(e) => setId(e.target.value)}
        />
        <Button variant="contained" onClick={handleSearch} disabled={!id}>
          Cerca
        </Button>
      </Box>

      {loading && <CircularProgress />}

      {error && <Typography color="error">{error}</Typography>}

      {job && (
        <Card>
          <CardContent>
            <Typography variant="h6">{job.postProfile}</Typography>
            <Typography color="text.secondary" gutterBottom>
              ID: {job.postId} · Esperienza: {job.reqExperience} anni
            </Typography>
            <Typography sx={{ mb: 1 }}>{job.postDesc}</Typography>
            <Typography variant="body2">
              Skills: {job.postTechStack?.join(", ")}
            </Typography>
          </CardContent>
        </Card>
      )}
    </Box>
  );
};

export default JobById;
