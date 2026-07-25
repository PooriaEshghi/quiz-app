import {
  Card,
  CardContent,
  CardActions,
  Typography,
  Button,
  Stack,
  Chip,
  CircularProgress,
} from "@mui/material";

/**
 * Card di un singolo job post.
 * @param post     l'oggetto job post
 * @param onEdit   callback(post)  invocata al click su "Edit"
 * @param onDelete callback(id)    invocata al click su "Delete"
 * @param handleGetJobDescription callback(postId) invocata al click su "Get Job Description"
 * @param summary  testo AI per questo post (opzionale)
 * @param loadingAi true mentre si genera il summary
 */
function JobCard({
  post,
  onEdit,
  onDelete,
  handleGetJobDescription,
  summary,
  loadingAi = false,
}) {
  const skills = post.postTechStack ?? [];

  return (
    <Card sx={{ height: "100%", display: "flex", flexDirection: "column" }}>
      <CardContent sx={{ flexGrow: 1 }}>
        <Typography variant="h5" sx={{ fontWeight: 600 }} gutterBottom>
          {post.postProfile}
        </Typography>

        <Typography variant="body1" sx={{ color: "text.secondary", mb: 2 }}>
          {post.postDesc}
        </Typography>

        <Typography variant="subtitle2" gutterBottom>
          Esperienza richiesta: {post.reqExperience} anni
        </Typography>

        {skills.length > 0 && (
          <Stack
            direction="row"
            spacing={1}
            useFlexGap
            flexWrap="wrap"
            sx={{ mt: 1 }}
          >
            {skills.map((skill) => (
              <Chip key={skill} label={skill} size="small" />
            ))}
          </Stack>
        )}

        {summary ? (
          <Typography
            variant="body2"
            component="div"
            sx={{ color: "text.secondary", mt: 2, whiteSpace: "pre-wrap" }}
          >
            <strong>Riassunto AI:</strong>
            <br />
            {summary}
          </Typography>
        ) : null}
      </CardContent>

      <CardActions sx={{ px: 2, pb: 2, flexWrap: "wrap", gap: 1 }}>
        <Button size="small" variant="outlined" onClick={() => onEdit(post)}>
          Edit
        </Button>
        <Button
          size="small"
          variant="outlined"
          color="error"
          onClick={() => onDelete(post.postId)}
        >
          Delete
        </Button>
        {typeof handleGetJobDescription === "function" && (
          <Button
            size="small"
            variant="outlined"
            color="primary"
            disabled={loadingAi}
            onClick={() => handleGetJobDescription(post.postId)}
            startIcon={
              loadingAi ? <CircularProgress size={14} color="inherit" /> : null
            }
          >
            {loadingAi ? "Generazione..." : "Riassunto AI"}
          </Button>
        )}
      </CardActions>
    </Card>
  );
}

export default JobCard;
