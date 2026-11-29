package com.example.data.model

enum class Subject(val title: String, val iconBadge: String) {
    MATH("Mathematics", "📐"),
    // Updated PHYSICS title from "Class 12 Physics" to "Physics" per user request ("For Physics no need to show class 12")
    PHYSICS("Physics", "⚡"),
    CHEMISTRY("Chemistry", "🧪")
}

enum class TopicTag(val title: String) {
    ALL("All"),
    // Mathematics
    ROOTS_POWERS("Roots & Powers"),
    ALGEBRA("Algebra"),
    TRIGONOMETRY("Trigonometry"),
    CALCULUS("Calculus"),
    GEOMETRY("Geometry"),
    STATISTICS("Probability & Stats"),
    LINEAR_ALGEBRA("Linear Algebra"),
    COMPLEX_NUMBERS("Complex Numbers"),

    // Class 12 Physics
    ELECTROSTATICS("Electrostatics & Capacitance"),
    CURRENT_ELECTRICITY("Current Electricity"),
    MAGNETISM_EMI("Magnetism & EMI"),
    OPTICS("Optics (Ray & Wave)"),
    MODERN_PHYSICS("Modern Physics & Devices"),

    // Chemistry
    PHYSICAL_CHEMISTRY("Physical Chemistry"),
    INORGANIC_CHEMISTRY("Inorganic Chemistry"),
    ORGANIC_CHEMISTRY("Organic Chemistry")
}

enum class EducationLevel(val label: String, val shortBadge: String) {
    ALL("All Grades", "ALL"),
    CLASS_10("Class 10th", "STD 10"),
    CLASS_12("Class 12th", "STD 12"),
    ADVANCED("College / Advanced", "ADV")
}

data class Formula(
    val id: String,
    val title: String,
    val formulaDisplay: String,
    val description: String,
    val category: TopicTag,
    val subcategory: String,
    val variables: List<String> = emptyList(),
    val example: String? = null,
    val memoryTip: String? = null,
    val isHighYield: Boolean = true,
    val searchTags: List<String> = emptyList(),
    val educationLevel: EducationLevel = EducationLevel.CLASS_12,
    val subject: Subject = Subject.MATH,
    val chapterNumber: Int = 0,
    val chapterName: String = "",
    val boardTag: String = "NCERT / State Board"
)
