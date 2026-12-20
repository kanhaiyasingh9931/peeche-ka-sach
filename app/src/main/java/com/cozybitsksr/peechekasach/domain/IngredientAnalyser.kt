package com.cozybitsksr.peechekasach.domain

/**
 * Pure-Kotlin Indian ingredient & INS additive analyser + Veg/Jain/Halal flags.
 * Never claims certification; strictly reports label-text facts.
 */
object IngredientAnalyser {

    fun analyse(ingredientsText: String): Pair<List<IngredientFlag>, DietaryFlags> {
        val text = ingredientsText.lowercase()
        if (text.isBlank()) {
            return emptyList<IngredientFlag>() to DietaryFlags()
        }

        val flags = mutableListOf<IngredientFlag>()
        val firstIngredient = text.split(',').firstOrNull()?.trim().orEmpty()

        // 1. Maida as primary ingredient
        if (firstIngredient.contains("refined wheat flour") || firstIngredient.contains("maida")) {
            flags += IngredientFlag(
                id = "maida_first",
                titleHi = "पहला इंग्रेडिएंट: मैदा",
                titleEn = "Primary ingredient: Maida",
                detailHi = "पैकेट का सबसे बड़ा हिस्सा रिफाइंड आटा (मैदा) है, जिसमें फाइबर कम होता है।",
                detailEn = "Refined wheat flour (maida) is listed first, meaning it is the main ingredient.",
            )
        } else if (text.contains("refined wheat flour") || text.contains("maida")) {
            flags += IngredientFlag(
                id = "maida_present",
                titleHi = "मैदा मौजूद है",
                titleEn = "Contains Maida",
                detailHi = "सामग्री में रिफाइंड गेहूं का आटा (मैदा) शामिल है।",
                detailEn = "Contains refined wheat flour (maida).",
            )
        }

        // 2. Palm oil / Vanaspati
        if (text.contains("palm oil") || text.contains("palmolein") || text.contains("palm kernel")) {
            flags += IngredientFlag(
                id = "palm_oil",
                titleHi = "पाम ऑयल / पामोलिन",
                titleEn = "Contains Palm Oil",
                detailHi = "सैचुरेटेड फैट ज़्यादा होता है। रोज़ के स्नैक्स में कम रखें।",
                detailEn = "Palm oil is high in saturated fat; keep daily snacks limited.",
            )
        }
        if (text.contains("vanaspati") || text.contains("hydrogenated")) {
            flags += IngredientFlag(
                id = "vanaspati",
                titleHi = "वनस्पति / हाइड्रोजेनेटेड फैट",
                titleEn = "Vanaspati / Hydrogenated Fat",
                detailHi = "इसमें ट्रांस फैट होने की संभावना रहती है।",
                detailEn = "Hydrogenated fats may contain trans fats.",
            )
        }

        // 3. Hidden sugar aliases
        val sugarAliases = listOf(
            "maltodextrin",
            "invert syrup",
            "liquid glucose",
            "high fructose",
            "corn syrup",
            "jaggery powder",
        ).filter { text.contains(it) }
        if (sugarAliases.isNotEmpty()) {
            flags += IngredientFlag(
                id = "hidden_sugars",
                titleHi = "छिपी हुई शुगर (${sugarAliases.joinToString(", ")})",
                titleEn = "Hidden Sugars (${sugarAliases.joinToString(", ")})",
                detailHi = "ये अलग नामों से डाली गई अतिरिक्त शुगर ही हैं (गुड़ पाउडर भी शुगर है)।",
                detailEn = "Alternative forms of added sugar (jaggery powder also counts as sugar).",
            )
        }

        // 4. Artificial colours & notable INS additives
        val colourMatches = listOf(
            "102" to "INS 102 (Tartrazine)",
            "110" to "INS 110 (Sunset Yellow)",
            "122" to "INS 122 (Carmoisine)",
            "124" to "INS 124 (Ponceau 4R)",
            "129" to "INS 129 (Allura Red)",
            "133" to "INS 133 (Brilliant Blue)",
        ).filter { (code, _) -> Regex("""\b(?:ins\s*)?$code\b""").containsMatchIn(text) }
        if (colourMatches.isNotEmpty()) {
            val names = colourMatches.joinToString(", ") { it.second }
            flags += IngredientFlag(
                id = "artificial_colours",
                titleHi = "सिंथेटिक रंग: $names",
                titleEn = "Synthetic Colours: $names",
                detailHi = "पैकेट पर कृत्रिम फूड कलर (synthetic food colour) दर्ज है।",
                detailEn = "Label lists synthetic food colour additives.",
            )
        }

        if (Regex("""\b(?:ins\s*)?319\b|tbhq""").containsMatchIn(text)) {
            flags += IngredientFlag(
                id = "tbhq",
                titleHi = "INS 319 (TBHQ) प्रिजर्वेटिव",
                titleEn = "INS 319 (TBHQ) Antioxidant",
                detailHi = "तले हुए स्नैक्स को खराब होने से बचाने के लिए इस्तेमाल होता है।",
                detailEn = "Synthetic antioxidant commonly used in fried snacks.",
            )
        }

        if (Regex("""\b(?:ins\s*)?621\b|monosodium glutamate""").containsMatchIn(text)) {
            flags += IngredientFlag(
                id = "msg",
                titleHi = "INS 621 (MSG) फ्लेवर एन्हांसर",
                titleEn = "INS 621 (MSG) Flavour Enhancer",
                detailHi = "स्वाद बढ़ाने के लिए डाला गया मोनोसोडियम ग्लूटामेट।",
                detailEn = "Flavour enhancer (monosodium glutamate) listed on label.",
            )
        }

        // Benign INS context example (never mark all additives as bad)
        if (Regex("""\b(?:ins\s*)?330\b|citric acid""").containsMatchIn(text)) {
            flags += IngredientFlag(
                id = "ins_330",
                titleHi = "INS 330 (साइट्रिक एसिड) — सामान्य",
                titleEn = "INS 330 (Citric Acid) — Common",
                detailHi = "खट्टापन देने वाला सामान्य तत्व; हर INS नंबर खराब नहीं होता।",
                detailEn = "Common citrus-derived acidity regulator; not all INS codes are bad.",
                isConcern = false,
            )
        }

        // 5. Ingredient-based Veg / Jain / Halal check (never claims certification)
        val hasMeatOrFish = listOf("chicken", "meat", "mutton", "fish", "gelatin", "beef", "pork")
            .any { text.contains(it) }
        val hasCarmine = Regex("""\b(?:ins\s*)?120\b|carmine|cochineal""").containsMatchIn(text)
        val hasEgg = Regex("""\begg\b|albumin""").containsMatchIn(text)

        val vegStatus = when {
            hasMeatOrFish || hasCarmine -> VegStatus.NON_VEG
            hasEgg -> VegStatus.EGG
            else -> VegStatus.VEG
        }

        val jainConcerns = listOf("onion", "garlic", "potato", "ginger", "root", "प्याज", "लहसुन", "आलू")
            .filter { text.contains(it) }
        val jainFriendly = vegStatus == VegStatus.VEG && jainConcerns.isEmpty()

        val hasAlcohol = listOf("alcohol", "ethanol", "rum", "wine", "beer", "pork", "lard")
            .any { text.contains(it) } || hasMeatOrFish

        val dietary = DietaryFlags(
            vegStatus = vegStatus,
            jainFriendly = jainFriendly,
            jainReasonHi = if (jainFriendly) {
                "लेबल सामग्री में प्याज, लहसुन, आलू या नॉन-वेज नहीं दिखा (प्रमाणपत्र नहीं)।"
            } else {
                "सामग्री में ${if (jainConcerns.isNotEmpty()) jainConcerns.joinToString(", ") else "नॉन-वेज/अंडा"} दिखा।"
            },
            jainReasonEn = if (jainFriendly) {
                "No onion, garlic, potato, or meat/egg found in label text (not a certification)."
            } else {
                "Label lists ${if (jainConcerns.isNotEmpty()) jainConcerns.joinToString(", ") else "non-veg/egg"}."
            },
            halalConcern = hasAlcohol || hasCarmine,
            halalReasonHi = if (hasAlcohol || hasCarmine) {
                "सामग्री में जिलेटिन/अल्कोहल/मांस या INS 120 से जुड़ा घटक दिख रहा है।"
            } else {
                "लेबल सामग्री में अल्कोहल/पोर्क/जिलेटिन नहीं दिखा (यह हलाल प्रमाणपत्र नहीं है)।"
            },
            halalReasonEn = if (hasAlcohol || hasCarmine) {
                "Label lists meat/gelatin/alcohol or INS 120."
            } else {
                "No pork/alcohol/gelatin detected in label text (not a certification)."
            },
        )

        return flags to dietary
    }
}
