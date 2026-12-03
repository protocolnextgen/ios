package com.example.i18n

enum class AppLanguage(val code: String, val label: String, val shortLabel: String) {
    EN("en", "English", "EN"),
    HI("hi", "हिंदी / Hindi", "हिंदी"),
    MR("mr", "मराठी / Marathi", "मराठी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

object SkillFlexStrings {

    // Official backend SKILLS enum values from packages/shared/src/enums.ts
    val OfficialSkills = listOf(
        "self_introduction",
        "group_discussion",
        "presentation",
        "interview_answering",
        "body_language",
        "email_writing",
        "teamwork",
        "conflict_handling",
    )

    // Official selectable SWITCH_REASON_CODES from packages/shared/src/enums.ts
    val SwitchReasonCodes = listOf(
        "teaching_style",
        "language_mismatch",
        "want_different_skill_focus",
        "scheduling",
        "feedback_too_slow",
        "feedback_not_useful",
        "other",
    )

    fun t(key: String, lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.EN -> en[key] ?: key
            AppLanguage.HI -> hi[key] ?: en[key] ?: key
            AppLanguage.MR -> mr[key] ?: en[key] ?: key
        }
    }

    fun format(key: String, lang: AppLanguage, vararg args: Pair<String, String>): String {
        var result = t(key, lang)
        args.forEach { (placeholder, value) ->
            result = result.replace("{$placeholder}", value)
        }
        return result
    }

    /**
     * True when the student re-recorded and submitted a new video on an assignment
     * that still has an older feedback row from their previous take.
     */
    fun isAwaitingNewFeedback(status: String, hasFeedback: Boolean): Boolean {
        return hasFeedback && (status == "submitted" || status == "in_review" || status == "uploading")
    }

    /**
     * True when the assignment has mentor feedback for its latest submission.
     */
    fun isReviewedCurrent(status: String, hasFeedback: Boolean): Boolean {
        return status == "reviewed" || (hasFeedback && !isAwaitingNewFeedback(status, hasFeedback))
    }

    fun statusLabel(status: String, hasFeedback: Boolean, lang: AppLanguage): String {
        if (isAwaitingNewFeedback(status, hasFeedback)) {
            return t("status.awaiting_new_feedback", lang)
        }
        if (isReviewedCurrent(status, hasFeedback)) {
            return t("status.reviewed", lang)
        }
        return when (status) {
            "in_review" -> t("status.in_review", lang)
            "submitted" -> t("status.submitted", lang)
            "uploading" -> t("status.uploading", lang)
            "draft" -> t("status.draft", lang)
            else -> t("status.not_started", lang)
        }
    }

    fun switchReasonLabel(codeOrLabel: String, lang: AppLanguage): String {
        val normalized = codeOrLabel.trim().lowercase().replace(' ', '_')
        val key = when (normalized) {
            "language_mismatch", "language_preference" -> "mentor.reason.language_mismatch"
            "teaching_style" -> "mentor.reason.teaching_style"
            "feedback_too_slow" -> "mentor.reason.feedback_too_slow"
            "feedback_not_useful" -> "mentor.reason.feedback_not_useful"
            "scheduling", "schedule_fit" -> "mentor.reason.scheduling"
            "want_different_skill_focus", "fresh_perspective" -> "mentor.reason.want_different_skill_focus"
            "initial_assignment" -> "mentor.reason.initial_assignment"
            "other" -> "mentor.reason.other"
            else -> null
        }
        return if (key != null) t(key, lang) else translateServerText(codeOrLabel, lang)
    }

    fun skillLabel(raw: String, lang: AppLanguage): String {
        val key = raw.trim().lowercase().replace('-', '_').replace(' ', '_')
        return when (lang) {
            AppLanguage.EN -> when (key) {
                "self_introduction" -> "Self-introduction"
                "group_discussion" -> "Group discussion"
                "presentation" -> "Presentation"
                "interview_answering", "interview_prep" -> "Interview answering"
                "body_language" -> "Body language"
                "email_writing" -> "Email writing"
                "teamwork" -> "Teamwork"
                "conflict_handling" -> "Conflict handling"
                "active_listening" -> "Active Listening"
                "structure" -> "Structure"
                "clarity" -> "Clarity"
                "vocabulary" -> "Vocabulary"
                "confidence" -> "Confidence"
                "eye_contact" -> "Eye Contact"
                "contribution" -> "Contribution"
                "tone" -> "Tone"
                "delivery" -> "Delivery"
                "relevance" -> "Relevance"
                "grammar" -> "Grammar"
                else -> raw.replace('_', ' ').replaceFirstChar { it.uppercase() }
            }
            AppLanguage.HI -> when (key) {
                "self_introduction" -> "आत्म-परिचय"
                "group_discussion" -> "समूह चर्चा (GD)"
                "presentation" -> "प्रस्तुति (Presentation)"
                "interview_answering", "interview_prep" -> "साक्षात्कार उत्तर"
                "body_language" -> "शारीरिक हावभाव"
                "email_writing" -> "ईमेल लेखन"
                "teamwork" -> "टीमवर्क"
                "conflict_handling" -> "विवाद समाधान"
                "active_listening" -> "सक्रिय श्रवण"
                "structure" -> "संरचना"
                "clarity" -> "स्पष्टता"
                "vocabulary" -> "शब्दसंग्रह"
                "confidence" -> "आत्मविश्वास"
                "eye_contact" -> "दृष्टि संपर्क"
                "contribution" -> "योगदान"
                "tone" -> "लहजा"
                "delivery" -> "प्रस्तुति शैली"
                "relevance" -> "प्रासंगिकता"
                "grammar" -> "व्याकरण"
                else -> raw
            }
            AppLanguage.MR -> when (key) {
                "self_introduction" -> "स्वतःची ओळख"
                "group_discussion" -> "गट चर्चा (GD)"
                "presentation" -> "सादरीकरण"
                "interview_answering", "interview_prep" -> "मुलाखतीची उत्तरे"
                "body_language" -> "देहबोली"
                "email_writing" -> "ईमेल लेखन"
                "teamwork" -> "सांघिक कार्य"
                "conflict_handling" -> "वाद निवारण"
                "active_listening" -> "लक्षपूर्वक ऐकणे"
                "structure" -> "मांडणी"
                "clarity" -> "स्पष्टता"
                "vocabulary" -> "शब्दभांडार"
                "confidence" -> "आत्मविश्वास"
                "eye_contact" -> "नजरेचा संपर्क"
                "contribution" -> "सहभाग"
                "tone" -> "सूर आणि शैली"
                "delivery" -> "बोलण्याची शैली"
                "relevance" -> "सुसंगतता"
                "grammar" -> "व्याकरण"
                else -> raw
            }
        }
    }

    fun translateServerText(raw: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN || raw.isBlank()) return raw
        val trimmed = raw.trim()
        val lower = trimmed.lowercase()

        // First check if it's a skill or rubric criterion
        val skillAttempt = skillLabel(trimmed, lang)
        if (skillAttempt != trimmed) return skillAttempt

        // Known seeded curriculum & assignment titles/descriptions
        return when (lang) {
            AppLanguage.HI -> when (lower) {
                "make your gd opening" -> "अपनी समूह चर्चा (GD) की शुरुआत करें"
                "record your 60-second self-introduction" -> "अपना 60-सेकंड का आत्म-परिचय रिकॉर्ड करें"
                "60-second self-introduction" -> "60-सेकंड का आत्म-परिचय"
                "tell me about yourself" -> "अपने बारे में बताएं"
                "disagree politely in a gd" -> "समूह चर्चा (GD) में विनम्रता से असहमति जताएं"
                "summarise a group discussion" -> "समूह चर्चा (GD) का सारांश प्रस्तुत करें"
                "answer a behavioural interview question" -> "व्यवहारिक साक्षात्कार प्रश्न का उत्तर दें"
                "explain your final-year project" -> "अपने अंतिम वर्ष के प्रोजेक्ट को समझाएं"
                "campus placement communication" -> "कैंपस प्लेसमेंट संवाद कौशल"
                "interview & gd readiness" -> "साक्षात्कार और समूह चर्चा की तैयारी"
                "group discussion foundations" -> "समूह चर्चा (GD) की बुनियाद"
                "self-introduction & first impressions" -> "आत्म-परिचय और पहला प्रभाव"
                "interview answering & star method" -> "साक्षात्कार उत्तर और STAR पद्धति"
                "how to open a group discussion" -> "समूह चर्चा की शुरुआत कैसे करें"
                "building on others' points & active listening" -> "दूसरों के विचारों को आगे बढ़ाना और सक्रिय श्रवण"
                "crafting a clear 60-second introduction" -> "स्पष्ट 60-सेकंड का परिचय तैयार करना"
                else -> trimmed
            }
            AppLanguage.MR -> when (lower) {
                "make your gd opening" -> "तुमच्या गट चर्चेची (GD) सुरुवात करा"
                "record your 60-second self-introduction" -> "तुमची ६० सेकंदांची स्वतःची ओळख रेकॉर्ड करा"
                "60-second self-introduction" -> "६० सेकंदांची स्वतःची ओळख"
                "tell me about yourself" -> "स्वतःबद्दल सांगा"
                "disagree politely in a gd" -> "गट चर्चेत (GD) नम्रपणे वेगळे मत मांडा"
                "summarise a group discussion" -> "गट चर्चेचा (GD) सारांश सांगा"
                "answer a behavioural interview question" -> "मुलाखतीतील व्यावहारिक प्रश्नाचे उत्तर द्या"
                "explain your final-year project" -> "तुमचा अंतिम वर्षाचा प्रकल्प समजावून सांगा"
                "campus placement communication" -> "कॅम्पस प्लेसमेंट संवाद कौशल्य"
                "interview & gd readiness" -> "मुलाखत आणि गट चर्चेची तयारी"
                "group discussion foundations" -> "गट चर्चेची (GD) मूलतत्त्वे"
                "self-introduction & first impressions" -> "स्वतःची ओळख आणि पहिली छाप"
                "interview answering & star method" -> "मुलाखतीची उत्तरे आणि STAR पद्धत"
                "how to open a group discussion" -> "गट चर्चेची सुरुवात कशी करावी"
                "building on others' points & active listening" -> "इतरांच्या मुद्द्यांवर भर घालणे आणि लक्षपूर्वक ऐकणे"
                "crafting a clear 60-second introduction" -> "स्पष्ट ६० सेकंदांची ओळख तयार करणे"
                else -> trimmed
            }
            AppLanguage.EN -> trimmed
        }
    }

    fun translatePlanTitle(title: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return title
        val regex = Regex("""^Practise\s+(.+?)\s+—\s+record one 60-second take this week$""", RegexOption.IGNORE_CASE)
        val match = regex.find(title.trim())
        if (match != null) {
            val rawSkill = match.groupValues[1].trim()
            val skillLocalized = skillLabel(rawSkill, lang)
            return when (lang) {
                AppLanguage.HI -> "$skillLocalized का अभ्यास करें — इस सप्ताह एक 60-सेकंड का टेक रिकॉर्ड करें"
                AppLanguage.MR -> "$skillLocalized चा सराव करा — या आठवड्यात ६० सेकंदांचा एक टेक रेकॉर्ड करा"
                AppLanguage.EN -> title
            }
        }
        return translateServerText(title, lang)
    }

    fun translatePlanWhy(why: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return why
        val nextStepRegex = Regex("""^(.+?)\s+set this as your next step on\s+"([^"]+)"$""", RegexOption.IGNORE_CASE)
        nextStepRegex.find(why)?.let { m ->
            val mentor = m.groupValues[1]
            val task = translateServerText(m.groupValues[2], lang)
            return when (lang) {
                AppLanguage.HI -> "$mentor ने \"$task\" पर इसे आपके अगले कदम के रूप में निर्धारित किया"
                AppLanguage.MR -> "$mentor यांनी \"$task\" वर हे तुमचे पुढील पाऊल म्हणून सुचवले"
                AppLanguage.EN -> why
            }
        }
        val scoreRegex = Regex("""^(.+?)\s+scored you\s+(\d+/\d+)\s+on\s+(.+?)\s+in\s+"([^"]+)"$""", RegexOption.IGNORE_CASE)
        scoreRegex.find(why)?.let { m ->
            val mentor = m.groupValues[1]
            val score = m.groupValues[2]
            val skill = skillLabel(m.groupValues[3], lang)
            val task = translateServerText(m.groupValues[4], lang)
            return when (lang) {
                AppLanguage.HI -> "$mentor ने \"$task\" में $skill पर आपको $score अंक दिए"
                AppLanguage.MR -> "$mentor यांनी \"$task\" मधील $skill साठी तुम्हाला $score गुण दिले"
                AppLanguage.EN -> why
            }
        }
        return translateServerText(why, lang)
    }

