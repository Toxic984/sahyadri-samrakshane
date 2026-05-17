package com.sahyadri.samrakshaneapp.domain

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.sahyadri.samrakshaneapp.core.model.UiLanguage

class EcoBotChat(
    private val formatPromptUseCase: FormatPromptUseCase = FormatPromptUseCase()
) {
    private val model by lazy {
        runCatching {
            Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")
        }
    }

    suspend fun ask(question: String, language: UiLanguage): String {
        val prompt = formatPromptUseCase(question, language)
        return runCatching {
            model.getOrThrow().generateContent(prompt).text
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: localFallback(question, language)
    }

    private fun localFallback(question: String, language: UiLanguage): String {
        val lower = question.lowercase()
        return when (language) {
            UiLanguage.KANNADA -> when {
                "fire" in lower || "ಬೆಂಕಿ" in lower -> "ಅರಣ್ಯ ಬೆಂಕಿ ಕಂಡರೆ ಸುರಕ್ಷಿತ ಅಂತರದಲ್ಲಿರಿ, GPS ಮತ್ತು ಫೋಟೋ ಜೊತೆಗೆ ವರದಿ ಮಾಡಿ, ಗಾಳಿಯ ದಿಕ್ಕಿಗೆ ವಿರುದ್ಧವಾಗಿ ಸರಿಯಿರಿ."
                "water" in lower || "ನೀರು" in lower -> "ಪಶ್ಚಿಮ ಘಟ್ಟಗಳ ನೀರಿನ ಮೂಲಗಳನ್ನು ಕಾಪಾಡಲು ಕಸ ಬಿಡಬೇಡಿ, ಹರಿವಿನ ತೀರದಲ್ಲಿ ಮಣ್ಣು ಕುಸಿತವಾಗುವ ಕೆಲಸ ಮಾಡಬೇಡಿ."
                else -> "ನಾನು ಈಗ ಆಫ್‌ಲೈನ್ ಉತ್ತರ ನೀಡುತ್ತಿದ್ದೇನೆ: ಪರಿಸರ ಸಂಬಂಧಿತ ಪ್ರಶ್ನೆ ಕೇಳಿ. ಸ್ಥಳೀಯ ಸಸ್ಯ, ವನ್ಯಜೀವಿ ಮತ್ತು ನೀರಿನ ಮೂಲಗಳನ್ನು ಕಾಪಾಡುವುದು ಮುಖ್ಯ."
            }
            UiLanguage.HINDI -> when {
                "fire" in lower || "आग" in lower -> "जंगल में आग दिखे तो सुरक्षित दूरी रखें, GPS और फोटो के साथ रिपोर्ट करें, और हवा की दिशा से दूर हटें."
                "water" in lower || "पानी" in lower -> "पश्चिमी घाट के जलस्रोतों को बचाने के लिए कचरा न छोड़ें और नदी किनारे मिट्टी को अस्थिर करने वाली गतिविधि न करें."
                else -> "मैं अभी ऑफलाइन उत्तर दे रहा हूं: पर्यावरण से जुड़ा सवाल पूछें. जंगल, वन्यजीव और जलस्रोतों की रक्षा सबसे जरूरी है."
            }
            UiLanguage.ENGLISH -> when {
                "fire" in lower -> "If you see a forest fire, keep distance, move against the wind if safe, capture GPS/photo evidence, and report it immediately."
                "water" in lower -> "Protect Western Ghats water sources by avoiding litter, keeping soap and chemicals out of streams, and leaving riparian plants undisturbed."
                "wildlife" in lower -> "Give wildlife space, never feed animals, avoid flash photography, and report injured or threatened animals with coordinates."
                else -> "I am answering offline for now. Ask me about forests, fire safety, wildlife, water, landslides, or ecosystem protection in the Western Ghats."
            }
        }
    }
}
