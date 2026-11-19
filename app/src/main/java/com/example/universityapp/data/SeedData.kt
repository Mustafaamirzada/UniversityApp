package com.example.universityapp.data

object SeedData {

    const val UNIVERSITY_NAME = "Horizon International University"
    const val CAMPUS = "North Campus, Building C"

    const val AVATAR_URL =
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=400&q=80&auto=format&fit=crop"

    val sliderImages = listOf(
        "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=1200&q=80&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1562774053-701939374585?w=1200&q=80&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?w=1200&q=80&auto=format&fit=crop"
    )

    val student = Student(
        name = "Mustafa Karim",
        studentId = "HU-2023-04817",
        email = "mustafa.karim@horizon.edu",
        phone = "+1 (555) 014-2338",
        program = "B.Sc. Computer Science",
        faculty = "Faculty of Engineering & Computing",
        university = UNIVERSITY_NAME,
        year = 3,
        semester = 5,
        gpa = 3.68,
        avatarUrl = AVATAR_URL,
        bio = "Passionate about building things that live on the internet. " +
            "Currently exploring machine learning and distributed systems."
    )

    val courses = listOf(
        Course(
            id = 1, code = "CS-201", title = "Data Structures & Algorithms",
            description = "Core data structures (lists, trees, heaps, graphs) and algorithm " +
                "design techniques including divide and conquer, greedy methods and dynamic " +
                "programming. Weekly labs focus on real implementations and complexity analysis.",
            instructor = "Dr. Alan Reyes", instructorTitle = "Professor, Computer Science",
            credits = 4, daysCsv = "MON,WED", time = "09:00 - 10:30", room = "C-204",
            seatsTotal = 40, seatsTaken = 33,
            imageUrl = "https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#4F46E5", registered = true
        ),
        Course(
            id = 2, code = "CS-210", title = "Database Systems",
            description = "Relational algebra, SQL, normalization, indexing and transaction " +
                "management. The project track builds a complete database application from " +
                "ER modeling to query optimization.",
            instructor = "Prof. Linda Okafor", instructorTitle = "Associate Professor, CS",
            credits = 3, daysCsv = "TUE,THU", time = "11:00 - 12:30", room = "C-112",
            seatsTotal = 35, seatsTaken = 21,
            imageUrl = "https://images.unsplash.com/photo-1522202176988-66273c2fd55f?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#0EA5E9", registered = true
        ),
        Course(
            id = 3, code = "MA-150", title = "Linear Algebra",
            description = "Vector spaces, linear transformations, eigenvalues and " +
                "diagonalization with applications to graphics, data science and engineering " +
                "systems. Includes MATLAB-based problem sessions.",
            instructor = "Dr. Sofia Marchetti", instructorTitle = "Senior Lecturer, Mathematics",
            credits = 4, daysCsv = "MON,FRI", time = "08:00 - 09:30", room = "B-301",
            seatsTotal = 45, seatsTaken = 39,
            imageUrl = "https://images.unsplash.com/photo-1635070041078-e363dbe005cb?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#8B5CF6", registered = true
        ),
        Course(
            id = 4, code = "PH-101", title = "Physics for Engineers",
            description = "Classical mechanics, waves, thermodynamics and electromagnetism " +
                "with an emphasis on engineering applications. Laboratory component includes " +
                "measurement error analysis and report writing.",
            instructor = "Prof. David Kim", instructorTitle = "Professor, Applied Physics",
            credits = 4, daysCsv = "TUE,THU", time = "14:00 - 15:30", room = "Lab-2",
            seatsTotal = 50, seatsTaken = 47,
            imageUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#06B6D4", registered = true
        ),
        Course(
            id = 5, code = "SE-260", title = "Software Engineering",
            description = "Modern software development lifecycle: agile methods, version " +
                "control, testing strategy, CI/CD and design patterns. Semester-long group " +
                "project delivers a production-quality application.",
            instructor = "Dr. Amara Nwosu", instructorTitle = "Associate Professor, SE",
            credits = 3, daysCsv = "WED", time = "10:00 - 13:00", room = "C-008",
            seatsTotal = 30, seatsTaken = 28,
            imageUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#10B981", registered = false
        ),
        Course(
            id = 6, code = "AI-330", title = "Machine Learning",
            description = "Supervised and unsupervised learning, neural network fundamentals " +
                "and model evaluation. Students train, tune and deploy models on real datasets " +
                "using Python and PyTorch.",
            instructor = "Prof. Elena Petrova", instructorTitle = "Professor, AI Lab Director",
            credits = 3, daysCsv = "MON,THU", time = "13:00 - 14:30", room = "C-401",
            seatsTotal = 25, seatsTaken = 19,
            imageUrl = "https://images.unsplash.com/photo-1620712943543-bcc4688e7485?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#F59E0B", registered = false
        ),
        Course(
            id = 7, code = "HS-110", title = "Academic Writing & Communication",
            description = "Argumentation, research writing and presentation skills for " +
                "STEM students. Focus on structuring technical reports, citing sources and " +
                "communicating complex ideas clearly.",
            instructor = "Dr. James Whitfield", instructorTitle = "Lecturer, Humanities",
            credits = 2, daysCsv = "FRI", time = "10:00 - 11:30", room = "D-220",
            seatsTotal = 40, seatsTaken = 26,
            imageUrl = "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#EC4899", registered = true
        ),
        Course(
            id = 8, code = "EE-140", title = "Digital Logic & Circuits",
            description = "Boolean algebra, combinational and sequential logic, FPGA labs " +
                "and an introduction to microprocessor architecture. Strongly recommended " +
                "before embedded systems electives.",
            instructor = "Prof. Omar Haddad", instructorTitle = "Professor, Electrical Eng.",
            credits = 4, daysCsv = "TUE", time = "09:00 - 12:00", room = "Lab-5",
            seatsTotal = 36, seatsTaken = 31,
            imageUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?w=1200&q=80&auto=format&fit=crop",
            accentHex = "#EF4444", registered = false
        )
    )

