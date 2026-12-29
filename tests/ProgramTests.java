import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ProgramTests {
    private static final int TIME_LIMIT_SECONDS = 30;
    private static final String JAVA = Path.of(System.getProperty("java.home"), "bin", "java").toString();
    private static final Path OUTPUT_FILE = Path.of("build", "program-output.txt");

    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String PLAIN = "\u001B[0m";
    private static final String MENU = """
        ------------------GWA CALCULATOR------------------
        What do you want to do?
         1. Calculate GWA for a semester.
         2. Calculate GWA for entire academic year.
         3. Calculate GWA for entire college life.
         0. Exit.

        Enter your choice:\s""";
    private static final String GOODBYE = "Thank you for using the GWA Calculator!\n";
    private static final String MENU_THEN_EXIT = MENU + "\nExiting...\n\n" + GOODBYE;
    private static final String ACADEMIC_YEAR_QUESTIONS = "Enter Academic Year (e.g. 2021-2022): "
        + "How many semesters did you take for the academic year 2021-2022? ";
    private static final String SEMESTERS_REFUSED = RED
        + "You must have taken at least two semesters to calculate your GWA for the entire academic year.\n"
        + PLAIN + "\n";
    private static final String COLLEGE_QUESTIONS = "What is/was your degree program (e.g. BSIT, BSCS, BSCPE)? "
        + "How many years did you spend in college? ";
    private static final String COLLEGE_YEARS_REFUSED = COLLEGE_QUESTIONS + RED
        + "You must have spent at least a year or more in college to calculate your GWA for your entire college life.\n"
        + PLAIN + "\n";
    private static final String CHOICE_REFUSED = RED + "\nPlease choose between 0 to 3 only." + PLAIN + "\n\n";

    private record Case(String name, String input, String expected) {}

    private static final List<Case> CASES = List.of(
        new Case("the grades of a semester are weighted by their units", "1\n1\n3\n3\n1.25\n5\n1.5\n2\n2\n0\n",
            MENU + "What semester is this (1 or 2)? \nCalculate GWA for First Semester \uD83D\uDC47\n\n"
                + "Enter total number of subjects for this semester: "
                + RED + "Note: Please enter the unit and grade for each subject alternatively." + PLAIN + "\n"
                + "Enter unit for subject 1: Enter grade for subject 1: "
                + "Enter unit for subject 2: Enter grade for subject 2: "
                + "Enter unit for subject 3: Enter grade for subject 3: "
                + "\nTotal number of units for this semester: 10\n"
                + "Total Grade x Total Units formula for this semester: 15.250\n"
                + "\nYour GWA for this semester is " + GREEN + "1.525" + PLAIN + ".\n\n"
                + MENU_THEN_EXIT),
        new Case("the second semester is named", "1\n2\n1\n3\n1.5\n0\n",
            MENU + "What semester is this (1 or 2)? \nCalculate GWA for Second Semester \uD83D\uDC47\n\n"
                + "Enter total number of subjects for this semester: "
                + RED + "Note: Please enter the unit and grade for each subject alternatively." + PLAIN + "\n"
                + "Enter unit for subject 1: Enter grade for subject 1: "
                + "\nTotal number of units for this semester: 3\n"
                + "Total Grade x Total Units formula for this semester: 4.500\n"
                + "\nYour GWA for this semester is " + GREEN + "1.500" + PLAIN + ".\n\n"
                + MENU_THEN_EXIT),
        new Case("a year is the average of its two semesters", "2\n2021-2022\n2\n1.500\n1.750\n0\n",
            MENU + ACADEMIC_YEAR_QUESTIONS + semesterQuestions(2) + academicYearResult("1.625") + MENU_THEN_EXIT),
        new Case("a year is the average of its three semesters", "2\n2021-2022\n3\n1.500\n1.750\n2.500\n0\n",
            MENU + ACADEMIC_YEAR_QUESTIONS + semesterQuestions(3) + academicYearResult("1.917") + MENU_THEN_EXIT),
        new Case("a year is the average of its four semesters", "2\n2021-2022\n4\n1.250\n1.500\n2.000\n2.750\n0\n",
            MENU + ACADEMIC_YEAR_QUESTIONS + semesterQuestions(4) + academicYearResult("1.875") + MENU_THEN_EXIT),
        new Case("a year with one semester is refused", "2\n2021-2022\n1\n0\n",
            MENU + ACADEMIC_YEAR_QUESTIONS + SEMESTERS_REFUSED + MENU_THEN_EXIT),
        new Case("a year with 0 semesters is refused", "2\n2021-2022\n0\n0\n",
            MENU + ACADEMIC_YEAR_QUESTIONS + SEMESTERS_REFUSED + MENU_THEN_EXIT),
        new Case("a degree of one year", "3\nBSIT\n1\n1.750\n0\n",
            MENU + COLLEGE_QUESTIONS + yearQuestions("First") + collegeResult("1.750") + MENU_THEN_EXIT),
        new Case("a degree of two years", "3\nBSIT\n2\n1.250\n1.500\n0\n",
            MENU + COLLEGE_QUESTIONS + yearQuestions("First", "Second") + collegeResult("1.375") + MENU_THEN_EXIT),
        new Case("a degree of three years", "3\nBSIT\n3\n1.250\n1.500\n2.500\n0\n",
            MENU + COLLEGE_QUESTIONS + yearQuestions("First", "Second", "Third") + collegeResult("1.750") + MENU_THEN_EXIT),
        new Case("a degree of four years", "3\nBSIT\n4\n1.250\n1.500\n2.000\n2.250\n0\n",
            MENU + COLLEGE_QUESTIONS + yearQuestions("First", "Second", "Third", "Fourth") + collegeResult("1.750")
                + MENU_THEN_EXIT),
        new Case("a degree of 0 years is refused", "3\nBSIT\n0\n0\n", MENU + COLLEGE_YEARS_REFUSED + MENU_THEN_EXIT),
        new Case("a degree of 5 years is refused", "3\nBSIT\n5\n0\n", MENU + COLLEGE_YEARS_REFUSED + MENU_THEN_EXIT),
        new Case("a choice above 3 is refused", "4\n0\n", MENU + CHOICE_REFUSED + MENU_THEN_EXIT),
        new Case("a choice below 0 is refused", "-1\n0\n", MENU + CHOICE_REFUSED + MENU_THEN_EXIT),
        new Case("text instead of a number is refused", "one\n",
            MENU + "\nYou are only allowed to enter the number of your preferred choice.\n" + GOODBYE),
        new Case("0 ends the program", "0\n", MENU_THEN_EXIT));

    public static void main(String[] args) throws InterruptedException {
        int failures = 0;
        for (Case testCase : CASES) {
            String problem;
            try {
                problem = problemWith(testCase);
            } catch (IOException e) {
                problem = "It could not be run to its end: " + e;
            }
            System.out.println((problem == null ? "PASS  " : "FAIL  ") + testCase.name());
            if (problem != null) {
                System.out.println(problem);
                failures++;
            }
        }
        System.exit(failures == 0 ? 0 : 1);
    }

    private static String semesterQuestions(int semesters) {
        StringBuilder questions = new StringBuilder();
        for (int semester = 1; semester <= semesters; semester++) {
            questions.append("Enter GWA for semester ").append(semester).append(" (3 decimal places only): ");
        }
        return questions.toString();
    }

    private static String academicYearResult(String gwa) {
        return "\nYour GWA for the Academic Year 2021-2022 is " + GREEN + gwa + PLAIN + ".\n\n";
    }

    private static String yearQuestions(String... years) {
        StringBuilder questions = new StringBuilder();
        for (String year : years) {
            questions.append("Enter GWA for ").append(year).append(" Year (3 decimal places only): ");
        }
        return questions.toString();
    }

    private static String collegeResult(String gwa) {
        return "\nAs a BSIT student, your GWA for your entire college life is " + GREEN + gwa + PLAIN + "!\n\n";
    }

    private static String problemWith(Case testCase) throws IOException, InterruptedException {
        // The program reads and prints numbers and symbols the way the machine is set up: 1.625 or 1,625.
        Process process = new ProcessBuilder(JAVA, "-Duser.language=en", "-Duser.country=US", "-Dstdout.encoding=UTF-8",
            "-cp", System.getProperty("java.class.path"), "Main")
            .redirectError(ProcessBuilder.Redirect.INHERIT)
            .redirectOutput(OUTPUT_FILE.toFile())
            .start();
        try (var input = process.outputWriter(StandardCharsets.UTF_8)) {
            input.write(testCase.input());
        }
        boolean ended = process.waitFor(TIME_LIMIT_SECONDS, TimeUnit.SECONDS);
        int exitCode = process.destroyForcibly().waitFor();
        String output = Files.readString(OUTPUT_FILE);

        if (!ended) {
            return "It did not end within " + TIME_LIMIT_SECONDS + " seconds. Its output:\n" + output;
        }
        if (exitCode != 0) {
            return "It ended with exit code " + exitCode + ". Its output:\n" + output;
        }
        if (!output.equals(testCase.expected())) {
            return "Expected this output:\n" + testCase.expected() + "\nbut it was:\n" + output;
        }
        return null;
    }
}
