package com.example.smartprinter.ui.quiz

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.example.smartprinter.data.model.QuizData
import com.example.smartprinter.databinding.FragmentQuizBinding
import com.example.smartprinter.ui.viewModel.QuizViewModel
import androidx.core.graphics.createBitmap


class QuizFragment : Fragment() {
    private lateinit var binding: FragmentQuizBinding
    private val viewModel: QuizViewModel by activityViewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentQuizBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.addQuestionButton.setOnClickListener {


            val question = binding.questionInput.text.toString()
            val options = listOf(
                binding.option1.text.toString().trim(),
                binding.option2.text.toString().trim(),
                binding.option3.text.toString().trim(),
                binding.option4.text.toString().trim(),
            )
            if (question.isEmpty() || options.any { it.isEmpty() }) {
                Toast.makeText(
                    requireContext(),
                    "Fill question and all options",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val quizQuestion = QuizData(question, options)

            viewModel.adQuiz(quizQuestion)


            // Clear inputs for next question
            binding.questionInput.text.clear()
            binding.option1.text.clear()
            binding.option2.text.clear()
            binding.option3.text.clear()
            binding.option4.text.clear()

        }
        binding.printQuizButton.setOnClickListener {
            printQuiz()


        }


    }

    private fun printQuiz() {
        val quizList = viewModel.quiz
        if (quizList.isEmpty()) {
            Toast.makeText(requireContext(), "Add at least one question", Toast.LENGTH_SHORT).show()
            return
        }

        val paint = Paint()
        paint.textSize = 40f
        paint.color = Color.BLACK

        val pageWidth = 1200
        val pageHeight = 1800
        val lineHeight = 60f

        val pages = mutableListOf<Bitmap>()

        // Create first page
        var currentBitmap = createBitmap(pageWidth, pageHeight)
        var canvas = Canvas(currentBitmap)
        var y = 50f

        quizList.forEachIndexed { index, q ->
            val questionLines = 1 + q.options.size + 1
            val requiredHeight = y + questionLines * lineHeight

            // Check if it fits, else create new page first
            if (requiredHeight > pageHeight) {
                pages.add(currentBitmap)
                currentBitmap = createBitmap(pageWidth, pageHeight)
                canvas = Canvas(currentBitmap)
                y = 50f
            }

            // Draw question AFTER checking page break
            canvas.drawText("${index + 1}. ${q.question}", 20f, y, paint)
            y += lineHeight

            q.options.forEachIndexed { i, opt ->
                canvas.drawText("${'A' + i}. $opt", 40f, y, paint)
                y += lineHeight
            }

            y += lineHeight / 2
        }
        // Add last page
        pages.add(currentBitmap)

        // Print all pages
        val printHelper = androidx.print.PrintHelper(requireContext())
        printHelper.scaleMode = androidx.print.PrintHelper.SCALE_MODE_FIT

        pages.forEachIndexed { i, bmp ->
            printHelper.printBitmap("Quiz Page ${i + 1}", bmp)
        }
    }

}