    private val en = mapOf(
        "nav.home" to "Home",
        "nav.lessons" to "Lessons",
        "nav.live" to "Live",
        "nav.feedback" to "Feedback",
        "nav.plan" to "Plan",
        "nav.exit" to "Exit",
        "auth.tagline" to "Real mentors. Your language. Switch anytime.",
        "auth.sign_in" to "Sign in",
        "auth.create_account" to "Create account",
        "auth.full_name" to "Full name",
        "auth.college_code" to "College code",
        "auth.college_hint" to "Enter the code provided by your college or institute.",
        "auth.learn_in" to "I want to learn in",
        "auth.email" to "Email",
        "auth.password" to "Password",
        "auth.consent" to "I agree to record short practice videos that only my assigned mentor will watch. I can withdraw this anytime, and my videos are deleted after 12 months.",
        "auth.under_18" to "I am under 18",
        "auth.guardian_name" to "Guardian name",
        "auth.guardian_email" to "Guardian email",
        "auth.signing_in" to "Signing in…",
        "auth.creating" to "Creating account…",
        "home.greeting" to "Namaste, {name}",
        "home.subtitle" to "Assessed by real human mentors — never by AI.",
        "home.status_waiting_one" to "1 task waiting for your voice.",
        "home.status_waiting_many" to "{count} tasks waiting for your voice.",
        "home.status_in_review" to "Your mentor is reviewing your new recording.",
        "home.status_feedback_ready" to "Feedback ready — check your notes and weekly plan.",
        "home.loading_tasks" to "Loading your weekly tasks…",
        "home.max_duration" to "Max {duration}",
        "home.your_mentor" to "Your Mentor",
        "home.mentor_pending" to "Mentor assignment in progress",
        "home.mentor_guarantee" to "Human review · 100% private video",
        "home.switch_mentor_badge" to "CORE FEATURE · FREE SWITCHING",
        "home.switch_mentor_guarantee" to "₹0 · 100% History Kept",
        "home.switch_mentor_desc" to "Not the right fit? Switch anytime at ₹0 cost. All history kept.",
        "home.switch_mentor_btn" to "Switch Mentor",
        "home.switch_mentor_choose" to "Pick a Mentor",
        "home.quote" to "Learn at your pace, in your language.",
        "home.this_week" to "This week's assignments",
        "home.pending_count" to "{count} waiting",
        "home.reviewed_count" to "{count} ready",
        "home.in_review" to "in review",
        "home.record_answer" to "Record my answer",
        "home.record_again" to "Record again",
        "home.see_feedback" to "See feedback",
        "home.see_old_feedback" to "Previous feedback",
        "home.awaiting_new_note" to "New video submitted — waiting for your mentor's updated assessment.",
        "home.how_it_works" to "How to use SkillFlex",
        "home.how_sub" to "Just 4 simple steps to make the most of your learning journey.",
        "home.step1_title" to "Watch a lesson",
        "home.step1_desc" to "Pick any video and play it to the end.",
        "home.step2_title" to "Record your answer",
        "home.step2_desc" to "Open a task and speak into your phone.",
        "home.step3_title" to "Read mentor's notes",
        "home.step3_desc" to "Check feedback after a day or two — a person writes them.",
        "home.step4_title" to "Work through your plan",
        "home.step4_desc" to "Take small steps from your notes.",
        "home.close_title" to "Small steps.\nBig progress.",
        "home.close_sub" to "Your mentor is with you at every step.",
        "home.no_assignments" to "No published assignments right now.",
        "lessons.title" to "Lessons",
        "lessons.subtitle" to "Lectures in {lang} (with Hindi/English fallback where needed).",
        "lessons.loading" to "Loading lessons…",
        "lessons.detail_loading" to "Loading lesson…",
        "lessons.empty" to "No lessons available yet.",
        "lessons.open" to "Watch lesson",
        "lessons.assignments_title" to "Practical assignments",
        "lessons.no_video" to "No video uploaded for this lesson yet.",
        "lessons.no_video_body" to "You can still read the brief and record your assignment below.",
        "lessons.available_in" to "Available in",
        "live.title" to "Live",
        "live.subtitle" to "Group lectures with a real mentor, and every past one recorded so you can catch up.",
        "live.upcoming" to "Upcoming",
        "live.mine" to "Mine",
        "live.recordings" to "Recordings",
        "live.all_skills" to "All skills",
        "live.only_my_lang" to "Only in my language ({lang})",
        "live.loading" to "Loading live lectures…",
        "live.detail_loading" to "Loading lecture…",
        "live.no_classes" to "No lectures scheduled",
        "live.no_classes_sub" to "New live lectures will appear here. Check Recordings in the meantime!",
        "live.no_mine" to "No registered lectures",
        "live.no_mine_sub" to "Pick an upcoming lecture to attend live or review your recordings.",
        "live.no_recordings" to "No recordings yet",
        "live.no_recordings_sub" to "Lectures are automatically recorded and published here after they end.",
        "live.live_now" to "Live now",
        "live.recording_badge" to "Recording",
        "live.registered_badge" to "Registered",
        "live.full" to "Full",
        "live.seats_left" to "{count} left",
        "live.minutes" to "{min} min",
        "live.recorded_lecture" to "Recorded Lecture",
        "live.recording_unavailable" to "Recording unavailable",
        "live.recording_unavailable_body" to "Check back shortly or contact your mentor.",
        "live.watched" to "Watched {time}",
        "live.length" to "Length {time}",
        "live.status_ended" to "Ended",
        "live.status_cancelled" to "Cancelled",
        "live.status_scheduled" to "Scheduled",
        "live.seats_taken_summary" to "{taken}/{capacity} seats taken · {left} left",
        "live.seat_reserved_info" to "Your seat is reserved. You can join when the room opens.",
        "live.join_room" to "Join live room →",
        "live.class_full" to "Class is full",
        "live.reserve_seat" to "Reserve my seat",
        "live.give_up_seat" to "Give up seat",
        "mentor.switch_anytime_title" to "Switch your mentor anytime",
        "mentor.pillar_free_title" to "Always ₹0 Free",
        "mentor.pillar_free_sub" to "Zero switching fees",
        "mentor.pillar_history_title" to "100% History Kept",
        "mentor.pillar_history_sub" to "All videos & notes stay",
        "mentor.pillar_disruption_title" to "Zero Disruption",
        "mentor.pillar_disruption_sub" to "Keep current track",
        "mentor.pillar_pool_title" to "Verified Pool",
        "mentor.pillar_pool_sub" to "Across partner colleges",
        "mentor.browse_cta" to "Browse Mentors & Switch →",
        "mentor.history_title" to "Switch history",
        "mentor.confirm_switch_title" to "Confirm switch",
        "mentor.switching_to" to "Switching to {name}",
        "mentor.free_keep_history_banner" to "₹0 fee · All your past submissions, feedback, and weekly plan stay intact.",
        "mentor.why_switching" to "Why are you switching?",
        "mentor.optional_note_label" to "Optional note (leave blank if none)",
        "mentor.optional_note_hint" to "Any preference you'd like noted (optional)",
        "mentor.confirm_btn" to "Confirm ₹0 Switch",
        "mentor.search_hint" to "Search mentor by name or focus",
        "mentor.all_languages" to "All languages",
        "mentor.all_skills" to "All skills",
        "mentor.loading" to "Loading mentors…",
        "mentor.no_matching_title" to "No matching mentors",
        "mentor.no_matching_body" to "Try clearing one of the language or skill filters.",
        "mentor.current_badge" to "Current",
        "mentor.open_seats" to "{count} open",
        "mentor.select_btn" to "Select {name}",
        "mentor.reason.language_mismatch" to "Prefer a different language",
        "mentor.reason.teaching_style" to "Looking for a different teaching style",
        "mentor.reason.feedback_too_slow" to "Feedback took longer than expected",
        "mentor.reason.feedback_not_useful" to "Want more actionable feedback",
        "mentor.reason.scheduling" to "Better time / live class schedule fit",
        "mentor.reason.want_different_skill_focus" to "Want a different skill focus",
        "mentor.reason.initial_assignment" to "Initial mentor assignment",
        "mentor.reason.other" to "Other reason",
        "mascot.study_buddy" to "STUDY BUDDY",
        "mascot.online" to "Online",
        "mascot.fun_time" to "Fun Time",
        "mascot.fun_time_desc" to "Play drills & games",
        "mascot.ai_support" to "AI Support",
        "mascot.ai_support_desc" to "Get 24/7 help",
        "mascot.home_line" to "Four steps, in order. Start at one — I'll be here.",
        "mascot.home_tip2" to "Need a better mentor fit? Switching is 100% free (₹0) with all history kept.",
        "mascot.home_tip3" to "Hoot! Drag me anywhere on your screen, or tap below for Fun Time & Help.",
        "mascot.lessons_line" to "Lectures, module by module. Watch one all the way through.",
        "mascot.lessons_tip2" to "You can switch between English, Hindi & Marathi anytime in the top bar.",
        "mascot.lessons_tip3" to "Drag me around or open Fun Time for quick vocabulary & soft-skill drills!",
        "mascot.live_line" to "Lectures happen at a scheduled time. Join live or catch the recording.",
        "mascot.live_tip2" to "Missed a class? Switch to Recordings to catch up and track your progress.",
        "mascot.live_tip3" to "Tap Reserve my seat on an upcoming session to unlock the live join link.",
        "mascot.feedback_line" to "Read what your mentor wrote and check your next step.",
        "mascot.feedback_tip2" to "Every rubric score and note here is written by a real human mentor.",
        "mascot.feedback_tip3" to "Recorded again? Your previous feedback stays marked until your mentor reviews the new video.",
        "mascot.plan_line" to "Small daily steps built directly from your mentor's notes.",
        "mascot.plan_tip2" to "Tick off tasks as you finish them — your mentor sees your consistency!",
        "mascot.plan_tip3" to "Tap me anytime for 24/7 AI Study Help or Fun Time warm-up games.",
        "mascot.signed_out" to "I'm your study buddy. Sign in and I'll show you around.",
        "mascot.signed_out_tip3" to "Drag me anywhere on your screen! I'll stay right where you place me.",
        "mascot.drag_hint" to "Drag owl anywhere",
        "mascot.next_tip" to "Next tip ({current}/{total}) →",
        "support.subtitle" to "Study Buddy · 24/7 App & Practice Help",
        "support.welcome" to "Ask about lessons, recording videos, live classes, switching mentors, or weekly plans. Your human mentor still handles all grading and personal review.",
        "support.loading" to "Loading conversation…",
        "support.thinking" to "Thinking…",
        "support.input_hint" to "Ask Study Buddy anything…",
        "support.prompt1" to "How do I record an assignment?",
        "support.prompt2" to "How does free mentor switching work?",
        "support.prompt3" to "Tips for my next 60s video?",
        "fun.title" to "Fun Time",
        "fun.intro_title" to "Warm up with quick drills",
        "fun.intro_sub" to "Practice games track effort only — mentors score your videos.",
        "fun.stat_rounds" to "Rounds",
        "fun.stat_strong" to "Strong",
        "fun.stat_best" to "Best",
        "fun.play_btn" to "Play →",
        "fun.round_complete" to "Round Complete!",
        "fun.you_scored" to "You scored {score} out of {total}",
        "fun.play_again" to "Play again",
        "fun.all_drills" to "All drills",
        "fun.question_progress" to "Question {current} of {total}",
        "fun.score_label" to "Score: {score}",
        "fun.next_btn" to "Next →",
        "fun.see_score_btn" to "See Score →",
        "fun.mode_spelling_title" to "Spell Check",
        "fun.mode_spelling_sub" to "Spot the accurately spelled professional English word.",
        "fun.mode_sentence_title" to "Sentence Quiz",
        "fun.mode_sentence_sub" to "Pick the clearest, most natural interview phrasing.",
        "fun.mode_quiz_title" to "Soft Skills Quiz",
        "fun.mode_quiz_sub" to "Active listening, body language, and GD etiquette.",
        "record.title" to "Record assignment",
        "record.before_start" to "Before you start",
        "record.instructions" to "Find a quiet spot and hold your phone at eye level. Maximum length is {duration} — recording stops automatically. Only your assigned mentor watches this.",
        "record.turn_on_camera" to "Turn on camera & mic",
        "record.start" to "Start recording",
        "record.stop" to "Stop recording",
        "record.recording" to "Recording",
        "record.preview_title" to "Preview your take",
        "record.retake" to "Retake",
        "record.submit" to "Send to mentor",
        "record.retry_upload" to "Retry upload",
        "record.uploading" to "Uploading your recording…",
        "record.uploading_step_ticket" to "Preparing private upload…",
        "record.uploading_step_put" to "Uploading video ({pct}%)…",
        "record.uploading_step_complete" to "Finalizing video…",
        "record.uploading_step_submit" to "Submitting to your mentor…",
        "record.keep_open" to "Keep this screen open until the server confirms your submission.",
        "record.note_label" to "Anything you want your mentor to know? (optional)",
        "record.note_hint" to "e.g. I paused near the ending…",
        "record.rubric_title" to "How your mentor scores this",
        "record.rubric_note" to "A real human mentor watches this and writes back. No AI scores your video.",
        "record.already_reviewed" to "You have previous mentor feedback on this task. Submitting a new take will mark the old feedback as previous while you wait for a new review.",
        "record.awaiting_new_banner" to "You already re-recorded this task! Your new recording is waiting for mentor assessment. You can still submit another take if you wish.",
        "record.permission_denied" to "Camera and microphone permissions are needed to record your assignment.",
        "record.open_settings" to "Open App Settings",
        "record.try_again" to "Grant permissions",
        "record.success_title" to "Submitted to your mentor!",
        "record.success_body" to "Your new video is safely uploaded and queued for human mentor review. Any previous feedback on this task is now marked as old until your mentor submits your updated assessment.",
        "record.back_home" to "Back to Home",
        "record.view_feedback" to "Go to Feedback",
        "record.watch_lesson" to "Watch lesson",
        "feedback.title" to "Mentor feedback",
        "feedback.subtitle" to "Written by real human mentors after watching your recording.",
        "feedback.loading" to "Loading mentor feedback…",
        "feedback.empty_title" to "No mentor feedback yet",
        "feedback.empty_body" to "Record and submit an assignment first. Once your mentor reviews it on skillflex.in, their rubric scores, notes, and next step will appear right here.",
        "feedback.wrote" to "{mentor} wrote",
        "feedback.strengths" to "Strengths",
        "feedback.next_step" to "Next step",
        "feedback.open_assignment" to "Record again",
        "feedback.recording_missing" to "Recording unavailable — your mentor's notes below are unaffected.",
        "feedback.submitted_recording" to "Submitted recording",
        "feedback.previous_badge" to "Previous Feedback",
        "feedback.waiting_new_banner_title" to "Waiting for new feedback · New video not assessed yet",
        "feedback.waiting_new_banner_body" to "You submitted a newer recording for this task. The scores and notes below are from your previous take and will update once your mentor assesses your new video.",
        "feedback.keep_going_title" to "Keep going!",
        "feedback.keep_going_body" to "Human feedback helps you improve one clear step at a time.",
        "plan.title" to "This week's plan",
        "plan.subtitle" to "Built directly from what your human mentor wrote.",
        "plan.loading" to "Loading your weekly plan…",
        "plan.week_of" to "Week of {date}",
        "plan.no_plan_title" to "No weekly plan yet",
        "plan.no_plan_body" to "Your plan appears automatically once a mentor reviews one of your submissions.",
        "plan.provenance_title" to "How this plan was made",
        "plan.provenance_body" to "Restructured from {count} mentor review(s). No AI watched or scored your videos — it only organised what a human mentor already told you.",
        "plan.done_count" to "{done}/{total} done",
        "plan.motivation_title" to "Small steps. Big progress.",
        "plan.motivation_body" to "Consistency builds confidence for every interview and group discussion.",
        "status.not_started" to "Not started",
        "status.draft" to "Draft",
        "status.uploading" to "Uploading",
        "status.submitted" to "Waiting for review",
        "status.in_review" to "Mentor watching",
        "status.reviewed" to "Feedback ready",
        "status.awaiting_new_feedback" to "Waiting for new feedback",
        "common.retry" to "Retry",
        "common.refresh" to "Refresh",
        "common.sign_out" to "Sign out",
        "common.save" to "Save",
        "common.cancel" to "Cancel",
        "role.mentor_notice_title" to "Mentor & Admin Dashboard",
        "role.mentor_notice_body" to "You are signed in as {name} ({role}). Reviewing student recordings and writing mentor feedback happens on the SkillFlex web dashboard.",
        "role.open_web" to "Open SkillFlex Web Dashboard",
        "auth.toggle_password" to "Toggle password visibility",
        "auth.err_empty_credentials" to "Please enter your email and password.",
        "auth.err_invalid_email" to "Please enter a valid email address.",
        "auth.err_name_short" to "Please enter your full name.",
        "auth.err_college_empty" to "Please enter your college code.",
        "auth.err_password_short" to "Password must be at least 8 characters.",
        "auth.err_consent_required" to "Video recording consent is required to submit practice recordings.",
        "auth.err_guardian_required" to "Please enter your guardian's full name and valid email.",
        "live.join_link_error" to "Could not open the live session link safely.",
        "mascot.reset_pos" to "Reset owl position",
        "mascot.close" to "Close study buddy",
        "support.send" to "Send",
        "fun.correct" to "Correct",
        "fun.incorrect" to "Incorrect",
        "record.loading_assignment" to "Loading assignment…",
        "record.preview_unavailable" to "Preview unavailable",
        "record.preview_unavailable_body" to "Your recorded clip could not be opened.",
        "record.no_camera" to "No camera was detected on this device.",
        "record.camera_start_failed" to "Could not start the camera on this device.",
        "record.camera_initializing" to "Camera is still initializing. Please wait a second and try again.",
        "record.error_storage" to "Not enough storage space to save your recording.",
        "record.error_inactive" to "Recording stopped because the camera was interrupted.",
        "record.error_generic" to "Recording could not be saved. Please try again.",
        "record.interrupted" to "Recording interrupted. Please try again.",
        "record.offline_saved_title" to "Saved locally for auto-upload",
        "record.offline_saved_body" to "Your internet connection was unavailable, so your recording is safely stored on this device. SkillFlex will submit it automatically once a stable connection returns.",
        "record.queued_banner" to "A recording for this assignment is saved offline and queued for automatic upload.",
        "record.save_offline_btn" to "Save offline & auto-upload",
        "queue.section_title" to "Offline upload queue",
        "queue.subtitle" to "Saved on this device — uploads automatically when connected.",
        "queue.status_queued" to "Queued",
        "queue.status_uploading" to "Uploading…",
        "queue.status_failed" to "Needs retry",
        "queue.retry_all" to "Retry all",
        "queue.retry_now" to "Retry",
        "queue.remove" to "Remove",
        "queue.attempts_count" to "Attempt {count}",
        "queue.waiting_network" to "Waiting for internet connection…",
        "notif.channel_feedback_name" to "Mentor Feedback & Assessments",
        "notif.channel_feedback_desc" to "Alerts when your mentor saves a new assessment or feedback note.",
        "notif.default_feedback_title" to "New mentor feedback",
        "notif.default_feedback_body" to "Your mentor saved a new assessment note on your recording.",
        "live.register_to_join" to "Register to join",
        "live.join_skillflex" to "Join Lecture on SkillFlex",
        "live.external_opened_notice" to "Meeting link opened · Participation needs verification",
        "live.room_badge" to "SkillFlex Live Room",
        "live.registered_count" to "{taken} registered",
        "live.live_stage_title" to "In-app live session active",
        "live.live_stage_sub" to "Stay on this screen during the lecture. Use the controls below to confirm understanding or capture notes/questions.",
        "live.mark_understood" to "Mark understood",
        "live.understood_marked" to "Marked understood ({count})",
        "live.qa_notes_title" to "Session Q&A & Notes",
        "live.qa_notes_hint" to "Ask a question or write a quick note…",
        "live.qa_notes_send" to "Send",
        "live.qa_notes_empty" to "No notes or questions posted in this session yet.",
        "live.leave_room" to "Leave lecture room",
        "lesson.finish_session" to "Finish lesson & save summary",
        "activity.title" to "Learning Activity",
        "activity.notice" to "During this SkillFlex session, we check for learning activity about every four minutes. Your mentor may review the session summary. If your connection drops or you leave the screen, some checks may be unconfirmed.",
        "activity.status_ready" to "Ready",
        "activity.status_recording" to "Recording observations",
        "activity.status_retrying" to "Connection gap — retrying",
        "activity.status_finalizing" to "Finalizing summary",
        "activity.status_completed" to "Session completed",
        "activity.status_insufficient" to "Insufficient observation",
        "activity.observed" to "Observed: {count}",
        "activity.delivered" to "Delivered: {count}",
        "activity.expected" to "Expected: {count}",
        "activity.unconfirmed" to "Unconfirmed: {count}",
        "launch.subtitle" to "Learn at your pace, with your mentor.",
        "launch.get_started" to "Get started",
        "launch.opening_workspace" to "Opening your workspace…",
        "exit_dialog.title" to "Close SkillFlex?",
        "exit_dialog.body" to "Are you sure you want to close the app?",
        "exit_dialog.confirm" to "Yes, close",
        "exit_dialog.stay" to "Stay",
    )

