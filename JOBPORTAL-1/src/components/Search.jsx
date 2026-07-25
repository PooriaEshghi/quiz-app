import { Box, Grid, Typography, Dialog } from "@mui/material";
import { useState } from "react";
import { deleteJobPost, updateJobPost } from "../api/posts-api";
import ModalEditJob from "./ModalEditJob";
import JobCard from "./JobCard";
import { generateJobDescriptionFromJobPost } from "../api/ai-api";

const Search = ({ posts = [], onDeleted }) => {
  // il post in editing è l'unica fonte di verità: se valorizzato, il modale è aperto
  const [selectedPost, setSelectedPost] = useState(null);
  // summary per postId (non un'unica stringa per tutte le card)
  const [summaries, setSummaries] = useState({});
  const [loadingAiId, setLoadingAiId] = useState(null);

  const closeEditModal = () => setSelectedPost(null);

  const handleDelete = async (id) => {
    try {
      await deleteJobPost(id);
      onDeleted(); // ricarica la lista dopo la cancellazione
    } catch (error) {
      console.error("Errore durante l'eliminazione", error);
    }
  };

  const handleEdited = async (id, updatedPost) => {
    try {
      await updateJobPost(id, updatedPost);
      closeEditModal();
      onDeleted(); // ricarica la lista dopo la modifica
    } catch (error) {
      console.error("Errore durante l'aggiornamento", error);
    }
  };

  const handleGetJobDescription = async (postId) => {
    setLoadingAiId(postId);
    try {
      const jobSummary = await generateJobDescriptionFromJobPost(postId);
      setSummaries((prev) => ({ ...prev, [postId]: jobSummary }));
    } catch (error) {
      console.error("Errore durante la generazione della job description", error);
    } finally {
      setLoadingAiId(null);
    }
  };

  return (
    <Box sx={{ flexGrow: 1 }}>
      <Grid container spacing={2} sx={{ p: 2 }}>
        {posts.map((post) => (
          <Grid key={post.postId} item xs={12} md={6} lg={4}>
            <JobCard
              post={post}
              onEdit={setSelectedPost}
              onDelete={handleDelete}
              handleGetJobDescription={handleGetJobDescription}
              summary={summaries[post.postId]}
              loadingAi={loadingAiId === post.postId}
            />
          </Grid>
        ))}
      </Grid>

      <Dialog open={Boolean(selectedPost)} onClose={closeEditModal}>
        <Box sx={{ p: 3 }}>
          <Typography variant="h5" gutterBottom>
            Edit Job Post
          </Typography>
          {selectedPost && (
            <ModalEditJob post={selectedPost} onEdited={handleEdited} />
          )}
        </Box>
      </Dialog>
    </Box>
  );
};

export default Search;
