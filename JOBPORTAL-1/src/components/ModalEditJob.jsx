import { useState } from "react";
import { TextField, Button, Box, Typography, Stack } from "@mui/material";
import { createJobPost } from "../api/posts-api";


function ModalEditJob({ post, onEdited }) {
  const [form, setForm] = useState({
  ...post,
  postTechStack: post.postTechStack.join(", "),
});
  const [message, setMessage] = useState(null);
  const [saving, setSaving] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prevForm) => ({
      ...prevForm,
      [name]: value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage(null);

    // costruisco l'oggetto nel formato che si aspetta il backend
    const payload = {
      postId: Number(form.postId),
      postProfile: form.postProfile,
      postDesc: form.postDesc,
      reqExperience: Number(form.reqExperience),
      postTechStack: form.postTechStack
        .split(",") // "Java, Spring" -> ["Java", " Spring"]
        .map((s) => s.trim()) // rimuove spazi -> ["Java", "Spring"]
        .filter((s) => s), // scarta stringhe vuote
    };

    try {
        onEdited(form.postId, payload)
        setMessage(`Job post aggiornato con successo! ID: ${post.postId}`);
        
    } catch (error) {
        console.error(error);
        setMessage("Errore nell'aggiornamento del job post");
    } finally {
        setSaving(false);
    }
  };

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      sx={{ maxWidth: 500, mx: "auto", p: 3 }}
    >
      <Typography variant="h5" gutterBottom>
        Modifica Job Post
      </Typography>

      <Stack spacing={2}>
        
        <TextField
          label="Profilo"
          name="postProfile"
          value={form.postProfile}
          onChange={handleChange}
          required
        />
        <TextField
          label="Descrizione"
          name="postDesc"
          value={form.postDesc}
          onChange={handleChange}
          multiline
          rows={3}
        />
        <TextField
          label="Anni di esperienza"
          name="reqExperience"
          type="number"
          value={form.reqExperience}
          onChange={handleChange}
        />
        <TextField
          label="Tech stack (separate da virgola)"
          name="postTechStack"
          value={form.postTechStack}
          onChange={handleChange}
          placeholder="Core Java, Spring Boot, Hibernate"
        />

         <Button type="submit" variant="contained" disabled={saving}>
          {saving ? "Salvataggio..." : "Modifica Job"}
        </Button>

        {message && <Typography>{message}</Typography>}
      </Stack>
    </Box>
  );
}

export default ModalEditJob;