    private val hi = mapOf(
        "nav.home" to "होम",
        "nav.lessons" to "पाठ",
        "nav.live" to "लाइव",
        "nav.feedback" to "प्रतिक्रिया",
        "nav.plan" to "योजना",
        "nav.exit" to "बाहर",
        "auth.tagline" to "असली मेंटर। आपकी भाषा। कभी भी बदलें।",
        "auth.sign_in" to "साइन इन करें",
        "auth.create_account" to "खाता बनाएं",
        "auth.full_name" to "पूरा नाम",
        "auth.college_code" to "कॉलेज कोड",
        "auth.college_hint" to "अपने कॉलेज या संस्थान द्वारा दिया गया कोड दर्ज करें।",
        "auth.learn_in" to "मैं इस भाषा में सीखना चाहता/चाहती हूँ",
        "auth.email" to "ईमेल",
        "auth.password" to "पासवर्ड",
        "auth.consent" to "मैं छोटे अभ्यास वीडियो रिकॉर्ड करने के लिए सहमत हूँ जिन्हें केवल मेरे निर्धारित मेंटर देखेंगे। मैं इसे कभी भी वापस ले सकता/सकती हूँ, और मेरे वीडियो 12 महीने बाद हटा दिए जाते हैं।",
        "auth.under_18" to "मेरी आयु 18 वर्ष से कम है",
        "auth.guardian_name" to "अभिभावक का नाम",
        "auth.guardian_email" to "अभिभावक का ईमेल",
        "auth.signing_in" to "साइन इन हो रहा है…",
        "auth.creating" to "खाता बन रहा है…",
        "home.greeting" to "नमस्ते, {name}",
        "home.subtitle" to "असली मानव मेंटर द्वारा मूल्यांकन — कभी AI द्वारा नहीं।",
        "home.status_waiting_one" to "1 असाइनमेंट आपकी आवाज़ की प्रतीक्षा में है।",
        "home.status_waiting_many" to "{count} असाइनमेंट आपकी आवाज़ की प्रतीक्षा में हैं।",
        "home.status_in_review" to "आपके मेंटर आपकी नई रिकॉर्डिंग की समीक्षा कर रहे हैं।",
        "home.status_feedback_ready" to "प्रतिक्रिया तैयार है — अपने नोट्स और साप्ताहिक योजना देखें।",
        "home.loading_tasks" to "आपके साप्ताहिक कार्य लोड हो रहे हैं…",
        "home.max_duration" to "अधिकतम {duration}",
        "home.your_mentor" to "आपके मेंटर",
        "home.mentor_pending" to "मेंटर असाइन किया जा रहा है",
        "home.mentor_guarantee" to "मानव समीक्षा · 100% निजी वीडियो",
        "home.switch_mentor_badge" to "मुख्य सुविधा · मुफ़्त बदलाव",
        "home.switch_mentor_guarantee" to "₹0 · 100% इतिहास सुरक्षित",
        "home.switch_mentor_desc" to "सही तालमेल नहीं? ₹0 खर्च में कभी भी मेंटर बदलें। पूरा इतिहास सुरक्षित।",
        "home.switch_mentor_btn" to "मेंटर बदलें",
        "home.switch_mentor_choose" to "मेंटर चुनें",
        "home.quote" to "अपनी गति से, अपनी भाषा में सीखें।",
        "home.this_week" to "इस सप्ताह के असाइनमेंट",
        "home.pending_count" to "{count} बाकी",
        "home.reviewed_count" to "{count} तैयार",
        "home.in_review" to "समीक्षा में",
        "home.record_answer" to "अपना उत्तर रिकॉर्ड करें",
        "home.record_again" to "फिर से रिकॉर्ड करें",
        "home.see_feedback" to "प्रतिक्रिया देखें",
        "home.see_old_feedback" to "पिछली प्रतिक्रिया",
        "home.awaiting_new_note" to "नया वीडियो सबमिट किया गया — मेंटर के नए मूल्यांकन की प्रतीक्षा है।",
        "home.how_it_works" to "SkillFlex का उपयोग कैसे करें",
        "home.how_sub" to "आपकी सीखने की यात्रा के बस 4 आसान कदम।",
        "home.step1_title" to "एक पाठ देखें",
        "home.step1_desc" to "कोई भी वीडियो चुनें और अंत तक देखें।",
        "home.step2_title" to "अपना उत्तर रिकॉर्ड करें",
        "home.step2_desc" to "कार्य खोलें और अपने फ़ोन पर बोलें।",
        "home.step3_title" to "मेंटर की टिप्पणियाँ पढ़ें",
        "home.step3_desc" to "एक या दो दिन में प्रतिक्रिया देखें — यह एक व्यक्ति लिखता है।",
        "home.step4_title" to "अपनी योजना पर काम करें",
        "home.step4_desc" to "मेंटर के नोट्स से छोटे कदम उठाएं।",
        "home.close_title" to "छोटे कदम।\nबड़ी प्रगति।",
        "home.close_sub" to "हर कदम पर आपके मेंटर आपके साथ हैं।",
        "home.no_assignments" to "अभी कोई प्रकाशित असाइनमेंट नहीं है।",
        "lessons.title" to "पाठ",
        "lessons.subtitle" to "{lang} में व्याख्यान (जहाँ आवश्यक हो वहाँ हिंदी/अंग्रेजी के साथ)।",
        "lessons.loading" to "पाठ लोड हो रहे हैं…",
        "lessons.detail_loading" to "पाठ लोड हो रहा है…",
        "lessons.empty" to "अभी कोई पाठ उपलब्ध नहीं है।",
        "lessons.open" to "पाठ देखें",
        "lessons.assignments_title" to "व्यावहारिक असाइनमेंट",
        "lessons.no_video" to "इस पाठ के लिए अभी कोई वीडियो अपलोड नहीं हुआ है।",
        "lessons.no_video_body" to "आप नीचे विवरण पढ़ सकते हैं और अपना असाइनमेंट रिकॉर्ड कर सकते हैं।",
        "lessons.available_in" to "इन भाषाओं में उपलब्ध",
        "live.title" to "लाइव",
        "live.subtitle" to "असली मेंटर के साथ समूह व्याख्यान, और हर पिछली कक्षा की रिकॉर्डिंग।",
        "live.upcoming" to "आगामी",
        "live.mine" to "मेरी कक्षाएं",
        "live.recordings" to "रिकॉर्डिंग",
        "live.all_skills" to "सभी कौशल",
        "live.only_my_lang" to "केवल मेरी भाषा में ({lang})",
        "live.loading" to "लाइव कक्षाएं लोड हो रही हैं…",
        "live.detail_loading" to "व्याख्यान लोड हो रहा है…",
        "live.no_classes" to "कोई लाइव व्याख्यान निर्धारित नहीं है",
        "live.no_classes_sub" to "नए लाइव व्याख्यान यहाँ दिखाई देंगे। तब तक पिछली रिकॉर्डिंग देखें!",
        "live.no_mine" to "कोई पंजीकृत कक्षा नहीं",
        "live.no_mine_sub" to "लाइव जुड़ने के लिए आगामी कक्षा चुनें या रिकॉर्डिंग देखें।",
        "live.no_recordings" to "अभी कोई रिकॉर्डिंग नहीं है",
        "live.no_recordings_sub" to "लाइव कक्षा समाप्त होने के बाद उसकी रिकॉर्डिंग यहाँ उपलब्ध होती है।",
        "live.live_now" to "अभी लाइव",
        "live.recording_badge" to "रिकॉर्डिंग",
        "live.registered_badge" to "पंजीकृत",
        "live.full" to "पूर्ण",
        "live.seats_left" to "{count} सीटें शेष",
        "live.minutes" to "{min} मिनट",
        "live.recorded_lecture" to "रिकॉर्ड किया गया व्याख्यान",
        "live.recording_unavailable" to "रिकॉर्डिंग उपलब्ध नहीं है",
        "live.recording_unavailable_body" to "कृपया थोड़ी देर बाद देखें या अपने मेंटर से संपर्क करें।",
        "live.watched" to "देखा गया: {time}",
        "live.length" to "अवधि: {time}",
        "live.status_ended" to "समाप्त",
        "live.status_cancelled" to "रद्द",
        "live.status_scheduled" to "निर्धारित",
        "live.seats_taken_summary" to "{taken}/{capacity} सीटें भरीं · {left} शेष",
        "live.seat_reserved_info" to "आपकी सीट आरक्षित है। कक्षा शुरू होने पर आप जुड़ सकते हैं।",
        "live.join_room" to "लाइव कक्षा में जुड़ें →",
        "live.class_full" to "कक्षा पूर्ण है",
        "live.reserve_seat" to "मेरी सीट आरक्षित करें",
        "live.give_up_seat" to "सीट छोड़ें",
        "mentor.switch_anytime_title" to "कभी भी अपने मेंटर बदलें",
        "mentor.pillar_free_title" to "हमेशा ₹0 मुफ़्त",
        "mentor.pillar_free_sub" to "कोई बदलाव शुल्क नहीं",
        "mentor.pillar_history_title" to "100% इतिहास सुरक्षित",
        "mentor.pillar_history_sub" to "सभी वीडियो और नोट्स सुरक्षित",
        "mentor.pillar_disruption_title" to "शून्य रुकावट",
        "mentor.pillar_disruption_sub" to "वर्तमान ट्रैक जारी रखें",
        "mentor.pillar_pool_title" to "सत्यापित मेंटर",
        "mentor.pillar_pool_sub" to "सहयोगी कॉलेजों के विशेषज्ञ",
        "mentor.browse_cta" to "मेंटर देखें और बदलें →",
        "mentor.history_title" to "मेंटर बदलाव का इतिहास",
        "mentor.confirm_switch_title" to "बदलाव की पुष्टि करें",
        "mentor.switching_to" to "{name} को चुन रहे हैं",
        "mentor.free_keep_history_banner" to "₹0 शुल्क · आपके सभी पिछले वीडियो, प्रतिक्रिया और साप्ताहिक योजना सुरक्षित रहेंगे।",
        "mentor.why_switching" to "आप मेंटर क्यों बदलना चाहते हैं?",
        "mentor.optional_note_label" to "वैकल्पिक नोट (खाली छोड़ सकते हैं)",
        "mentor.optional_note_hint" to "कोई विशेष प्राथमिकता जो आप बताना चाहें (वैकल्पिक)",
        "mentor.confirm_btn" to "₹0 में मेंटर बदलाव की पुष्टि करें",
        "mentor.search_hint" to "नाम या कौशल से मेंटर खोजें",
        "mentor.all_languages" to "सभी भाषाएं",
        "mentor.all_skills" to "सभी कौशल",
        "mentor.loading" to "मेंटर लोड हो रहे हैं…",
        "mentor.no_matching_title" to "कोई मेंटर नहीं मिला",
        "mentor.no_matching_body" to "भाषा या कौशल फ़िल्टर हटाकर पुनः प्रयास करें।",
        "mentor.current_badge" to "वर्तमान",
        "mentor.open_seats" to "{count} खाली",
        "mentor.select_btn" to "{name} को चुनें",
        "mentor.reason.language_mismatch" to "दूसरी भाषा में सीखना चाहता/चाहती हूँ",
        "mentor.reason.teaching_style" to "अलग शिक्षण शैली की तलाश है",
        "mentor.reason.feedback_too_slow" to "प्रतिक्रिया मिलने में अधिक समय लगा",
        "mentor.reason.feedback_not_useful" to "अधिक विस्तृत और व्यावहारिक प्रतिक्रिया चाहिए",
        "mentor.reason.scheduling" to "समय / लाइव कक्षा का बेहतर तालमेल",
        "mentor.reason.want_different_skill_focus" to "किसी अन्य कौशल पर ध्यान केंद्रित करना है",
        "mentor.reason.initial_assignment" to "प्रारंभिक मेंटर आवंटन",
        "mentor.reason.other" to "अन्य कारण",
        "mascot.study_buddy" to "स्टडी बडी",
        "mascot.online" to "ऑनलाइन",
        "mascot.fun_time" to "फन टाइम",
        "mascot.fun_time_desc" to "ड्रिल और गेम खेलें",
        "mascot.ai_support" to "AI सहायता",
        "mascot.ai_support_desc" to "24/7 मदद पाएं",
        "mascot.home_line" to "चार कदम, क्रम से। पहले से शुरू करें — मैं यहीं हूँ।",
        "mascot.home_tip2" to "बेहतर मेंटर तालमेल चाहिए? मेंटर बदलना 100% मुफ़्त (₹0) है और पूरा इतिहास सुरक्षित रहता है।",
        "mascot.home_tip3" to "मुझे स्क्रीन पर कहीं भी खींचें, या फन टाइम और सहायता के लिए नीचे टैप करें!",
        "mascot.lessons_line" to "हर मॉड्यूल के व्याख्यान। किसी एक को पूरा देखें।",
        "mascot.lessons_tip2" to "आप ऊपर दिए गए बटन से कभी भी अंग्रेजी, हिंदी और मराठी के बीच भाषा बदल सकते हैं।",
        "mascot.lessons_tip3" to "त्वरित शब्दसंग्रह और संवाद अभ्यास के लिए फन टाइम खोलें!",
        "mascot.live_line" to "लाइव कक्षाएं निर्धारित समय पर होती हैं। लाइव जुड़ें या रिकॉर्डिंग देखें।",
        "mascot.live_tip2" to "कोई कक्षा छूट गई? रिकॉर्डिंग टैब में जाकर कभी भी देखें।",
        "mascot.live_tip3" to "आगामी सत्र में सीट आरक्षित करें ताकि लाइव जुड़ने का लिंक मिल सके।",
        "mascot.feedback_line" to "पढ़ें कि आपके मेंटर ने क्या लिखा है और अपना अगला कदम देखें।",
        "mascot.feedback_tip2" to "यहाँ हर अंक और टिप्पणी असली मानव मेंटर द्वारा लिखी गई है।",
        "mascot.feedback_tip3" to "दोबारा रिकॉर्ड किया? जब तक मेंटर नया वीडियो नहीं देखते, पुरानी प्रतिक्रिया 'पिछली प्रतिक्रिया' के रूप में दिखेगी।",
        "mascot.plan_line" to "आपके मेंटर के नोट्स से बने छोटे दैनिक कदम।",
        "mascot.plan_tip2" to "कार्य पूरा होने पर उन्हें टिक करें — आपके मेंटर आपकी निरंतरता देखते हैं!",
        "mascot.plan_tip3" to "24/7 AI अध्ययन सहायता या फन टाइम गेम्स के लिए मुझे कभी भी टैप करें।",
        "mascot.signed_out" to "मैं आपका स्टडी बडी हूँ। साइन इन करें और मैं आपकी मदद करूँगा।",
        "mascot.signed_out_tip3" to "मुझे स्क्रीन पर कहीं भी खींचें! मैं वहीं रहूँगा जहाँ आप मुझे रखेंगे।",
        "mascot.drag_hint" to "उल्लू को कहीं भी खींचें",
        "mascot.next_tip" to "अगला सुझाव ({current}/{total}) →",
        "support.subtitle" to "स्टडी बडी · 24/7 ऐप और अभ्यास सहायता",
        "support.welcome" to "पाठ, वीडियो रिकॉर्डिंग, लाइव कक्षाएं, मेंटर बदलने या साप्ताहिक योजना के बारे में पूछें। आपके वीडियो का मूल्यांकन हमेशा आपके मानव मेंटर ही करते हैं।",
        "support.loading" to "बातचीत लोड हो रही है…",
        "support.thinking" to "सोच रहा है…",
        "support.input_hint" to "स्टडी बडी से कुछ भी पूछें…",
        "support.prompt1" to "मैं असाइनमेंट कैसे रिकॉर्ड करूँ?",
        "support.prompt2" to "मुफ़्त मेंटर बदलाव कैसे काम करता है?",
        "support.prompt3" to "मेरे अगले 60-सेकंड वीडियो के लिए सुझाव?",
        "fun.title" to "फन टाइम",
        "fun.intro_title" to "त्वरित अभ्यास खेलों से शुरुआत करें",
        "fun.intro_sub" to "ये खेल केवल आपके अभ्यास के लिए हैं — आपके वीडियो का मूल्यांकन मेंटर ही करते हैं।",
        "fun.stat_rounds" to "राउंड",
        "fun.stat_strong" to "शानदार",
        "fun.stat_best" to "सर्वश्रेष्ठ",
        "fun.play_btn" to "खेलें →",
        "fun.round_complete" to "राउंड पूरा हुआ!",
        "fun.you_scored" to "आपने {total} में से {score} अंक प्राप्त किए",
        "fun.play_again" to "फिर से खेलें",
        "fun.all_drills" to "सभी खेल",
        "fun.question_progress" to "प्रश्न {current} / {total}",
        "fun.score_label" to "स्कोर: {score}",
        "fun.next_btn" to "अगला →",
        "fun.see_score_btn" to "स्कोर देखें →",
        "fun.mode_spelling_title" to "स्पेलिंग जाँच (Spell Check)",
        "fun.mode_spelling_sub" to "सही स्पेलिंग वाले पेशेवर अंग्रेजी शब्द को पहचानें।",
        "fun.mode_sentence_title" to "वाक्य क्विज़ (Sentence Quiz)",
        "fun.mode_sentence_sub" to "साक्षात्कार और GD के लिए सबसे स्पष्ट और सटीक वाक्य चुनें।",
        "fun.mode_quiz_title" to "सॉफ्ट स्किल्स क्विज़",
        "fun.mode_quiz_sub" to "सक्रिय श्रवण, शारीरिक हावभाव और समूह चर्चा शिष्टाचार।",
        "record.title" to "असाइनमेंट रिकॉर्ड करें",
        "record.before_start" to "शुरू करने से पहले",
        "record.instructions" to "एक शांत जगह चुनें और फ़ोन को आँखों के स्तर पर रखें। अधिकतम समय {duration} है — रिकॉर्डिंग अपने आप रुक जाएगी। इसे केवल आपके मेंटर देखेंगे।",
        "record.turn_on_camera" to "कैमरा और माइक चालू करें",
        "record.start" to "रिकॉर्डिंग शुरू करें",
        "record.stop" to "रिकॉर्डिंग रोकें",
        "record.recording" to "रिकॉर्डिंग चल रही है",
        "record.preview_title" to "अपना वीडियो देखें",
        "record.retake" to "दोबारा रिकॉर्ड करें",
        "record.submit" to "मेंटर को भेजें",
        "record.retry_upload" to "अपलोड फिर से प्रयास करें",
        "record.uploading" to "आपका वीडियो अपलोड हो रहा है…",
        "record.uploading_step_ticket" to "निजी अपलोड तैयार किया जा रहा है…",
        "record.uploading_step_put" to "वीडियो अपलोड हो रहा है ({pct}%)…",
        "record.uploading_step_complete" to "वीडियो को अंतिम रूप दिया जा रहा है…",
        "record.uploading_step_submit" to "आपके मेंटर को भेजा जा रहा है…",
        "record.keep_open" to "जब तक सर्वर आपके सबमिशन की पुष्टि न करे, इस स्क्रीन को खुला रखें।",
        "record.note_label" to "क्या आप अपने मेंटर को कुछ बताना चाहते हैं? (वैकल्पिक)",
        "record.note_hint" to "उदा. मैं अंत के करीब थोड़ा रुक गया था…",
        "record.rubric_title" to "आपके मेंटर इसका मूल्यांकन कैसे करते हैं",
        "record.rubric_note" to "एक असली मानव मेंटर इसे देखते हैं और प्रतिक्रिया लिखते हैं। कोई AI आपके वीडियो को अंक नहीं देता।",
        "record.already_reviewed" to "इस कार्य पर आपकी पिछली मेंटर प्रतिक्रिया मौजूद है। नया वीडियो भेजने पर पुरानी प्रतिक्रिया 'पिछली' के रूप में चिह्नित हो जाएगी जब तक नई समीक्षा नहीं आती।",
        "record.awaiting_new_banner" to "आपने यह कार्य दोबारा रिकॉर्ड कर दिया है! आपका नया वीडियो मेंटर के मूल्यांकन की प्रतीक्षा में है।",
        "record.permission_denied" to "असाइनमेंट रिकॉर्ड करने के लिए कैमरा और माइक्रोफ़ोन की अनुमति आवश्यक है।",
        "record.open_settings" to "ऐप सेटिंग्स खोलें",
        "record.try_again" to "अनुमति दें",
        "record.success_title" to "मेंटर को सफलतापूर्वक भेजा गया!",
        "record.success_body" to "आपका नया वीडियो सुरक्षित रूप से अपलोड हो गया है और मेंटर की समीक्षा के लिए कतार में है। जब तक मेंटर नया मूल्यांकन नहीं देते, पुरानी प्रतिक्रिया 'पिछली प्रतिक्रिया' के रूप में दिखेगी।",
        "record.back_home" to "होम पर वापस जाएं",
        "record.view_feedback" to "प्रतिक्रिया पर जाएं",
        "record.watch_lesson" to "पाठ देखें",
        "feedback.title" to "मेंटर की प्रतिक्रिया",
        "feedback.subtitle" to "आपका वीडियो देखने के बाद असली मेंटर द्वारा लिखित।",
        "feedback.loading" to "मेंटर की प्रतिक्रिया लोड हो रही है…",
        "feedback.empty_title" to "अभी तक कोई प्रतिक्रिया नहीं",
        "feedback.empty_body" to "पहले एक असाइनमेंट रिकॉर्ड करें और सबमिट करें। जब आपके मेंटर skillflex.in पर इसकी समीक्षा करेंगे, तो उनके अंक और सुझाव यहाँ दिखाई देंगे।",
        "feedback.wrote" to "{mentor} ने लिखा",
        "feedback.strengths" to "मजबूत पक्ष",
        "feedback.next_step" to "अगला कदम",
        "feedback.open_assignment" to "फिर से रिकॉर्ड करें",
        "feedback.recording_missing" to "रिकॉर्डिंग उपलब्ध नहीं है — नीचे दिए गए मेंटर के नोट्स सुरक्षित हैं।",
        "feedback.submitted_recording" to "सबमिट की गई रिकॉर्डिंग",
        "feedback.previous_badge" to "पिछली प्रतिक्रिया",
        "feedback.waiting_new_banner_title" to "नई प्रतिक्रिया की प्रतीक्षा · नए वीडियो का मूल्यांकन अभी बाकी है",
        "feedback.waiting_new_banner_body" to "आपने इस असाइनमेंट के लिए एक नया वीडियो सबमिट किया है। नीचे दिए गए अंक और नोट्स आपके पिछले वीडियो के हैं और मेंटर द्वारा नए वीडियो की समीक्षा के बाद अपडेट हो जाएंगे।",
        "feedback.keep_going_title" to "बढ़ते रहो!",
        "feedback.keep_going_body" to "मानव मेंटर की प्रतिक्रिया आपको एक-एक कदम करके बेहतर बनाती है।",
        "plan.title" to "इस सप्ताह की योजना",
        "plan.subtitle" to "आपके मेंटर की वास्तविक प्रतिक्रिया पर आधारित।",
        "plan.loading" to "आपकी साप्ताहिक योजना लोड हो रही है…",
        "plan.week_of" to "{date} का सप्ताह",
        "plan.no_plan_title" to "अभी तक कोई योजना नहीं",
        "plan.no_plan_body" to "जैसे ही मेंटर आपके किसी सबमिशन की समीक्षा करेंगे, आपकी योजना यहाँ दिखाई देगी।",
        "plan.provenance_title" to "यह योजना कैसे बनी",
        "plan.provenance_body" to "{count} मेंटर समीक्षा(ओं) से व्यवस्थित। किसी AI ने आपका वीडियो नहीं देखा — इसने केवल आपके मानव मेंटर की सलाह को क्रमबद्ध किया है।",
        "plan.done_count" to "{done}/{total} पूर्ण",
        "plan.motivation_title" to "छोटे कदम। बड़ी प्रगति।",
        "plan.motivation_body" to "निरंतर अभ्यास हर साक्षात्कार और समूह चर्चा के लिए आत्मविश्वास बढ़ाता है।",
        "status.not_started" to "शुरू नहीं हुआ",
        "status.draft" to "ड्राफ्ट",
        "status.uploading" to "अपलोड हो रहा है",
        "status.submitted" to "समीक्षा की प्रतीक्षा",
        "status.in_review" to "मेंटर देख रहे हैं",
        "status.reviewed" to "प्रतिक्रिया तैयार",
        "status.awaiting_new_feedback" to "नई प्रतिक्रिया की प्रतीक्षा",
        "common.retry" to "पुनः प्रयास करें",
        "common.refresh" to "रिफ्रेश करें",
        "common.sign_out" to "साइन आउट",
        "common.save" to "सहेजें",
        "common.cancel" to "रद्द करें",
        "role.mentor_notice_title" to "मेंटर और एडमिन डैशबोर्ड",
        "role.mentor_notice_body" to "आप {name} ({role}) के रूप में साइन इन हैं। छात्रों के वीडियो की समीक्षा और प्रतिक्रिया SkillFlex वेब डैशबोर्ड पर की जाती है।",
        "role.open_web" to "SkillFlex वेब डैशबोर्ड खोलें",
        "auth.toggle_password" to "पासवर्ड दिखाएं या छिपाएं",
        "auth.err_empty_credentials" to "कृपया अपना ईमेल और पासवर्ड दर्ज करें।",
        "auth.err_invalid_email" to "कृपया एक मान्य ईमेल पता दर्ज करें।",
        "auth.err_name_short" to "कृपया अपना पूरा नाम दर्ज करें।",
        "auth.err_college_empty" to "कृपया अपना कॉलेज कोड दर्ज करें।",
        "auth.err_password_short" to "पासवर्ड कम से कम 8 अक्षरों का होना चाहिए।",
        "auth.err_consent_required" to "अभ्यास वीडियो सबमिट करने के लिए वीडियो रिकॉर्डिंग सहमति आवश्यक है।",
        "auth.err_guardian_required" to "कृपया अपने अभिभावक का पूरा नाम और मान्य ईमेल दर्ज करें।",
        "live.join_link_error" to "लाइव सत्र का लिंक सुरक्षित रूप से खोला नहीं जा सका।",
        "mascot.reset_pos" to "उल्लू की स्थिति रीसेट करें",
        "mascot.close" to "स्टडी बडी बंद करें",
        "support.send" to "भेजें",
        "fun.correct" to "सही",
        "fun.incorrect" to "गलत",
        "record.loading_assignment" to "असाइनमेंट लोड हो रहा है…",
        "record.preview_unavailable" to "पूर्वावलोकन उपलब्ध नहीं है",
        "record.preview_unavailable_body" to "आपकी रिकॉर्ड की गई क्लिप खोली नहीं जा सकी।",
        "record.no_camera" to "इस डिवाइस पर कोई कैमरा नहीं मिला।",
        "record.camera_start_failed" to "इस डिवाइस पर कैमरा शुरू नहीं किया जा सका।",
        "record.camera_initializing" to "कैमरा अभी शुरू हो रहा है। कृपया एक सेकंड प्रतीक्षा करें और फिर प्रयास करें।",
        "record.error_storage" to "आपकी रिकॉर्डिंग सहेजने के लिए पर्याप्त स्टोरेज स्थान नहीं है।",
        "record.error_inactive" to "कैमरा बाधित होने के कारण रिकॉर्डिंग रुक गई।",
        "record.error_generic" to "रिकॉर्डिंग सहेजी नहीं जा सकी। कृपया पुनः प्रयास करें।",
        "record.interrupted" to "रिकॉर्डिंग बाधित हुई। कृपया पुनः प्रयास करें।",
        "record.offline_saved_title" to "ऑटो-अपलोड के लिए स्थानीय रूप से सहेजा गया",
        "record.offline_saved_body" to "इंटरनेट उपलब्ध नहीं होने के कारण आपकी रिकॉर्डिंग डिवाइस पर सुरक्षित रूप से सहेजी गई है। स्थिर कनेक्शन मिलने पर SkillFlex इसे अपने आप सबमिट कर देगा।",
        "record.queued_banner" to "इस असाइनमेंट की एक रिकॉर्डिंग ऑफ़लाइन सहेजी गई है और ऑटो-अपलोड की प्रतीक्षा में है।",
        "record.save_offline_btn" to "ऑफ़लाइन सहेजें और ऑटो-अपलोड करें",
        "queue.section_title" to "ऑफ़लाइन अपलोड कतार",
        "queue.subtitle" to "डिवाइस पर सहेजा गया — कनेक्ट होते ही अपने आप अपलोड होगा।",
        "queue.status_queued" to "कतार में",
        "queue.status_uploading" to "अपलोड हो रहा है…",
        "queue.status_failed" to "पुनः प्रयास आवश्यक",
        "queue.retry_all" to "सभी पुनः प्रयास करें",
        "queue.retry_now" to "पुनः प्रयास",
        "queue.remove" to "हटाएं",
        "queue.attempts_count" to "प्रयास {count}",
        "queue.waiting_network" to "इंटरनेट कनेक्शन की प्रतीक्षा है…",
        "notif.channel_feedback_name" to "मेंटर प्रतिक्रिया और मूल्यांकन",
        "notif.channel_feedback_desc" to "जब आपके मेंटर नया मूल्यांकन या प्रतिक्रिया नोट सहेजते हैं तब सूचनाएं।",
        "notif.default_feedback_title" to "नई मेंटर प्रतिक्रिया",
        "notif.default_feedback_body" to "आपके मेंटर ने आपकी रिकॉर्डिंग पर नया मूल्यांकन नोट सहेजा है।",
        "live.register_to_join" to "जुड़ने के लिए पंजीकरण करें",
        "live.join_skillflex" to "SkillFlex पर व्याख्यान में जुड़ें",
        "live.external_opened_notice" to "मीटिंग लिंक खोला गया · भागीदारी का सत्यापन आवश्यक है",
        "live.room_badge" to "SkillFlex लाइव रूम",
        "live.registered_count" to "{taken} पंजीकृत",
        "live.live_stage_title" to "इन-ऐप लाइव सत्र सक्रिय है",
        "live.live_stage_sub" to "व्याख्यान के दौरान इस स्क्रीन पर बने रहें। अपनी समझ की पुष्टि करने या नोट्स/प्रश्न लिखने के लिए नीचे दिए गए विकल्पों का उपयोग करें।",
        "live.mark_understood" to "समझ आ गया चिह्नित करें",
        "live.understood_marked" to "समझ आ गया ({count})",
        "live.qa_notes_title" to "सत्र प्रश्नोत्तर और नोट्स",
        "live.qa_notes_hint" to "कोई प्रश्न पूछें या त्वरित नोट लिखें…",
        "live.qa_notes_send" to "भेजें",
        "live.qa_notes_empty" to "इस सत्र में अभी तक कोई नोट या प्रश्न नहीं जोड़ा गया है।",
        "live.leave_room" to "लाइव कक्षा से बाहर निकलें",
        "lesson.finish_session" to "पाठ पूरा करें और सारांश सहेजें",
        "activity.title" to "अध्ययन गतिविधि",
        "activity.notice" to "इस SkillFlex सत्र के दौरान, हम लगभग हर चार मिनट में अध्ययन गतिविधि की जाँच करते हैं। आपके मेंटर सत्र सारांश की समीक्षा कर सकते हैं। यदि आपका इंटरनेट टूटता है या आप स्क्रीन छोड़ते हैं, तो कुछ जाँचें अपुष्ट रह सकती हैं।",
        "activity.status_ready" to "तैयार",
        "activity.status_recording" to "गतिविधि दर्ज हो रही है",
        "activity.status_retrying" to "कनेक्शन बाधित — पुनः प्रयास हो रहा है",
        "activity.status_finalizing" to "सारांश अंतिम रूप ले रहा है",
        "activity.status_completed" to "सत्र पूर्ण",
        "activity.status_insufficient" to "अपर्याप्त अवलोकन",
        "activity.observed" to "देखे गए: {count}",
        "activity.delivered" to "भेजे गए: {count}",
        "activity.expected" to "अपेक्षित: {count}",
        "activity.unconfirmed" to "अपुष्ट: {count}",
        "launch.subtitle" to "अपनी गति से, अपने मेंटर के साथ सीखें।",
        "launch.get_started" to "शुरू करें",
        "launch.opening_workspace" to "आपका कार्यक्षेत्र खुल रहा है…",
        "exit_dialog.title" to "SkillFlex बंद करें?",
        "exit_dialog.body" to "क्या आप वाकई ऐप बंद करना चाहते हैं?",
        "exit_dialog.confirm" to "हाँ, बंद करें",
        "exit_dialog.stay" to "यहीं रहें",
    )

