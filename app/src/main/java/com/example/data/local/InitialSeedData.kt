package com.example.data.local

import com.example.data.local.entities.DailyResultEntity
import com.example.data.local.entities.QuestionEntity
import com.example.data.local.entities.UserEntity
import com.example.data.model.Difficulty
import com.example.data.model.Sector
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InitialSeedData {

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    val initialUsers = listOf(
        UserEntity(
            id = "user_demo_1",
            name = "Narendran S",
            studentId = "710021104042",
            college = "PSG College of Technology",
            department = "Computer Science & Engineering",
            year = "3rd Year",
            email = "narendran@student.edu",
            passwordHash = "password123",
            reminderTime = "07:00 PM",
            notificationsEnabled = true,
            streak = 5,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (15 * 86400000L)
        ),
        UserEntity(
            id = "user_admin",
            name = "Dr. Vignesh Raja (Admin)",
            studentId = "FACULTY-001",
            college = "SKILL NOVA Academic Council",
            department = "Academic Development Cell",
            year = "Faculty",
            email = "admin@skillnova.edu",
            passwordHash = "admin123",
            reminderTime = "08:00 AM",
            notificationsEnabled = true,
            streak = 12,
            isAdmin = true,
            createdAt = System.currentTimeMillis() - (60 * 86400000L)
        ),
        UserEntity(
            id = "user_peer_1",
            name = "Ananya Sharma",
            studentId = "710021104008",
            college = "Coimbatore Institute of Technology",
            department = "Computer Science & Engineering",
            year = "3rd Year",
            email = "ananya@student.edu",
            passwordHash = "peer123",
            reminderTime = "06:30 PM",
            notificationsEnabled = true,
            streak = 7,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (20 * 86400000L)
        ),
        UserEntity(
            id = "user_peer_2",
            name = "Karthik Raja",
            studentId = "710021106024",
            college = "PSG College of Technology",
            department = "Electronics & Communication",
            year = "4th Year",
            email = "karthik@student.edu",
            passwordHash = "peer123",
            reminderTime = "08:00 PM",
            notificationsEnabled = true,
            streak = 6,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (18 * 86400000L)
        ),
        UserEntity(
            id = "user_peer_3",
            name = "Pooja Krishnan",
            studentId = "710021205019",
            college = "Anna University CEG",
            department = "Information Technology",
            year = "3rd Year",
            email = "pooja@student.edu",
            passwordHash = "peer123",
            reminderTime = "07:30 PM",
            notificationsEnabled = true,
            streak = 4,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (12 * 86400000L)
        ),
        UserEntity(
            id = "user_peer_4",
            name = "Rahul Varma",
            studentId = "710021114035",
            college = "Government College of Technology",
            department = "Mechanical Engineering",
            year = "4th Year",
            email = "rahul@student.edu",
            passwordHash = "peer123",
            reminderTime = "09:00 PM",
            notificationsEnabled = true,
            streak = 3,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (8 * 86400000L)
        ),
        UserEntity(
            id = "user_peer_5",
            name = "Deepika Sundar",
            studentId = "710021104015",
            college = "PSG College of Technology",
            department = "Computer Science & Engineering",
            year = "2nd Year",
            email = "deepika@student.edu",
            passwordHash = "peer123",
            reminderTime = "07:00 AM",
            notificationsEnabled = true,
            streak = 8,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (25 * 86400000L)
        ),
        UserEntity(
            id = "user_peer_6",
            name = "Siddharth Menon",
            studentId = "710021105044",
            college = "SSN College of Engineering",
            department = "Electrical & Electronics",
            year = "3rd Year",
            email = "siddharth@student.edu",
            passwordHash = "peer123",
            reminderTime = "08:30 PM",
            notificationsEnabled = true,
            streak = 2,
            isAdmin = false,
            createdAt = System.currentTimeMillis() - (5 * 86400000L)
        )
    )

    fun getInitialDailyResults(todayDate: String): List<DailyResultEntity> = listOf(
        DailyResultEntity(
            id = "user_peer_1_$todayDate",
            userId = "user_peer_1",
            dateString = todayDate,
            aptitudeScore = 5,
            englishScore = 5,
            programmingScore = 5,
            totalScore = 15,
            percentage = 100.0f,
            timeTakenSeconds = 340,
            completedAt = System.currentTimeMillis() - 7200000L
        ),
        DailyResultEntity(
            id = "user_peer_5_$todayDate",
            userId = "user_peer_5",
            dateString = todayDate,
            aptitudeScore = 5,
            englishScore = 5,
            programmingScore = 4,
            totalScore = 14,
            percentage = 93.3f,
            timeTakenSeconds = 410,
            completedAt = System.currentTimeMillis() - 10800000L
        ),
        DailyResultEntity(
            id = "user_peer_2_$todayDate",
            userId = "user_peer_2",
            dateString = todayDate,
            aptitudeScore = 4,
            englishScore = 5,
            programmingScore = 4,
            totalScore = 13,
            percentage = 86.7f,
            timeTakenSeconds = 380,
            completedAt = System.currentTimeMillis() - 5400000L
        ),
        DailyResultEntity(
            id = "user_peer_3_$todayDate",
            userId = "user_peer_3",
            dateString = todayDate,
            aptitudeScore = 4,
            englishScore = 4,
            programmingScore = 4,
            totalScore = 12,
            percentage = 80.0f,
            timeTakenSeconds = 460,
            completedAt = System.currentTimeMillis() - 3600000L
        ),
        DailyResultEntity(
            id = "user_peer_4_$todayDate",
            userId = "user_peer_4",
            dateString = todayDate,
            aptitudeScore = 3,
            englishScore = 4,
            programmingScore = 4,
            totalScore = 11,
            percentage = 73.3f,
            timeTakenSeconds = 520,
            completedAt = System.currentTimeMillis() - 1800000L
        )
    )

    val initialQuestions = listOf(
        // ==================== 1. APTITUDE QUESTIONS ====================
        QuestionEntity(
            id = "apt_01",
            category = Sector.APTITUDE,
            difficulty = Difficulty.EASY,
            question = "A train running at the speed of 60 km/hr crosses a pole in 9 seconds. What is the length of the train?",
            codeSnippet = null,
            optionA = "120 meters",
            optionB = "150 meters",
            optionC = "180 meters",
            optionD = "324 meters",
            correctAnswer = "B",
            explanation = "Speed in m/s = 60 × (5/18) = 50/3 m/s. Length of train = Speed × Time = (50/3) × 9 = 150 meters.",
            isCustom = false
        ),
        QuestionEntity(
            id = "apt_02",
            category = Sector.APTITUDE,
            difficulty = Difficulty.EASY,
            question = "If 20% of a number is 50, what is 60% of that same number?",
            codeSnippet = null,
            optionA = "120",
            optionB = "150",
            optionC = "180",
            optionD = "250",
            correctAnswer = "B",
            explanation = "Let the number be x. 0.20x = 50 => x = 250. Therefore, 60% of 250 = 0.60 × 250 = 150 (or directly 50 × 3 = 150).",
            isCustom = false
        ),
        QuestionEntity(
            id = "apt_03",
            category = Sector.APTITUDE,
            difficulty = Difficulty.MEDIUM,
            question = "A can do a piece of work in 10 days, and B can do the same work in 15 days. If they work together, in how many days will the work be completed?",
            codeSnippet = null,
            optionA = "5 days",
            optionB = "6 days",
            optionC = "8 days",
            optionD = "12 days",
            correctAnswer = "B",
            explanation = "A's 1-day work = 1/10. B's 1-day work = 1/15. Together 1-day work = 1/10 + 1/15 = 5/30 = 1/6. Total days = 6 days.",
            isCustom = false
        ),
        QuestionEntity(
            id = "apt_04",
            category = Sector.APTITUDE,
            difficulty = Difficulty.MEDIUM,
            question = "A merchant sells an article for ₹840 and makes a profit of 20%. What was the cost price of the article?",
            codeSnippet = null,
            optionA = "₹700",
            optionB = "₹720",
            optionC = "₹680",
            optionD = "₹750",
            correctAnswer = "A",
            explanation = "Selling Price = CP × (1 + Profit%). 840 = CP × 1.20 => CP = 840 / 1.20 = ₹700.",
            isCustom = false
        ),
        QuestionEntity(
            id = "apt_05",
            category = Sector.APTITUDE,
            difficulty = Difficulty.HARD,
            question = "Two pipes A and B can fill a tank in 20 minutes and 30 minutes respectively. If both pipes are opened together, but pipe A is closed after 8 minutes, how long will pipe B take to fill the remaining part of the tank?",
            codeSnippet = null,
            optionA = "10 minutes",
            optionB = "12 minutes",
            optionC = "14 minutes",
            optionD = "18 minutes",
            correctAnswer = "A",
            explanation = "Combined 1-min rate = 1/20 + 1/30 = 5/60 = 1/12. In 8 mins, filled = 8/12 = 2/3. Remaining = 1 - 2/3 = 1/3. Time for B alone = (1/3) / (1/30) = 10 minutes.",
            isCustom = false
        ),
        QuestionEntity(
            id = "apt_06",
            category = Sector.APTITUDE,
            difficulty = Difficulty.EASY,
            question = "What is the average of first 5 multiples of 3?",
            codeSnippet = null,
            optionA = "7",
            optionB = "9",
            optionC = "12",
            optionD = "15",
            correctAnswer = "B",
            explanation = "The first 5 multiples of 3 are 3, 6, 9, 12, 15. Sum = 45. Average = 45 / 5 = 9.",
            isCustom = false
        ),
        QuestionEntity(
            id = "apt_07",
            category = Sector.APTITUDE,
            difficulty = Difficulty.MEDIUM,
            question = "In a simultaneous throw of two dice, what is the probability of getting a total score of 7?",
            codeSnippet = null,
            optionA = "1/6",
            optionB = "1/12",
            optionC = "5/36",
            optionD = "7/36",
            correctAnswer = "A",
            explanation = "Total outcomes = 36. Favorable outcomes for sum 7: (1,6),(2,5),(3,4),(4,3),(5,2),(6,1) = 6 pairs. Probability = 6/36 = 1/6.",
            isCustom = false
        ),

        // ==================== 2. ENGLISH COMMUNICATION QUESTIONS ====================
        QuestionEntity(
            id = "eng_01",
            category = Sector.ENGLISH,
            difficulty = Difficulty.EASY,
            question = "Choose the correct synonym for the word: 'PRAGMATIC'",
            codeSnippet = null,
            optionA = "Idealistic",
            optionB = "Practical",
            optionC = "Theoretical",
            optionD = "Hesitant",
            correctAnswer = "B",
            explanation = "'Pragmatic' refers to dealing with things sensibly and realistically based on practical rather than theoretical considerations.",
            isCustom = false
        ),
        QuestionEntity(
            id = "eng_02",
            category = Sector.ENGLISH,
            difficulty = Difficulty.EASY,
            question = "Fill in the blank with the appropriate preposition: 'She has been living in this city _____ 2018.'",
            codeSnippet = null,
            optionA = "for",
            optionB = "since",
            optionC = "from",
            optionD = "during",
            correctAnswer = "B",
            explanation = "'Since' is used with a specific point in time (2018) in the present perfect continuous tense, whereas 'for' is used for a duration.",
            isCustom = false
        ),
        QuestionEntity(
            id = "eng_03",
            category = Sector.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            question = "Identify the grammatically correct sentence:",
            codeSnippet = null,
            optionA = "Neither of the candidates have submitted their resume.",
            optionB = "Neither of the candidates has submitted his or her resume.",
            optionC = "Neither of the candidates are submitting resumes.",
            optionD = "Neither candidates have submitted resume.",
            correctAnswer = "B",
            explanation = "'Neither of' takes a singular subject and verb ('has submitted'). Therefore 'has submitted his or her resume' is grammatically correct.",
            isCustom = false
        ),
        QuestionEntity(
            id = "eng_04",
            category = Sector.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            question = "Choose the word which is opposite in meaning (Antonym) to: 'CANDID'",
            codeSnippet = null,
            optionA = "Frank",
            optionB = "Deceitful",
            optionC = "Blunt",
            optionD = "Transparent",
            correctAnswer = "B",
            explanation = "'Candid' means truthful and straightforward. Its direct antonym is 'Deceitful' (or disingenuous/guarded).",
            isCustom = false
        ),
        QuestionEntity(
            id = "eng_05",
            category = Sector.ENGLISH,
            difficulty = Difficulty.HARD,
            question = "Choose the correct idiom meaning for: 'To burn the candle at both ends'",
            codeSnippet = null,
            optionA = "To waste money foolishly",
            optionB = "To exhaust oneself by working early and late",
            optionC = "To create friction between two groups",
            optionD = "To solve two problems at the same time",
            correctAnswer = "B",
            explanation = "'To burn the candle at both ends' means to overwork oneself by going to bed late and waking up early without adequate rest.",
            isCustom = false
        ),
        QuestionEntity(
            id = "eng_06",
            category = Sector.ENGLISH,
            difficulty = Difficulty.EASY,
            question = "Identify the correctly spelled word:",
            codeSnippet = null,
            optionA = "Accomodation",
            optionB = "Acommodation",
            optionC = "Accommodation",
            optionD = "Accomadation",
            correctAnswer = "C",
            explanation = "The correct spelling is 'Accommodation' with double 'c' and double 'm'.",
            isCustom = false
        ),
        QuestionEntity(
            id = "eng_07",
            category = Sector.ENGLISH,
            difficulty = Difficulty.MEDIUM,
            question = "Complete the sentence with the correct conditional form: 'If he had prepared thoroughly, he ________ the technical round.'",
            codeSnippet = null,
            optionA = "would clear",
            optionB = "will have cleared",
            optionC = "would have cleared",
            optionD = "had cleared",
            correctAnswer = "C",
            explanation = "Third conditional structure: 'If + past perfect (had prepared) ..., would have + past participle (cleared)'.",
            isCustom = false
        ),

        // ==================== 3. PROGRAMMING QUESTIONS ====================
        QuestionEntity(
            id = "prog_01",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.EASY,
            question = "What is the time complexity of searching an element in a balanced Binary Search Tree (BST) with N nodes?",
            codeSnippet = null,
            optionA = "O(1)",
            optionB = "O(log N)",
            optionC = "O(N)",
            optionD = "O(N log N)",
            correctAnswer = "B",
            explanation = "In a balanced BST (like AVL or Red-Black Tree), the height is log2(N), so search, insertion, and deletion take O(log N) time.",
            isCustom = false
        ),
        QuestionEntity(
            id = "prog_02",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.EASY,
            question = "What will be the output of the following Python code?",
            codeSnippet = "nums = [1, 2, 3, 4]\nprint(nums[::-1])",
            optionA = "[4, 3, 2, 1]",
            optionB = "[1, 2, 3, 4]",
            optionC = "[-1, -2, -3, -4]",
            optionD = "IndexError",
            correctAnswer = "A",
            explanation = "In Python, slice notation [::-1] steps backwards through the list from end to beginning, reversing the list to [4, 3, 2, 1].",
            isCustom = false
        ),
        QuestionEntity(
            id = "prog_03",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.MEDIUM,
            question = "Which Object-Oriented Programming (OOP) principle is demonstrated when a subclass provides a specific implementation of a method declared in its parent class?",
            codeSnippet = null,
            optionA = "Encapsulation",
            optionB = "Abstraction",
            optionC = "Method Overriding (Polymorphism)",
            optionD = "Inheritance coupling",
            correctAnswer = "C",
            explanation = "Method Overriding is runtime polymorphism where a subclass provides its own version of an inherited method.",
            isCustom = false
        ),
        QuestionEntity(
            id = "prog_04",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.MEDIUM,
            question = "What will be the output of the following Java snippet?",
            codeSnippet = "String s1 = new String(\"Nova\");\nString s2 = \"Nova\";\nSystem.out.println((s1 == s2) + \" \" + s1.equals(s2));",
            optionA = "true true",
            optionB = "false true",
            optionC = "true false",
            optionD = "false false",
            correctAnswer = "B",
            explanation = "'==' compares memory object references (heap vs string pool: false), while '.equals()' compares character contents (true).",
            isCustom = false
        ),
        QuestionEntity(
            id = "prog_05",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.HARD,
            question = "In SQL, what is the key difference between WHERE and HAVING clauses?",
            codeSnippet = null,
            optionA = "WHERE filters after aggregation, HAVING filters rows before aggregation.",
            optionB = "HAVING filters groups created by GROUP BY, while WHERE filters individual rows before aggregation.",
            optionC = "HAVING can only be used with SELECT * statements.",
            optionD = "There is no functional difference; they are interchangeable aliases.",
            correctAnswer = "B",
            explanation = "WHERE filters individual rows prior to grouping/aggregating. HAVING filters grouped rows after aggregate functions (COUNT, AVG, SUM) are applied.",
            isCustom = false
        ),
        QuestionEntity(
            id = "prog_06",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.EASY,
            question = "Which data structure follows the Last In, First Out (LIFO) order?",
            codeSnippet = null,
            optionA = "Queue",
            optionB = "Stack",
            optionC = "Array",
            optionD = "Linked List",
            correctAnswer = "B",
            explanation = "A Stack operates on LIFO (Last In First Out) principle, with push and pop occurring at the top of the stack.",
            isCustom = false
        ),
        QuestionEntity(
            id = "prog_07",
            category = Sector.PROGRAMMING,
            difficulty = Difficulty.MEDIUM,
            question = "In C++, what happens when a destructor in a base class is NOT marked as 'virtual' and an object is deleted via a base class pointer?",
            codeSnippet = null,
            optionA = "Compilation error occurs.",
            optionB = "Undefined behavior / Derived class destructor will not be invoked, risking resource leaks.",
            optionC = "Derived destructor is automatically called first.",
            optionD = "The program terminates with a Segmentation Fault immediately.",
            correctAnswer = "B",
            explanation = "Without a virtual base destructor, deleting a derived object through a base pointer invokes only the base destructor, leaking derived resources.",
            isCustom = false
        )
    )
}
