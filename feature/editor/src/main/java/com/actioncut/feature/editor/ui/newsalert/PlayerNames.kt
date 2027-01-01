package com.actioncut.feature.editor.ui.newsalert

/** Player name matching: Tamil spellings and strict full-name comparison. */
internal object PlayerNames {

    /** English full name to Tamil spellings (separated by |). */
    private val TAMIL: Map<String, String> = mapOf(
        "Rohit Sharma" to "ரோஹித் சர்மா|ரோகித் சர்மா|ரோஹித் ஷர்மா|ரோஹித்|ரோகித்",
        "Virat Kohli" to "விராட் கோலி|விராட் கோஹ்லி|விராட்|கோலி|கோஹ்லி",
        "Shubman Gill" to "சுப்மன் கில்|ஷுப்மன் கில்|சுப்மன்|ஷுப்மன்",
        "Shreyas Iyer" to "ஷ்ரேயாஸ் அய்யர்|ஷ்ரேயாஸ் ஐயர்|ஸ்ரேயாஸ் அய்யர்|ஸ்ரேயாஸ் ஐயர்|ஷ்ரேயாஸ்|ஸ்ரேயாஸ்",
        "KL Rahul" to "கேஎல் ராகுல்|கே.எல். ராகுல்|கே எல் ராகுல்",
        "Rahul Tripathi" to "ராகுல் திரிபாதி",
        "Rahul Chahar" to "ராகுல் சஹார்",
        "Rahul Dravid" to "ராகுல் டிராவிட்",
        "Hardik Pandya" to "ஹர்திக் பாண்டியா|ஹர்திக்",
        "Krunal Pandya" to "க்ருணால் பாண்டியா|குருணால் பாண்டியா",
        "Ruturaj Gaikwad" to "ருதுராஜ் கெய்க்வாட்|ருதுராஜ்",
        "Suryakumar Yadav" to "சூர்யகுமார் யாதவ்|சூர்யகுமார்",
        "Kuldeep Yadav" to "குல்தீப் யாதவ்|குல்தீப்",
        "Rishabh Pant" to "ரிஷப் பண்ட்|ரிஷப் பந்த்|ரிஷப்",
        "Ishan Kishan" to "இஷான் கிஷன்|இஷான் கிஷான்|இஷான்",
        "Sanju Samson" to "சஞ்சு சாம்சன்|சஞ்சு",
        "Yashasvi Jaiswal" to "யஷஸ்வி ஜெய்ஸ்வால்|ஜெய்ஸ்வால்",
        "Abhishek Sharma" to "அபிஷேக் சர்மா|அபிஷேக் ஷர்மா",
        "Tilak Varma" to "திலக் வர்மா",
        "Rinku Singh" to "ரிங்கு சிங்",
        "Shivam Dube" to "சிவம் துபே|ஷிவம் துபே",
        "Ravindra Jadeja" to "ரவீந்திர ஜடேஜா|ஜடேஜா",
        "Axar Patel" to "அக்சர் படேல்|அக்ஷர் படேல்|அக்சர் பட்டேல்",
        "Washington Sundar" to "வாஷிங்டன் சுந்தர்",
        "Ravichandran Ashwin" to "ரவிச்சந்திரன் அஸ்வின்|அஸ்வின்",
        "Varun Chakaravarthy" to "வருண் சக்கரவர்த்தி|வருண் சக்ரவர்த்தி",
        "Yuzvendra Chahal" to "யுஸ்வேந்திர சாஹல்|சாஹல்",
        "Ravi Bishnoi" to "ரவி பிஷ்னோய்",
        "Jasprit Bumrah" to "ஜஸ்பிரித் பும்ரா|பும்ரா",
        "Mohammed Siraj" to "முகமது சிராஜ்|சிராஜ்",
        "Mohammed Shami" to "முகமது ஷமி|ஷமி",
        "Arshdeep Singh" to "அர்ஷ்தீப் சிங்|அர்ஷ்தீப்",
        "Harshit Rana" to "ஹர்ஷித் ராணா",
        "Prasidh Krishna" to "பிரசித் கிருஷ்ணா",
        "Mukesh Kumar" to "முகேஷ் குமார்",
        "Avesh Khan" to "ஆவேஷ் கான்",
        "Khaleel Ahmed" to "கலீல் அகமது",
        "Shardul Thakur" to "ஷர்துல் தாக்கூர்",
        "Bhuvneshwar Kumar" to "புவனேஷ்வர் குமார்",
        "Deepak Chahar" to "தீபக் சஹார்",
        "T Natarajan" to "டி நடராஜன்|நடராஜன்",
        "Nitish Kumar Reddy" to "நிதீஷ் குமார் ரெட்டி|நிதீஷ் ரெட்டி",
        "Sai Sudharsan" to "சாய் சுதர்சன்",
        "Dhruv Jurel" to "துருவ் ஜூரல்",
        "Riyan Parag" to "ரியான் பராக்",
        "Vaibhav Suryavanshi" to "வைபவ் சூர்யவன்ஷி",
        "MS Dhoni" to "எம்எஸ் தோனி|எம்.எஸ். தோனி|தோனி",
        "Gautam Gambhir" to "கவுதம் கம்பீர்|கௌதம் கம்பீர்|கம்பீர்",
        "Travis Head" to "டிராவிஸ் ஹெட்",
        "Steve Smith" to "ஸ்டீவ் ஸ்மித்",
        "Pat Cummins" to "பேட் கம்மின்ஸ்|பாட் கம்மின்ஸ்",
        "Mitchell Starc" to "மிட்செல் ஸ்டார்க்",
        "Glenn Maxwell" to "கிளென் மேக்ஸ்வெல்|மேக்ஸ்வெல்",
        "Joe Root" to "ஜோ ரூட்",
        "Ben Stokes" to "பென் ஸ்டோக்ஸ்",
        "Jos Buttler" to "ஜோஸ் பட்லர்",
        "Harry Brook" to "ஹாரி புரூக்",
        "Kane Williamson" to "கேன் வில்லியம்சன்",
        "Rachin Ravindra" to "ரச்சின் ரவீந்திரா",
        "Babar Azam" to "பாபர் அசாம்",
        "Shaheen Afridi" to "ஷாஹீன் அப்ரிடி|ஷாஹீன் அஃப்ரிடி",
        "Quinton de Kock" to "குவின்டன் டி காக்",
        "Heinrich Klaasen" to "ஹென்ரிச் கிளாசன்",
        "Kagiso Rabada" to "ககிசோ ரபாடா",
        "Rashid Khan" to "ரஷித் கான்",
        "Nicholas Pooran" to "நிக்கோலஸ் பூரன்",
        "Wanindu Hasaranga" to "வனிந்து ஹசரங்கா",
    )

