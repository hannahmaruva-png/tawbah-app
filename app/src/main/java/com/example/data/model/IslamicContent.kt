package com.example.data.model

enum class DuaCategory(val label: String) {
    ALL("All"),
    MASTER("Sayyidul Istighfar"),
    DEEP_REGRET("Deep Regret"),
    TONGUE_AND_GAZE("Tongue & Gaze"),
    STEADFASTNESS("Steadfastness"),
    NIGHTLY("Nightly")
}

data class ForgivenessDua(
    val id: String,
    val title: String,
    val category: DuaCategory,
    val situationNote: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val reference: String,
    val linkedDhikrKey: String? = null
)

data class IslamicReminder(
    val id: String,
    val title: String,
    val arabic: String,
    val translation: String,
    val source: String,
    val reflectionPrompt: String
)

data class DhikrPreset(
    val key: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val defaultTarget: Long,
    val virtueNote: String
)

object IslamicContentCatalog {

    val dhikrPresets: List<DhikrPreset> = listOf(
        DhikrPreset(
            key = "astaghfirullah",
            title = "Astaghfirullah",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullāh",
            translation = "I seek the forgiveness of Allah.",
            defaultTarget = 100L,
            virtueNote = "The Prophet (peace be upon him) sought Allah's forgiveness more than seventy times each day (Sahih al-Bukhari)."
        ),
        DhikrPreset(
            key = "astaghfirullah_azim",
            title = "Istighfar of Return",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Astaghfirullāh al-‘Aẓīm alladhī lā ilāha illā Huwa al-Ḥayy al-Qayyūm wa atūbu ilayh",
            translation = "I seek forgiveness from Allah the Almighty, besides Whom there is no deity, the Ever-Living, the Sustainer of all, and I turn to Him in repentance.",
            defaultTarget = 33L,
            virtueNote = "Whoever says this receives Allah's forgiveness even for major slips (Abu Dawud, Tirmidhi)."
        ),
        DhikrPreset(
            key = "yunus_dua",
            title = "Tasbih of Yunus",
            arabic = "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            transliteration = "Lā ilāha illā Anta subḥānaka innī kuntu minaẓ-ẓālimīn",
            translation = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            defaultTarget = 33L,
            virtueNote = "No Muslim supplicates with these words in distress except that Allah answers them (Tirmidhi, Surah Al-Anbiya 21:87)."
        ),
        DhikrPreset(
            key = "subhanallah",
            title = "SubhanAllah",
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "SubḥānAllāh",
            translation = "Glory and perfection belong to Allah.",
            defaultTarget = 33L,
            virtueNote = "Part of the post-prayer Tasbih Fatimi that steadies the heart in remembrance."
        ),
        DhikrPreset(
            key = "alhamdulillah",
            title = "Alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alḥamdulillāh",
            translation = "All praise and gratitude belong to Allah.",
            defaultTarget = 33L,
            virtueNote = "Gratitude fills the scale of good deeds and protects the heart from heedlessness (Sahih Muslim)."
        ),
        DhikrPreset(
            key = "allahu_akbar",
            title = "Allahu Akbar",
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allāhu Akbar",
            translation = "Allah is the Greatest.",
            defaultTarget = 34L,
            virtueNote = "Reminds the soul that Allah is greater than every temptation, habit, or fear."
        ),
        DhikrPreset(
            key = "hawqala",
            title = "Al-Hawqalah",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Lā ḥawla wa lā quwwata illā billāh",
            translation = "There is no power to avoid sin and no strength to obey except through Allah.",
            defaultTarget = 33L,
            virtueNote = "A treasure from the treasures of Paradise for seeking strength against temptation (Bukhari & Muslim)."
        )
    )

