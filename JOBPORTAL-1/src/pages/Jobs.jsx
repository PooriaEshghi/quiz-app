import Search from "../components/Search";
import JobById from "../components/JobById";
import CreateJob from "../components/CreateJob";
import { useState, useEffect, useCallback } from "react";
import {
  fetchInitialPosts,
  fetchPostsByKeyword,
  fetchPostsBySemantic,
  reindexJobEmbeddings,
} from "../api/posts-api";
import SearchBoxJob from "../components/SearchBoxJob";
import { Alert, Snackbar } from "@mui/material";

const Jobs = () => {
  const [posts, setPosts] = useState([]);
  const [toast, setToast] = useState(null);

  const fetchPosts = useCallback(async () => {
    const data = await fetchInitialPosts();
    setPosts(data);
  }, []);

  const handleSearch = async (searchTerm, mode = "semantic") => {
    const keyword = searchTerm.trim();
    if (!keyword) {
      fetchPosts();
      return;
    }
    try {
      const result =
        mode === "semantic"
          ? await fetchPostsBySemantic(keyword)
          : await fetchPostsByKeyword(keyword);
      setPosts(result);
      if (mode === "semantic" && (!result || result.length === 0)) {
        setToast(
          "Nessun risultato semantico. Prova Reindex AI oppure la modalità Keyword."
        );
      }
    } catch (error) {
      console.error("Error searching posts:", error);
      setToast(
        "Errore ricerca. Verifica backend e (se semantica) Ollama + nomic-embed-text."
      );
    }
  };

  const handleReindex = async () => {
    try {
      const data = await reindexJobEmbeddings();
      setToast(
        `Embedding aggiornati: ${data.indexed} job (totale in DB: ${data.embeddingCount}).`
      );
    } catch (error) {
      console.error(error);
      setToast(
        "Reindex fallito. Avvia Ollama e fai: ollama pull nomic-embed-text"
      );
      throw error;
    }
  };

  useEffect(() => {
    fetchPosts();
  }, [fetchPosts]);

  return (
    <div>
      <SearchBoxJob onSearch={handleSearch} onReindex={handleReindex} />
      <Search posts={posts} onDeleted={fetchPosts} />
      <JobById />
      <CreateJob onCreated={fetchPosts} />

      <Snackbar
        open={Boolean(toast)}
        autoHideDuration={6000}
        onClose={() => setToast(null)}
        anchorOrigin={{ vertical: "bottom", horizontal: "center" }}
      >
        <Alert
          onClose={() => setToast(null)}
          severity="info"
          variant="filled"
          sx={{ width: "100%" }}
        >
          {toast}
        </Alert>
      </Snackbar>
    </div>
  );
};

export default Jobs;
