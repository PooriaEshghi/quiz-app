import { useState } from "react";
import { TextField, Button, Box, Typography, Stack } from "@mui/material";

function ModalEditStudent({ student, onEdited }) {
  const [form, setForm] = useState({
    ...student,
    bio: student.bio ?? "",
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

    const payload = {
      rollNo: Number(form.rollNo),
      name: form.name,
      marks: Number(form.marks),
      bio: form.bio ?? "",
    };

    try {
      await onEdited(form.rollNo, payload);
      setMessage(`Studente aggiornato con successo! ID: ${student.rollNo}`);
    } catch (error) {
      console.error(error);
      setMessage("Errore nell'aggiornamento del studente");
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
        Modifica Studente
      </Typography>

      <Stack spacing={2}>
        <TextField
          label="ID"
          name="rollNo"
          type="number"
          value={form.rollNo}
          onChange={handleChange}
          required
          disabled
        />
        <TextField
          label="Nome"
          name="name"
          value={form.name}
          onChange={handleChange}
          required
        />
        <TextField
          label="Punteggio"
          name="marks"
          type="number"
          value={form.marks}
          onChange={handleChange}
          required
        />
        <TextField
          label="Bio / testo (re-embedding su salvataggio)"
          name="bio"
          value={form.bio ?? ""}
          onChange={handleChange}
          multiline
          minRows={3}
        />

        <Button type="submit" variant="contained" disabled={saving}>
          {saving ? "Salvataggio..." : "Modifica Studente"}
        </Button>

        {message && <Typography>{message}</Typography>}
      </Stack>
    </Box>
  );
}

export default ModalEditStudent;