    private val ALIASES: List<Pair<String, String>> =
        TAMIL.flatMap { (english, spellings) -> spellings.split('|').map { it to english } }

    /** Other English spellings of the same full name. */
    private val SAME_PERSON = mapOf(
        "lokeshrahul" to "klrahul",
        "mahendrasinghdhoni" to "msdhoni",
        "varunchakravarthy" to "varunchakaravarthy",
        "thangarasunatarajan" to "tnatarajan",
        "bsaisudharsan" to "saisudharsan",
    )

    /** Comparison key for a whole name. Keeps Tamil letters and vowel signs. */
    fun key(name: String): String {
        val plain = name.lowercase().replace(Regex("[^\\p{L}\\p{M}\\p{N}]"), "")
        return SAME_PERSON[plain] ?: plain
    }

    /** The first Tamil player name written in [text]; the longest spelling wins. */
    fun findTamil(text: String): String? =
        ALIASES.mapNotNull { (tamil, english) ->
            var at = text.indexOf(tamil)
            // Skip hits that start in the middle of another word.
            while (at > 0 && (text[at - 1].isLetter() || text[at - 1] in '\u0B80'..'\u0BFF')) {
                at = text.indexOf(tamil, at + 1)
            }
            if (at < 0) null else Triple(at, tamil.length, english)
        }.minWithOrNull(compareBy<Triple<Int, Int, String>> { it.first }.thenByDescending { it.second })
            ?.third
}