    val forgivenessDuas: List<ForgivenessDua> = listOf(
        ForgivenessDua(
            id = "sayyidul_istighfar",
            title = "Sayyidul Istighfar (Master Supplication)",
            category = DuaCategory.MASTER,
            situationNote = "For sincere, wholehearted repentance morning and night.",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allāhumma Anta Rabbī lā ilāha illā Anta, khalaqtanī wa ana ‘abduka, wa ana ‘alā ‘ahdika wa wa‘dika mastaṭa‘tu, a‘ūdhu bika min sharri mā ṣana‘tu, abū’u laka bini‘matika ‘alayya, wa abū’u bidhanbī faghfir lī fa’innahu lā yaghfirudh-dhunūba illā Anta.",
            translation = "O Allah, You are my Lord; there is no deity worthy of worship except You. You created me and I am Your servant, and I uphold Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your favors upon me and I acknowledge my sin, so forgive me, for none forgives sins except You.",
            reference = "Sahih al-Bukhari 6306",
            linkedDhikrKey = "astaghfirullah"
        ),
        ForgivenessDua(
            id = "comprehensive_forgiveness",
            title = "For Every Sin, Secret and Open",
            category = DuaCategory.DEEP_REGRET,
            situationNote = "When seeking forgiveness for hidden slips, past mistakes, and heavy guilt.",
            arabic = "اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ",
            transliteration = "Allāhumma-ghfir lī dhanbī kullahu, diqqahu wa jillahu, wa awwalahu wa ākhirahu, wa ‘alāniyatahu wa sirrahu.",
            translation = "O Allah, forgive all of my sins—the small and the great, the first and the last, the open and the secret.",
            reference = "Sahih Muslim 483",
            linkedDhikrKey = "astaghfirullah_azim"
        ),
        ForgivenessDua(
            id = "adam_hawwa_dua",
            title = "Dua of Adam & Hawwa (Upon Slipping)",
            category = DuaCategory.DEEP_REGRET,
            situationNote = "For immediate remorse and returning to Allah after a lapse.",
            arabic = "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbanā ẓalamnā anfusanā wa in lam taghfir lanā wa tarḥamnā lanakūnanna minal-khāsirīn.",
            translation = "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
            reference = "Surah Al-A‘raf 7:23",
            linkedDhikrKey = "yunus_dua"
        ),
        ForgivenessDua(
            id = "yunus_distress_dua",
            title = "Dua of Prophet Yunus (Deep Remorse)",
            category = DuaCategory.DEEP_REGRET,
            situationNote = "When overwhelmed by regret, loneliness, or inner struggle.",
            arabic = "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            transliteration = "Lā ilāha illā Anta subḥānaka innī kuntu minaẓ-ẓālimīn.",
            translation = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            reference = "Surah Al-Anbiya 21:87",
            linkedDhikrKey = "yunus_dua"
        ),
        ForgivenessDua(
            id = "sins_of_senses",
            title = "Protection of Hearing, Gaze & Heart",
            category = DuaCategory.TONGUE_AND_GAZE,
            situationNote = "For sins of the eyes, ears, speech, and private desires.",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ شَرِّ سَمْعِي، وَمِنْ شَرِّ بَصَرِي، وَمِنْ شَرِّ لِسَانِي، وَمِنْ شَرِّ قَلْبِي",
            transliteration = "Allāhumma innī a‘ūdhu bika min sharri sam‘ī, wa min sharri baṣarī, wa min sharri lisānī, wa min sharri qalbī.",
            translation = "O Allah, I seek refuge in You from the evil of my hearing, the evil of my sight, the evil of my tongue, and the evil of my heart.",
            reference = "Jami‘ at-Tirmidhi 3492",
            linkedDhikrKey = "hawqala"
        ),
        ForgivenessDua(
            id = "ignorance_and_excess",
            title = "For Mistakes, Excess & Hasty Speech",
            category = DuaCategory.TONGUE_AND_GAZE,
            situationNote = "For sins of carelessness, anger, or crossing boundaries.",
            arabic = "رَبِّ اغْفِرْ لِي خَطِيئَتِي وَجَهْلِي وَإِسْرَافِي فِي أَمْرِي كُلِّهِ، وَمَا أَنْتَ أَعْلَمُ بِهِ مِنِّي",
            transliteration = "Rabbi-ghfir lī khaṭī’atī wa jahlī wa isrāfī fī amrī kullihi, wa mā Anta a‘lamu bihi minnī.",
            translation = "My Lord, forgive me my faults, my ignorance, my excess in all my affairs, and whatever You know better about me than I do.",
            reference = "Sahih al-Bukhari 6398",
            linkedDhikrKey = "astaghfirullah"
        ),
        ForgivenessDua(
            id = "steadfast_heart",
            title = "Steadfastness After Repentance",
            category = DuaCategory.STEADFASTNESS,
            situationNote = "When fearing a relapse and asking Allah to keep your heart firm.",
            arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            transliteration = "Yā Muqallibal-qulūb, thabbit qalbī ‘alā dīnik.",
            translation = "O Turner of the hearts, keep my heart firm upon Your religion.",
            reference = "Jami‘ at-Tirmidhi 2140",
            linkedDhikrKey = "hawqala"
        ),
        ForgivenessDua(
            id = "purify_soul_dua",
            title = "For Purity & Strength Over Temptation",
            category = DuaCategory.STEADFASTNESS,
            situationNote = "Asking Allah to grant your soul taqwa and cleanse inner desires.",
            arabic = "اللَّهُمَّ آتِ نَفْسِي تَقْوَاهَا، وَزَكِّهَا أَنْتَ خَيْرُ مَنْ زَكَّاهَا، أَنْتَ وَلِيُّهَا وَمَوْلَاهَا",
            transliteration = "Allāhumma āti nafsī taqwāhā, wa zakkihā Anta khayru man zakkāhā, Anta waliyyuhā wa mawlāhā.",
            translation = "O Allah, grant my soul its piety and purify it, for You are the Best of those who purify it; You are its Guardian and Master.",
            reference = "Sahih Muslim 2722",
            linkedDhikrKey = "subhanallah"
        ),
        ForgivenessDua(
            id = "afuw_pardon_dua",
            title = "Nightly Dua for Complete Pardon",
            category = DuaCategory.NIGHTLY,
            situationNote = "A gentle, brief supplication before sleep and during quiet nights.",
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "Allāhumma innaka ‘Afuwwun tuḥibbul-‘afwa fa‘fu ‘annī.",
            translation = "O Allah, You are Most Pardoning and You love to pardon, so pardon me.",
            reference = "Jami‘ at-Tirmidhi 3513",
            linkedDhikrKey = "astaghfirullah"
        ),
        ForgivenessDua(
            id = "kaffarah_evening",
            title = "Closing the Day with Istighfar",
            category = DuaCategory.NIGHTLY,
            situationNote = "Recited at night to seek atonement for any heedlessness of the day.",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ",
            transliteration = "Subḥānaka Allāhumma wa biḥamdika, astaghfiruka wa atūbu ilayk.",
            translation = "Glory be to You, O Allah, and praise be to You. I seek Your forgiveness and repent to You.",
            reference = "Sunan Abi Dawud 4859",
            linkedDhikrKey = "astaghfirullah_azim"
        )
    )

