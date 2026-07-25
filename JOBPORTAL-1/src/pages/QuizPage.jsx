import { useState } from "react";
import {getQuiz} from "../api/questions-api"
import { Box, Button } from "@mui/material";

const QuizPage = () => {
    const [questions, setQuestions] = useState([]);
    
    const getQuestions = async () => {
        const data = await getQuiz();
        setQuestions(data);
        console.log(data);
        
    } 
    return(
        <Box>
            <Button variant="contained" color="success" onClick={getQuestions}>
              Start Quiz
            </Button>
        </Box>
    );
}

export default QuizPage;