    private val mr = mapOf(
        "nav.home" to "होम",
        "nav.lessons" to "धडे",
        "nav.live" to "लाइव्ह",
        "nav.feedback" to "अभिप्राय",
        "nav.plan" to "योजना",
        "nav.exit" to "बाहेर",
        "auth.tagline" to "खरे मार्गदर्शक. तुमची भाषा. कधीही बदला.",
        "auth.sign_in" to "साइन इन करा",
        "auth.create_account" to "खाते तयार करा",
        "auth.full_name" to "पूर्ण नाव",
        "auth.college_code" to "महाविद्यालय कोड",
        "auth.college_hint" to "तुमच्या कॉलेजने किंवा संस्थेने दिलेला कोड टाका.",
        "auth.learn_in" to "मला या भाषेत शिकायचे आहे",
        "auth.email" to "ईमेल",
        "auth.password" to "पासवर्ड",
        "auth.consent" to "मी लहान सराव व्हिडिओ रेकॉर्ड करण्यास सहमती देतो जे फक्त माझे नियुक्त मार्गदर्शक पाहतील. मी हे कधीही मागे घेऊ शकतो आणि माझे व्हिडिओ १२ महिन्यांनंतर हटवले जातात.",
        "auth.under_18" to "माझे वय १८ वर्षांपेक्षा कमी आहे",
        "auth.guardian_name" to "पालकांचे नाव",
        "auth.guardian_email" to "पालकांचा ईमेल",
        "auth.signing_in" to "साइन इन होत आहे…",
        "auth.creating" to "खाते तयार होत आहे…",
        "home.greeting" to "नमस्कार, {name}",
        "home.subtitle" to "खऱ्या मानवी मार्गदर्शकांकडून मूल्यांकन — कधीही AI कडून नाही.",
        "home.status_waiting_one" to "१ स्वाध्याय तुमच्या आवाजाची वाट पाहत आहे.",
        "home.status_waiting_many" to "{count} स्वाध्याय तुमच्या आवाजाची वाट पाहत आहेत.",
        "home.status_in_review" to "तुमचे मार्गदर्शक तुमच्या नवीन व्हिडिओचे परीक्षण करत आहेत.",
        "home.status_feedback_ready" to "अभिप्राय तयार आहे — तुमच्या सूचना आणि साप्ताहिक योजना पहा.",
        "home.loading_tasks" to "तुमचे साप्ताहिक स्वाध्याय लोड होत आहेत…",
        "home.max_duration" to "कमाल {duration}",
        "home.your_mentor" to "तुमचे मार्गदर्शक",
        "home.mentor_pending" to "मार्गदर्शक नेमण्याची प्रक्रिया सुरू आहे",
        "home.mentor_guarantee" to "मानवी परीक्षण · 100% खाजगी व्हिडिओ",
        "home.switch_mentor_badge" to "मुख्य वैशिष्ट्य · मोफत बदल",
        "home.switch_mentor_guarantee" to "₹0 · 100% इतिहास सुरक्षित",
        "home.switch_mentor_desc" to "जुळवून घेणे कठीण? ₹0 खर्चात कधीही मार्गदर्शक बदला. सर्व इतिहास सुरक्षित.",
        "home.switch_mentor_btn" to "मार्गदर्शक बदला",
        "home.switch_mentor_choose" to "मार्गदर्शक निवडा",
        "home.quote" to "तुमच्या गतीने, तुमच्या भाषेत शिका.",
        "home.this_week" to "या आठवड्यातील स्वाध्याय",
        "home.pending_count" to "{count} शिल्लक",
        "home.reviewed_count" to "{count} तयार",
        "home.in_review" to "तपासणीत",
        "home.record_answer" to "माझे उत्तर रेकॉर्ड करा",
        "home.record_again" to "पुन्हा रेकॉर्ड करा",
        "home.see_feedback" to "अभिप्राय पहा",
        "home.see_old_feedback" to "मागील अभिप्राय",
        "home.awaiting_new_note" to "नवीन व्हिडिओ सादर केला — मार्गदर्शकांच्या नवीन अभिप्रायाची प्रतीक्षा आहे.",
        "home.how_it_works" to "SkillFlex कसे वापरावे",
        "home.how_sub" to "तुमच्या शिक्षण प्रवासासाठी फक्त 4 सोपे टप्पे.",
        "home.step1_title" to "धडा पहा",
        "home.step1_desc" to "कोणताही व्हिडिओ निवडा आणि शेवटपर्यंत पहा.",
        "home.step2_title" to "तुमचे उत्तर रेकॉर्ड करा",
        "home.step2_desc" to "स्वाध्याय उघडा आणि फोनवर बोला.",
        "home.step3_title" to "मार्गदर्शकांचा अभिप्राय वाचा",
        "home.step3_desc" to "एक-दोन दिवसांत अभिप्राय तपासा — तो एक व्यक्ती लिहिते.",
        "home.step4_title" to "योजनेवर काम करा",
        "home.step4_desc" to "मार्गदर्शकांच्या सूचनांमधून लहान पावले उचला.",
        "home.close_title" to "लहान पावले.\nमोठी प्रगती.",
        "home.close_sub" to "प्रत्येक टप्प्यावर तुमचे मार्गदर्शक सोबत आहेत.",
        "home.no_assignments" to "सध्या कोणताही स्वाध्याय उपलब्ध नाही.",
        "lessons.title" to "धडे",
        "lessons.subtitle" to "{lang} मधील व्याख्याने (आवश्यक असल्यास हिंदी/इंग्रजीसह).",
        "lessons.loading" to "धडे लोड होत आहेत…",
        "lessons.detail_loading" to "धडा लोड होत आहे…",
        "lessons.empty" to "अद्याप कोणतेही धडे उपलब्ध नाहीत.",
        "lessons.open" to "धडा पहा",
        "lessons.assignments_title" to "व्यावहारिक स्वाध्याय",
        "lessons.no_video" to "या धड्यासाठी अद्याप व्हिडिओ अपलोड केलेला नाही.",
        "lessons.no_video_body" to "तुम्ही खालील माहिती वाचून तुमचा स्वाध्याय रेकॉर्ड करू शकता.",
        "lessons.available_in" to "या भाषांमध्ये उपलब्ध",
        "live.title" to "लाइव्ह",
        "live.subtitle" to "खऱ्या मार्गदर्शकांसोबत लाइव्ह वर्ग आणि प्रत्येक मागील वर्गाचे रेकॉर्डिंग.",
        "live.upcoming" to "आगामी",
        "live.mine" to "माझे वर्ग",
        "live.recordings" to "रेकॉर्डिंग्ज",
        "live.all_skills" to "सर्व कौशल्ये",
        "live.only_my_lang" to "फक्त माझ्या भाषेत ({lang})",
        "live.loading" to "लाइव्ह वर्ग लोड होत आहेत…",
        "live.detail_loading" to "वर्ग लोड होत आहे…",
        "live.no_classes" to "कोणतेही लाइव्ह वर्ग नियोजित नाहीत",
        "live.no_classes_sub" to "नवीन लाइव्ह वर्ग येथे दिसतील. तोपर्यंत मागील रेकॉर्डिंग्ज पहा!",
        "live.no_mine" to "कोणतेही नोंदणीकृत वर्ग नाहीत",
        "live.no_mine_sub" to "लाइव्ह सहभागी होण्यासाठी आगामी वर्ग निवडा किंवा रेकॉर्डिंग्ज पहा.",
        "live.no_recordings" to "अद्याप कोणतेही रेकॉर्डिंग नाही",
        "live.no_recordings_sub" to "लाइव्ह वर्ग संपल्यानंतर त्याचे रेकॉर्डिंग येथे आपोआप उपलब्ध होते.",
        "live.live_now" to "आता लाइव्ह",
        "live.recording_badge" to "रेकॉर्डिंग",
        "live.registered_badge" to "नोंदणीकृत",
        "live.full" to "पूर्ण",
        "live.seats_left" to "{count} जागा शिल्लक",
        "live.minutes" to "{min} मिनिटे",
        "live.recorded_lecture" to "रेकॉर्ड केलेले व्याख्यान",
        "live.recording_unavailable" to "रेकॉर्डिंग उपलब्ध नाही",
        "live.recording_unavailable_body" to "कृपया थोड्या वेळाने पुन्हा तपासा किंवा मार्गदर्शकांशी संपर्क साधा.",
        "live.watched" to "पाहिलेले: {time}",
        "live.length" to "कालावधी: {time}",
        "live.status_ended" to "संपले",
        "live.status_cancelled" to "रद्द",
        "live.status_scheduled" to "नियोजित",
        "live.seats_taken_summary" to "{taken}/{capacity} जागा भरल्या · {left} शिल्लक",
        "live.seat_reserved_info" to "तुमची जागा राखीव आहे. वर्ग सुरू झाल्यावर तुम्ही सहभागी होऊ शकता.",
        "live.join_room" to "लाइव्ह वर्गात सहभागी व्हा →",
        "live.class_full" to "वर्ग पूर्ण भरला आहे",
        "live.reserve_seat" to "माझी जागा राखीव करा",
        "live.give_up_seat" to "जागा सोडा",
        "mentor.switch_anytime_title" to "तुमचे मार्गदर्शक कधीही बदला",
        "mentor.pillar_free_title" to "नेहमी ₹0 मोफत",
        "mentor.pillar_free_sub" to "कोणतेही बदल शुल्क नाही",
        "mentor.pillar_history_title" to "100% इतिहास सुरक्षित",
        "mentor.pillar_history_sub" to "सर्व व्हिडिओ आणि नोंदी सुरक्षित",
        "mentor.pillar_disruption_title" to "कोणताही खंड नाही",
        "mentor.pillar_disruption_sub" to "सध्याचा अभ्यासक्रम सुरू ठेवा",
        "mentor.pillar_pool_title" to "प्रमाणित मार्गदर्शक",
        "mentor.pillar_pool_sub" to "सहकारी महाविद्यालयांमधील तज्ज्ञ",
        "mentor.browse_cta" to "मार्गदर्शक पहा आणि बदला →",
        "mentor.history_title" to "मार्गदर्शक बदलाचा इतिहास",
        "mentor.confirm_switch_title" to "बदलाची पुष्टी करा",
        "mentor.switching_to" to "{name} यांची निवड करत आहात",
        "mentor.free_keep_history_banner" to "₹0 शुल्क · तुमचे सर्व मागील व्हिडिओ, अभिप्राय आणि साप्ताहिक योजना सुरक्षित राहतील.",
        "mentor.why_switching" to "तुम्ही मार्गदर्शक का बदलत आहात?",
        "mentor.optional_note_label" to "ऐच्छिक टीप (रिकामे सोडले तरी चालेल)",
        "mentor.optional_note_hint" to "तुमची काही विशेष पसंती असल्यास येथे लिहा (ऐच्छिक)",
        "mentor.confirm_btn" to "₹0 मध्ये मार्गदर्शक बदलाची पुष्टी करा",
        "mentor.search_hint" to "नाव किंवा कौशल्यानुसार मार्गदर्शक शोधा",
        "mentor.all_languages" to "सर्व भाषा",
        "mentor.all_skills" to "सर्व कौशल्ये",
        "mentor.loading" to "मार्गदर्शक लोड होत आहेत…",
        "mentor.no_matching_title" to "कोणतेही मार्गदर्शक सापडले नाहीत",
        "mentor.no_matching_body" to "भाषा किंवा कौशल्य फिल्टर काढून पुन्हा प्रयत्न करा.",
        "mentor.current_badge" to "सध्याचे",
        "mentor.open_seats" to "{count} जागा उपलब्ध",
        "mentor.select_btn" to "{name} निवडा",
        "mentor.reason.language_mismatch" to "वेगळ्या भाषेत शिकायचे आहे",
        "mentor.reason.teaching_style" to "वेगळ्या शिकवण्याच्या पद्धतीची गरज आहे",
        "mentor.reason.feedback_too_slow" to "अभिप्राय मिळण्यास जास्त वेळ लागला",
        "mentor.reason.feedback_not_useful" to "अधिक सविस्तर आणि उपयुक्त अभिप्राय हवा आहे",
        "mentor.reason.scheduling" to "वेळेचे / लाइव्ह वर्गाचे अधिक चांगले नियोजन",
        "mentor.reason.want_different_skill_focus" to "वेगळ्या कौशल्यावर लक्ष केंद्रित करायचे आहे",
        "mentor.reason.initial_assignment" to "प्रारंभिक मार्गदर्शक नियुक्ती",
        "mentor.reason.other" to "इतर कारण",
        "mascot.study_buddy" to "स्टडी बडी",
        "mascot.online" to "ऑनलाइन",
        "mascot.fun_time" to "फन टाइम",
        "mascot.fun_time_desc" to "खेळ आणि सराव करा",
        "mascot.ai_support" to "AI मदत",
        "mascot.ai_support_desc" to "24/7 मदत मिळवा",
        "mascot.home_line" to "चार टप्पे, क्रमाने. पहिल्यापासून सुरू करा — मी येथेच आहे.",
        "mascot.home_tip2" to "योग्य मार्गदर्शक हवा आहे? मार्गदर्शक बदलणे १००% मोफत (₹0) आहे आणि सर्व इतिहास सुरक्षित राहतो.",
        "mascot.home_tip3" to "मला स्क्रीनवर कुठेही हलवा, किंवा फन टाइम आणि मदतीसाठी खाली टॅप करा!",
        "mascot.lessons_line" to "प्रत्येक विभागातील व्याख्याने. कोणताही एक व्हिडिओ पूर्ण पहा.",
        "mascot.lessons_tip2" to "तुम्ही वरच्या पट्टीतील बटनावरून कधीही इंग्रजी, हिंदी किंवा मराठी भाषा निवडू शकता.",
        "mascot.lessons_tip3" to "शब्दभांडार आणि संवाद सरावासाठी फन टाइम उघडा!",
        "mascot.live_line" to "लाइव्ह वर्ग ठरलेल्या वेळी होतात. लाइव्ह सहभागी व्हा किंवा रेकॉर्डिंग पहा.",
        "mascot.live_tip2" to "वर्ग चुकला? रेकॉर्डिंग्ज टॅबवर जाऊन कधीही पहा.",
        "mascot.live_tip3" to "लाइव्ह वर्गात सहभागी होण्यासाठी आगामी वर्गावर तुमची जागा राखीव करा.",
        "mascot.feedback_line" to "तुमच्या मार्गदर्शकांनी काय लिहिले आहे ते वाचा आणि पुढील पाऊल पहा.",
        "mascot.feedback_tip2" to "येथील प्रत्येक गुण आणि टीप खऱ्या मानवी मार्गदर्शकांनी लिहिलेली आहे.",
        "mascot.feedback_tip3" to "पुन्हा रेकॉर्ड केले? मार्गदर्शक नवीन व्हिडिओ तपासेपर्यंत जुना अभिप्राय 'मागील अभिप्राय' म्हणून दिसेल.",
        "mascot.plan_line" to "तुमच्या मार्गदर्शकांच्या सूचनांमधून तयार केलेली लहान दैनंदिन पावले.",
        "mascot.plan_tip2" to "पूर्ण झालेली कामे टिक करा — तुमचे मार्गदर्शक तुमचे सातत्य पाहतात!",
        "mascot.plan_tip3" to "२४/७ AI मदत किंवा फन टाइम खेळांसाठी मला कधीही टॅप करा.",
        "mascot.signed_out" to "मी तुमचा स्टडी बडी आहे. साइन इन करा आणि मी तुम्हाला मदत करेन.",
        "mascot.signed_out_tip3" to "मला स्क्रीनवर कुठेही हलवा! तुम्ही जिथे ठेवाल तिथे मी राहीन.",
        "mascot.drag_hint" to "घुबडाला कुठेही हलवा",
        "mascot.next_tip" to "पुढील टीप ({current}/{total}) →",
        "support.subtitle" to "स्टडी बडी · २४/७ अ‍ॅप आणि सराव मदत",
        "support.welcome" to "धडे, व्हिडिओ रेकॉर्डिंग, लाइव्ह वर्ग, मार्गदर्शक बदलणे किंवा साप्ताहिक योजनेबद्दल विचारा. तुमच्या व्हिडिओचे मूल्यांकन नेहमी तुमचे मानवी मार्गदर्शकच करतात.",
        "support.loading" to "संभाषण लोड होत आहे…",
        "support.thinking" to "विचार करत आहे…",
        "support.input_hint" to "स्टडी बडीला काहीही विचारा…",
        "support.prompt1" to "मी स्वाध्याय कसा रेकॉर्ड करू?",
        "support.prompt2" to "मोफत मार्गदर्शक बदल कसा काम करतो?",
        "support.prompt3" to "माझ्या पुढील ६० सेकंदांच्या व्हिडिओसाठी टिप्स?",
        "fun.title" to "फन टाइम",
        "fun.intro_title" to "झटपट सराव खेळांनी सुरुवात करा",
        "fun.intro_sub" to "हे खेळ फक्त तुमच्या सरावासाठी आहेत — तुमच्या व्हिडिओचे मूल्यांकन मार्गदर्शकच करतात.",
        "fun.stat_rounds" to "फेऱ्या",
        "fun.stat_strong" to "उत्तम",
        "fun.stat_best" to "सर्वोत्तम",
        "fun.play_btn" to "खेळा →",
        "fun.round_complete" to "फेरी पूर्ण झाली!",
        "fun.you_scored" to "तुम्हाला {total} पैकी {score} गुण मिळाले",
        "fun.play_again" to "पुन्हा खेळा",
        "fun.all_drills" to "सर्व खेळ",
        "fun.question_progress" to "प्रश्न {current} / {total}",
        "fun.score_label" to "गुण: {score}",
        "fun.next_btn" to "पुढील →",
        "fun.see_score_btn" to "गुण पहा →",
        "fun.mode_spelling_title" to "स्पेलिंग चाचणी (Spell Check)",
        "fun.mode_spelling_sub" to "अचूक स्पेलिंग असलेला व्यावसायिक इंग्रजी शब्द ओळखा.",
        "fun.mode_sentence_title" to "वाक्य सराव (Sentence Quiz)",
        "fun.mode_sentence_sub" to "मुलाखत आणि गट चर्चेसाठी सर्वात स्पष्ट आणि योग्य वाक्य निवडा.",
        "fun.mode_quiz_title" to "सॉफ्ट स्किल्स क्विझ",
        "fun.mode_quiz_sub" to "लक्षपूर्वक ऐकणे, देहबोली आणि गट चर्चा शिष्टाचार.",
        "record.title" to "स्वाध्याय रेकॉर्ड करा",
        "record.before_start" to "सुरू करण्यापूर्वी",
        "record.instructions" to "शांत जागा निवडा आणि फोन डोळ्यांच्या पातळीवर धरा. कमाल वेळ {duration} आहे — रेकॉर्डिंग आपोआप थांबेल. हा व्हिडिओ फक्त तुमचे मार्गदर्शक पाहतात.",
        "record.turn_on_camera" to "कॅमेरा आणि माइक सुरू करा",
        "record.start" to "रेकॉर्डिंग सुरू करा",
        "record.stop" to "रेकॉर्डिंग थांबवा",
        "record.recording" to "रेकॉर्डिंग सुरू आहे",
        "record.preview_title" to "तुमचा व्हिडिओ पहा",
        "record.retake" to "पुन्हा रेकॉर्ड करा",
        "record.submit" to "मार्गदर्शकांना पाठवा",
        "record.retry_upload" to "अपलोड पुन्हा प्रयत्न करा",
        "record.uploading" to "तुमचा व्हिडिओ अपलोड होत आहे…",
        "record.uploading_step_ticket" to "खाजगी अपलोड तयार होत आहे…",
        "record.uploading_step_put" to "व्हिडिओ अपलोड होत आहे ({pct}%)…",
        "record.uploading_step_complete" to "व्हिडिओ पूर्ण करत आहे…",
        "record.uploading_step_submit" to "तुमच्या मार्गदर्शकांना पाठवत आहे…",
        "record.keep_open" to "सर्व्हरकडून सबमिशनची पुष्टी होईपर्यंत ही स्क्रीन उघडी ठेवा.",
        "record.note_label" to "तुम्हाला मार्गदर्शकांना काही सांगायचे आहे का? (ऐच्छिक)",
        "record.note_hint" to "उदा. शेवटी मी थोडा वेळ थांबलो होतो…",
        "record.rubric_title" to "तुमचे मार्गदर्शक याचे मूल्यांकन कसे करतात",
        "record.rubric_note" to "एक खरे मानवी मार्गदर्शक हा व्हिडिओ पाहतात आणि अभिप्राय लिहितात. कोणताही AI तुमच्या व्हिडिओला गुण देत नाही.",
        "record.already_reviewed" to "या स्वाध्यायावर तुमचा मागील अभिप्राय उपलब्ध आहे. नवीन व्हिडिओ पाठवल्यास नवीन परीक्षण मिळेपर्यंत जुना अभिप्राय 'मागील' म्हणून दर्शवला जाईल.",
        "record.awaiting_new_banner" to "तुम्ही हा स्वाध्याय पुन्हा रेकॉर्ड केला आहे! तुमचा नवीन व्हिडिओ मार्गदर्शकांच्या परीक्षणाच्या प्रतीक्षेत आहे.",
        "record.permission_denied" to "स्वाध्याय रेकॉर्ड करण्यासाठी कॅमेरा आणि मायक्रोफोनची परवानगी आवश्यक आहे.",
        "record.open_settings" to "अ‍ॅप सेटिंग्ज उघडा",
        "record.try_again" to "परवानगी द्या",
        "record.success_title" to "मार्गदर्शकांना यशस्वीरित्या पाठवले!",
        "record.success_body" to "तुमचा नवीन व्हिडिओ सुरक्षितपणे अपलोड झाला आहे आणि मार्गदर्शकांच्या परीक्षणासाठी रांगेत आहे. मार्गदर्शक नवीन अभिप्राय देईपर्यंत जुना अभिप्राय 'मागील अभिप्राय' म्हणून दिसेल.",
        "record.back_home" to "होमवर परत जा",
        "record.view_feedback" to "अभिप्रायावर जा",
        "record.watch_lesson" to "धडा पहा",
        "feedback.title" to "मार्गदर्शकांचा अभिप्राय",
        "feedback.subtitle" to "तुमचा व्हिडिओ पाहिल्यानंतर खऱ्या मार्गदर्शकांनी लिहिलेला.",
        "feedback.loading" to "मार्गदर्शकांचा अभिप्राय लोड होत आहे…",
        "feedback.empty_title" to "अद्याप कोणताही अभिप्राय नाही",
        "feedback.empty_body" to "प्रथम एक स्वाध्याय रेकॉर्ड करा आणि पाठवा. जेव्हा तुमचे मार्गदर्शक skillflex.in वर त्याचे परीक्षण करतील, तेव्हा त्यांचे गुण आणि सूचना येथे दिसतील.",
        "feedback.wrote" to "{mentor} यांनी लिहिले",
        "feedback.strengths" to "बलस्थाने",
        "feedback.next_step" to "पुढील पाऊल",
        "feedback.open_assignment" to "पुन्हा रेकॉर्ड करा",
        "feedback.recording_missing" to "रेकॉर्डिंग उपलब्ध नाही — खालील मार्गदर्शकांच्या सूचना सुरक्षित आहेत.",
        "feedback.submitted_recording" to "सादर केलेले रेकॉर्डिंग",
        "feedback.previous_badge" to "मागील अभिप्राय",
        "feedback.waiting_new_banner_title" to "नवीन अभिप्रायाची प्रतीक्षा · नवीन व्हिडिओचे मूल्यांकन अद्याप बाकी आहे",
        "feedback.waiting_new_banner_body" to "तुम्ही या स्वाध्यायासाठी नवीन व्हिडिओ सादर केला आहे. खालील गुण आणि सूचना तुमच्या मागील व्हिडिओच्या आहेत आणि मार्गदर्शकांनी नवीन व्हिडिओ तपासल्यानंतर त्या अपडेट होतील.",
        "feedback.keep_going_title" to "असेच सुरू ठेवा!",
        "feedback.keep_going_body" to "मानवी मार्गदर्शकांचा अभिप्राय तुम्हाला प्रत्येक टप्प्यावर सुधारणा करण्यास मदत करतो.",
        "plan.title" to "या आठवड्याची योजना",
        "plan.subtitle" to "तुमच्या मार्गदर्शकांनी लिहिलेल्या प्रत्यक्ष अभिप्रायावर आधारित.",
        "plan.loading" to "तुमची साप्ताहिक योजना लोड होत आहे…",
        "plan.week_of" to "{date} चा आठवडा",
        "plan.no_plan_title" to "अद्याप कोणतीही योजना नाही",
        "plan.no_plan_body" to "मार्गदर्शकांनी तुमच्या एका व्हिडिओचे परीक्षण केल्यानंतर तुमची योजना येथे आपोआप तयार होईल.",
        "plan.provenance_title" to "हे कसे तयार केले गेले",
        "plan.provenance_body" to "{count} मार्गदर्शक परीक्षणातून मांडणी केली आहे. कोणत्याही AI ने तुमचा व्हिडिओ पाहिलेला नाही — फक्त मानवी मार्गदर्शकांच्या सूचनांची मांडणी केली आहे.",
        "plan.done_count" to "{done}/{total} पूर्ण",
        "plan.motivation_title" to "लहान पावले. मोठी प्रगती.",
        "plan.motivation_body" to "सातत्यपूर्ण सरावामुळे प्रत्येक मुलाखत आणि गट चर्चेसाठी आत्मविश्वास वाढतो.",
        "status.not_started" to "सुरू नाही",
        "status.draft" to "मसुदा",
        "status.uploading" to "अपलोड होत आहे",
        "status.submitted" to "परीक्षणाची प्रतीक्षा",
        "status.in_review" to "मार्गदर्शक पाहत आहेत",
        "status.reviewed" to "अभिप्राय तयार",
        "status.awaiting_new_feedback" to "नवीन अभिप्रायाची प्रतीक्षा",
        "common.retry" to "पुन्हा प्रयत्न करा",
        "common.refresh" to "रिफ्रेश करा",
        "common.sign_out" to "साइन आउट",
        "common.save" to "जतन करा",
        "common.cancel" to "रद्द करा",
        "role.mentor_notice_title" to "मार्गदर्शक आणि अ‍ॅडमिन डॅशबोर्ड",
        "role.mentor_notice_body" to "तुम्ही {name} ({role}) म्हणून साइन इन केले आहे. विद्यार्थ्यांचे व्हिडिओ तपासणे आणि अभिप्राय लिहिणे SkillFlex वेब डॅशबोर्डवर केले जाते.",
        "role.open_web" to "SkillFlex वेब डॅशबोर्ड उघडा",
        "auth.toggle_password" to "पासवर्ड दाखवा किंवा लपवा",
        "auth.err_empty_credentials" to "कृपया तुमचा ईमेल आणि पासवर्ड भरा.",
        "auth.err_invalid_email" to "कृपया वैध ईमेल पत्ता प्रविष्ट करा.",
        "auth.err_name_short" to "कृपया तुमचे पूर्ण नाव प्रविष्ट करा.",
        "auth.err_college_empty" to "कृपया तुमचा महाविद्यालय कोड प्रविष्ट करा.",
        "auth.err_password_short" to "पासवर्ड किमान ८ अक्षरांचा असावा.",
        "auth.err_consent_required" to "सराव व्हिडिओ सादर करण्यासाठी व्हिडिओ रेकॉर्डिंगची संमती आवश्यक आहे.",
        "auth.err_guardian_required" to "कृपया तुमच्या पालकांचे पूर्ण नाव आणि वैध ईमेल प्रविष्ट करा.",
        "live.join_link_error" to "लाइव्ह सत्राची लिंक सुरक्षितपणे उघडता आली नाही.",
        "mascot.reset_pos" to "घुबडाची जागा रीसेट करा",
        "mascot.close" to "स्टडी बडी बंद करा",
        "support.send" to "पाठवा",
        "fun.correct" to "बरोबर",
        "fun.incorrect" to "चूक",
        "record.loading_assignment" to "स्वाध्याय लोड होत आहे…",
        "record.preview_unavailable" to "पूर्वावलोकन उपलब्ध नाही",
        "record.preview_unavailable_body" to "तुमची रेकॉर्ड केलेली क्लिप उघडता आली नाही.",
        "record.no_camera" to "या डिव्हाइसवर कॅमेरा आढळला नाही.",
        "record.camera_start_failed" to "या डिव्हाइसवर कॅमेरा सुरू करता आला नाही.",
        "record.camera_initializing" to "कॅमेरा अद्याप सुरू होत आहे. कृपया एक सेकंद थांबा आणि पुन्हा प्रयत्न करा.",
        "record.error_storage" to "तुमचे रेकॉर्डिंग जतन करण्यासाठी पुरेशी जागा नाही.",
        "record.error_inactive" to "कॅमेरामध्ये व्यत्यय आल्यामुळे रेकॉर्डिंग थांबले.",
        "record.error_generic" to "रेकॉर्डिंग जतन करता आले नाही. कृपया पुन्हा प्रयत्न करा.",
        "record.interrupted" to "रेकॉर्डिंगमध्ये व्यत्यय आला. कृपया पुन्हा प्रयत्न करा.",
        "record.offline_saved_title" to "ऑटो-अपलोडसाठी स्थानिकरित्या जतन केले",
        "record.offline_saved_body" to "इंटरनेट कनेक्शन नसल्यामुळे तुमचे रेकॉर्डिंग डिव्हाइसवर सुरक्षितपणे जतन केले आहे. स्थिर कनेक्शन मिळाल्यावर SkillFlex ते आपोआप सादर करेल.",
        "record.queued_banner" to "या स्वाध्यायाचे एक रेकॉर्डिंग ऑफलाइन जतन केले आहे आणि ऑटो-अपलोडसाठी रांगेत आहे.",
        "record.save_offline_btn" to "ऑफलाइन जतन करा आणि ऑटो-अपलोड करा",
        "queue.section_title" to "ऑफलाइन अपलोड रांग",
        "queue.subtitle" to "डिव्हाइसवर जतन केले — इंटरनेट आल्यावर आपोआप अपलोड होईल.",
        "queue.status_queued" to "रांगेत",
        "queue.status_uploading" to "अपलोड होत आहे…",
        "queue.status_failed" to "पुन्हा प्रयत्न आवश्यक",
        "queue.retry_all" to "सर्व पुन्हा प्रयत्न करा",
        "queue.retry_now" to "पुन्हा प्रयत्न",
        "queue.remove" to "काढा",
        "queue.attempts_count" to "प्रयत्न {count}",
        "queue.waiting_network" to "इंटरनेट कनेक्शनची प्रतीक्षा आहे…",
        "notif.channel_feedback_name" to "मार्गदर्शक अभिप्राय आणि मूल्यांकन",
        "notif.channel_feedback_desc" to "तुमच्या मार्गदर्शकाने नवीन मूल्यांकन किंवा अभिप्राय जतन केल्यावर सूचना.",
        "notif.default_feedback_title" to "नवीन मार्गदर्शक अभिप्राय",
        "notif.default_feedback_body" to "तुमच्या मार्गदर्शकाने तुमच्या रेकॉर्डिंगवर नवीन मूल्यांकन टीप जतन केली आहे.",
        "live.register_to_join" to "सहभागी होण्यासाठी नोंदणी करा",
        "live.join_skillflex" to "SkillFlex वर व्याख्यानात सहभागी व्हा",
        "live.external_opened_notice" to "मीटिंग लिंक उघडली · सहभागाची पडताळणी आवश्यक आहे",
        "live.room_badge" to "SkillFlex लाइव्ह रूम",
        "live.registered_count" to "{taken} नोंदणीकृत",
        "live.live_stage_title" to "इन-अॅप लाइव्ह सत्र सुरू आहे",
        "live.live_stage_sub" to "व्याख्यानादरम्यान या स्क्रीनवर रहा. समजल्याची नोंद करण्यासाठी किंवा नोट्स/प्रश्न लिहिण्यासाठी खालील नियंत्रणे वापरा.",
        "live.mark_understood" to "समजले म्हणून नोंदवा",
        "live.understood_marked" to "समजले नोंदवले ({count})",
        "live.qa_notes_title" to "सत्र प्रश्नोत्तरे आणि नोट्स",
        "live.qa_notes_hint" to "प्रश्न विचारा किंवा झटपट टीप लिहा…",
        "live.qa_notes_send" to "पाठवा",
        "live.qa_notes_empty" to "या सत्रात अद्याप कोणतीही टीप किंवा प्रश्न पोस्ट केलेला नाही.",
        "live.leave_room" to "व्याख्यान कक्ष सोडा",
        "lesson.finish_session" to "धडा पूर्ण करा आणि सारांश जतन करा",
        "activity.title" to "अभ्यास उपक्रम",
        "activity.notice" to "या SkillFlex सत्रादरम्यान, आम्ही दर चार मिनिटांनी अभ्यास उपक्रमाची तपासणी करतो. तुमचे मार्गदर्शक सत्र सारांश तपासू शकतात. तुमचे इंटरनेट बंद पडल्यास किंवा तुम्ही स्क्रीन सोडल्यास, काही तपासण्या अपुष्ट राहू शकतात.",
        "activity.status_ready" to "तयार",
        "activity.status_recording" to "निरीक्षणे नोंदवली जात आहेत",
        "activity.status_retrying" to "कनेक्शनमध्ये व्यत्यय — पुन्हा प्रयत्न सुरू",
        "activity.status_finalizing" to "सारांश अंतिम होत आहे",
        "activity.status_completed" to "सत्र पूर्ण झाले",
        "activity.status_insufficient" to "अपुरे निरीक्षण",
        "activity.observed" to "निरीक्षित: {count}",
        "activity.delivered" to "पाठवलेले: {count}",
        "activity.expected" to "अपेक्षित: {count}",
        "activity.unconfirmed" to "अपुष्ट: {count}",
        "launch.subtitle" to "तुमच्या गतीने, तुमच्या मार्गदर्शकांसोबत शिका.",
        "launch.get_started" to "सुरू करा",
        "launch.opening_workspace" to "तुमचे कार्यक्षेत्र उघडत आहे…",
        "exit_dialog.title" to "SkillFlex बंद करायचे?",
        "exit_dialog.body" to "तुम्हाला नक्की अॅप बंद करायचे आहे का?",
        "exit_dialog.confirm" to "होय, बंद करा",
        "exit_dialog.stay" to "येथेच रहा",
    )
}