    val reminders: List<IslamicReminder> = listOf(
        IslamicReminder(
            id = "mercy_39_53",
            title = "Never Despair of Allah's Mercy",
            arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            translation = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins. Indeed, it is He who is the Forgiving, the Merciful.'",
            source = "Surah Az-Zumar 39:53",
            reflectionPrompt = "A slip never closes the door of mercy. Return with sincerity tonight."
        ),
        IslamicReminder(
            id = "allah_loves_repentant",
            title = "Loved for Turning Back",
            arabic = "إِنَّ اللَّهَ يُحِبُّ التَّوَّابِينَ وَيُحِبُّ الْمُتَطَهِّرِينَ",
            translation = "Indeed, Allah loves those who are constantly repentant and loves those who purify themselves.",
            source = "Surah Al-Baqarah 2:222",
            reflectionPrompt = "Notice the word 'constantly repentant'—every time you choose restraint, you answer this love."
        ),
        IslamicReminder(
            id = "good_deeds_erase_bad",
            title = "Light Replaces Shadow",
            arabic = "إِنَّ الْحَسَنَاتِ يُذْهِبْنَ السَّيِّئَاتِ ۚ ذَٰلِكَ ذِكْرَىٰ لِلذَّاكِرِينَ",
            translation = "Indeed, good deeds do away with misdeeds. That is a reminder for those who remember.",
            source = "Surah Hud 11:114",
            reflectionPrompt = "Follow any moment of weakness with two rak'ahs, quiet dhikr, or kindness."
        ),
        IslamicReminder(
            id = "private_concealment",
            title = "Dignity in Private Struggle",
            arabic = "كُلُّ أُمَّتِي مُعَافًى إِلَّا الْمُجَاهِرِينَ",
            translation = "All of my Ummah will be pardoned except those who publicize their sins.",
            source = "Sahih al-Bukhari 6069",
            reflectionPrompt = "Keeping your struggle private between you and Allah honors His concealment."
        ),
        IslamicReminder(
            id = "step_by_step",
            title = "Every Step Closer",
            arabic = "وَمَن يَعْمَلْ سُوءًا أَوْ يَظْلِمْ نَفْسَهُ ثُمَّ يَسْتَغْفِرِ اللَّهَ يَجِدِ اللَّهَ غَفُورًا رَّحِيمًا",
            translation = "And whoever does a wrong or wrongs himself but then seeks forgiveness of Allah will find Allah Forgiving and Merciful.",
            source = "Surah An-Nisa 4:110",
            reflectionPrompt = "Take one day, one hour, one choice at a time—Allah sees every quiet refusal."
        ),
        IslamicReminder(
            id = "hadith_rejoice",
            title = "Allah Rejoices in Your Return",
            arabic = "لَلَّهُ أَشَدُّ فَرَحًا بِتَوْبَةِ عَبْدِهِ حِينَ يَتُوبُ إِلَيْهِ",
            translation = "Allah is more pleased with the repentance of His servant when he turns back to Him than one of you who finds his lost camel in a barren desert.",
            source = "Sahih Muslim 2747",
            reflectionPrompt = "Tonight at 9 PM, pause for one minute of quiet accounting (Muhasabah) and peace."
        )
    )

    fun reminderForDayIndex(daySeed: Int): IslamicReminder {
        val index = ((daySeed % reminders.size) + reminders.size) % reminders.size
        return reminders[index]
    }
}
