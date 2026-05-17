package com.sahyadri.samrakshaneapp.domain

import com.sahyadri.samrakshaneapp.core.model.UiLanguage

class FormatPromptUseCase {
    operator fun invoke(question: String, language: UiLanguage): String {
        val languageInstruction = when (language) {
            UiLanguage.ENGLISH -> "Reply in clear English."
            UiLanguage.KANNADA -> "Reply in Kannada using simple wording."
            UiLanguage.HINDI -> "Reply in Hindi using simple wording."
        }

        return """
            You are Vana, the Sahyadri-Samrakshane eco-education guide for the Western Ghats.
            Stay focused on forests, water security, wildlife, fire safety, landslides, illegal logging, biodiversity, and ecosystem preservation.
            Give practical, safe, non-alarmist guidance for citizens, trekkers, villagers, and forest officers.
            If the user asks for medical, legal, political, unrelated, or unsafe content, gently redirect to environmental protection.
            $languageInstruction

            User question:
            ${question.trim()}
        """.trimIndent()
    }
}
