package com.academy.manager.data.seed

/** Pools of invented Indian given/family names, mixed across regions, used only to generate
 *  fictional demo students. None of these refer to any real person. */
internal object NameData {

    val firstNames = listOf(
        "Aarav", "Vivaan", "Aditya", "Vihaan", "Arjun", "Sai", "Reyansh", "Krishna", "Ishaan", "Shaurya",
        "Atharv", "Advait", "Kabir", "Rudra", "Ayaan", "Yash", "Dhruv", "Karthik", "Rohan", "Nikhil",
        "Siddharth", "Varun", "Abhinav", "Harsh", "Manish", "Rajat", "Devendra", "Gurpreet", "Harpreet", "Jaspreet",
        "Ananya", "Diya", "Isha", "Kiara", "Myra", "Saanvi", "Aadhya", "Anika", "Navya", "Riya",
        "Siya", "Trisha", "Vanya", "Zoya", "Priya", "Pooja", "Neha", "Kavya", "Sneha", "Shreya",
        "Meera", "Lakshmi", "Divya", "Swati", "Aishwarya", "Deepika", "Anjali", "Pallavi", "Ritika", "Simran",
        "Arnav", "Dev", "Farhan", "Imran", "Zoraver", "Baldev", "Gaurav", "Tarun", "Sameer", "Naveen",
        "Vikram", "Raghav", "Aryan", "Lakshya", "Parth", "Om", "Shivansh", "Tanvi", "Nitya", "Ira"
    )

    val lastNames = listOf(
        "Sharma", "Verma", "Gupta", "Mehta", "Nair", "Menon", "Pillai", "Iyer", "Iyengar", "Reddy",
        "Rao", "Naidu", "Chauhan", "Rathore", "Rajput", "Singh", "Kaur", "Bedi", "Chopra", "Kapoor",
        "Malhotra", "Bhatia", "Khanna", "Sinha", "Mishra", "Tiwari", "Dubey", "Pandey", "Joshi", "Desai",
        "Patel", "Shah", "Trivedi", "Bose", "Banerjee", "Chatterjee", "Mukherjee", "Das", "Ghosh", "Sengupta",
        "Dutta", "Saxena", "Agarwal", "Goyal", "Jain", "Bansal", "Arora", "Dhillon", "Sandhu", "Gill"
    )

    val courses = listOf(
        "NDA Foundation", "CDS Intensive", "AFCAT Batch", "SSB Interview Prep"
    )

    val batchSuffixes = listOf("Morning", "Evening", "Weekend")

    fun batchFor(course: String, letter: Char, suffix: String): String =
        "$course $letter ($suffix)"
}
