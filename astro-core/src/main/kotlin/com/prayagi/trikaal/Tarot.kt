package com.prayagi.trikaal

import java.time.LocalDate

data class TarotCard(val id: Int, val name: String, val nameHi: String, val arcana: String, val keyword: String, val keywordHi: String, val upright: String, val uprightHi: String)

object TarotDeck {
    val cards = listOf(
        TarotCard(0, "The Fool", "मूर्ख (The Fool)", "Major Arcana", "New Beginnings, Spontaneity", "नई शुरुआत, सहजता", "Embarking on a new journey with optimism and pure potential.", "नई शुरुआत और असीम संभावनाओं के साथ नए सफर की शुरुआत।"),
        TarotCard(1, "The Magician", "जादूगर (The Magician)", "Major Arcana", "Manifestation, Power, Resourcefulness", "प्रकटीकरण, शक्ति, कौशल", "You have all the tools and resources needed to achieve your goals.", "आपके पास अपने लक्ष्यों को प्राप्त करने के लिए सभी साधन और क्षमताएं मौजूद हैं।"),
        TarotCard(2, "The High Priestess", "महापुरोहित (The High Priestess)", "Major Arcana", "Intuition, Mystery, Inner Wisdom", "अंतर्ज्ञान, रहस्य, आंतरिक ज्ञान", "Trust your intuition and listen to your inner voice today.", "आज अपने अंतर्ज्ञान (intuition) पर भरोसा करें और अपनी आंतरिक आवाज़ सुनें।"),
        TarotCard(3, "The Empress", "साम्राग्गी (The Empress)", "Major Arcana", "Abundance, Nurturing, Creativity", "समृद्धि, पोषण, रचनात्मकता", "A time of great creativity, fertility, and material abundance.", "रचनात्मकता, प्रचुरता और भौतिक सुख-समृद्धि का उत्तम समय।"),
        TarotCard(4, "The Emperor", "सम्राट (The Emperor)", "Major Arcana", "Authority, Structure, Stability", "अधिकार, संरचना, स्थिरता", "Leadership, discipline, and establishing firm foundations.", "नेतृत्व, अनुशासन और जीवन में मजबूत नींव स्थापित करने का समय।"),
        TarotCard(5, "The Hierophant", "गुरु (The Hierophant)", "Major Arcana", "Tradition, Spiritual Wisdom, Guidance", "परंपरा, आध्यात्मिक ज्ञान, मार्गदर्शन", "Seeking traditional values, mentorship, and spiritual alignment.", "पारंपरिक मूल्यों, आध्यात्मिक ज्ञान और उचित मार्गदर्शन की प्राप्ति।"),
        TarotCard(6, "The Lovers", "प्रेमी (The Lovers)", "Major Arcana", "Love, Harmony, Choices", "प्रेम, सामंजस्य, चुनाव", "Deep connections, partnerships, and important choices aligned with your values.", "गहरे संबंध, आपसी तालमेल और जीवन के महत्वपूर्ण निर्णय।"),
        TarotCard(7, "The Chariot", "रथ (The Chariot)", "Major Arcana", "Determination, Success, Willpower", "दृढ़ निश्चय, सफलता, इच्छाशक्ति", "Overcoming obstacles through focus, discipline, and sheer determination.", "ध्यान, अनुशासन और दृढ़ संकल्प के साथ बाधाओं पर विजय।"),
        TarotCard(8, "Strength", "शक्ति (Strength)", "Major Arcana", "Courage, Patience, Compassion", "साहस, धैर्य, करुणा", "Inner strength, gentle control, and conquering challenges with grace.", "आंतरिक शक्ति, संयम और शालीनता से चुनौतियों का सामना।"),
        TarotCard(9, "The Hermit", "तपस्वी (The Hermit)", "Major Arcana", "Soul Searching, Introspection, Solitude", "आत्म-खोज, अंतर्दर्शन, एकांत", "Taking time out for self-reflection and inner guidance.", "आत्म-विश्लेषण, ध्यान और एकांत में आत्म-चिंतन का समय।"),
        TarotCard(10, "Wheel of Fortune", "भाग्य चक्र (Wheel of Fortune)", "Major Arcana", "Good Luck, Karma, Life Cycles", "सौभाग्य, कर्म, जीवन चक्र", "Positive turning points, destiny, and changing cycles of fortune.", "सकारात्मक बदलाव, भाग्य का पहिया और नए अवसर।"),
        TarotCard(11, "Justice", "न्याय (Justice)", "Major Arcana", "Fairness, Truth, Cause and Effect", "न्याय, सत्य, कारण और प्रभाव", "Fair decisions, karma, and accountability in all actions.", "निष्पक्ष निर्णय, सच्चाई और कर्म के अनुसार फल की प्राप्ति।"),
        TarotCard(12, "The Hanged Man", "लटका हुआ व्यक्ति (The Hanged Man)", "Major Arcana", "Surrender, New Perspective, Release", "समर्पण, नया दृष्टिकोण, त्याग", "Letting go of control and viewing situations from a fresh perspective.", "नियंत्रण छोड़ना और जीवन को एक नए दृष्टिकोण से देखना।"),
        TarotCard(13, "Death", "परिवर्तन (Death)", "Major Arcana", "Transformation, Endings, Rebirth", "रूपांतरण, अंत, पुनर्जन्म", "Ending an old phase to make way for wonderful new beginnings.", "पुराने दौर का अंत और एक नए व बेहतर जीवन की शुरुआत।"),
        TarotCard(14, "Temperance", "संयम (Temperance)", "Major Arcana", "Balance, Moderation, Patience", "संतुलन, संयम, धैर्य", "Finding middle ground, harmony, and peaceful integration.", "जीवन में संतुलन, शांति और संयम बनाए रखना।"),
        TarotCard(15, "The Devil", "मोह पाश (The Devil)", "Major Arcana", "Attachment, Shadow Self, Liberation", "मोह, बंधन, मुक्ति", "Recognizing unhealthy attachments and reclaiming personal freedom.", "नकारात्मक बंधनों और मोह से मुक्ति पाने का समय।"),
        TarotCard(16, "मीनार (The Tower)", "मीनार (The Tower)", "Major Arcana", "Sudden Change, Awakening, Revelation", "अचानक बदलाव, जागृति, प्रकटीकरण", "Sudden breakthroughs clearing away illusions for ultimate truth.", "भ्रम का टूटना और एक नई सच्चाई का प्रकटीकरण।"),
        TarotCard(17, "The Star", "तारा (The Star)", "Major Arcana", "Hope, Faith, Inspiration", "आशा, विश्वास, प्रेरणा", "Healing, renewed hope, and divine inspiration guiding your path.", "उपचार, नवीनीकृत आशा और दिव्य प्रेरणा।"),
        TarotCard(18, "The Moon", "चंद्रमा (The Moon)", "Major Arcana", "Illusion, Intuition, Dreams", "भ्रम, अंतर्ज्ञान, सपने", "Navigating uncertainty, trusting your intuition through subconscious realms.", "अनिश्चितता का सामना और अपनी अंतरात्मा पर भरोसा।"),
        TarotCard(19, "The Sun", "सूर्य (The Sun)", "Major Arcana", "Joy, Success, Vitality", "आनंद, सफलता, जीवन शक्ति", "Radiant happiness, warmth, success, and boundless positive energy.", "चमकती हुई खुशी, सफलता, उत्साह और सकारात्मक ऊर्जा।"),
        TarotCard(20, "Judgement", "फैसला (Judgement)", "Major Arcana", "Rebirth, Inner Calling, Absolution", "पुनर्जन्म, आंतरिक पुकार, मुक्ति", "Awakening to a higher calling and evaluating past choices.", "एक नई चेतना का उदय और अतीत के अनुभवों से सीख।"),
        TarotCard(21, "The World", "संसार (The World)", "Major Arcana", "Completion, Accomplishment, Travel", "पूर्णता, उपलब्धि, यात्रा", "Successfully finishing a major life cycle and celebrating wholeness.", "एक बड़े चक्र की पूर्णता और शानदार सफलता का जश्न।")
    )

    fun dailyCard(date: LocalDate = LocalDate.now()): TarotCard {
        val dayIndex = Math.abs(date.toEpochDay().toInt()) % cards.size
        return cards[dayIndex]
    }
}