    fun scoresFor(courseId: Long): List<ScoreItem> {
        val seed = courseId * 31L
        return when (courseId) {
            1L -> listOf(
                ScoreItem(seed + 1, courseId, "Quiz 1", 18, 20, 10),
                ScoreItem(seed + 2, courseId, "Assignment 1", 47, 50, 15),
                ScoreItem(seed + 3, courseId, "Midterm Exam", 41, 50, 25),
                ScoreItem(seed + 4, courseId, "Quiz 2", 17, 20, 10),
                ScoreItem(seed + 5, courseId, "Lab Project", 26, 30, 10),
                ScoreItem(seed + 6, courseId, "Final Exam", 45, 50, 30)
            )
            2L -> listOf(
                ScoreItem(seed + 1, courseId, "Quiz 1", 19, 20, 10),
                ScoreItem(seed + 2, courseId, "SQL Assignment", 45, 50, 15),
                ScoreItem(seed + 3, courseId, "Midterm Exam", 38, 50, 25),
                ScoreItem(seed + 4, courseId, "ER Model Project", 27, 30, 10),
                ScoreItem(seed + 5, courseId, "Final Exam", 47, 50, 40)
            )
            3L -> listOf(
                ScoreItem(seed + 1, courseId, "Problem Set 1", 24, 25, 10),
                ScoreItem(seed + 2, courseId, "Problem Set 2", 22, 25, 10),
                ScoreItem(seed + 3, courseId, "Midterm Exam", 43, 50, 30),
                ScoreItem(seed + 4, courseId, "MATLAB Lab", 18, 25, 10),
                ScoreItem(seed + 5, courseId, "Final Exam", 44, 50, 40)
            )
            4L -> listOf(
                ScoreItem(seed + 1, courseId, "Lab Reports", 28, 30, 15),
                ScoreItem(seed + 2, courseId, "Quiz 1", 16, 20, 10),
                ScoreItem(seed + 3, courseId, "Midterm Exam", 40, 50, 25),
                ScoreItem(seed + 4, courseId, "Quiz 2", 18, 20, 10),
                ScoreItem(seed + 5, courseId, "Final Exam", 42, 50, 40)
            )
            5L -> listOf(
                ScoreItem(seed + 1, courseId, "Sprint Reviews", 26, 30, 20),
                ScoreItem(seed + 2, courseId, "Design Doc", 22, 25, 15),
                ScoreItem(seed + 3, courseId, "Quiz", 15, 20, 10),
                ScoreItem(seed + 4, courseId, "Final Project", 44, 50, 55)
            )
            6L -> listOf(
                ScoreItem(seed + 1, courseId, "Notebook 1", 23, 25, 15),
                ScoreItem(seed + 2, courseId, "Kaggle Challenge", 44, 50, 25),
                ScoreItem(seed + 3, courseId, "Midterm", 39, 50, 20),
                ScoreItem(seed + 4, courseId, "Final Project", 42, 50, 40)
            )
            7L -> listOf(
                ScoreItem(seed + 1, courseId, "Essay 1", 46, 50, 30),
                ScoreItem(seed + 2, courseId, "Presentation", 27, 30, 20),
                ScoreItem(seed + 3, courseId, "Essay 2", 48, 50, 30),
                ScoreItem(seed + 4, courseId, "Participation", 17, 20, 20)
            )
            else -> listOf(
                ScoreItem(seed + 1, courseId, "Lab 1", 24, 25, 10),
                ScoreItem(seed + 2, courseId, "Lab 2", 23, 25, 10),
                ScoreItem(seed + 3, courseId, "Midterm", 41, 50, 30),
                ScoreItem(seed + 4, courseId, "FPGA Project", 27, 30, 15),
                ScoreItem(seed + 5, courseId, "Final Exam", 43, 50, 35)
            )
        }
    }

    val quotes = listOf(
        Quote("The beautiful thing about learning is that no one can take it away from you.", "B.B. King"),
        Quote("Education is the most powerful weapon which you can use to change the world.", "Nelson Mandela"),
        Quote("The expert in anything was once a beginner.", "Helen Hayes"),
        Quote("Learning never exhausts the mind.", "Leonardo da Vinci"),
        Quote("Success is the sum of small efforts, repeated day in and day out.", "Robert Collier"),
        Quote("An investment in knowledge pays the best interest.", "Benjamin Franklin")
    )
}
