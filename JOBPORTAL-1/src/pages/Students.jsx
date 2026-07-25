import { useState, useEffect, useCallback } from "react";
import {
  Table,
  TableHead,
  TableBody,
  TableRow,
  TableCell,
  TableContainer,
  TablePagination,
  Paper,
  Typography,
  Box,
  Button,
  Dialog,
  TextField,
  Stack,
  Alert,
  CircularProgress,
} from "@mui/material";
import fetchInitialStudents, {
  updateStudent,
  deleteStudent,
  searchStudentsSemantic,
  reindexStudentEmbeddings,
} from "../api/students-api";
import CreateStudent from "../components/CreateStudent";
import ModalEditStudent from "../components/ModalEditStudent";
import StudentsMarksChart from "../components/StudentsMarksChart";

const Students = () => {
  const [students, setStudents] = useState([]);
  const [totalElements, setTotalElements] = useState(0);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(5);
  const [createModalOpen, setCreateModalOpen] = useState(false);
  const [editModalOpen, setEditModalOpen] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [chartKey, setChartKey] = useState(0);

  const [semanticQuery, setSemanticQuery] = useState("");
  const [semanticMode, setSemanticMode] = useState(false);
  const [semanticLoading, setSemanticLoading] = useState(false);
  const [reindexing, setReindexing] = useState(false);
  const [infoMsg, setInfoMsg] = useState(null);

  const refreshChart = () => setChartKey((k) => k + 1);

  const fetchStudents = useCallback(async () => {
    try {
      const data = await fetchInitialStudents(page, rowsPerPage);
      setStudents(data.content);
      setTotalElements(data.totalElements);
      setSemanticMode(false);
    } catch (error) {
      console.error("Error fetching students:", error);
    }
  }, [page, rowsPerPage]);

  useEffect(() => {
    if (!semanticMode) {
      fetchStudents();
    }
  }, [fetchStudents, semanticMode]);

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleCreated = () => {
    setCreateModalOpen(false);
    fetchStudents();
    refreshChart();
  };

  const openEditModal = (student) => {
    setSelectedStudent(student);
    setEditModalOpen(true);
  };

  const onEdited = async (rollNo, changes) => {
    try {
      await updateStudent(rollNo, changes);
      setEditModalOpen(false);
      setSelectedStudent(null);
      if (semanticMode) {
        handleSemanticSearch();
      } else {
        fetchStudents();
      }
      refreshChart();
    } catch (error) {
      console.error("Errore durante l'aggiornamento", error);
    }
  };

  const handleDelete = async (rollNo) => {
    try {
      await deleteStudent(rollNo);
      if (semanticMode) {
        handleSemanticSearch();
      } else {
        fetchStudents();
      }
      refreshChart();
    } catch (error) {
      console.error("Errore durante l'eliminazione", error);
    }
  };

  const handleSemanticSearch = async () => {
    const q = semanticQuery.trim();
    if (!q) {
      setInfoMsg("Inserisci una query (es. \"studenti eccellenti\")");
      return;
    }
    setSemanticLoading(true);
    setInfoMsg(null);
    try {
      const result = await searchStudentsSemantic(q, 20);
      setStudents(result || []);
      setTotalElements((result || []).length);
      setSemanticMode(true);
      setPage(0);
      if (!result || result.length === 0) {
        setInfoMsg(
          "Nessun risultato. Prova Reindex AI oppure una query diversa (serve Ollama + nomic-embed-text)."
        );
      }
    } catch (error) {
      console.error("Errore ricerca semantica students:", error);
      setInfoMsg(
        "Errore ricerca semantica. Verifica backend e Ollama (nomic-embed-text)."
      );
    } finally {
      setSemanticLoading(false);
    }
  };

  const handleReindex = async () => {
    setReindexing(true);
    setInfoMsg(null);
    try {
      const data = await reindexStudentEmbeddings();
      const backend = data.backend || "pgvector";
      setInfoMsg(
        `Embedding aggiornati: ${data.indexed} studenti (count: ${data.embeddingCount}, backend: ${backend}).`
      );
    } catch (error) {
      console.error("Errore reindex students:", error);
      setInfoMsg("Reindex fallito. Verifica Ollama e il backend.");
    } finally {
      setReindexing(false);
    }
  };

  const handleClearSemantic = () => {
    setSemanticMode(false);
    setSemanticQuery("");
    setInfoMsg(null);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Box
        sx={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          mb: 2,
        }}
      >
        <Typography variant="h4" gutterBottom>
          Students
        </Typography>
        <Button variant="contained" onClick={() => setCreateModalOpen(true)}>
          Nuovo Studente
        </Button>
      </Box>

      <StudentsMarksChart refreshKey={chartKey} />

      <Paper sx={{ p: 2, mb: 2 }}>
        <Typography variant="subtitle1" gutterBottom>
          Ricerca semantica (AI embedding)
        </Typography>
        <Stack direction={{ xs: "column", sm: "row" }} spacing={1} alignItems="center">
          <TextField
            size="small"
            fullWidth
            placeholder='Es. "appassionato di machine learning" o "studenti eccellenti"'
            value={semanticQuery}
            onChange={(e) => setSemanticQuery(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && handleSemanticSearch()}
          />
          <Button
            variant="contained"
            onClick={handleSemanticSearch}
            disabled={semanticLoading}
            sx={{ minWidth: 120 }}
          >
            {semanticLoading ? <CircularProgress size={20} color="inherit" /> : "Cerca AI"}
          </Button>
          <Button
            variant="outlined"
            onClick={handleReindex}
            disabled={reindexing}
            sx={{ minWidth: 120 }}
          >
            {reindexing ? "Indicizzazione..." : "Reindex AI"}
          </Button>
          {semanticMode && (
            <Button variant="text" onClick={handleClearSemantic}>
              Mostra tutti
            </Button>
          )}
        </Stack>
        {infoMsg && (
          <Alert severity="info" sx={{ mt: 1 }} onClose={() => setInfoMsg(null)}>
            {infoMsg}
          </Alert>
        )}
      </Paper>

      <Dialog open={createModalOpen} onClose={() => setCreateModalOpen(false)}>
        <CreateStudent onCreated={handleCreated} />
      </Dialog>

      <Dialog
        open={editModalOpen}
        onClose={() => {
          setEditModalOpen(false);
          setSelectedStudent(null);
        }}
      >
        {selectedStudent && (
          <ModalEditStudent student={selectedStudent} onEdited={onEdited} />
        )}
      </Dialog>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Roll No</TableCell>
              <TableCell>Name</TableCell>
              <TableCell align="right">Marks</TableCell>
              <TableCell>Bio</TableCell>
              <TableCell align="right">Azioni</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {students.length === 0 ? (
              <TableRow>
                <TableCell colSpan={5} align="center">
                  Nessuno studente trovato
                </TableCell>
              </TableRow>
            ) : (
              students.map((student) => (
                <TableRow key={student.rollNo}>
                  <TableCell>{student.rollNo}</TableCell>
                  <TableCell>{student.name}</TableCell>
                  <TableCell align="right">{student.marks}</TableCell>
                  <TableCell sx={{ maxWidth: 220 }}>
                    {student.bio
                      ? student.bio.length > 80
                        ? `${student.bio.slice(0, 80)}…`
                        : student.bio
                      : "—"}
                  </TableCell>
                  <TableCell align="right">
                    <Button
                      variant="outlined"
                      size="small"
                      onClick={() => openEditModal(student)}
                    >
                      Edit
                    </Button>
                    <Button
                      variant="outlined"
                      size="small"
                      color="error"
                      onClick={() => handleDelete(student.rollNo)}
                      sx={{ ml: 1 }}
                    >
                      Delete
                    </Button>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>

        {!semanticMode && (
          <TablePagination
            component="div"
            count={totalElements}
            page={page}
            onPageChange={handleChangePage}
            rowsPerPage={rowsPerPage}
            onRowsPerPageChange={handleChangeRowsPerPage}
            rowsPerPageOptions={[5, 10, 25]}
          />
        )}
      </TableContainer>
    </Box>
  );
};

export default Students;
