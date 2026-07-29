import {
  Card,
  CardContent,
  Typography,
  RadioGroup,
  FormControlLabel,
  Radio,
  FormControl,
  FormLabel,
} from "@mui/material";
import type { Question, QuestionWrapper } from "../types";

export interface QuestionCardProps {
  question: Question | QuestionWrapper | null | undefined;
  selected?: string;
  onSelect?: (value: string) => void;
  readOnly?: boolean;
}

/** Una domanda a scelta multipla (4 option). */
const QuestionCard = ({
  question,
  selected = "",
  onSelect,
  readOnly = false,
}: QuestionCardProps) => {
  if (!question) return null;

  const options = [
    question.option1,
    question.option2,
    question.option3,
    question.option4,
  ].filter(Boolean);

  return (
    <Card variant="outlined" sx={{ mb: 2 }}>
      <CardContent>
        <FormControl component="fieldset" fullWidth disabled={readOnly}>
          <FormLabel component="legend" sx={{ mb: 1, color: "text.primary" }}>
            <Typography variant="subtitle1" component="span" fontWeight={600}>
              {question.questionTitle}
            </Typography>
            {"category" in question && question.category && (
              <Typography variant="caption" color="text.secondary" display="block">
                {question.category}
                {question.difficultyLevel ? ` · ${question.difficultyLevel}` : ""}
              </Typography>
            )}
          </FormLabel>
          <RadioGroup
            value={selected}
            onChange={(e) => onSelect?.(e.target.value)}
          >
            {options.map((opt) => (
              <FormControlLabel
                key={opt}
                value={opt}
                control={<Radio size="small" />}
                label={opt}
              />
            ))}
          </RadioGroup>
        </FormControl>
      </CardContent>
    </Card>
  );
};

export default QuestionCard;
