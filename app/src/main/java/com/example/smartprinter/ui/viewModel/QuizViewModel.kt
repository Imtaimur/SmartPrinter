package com.example.smartprinter.ui.viewModel

import androidx.lifecycle.ViewModel
import com.example.smartprinter.data.model.QuizData

class QuizViewModel : ViewModel() {
    val quiz = mutableListOf<QuizData>()


    fun adQuiz(quizData: QuizData) {
        quiz.add(quizData)
    }

    fun clearQuestion() {
        quiz.clear()


    }
}