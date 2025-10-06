import java.util.Comparator;

import components.map.Map;
import components.map.Map.Pair;
import components.map.Map1L;
import components.set.Set;
import components.set.Set1L;
import components.simplereader.SimpleReader;
import components.simplereader.SimpleReader1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;
import components.sortingmachine.SortingMachine;
import components.sortingmachine.SortingMachine1L;

/**
 * Simple HelloWorld program (clear of Checkstyle and FindBugs warnings).
 *
 * @author Arnold Bangudi & Ibrahim Kassim
 */
public final class TagCloudGenerator {

    /**
     * Default constructor--private to prevent instantiation.
     */
    private TagCloudGenerator() {
        // no code needed here
    }

    /**
     * Compare {@code String}s in lexicographic order.
     */
    private static class StringLT
            implements Comparator<Map.Pair<String, Integer>> {
        @Override
        public int compare(Pair<String, Integer> o1, Pair<String, Integer> o2) {
            return o1.key().compareTo(o2.key());
        }
    }

    /*
     * Compare {@code Integer}s in decreasing order.
     */
    private static class IntegerLT
            implements Comparator<Map.Pair<String, Integer>> {

        @Override
        public int compare(Pair<String, Integer> o1, Pair<String, Integer> o2) {
            // TODO Auto-generated method stub
            return o2.value().compareTo(o1.value());
        }
    }

    /**
     * . .Outputs the following words and word counts in HTML
     *
     * @param out
     *
     * @param inputFile
     *
     * @param terms
     *
     * @param wordsAndCount
     *
     * @param numWords
     *
     * @updates out.content
     *
     * @requires out.is_open and the file or the words list is not empty
     *
     * @ensures out.content = #out.content * [HTML.WordsList]
     *
     */

    private static void outputHeader(SimpleWriter out, String inputFile,
            SortingMachine<Map.Pair<String, Integer>> terms,
            Map<String, Integer> wordsAndCount, int numWords) {

        //Title introduction
        String title = "The Tag Cloud Generator: Top " + numWords + " words in "
                + inputFile;

        //Outputs the header
        out.println("<html>");
        out.println("<head>");
        out.println("<title>" + title + "</title>");
        out.println("<link href="
                + "http://web.cse.ohio-state.edu/software/2231/web-sw2/assignments/projects/tag-cloud-generator/data/tagcloud.css"
                + " rel=\"stylesheet\" type=\"text/css\">");
        out.println(
                "<link href=\"tagcloud.css\" rel=\"stylesheet\" type=\"text/css\">");

        out.println("</head>");
        out.println("<body>");
        out.println("<h2>" + title + "</h2>");
        out.println("<hr/>");
        out.println("<div class =  \"cdiv\">");
        out.println("<p class = \"cbox\">");

    }

    /**
     * Generates a tag cloud for the top # of words based on the file.
     *
     * @param out
     *
     * @param inputFile
     *
     * @param terms
     *
     * @param numWords
     *
     * @param max
     *
     * @param min
     *
     * @requires numWords > 0 and input is open
     *
     * @ensures input.content = #output.content generated with top words
     *
     */
    private static void generateTagCloud(SimpleWriter out, String inputFile,
            SortingMachine<Map.Pair<String, Integer>> terms, int numWords,
            int max, int min) {

        //Generates the font size for the words
        final int maxFontSize = 48;
        final int minFontSize = 11;
        if (terms.size() != 1) {
            while (terms.size() > 0) {
                Pair<String, Integer> word = terms.removeFirst();

                String wordName = word.key();
                //word count
                int wordCount = word.value();

                //font size
                int fontSize = maxFontSize - minFontSize;
                fontSize = fontSize * (wordCount - min);
                fontSize = fontSize / (max - min);
                fontSize = fontSize + minFontSize;

                out.println("<span style=\"cursor:default\" class=\"" + "f"
                        + fontSize + "\" title=\"count: " + wordCount + "\">"
                        + wordName + "</span>");
            }
        } else {
            Pair<String, Integer> word = terms.removeFirst();
            terms.add(word);
            String wordName = word.key();
            //word count
            int wordCount = word.value();
            out.println("<span style=\"cursor:default\" class=\"" + "f" + 20
                    + "\" title=\"count: " + wordCount + "\">" + wordName
                    + "</span>");
        }

        //Outputs the footer
        out.println("</ul>");
        out.println("</body>");
        out.println("</html>");

    }

    /**
     * Generates the set of characters in the given {@code String} into the
     * given {@code Set}.
     *
     * @param str
     *            the given {@code String}
     * @param charSet
     *            the {@code Set} to be replaced
     * @replaces charSet
     *
     * @ensures charSet = entries(str)
     */
    private static void generateElements(String str, Set<Character> charSet) {
        assert str != null : "Violation of: str is not null";
        assert charSet != null : "Violation of: charSet is not null";

        Set<Character> temp = charSet.newInstance();
        for (int i = 0; i < str.length(); i++) {
            char strChar = str.charAt(i);
            if (!temp.contains(strChar)) {
                temp.add(strChar);
            }
        }

        charSet.transferFrom(temp);

    }

    /**
     * .
     *
     * Returns the first"word"( maximal length string of characters not in*
     * {@code separators})or"separator string"( maximal length string of*
     * characters in {@code separators}) in the given {@code text} starting at*
     * the given {@code position}.**@param text*the {@code String} from which to
     * get the word or separator*string*
     *
     * @param text
     *            the separator character
     *
     * @param position
     *            the starting index*@param separators*the {@code Set} of
     *            separator characters*@return the first word or separator
     *            string found in {@code text}starting* at index
     *            {@code position}*
     *
     * @param separators
     *            the separator set
     * @requires 0 <= position < |text|
     * @ensures <pre>
     * nextWordOrSeparator =
     *   text[position, position + |nextWordOrSeparator|)  and
       * if entries(text[position, position + 1)) intersection separators = {}
       * then
     *   entries(nextWordOrSeparator) intersection separators = {}  and
      *   (position + |nextWordOrSeparator| = |text|  or
     *    entries(text[position, position + |nextWordOrSeparator| + 1))
     *      intersection separators /= {})
    * else
     *   entries(nextWordOrSeparator) is subset of separators  and
       *   (position + |nextWordOrSeparator| = |text|  or
     *    entries(text[position, position + |nextWordOrSeparator| + 1))
     *      is not subset of separators)
     * </pre>
     *
     * @return the first word or separator string found in word
     */

    private static String nextWordOrSeparator(String text, int position,
            Set<Character> separators) {
        assert text != null : "Violation of: text is not null";
        assert separators != null : "Violation of: separators is not null";
        assert 0 <= position : "Violation of: 0 <= position";
        assert position < text.length() : "Violation of: position < |text|";

        char textChar = text.charAt(position);
        int i = position;
        StringBuilder nextWordOrSeparator = new StringBuilder();

        //Checks if it's a separator string
        if (separators.contains(textChar)) {
            while (i < text.length() && separators.contains(textChar)) {
                textChar = text.charAt(i);
                if (separators.contains(textChar)) {
                    nextWordOrSeparator.append(textChar);
                }
                i++;
            }
        } else {
            while (i < text.length() && !separators.contains(textChar)) {
                textChar = text.charAt(i);
                if (!separators.contains(textChar)) {
                    nextWordOrSeparator.append(textChar);
                }
                i++;
            }
        }
        return nextWordOrSeparator.toString();
    }

    /**
     * Gets the term and how many times it appears in the document, then
     * generates them on the map.
     *
     * @param input
     *
     * @param wordsAndCount
     *
     * @param separatorSet
     *
     * @updates input
     *
     * @requires input.is.open
     *
     * @ensures input.is open and #input.content = word * input.content and
     *          getOneWord = word * count
     *
     *
     */
    private static void generateWords(SimpleReader input,
            Map<String, Integer> wordsAndCount, Set<Character> separatorSet) {

        /*
         * Checks for the term and how many times it appears
         */
        int wordcount = 0;
        int position = 0;

        while (!input.atEOS()) {

            String line = input.nextLine();
            position = 0;

            //Checks for the separators (space, comma, period, or hyphen)
            while (position < line.length()) {
                String token = nextWordOrSeparator(line, position,
                        separatorSet);
                //If the word does not contain a separator, add it to the word count
                if (!separatorSet.contains(token.charAt(0))) {
                    /*
                     * If the word is found, increment the count otherwise add
                     * it back to the map
                     */
                    token = token.toLowerCase();
                    if (wordsAndCount.hasKey(token)) {
                        wordcount = wordsAndCount.value(token);
                        wordcount++;
                        wordsAndCount.replaceValue(token, wordcount);

                    } else {
                        wordsAndCount.add(token, 1);
                    }
                }

                position += token.length();
            }
        }

    }

    /**
     * Main method.
     *
     * @param args
     *            the command line arguments; unused here
     */
    public static void main(String[] args) {
        /*
         * Define separator characters for test
         */
        final String SEPARATORS = " \t\n\r,-.!?[]\";:/()@#$%^&*+=~{}|<>";
        Set<Character> separatorSet = new Set1L<>();
        generateElements(SEPARATORS, separatorSet);

        //Input and output
        SimpleReader in = new SimpleReader1L();
        SimpleWriter out = new SimpleWriter1L();

        //Ask the user to enter the input file and the name of the output file
        out.println("What is the name of the input file?");
        String inputFile = in.nextLine();
        out.println("What is the name of the output folder?");
        String outputFile = in.nextLine();
        SimpleWriter folder = new SimpleWriter1L(outputFile);
        out.println(
                "Please enter the number of words to be included in the tag cloud");
        int numWords = in.nextInteger();

        //Creates a map of string (word) and integer (count)
        Map<String, Integer> wordsAndCount = new Map1L<String, Integer>();
        Comparator<Map.Pair<String, Integer>> cs = new StringLT();
        Comparator<Map.Pair<String, Integer>> numSort = new IntegerLT();
        SortingMachine<Map.Pair<String, Integer>> numberSort = new SortingMachine1L<Map.Pair<String, Integer>>(
                numSort);
        SortingMachine<Map.Pair<String, Integer>> wordsSort = new SortingMachine1L<Map.Pair<String, Integer>>(
                cs);

        SimpleReader wordsFile = new SimpleReader1L(inputFile);

        //Gets the words from the file and counts how many times each word appears
        generateWords(wordsFile, wordsAndCount, separatorSet);

        for (Map.Pair<String, Integer> pair : wordsAndCount) {
            numberSort.add(pair);
        }
        numberSort.changeToExtractionMode();

        //Sorts the words in alphabetical order
        int count = 0;
        while (numWords > count) {
            wordsSort.add(numberSort.removeFirst());
            count++;
        }
        wordsSort.changeToExtractionMode();

        //Finds the maximum word count and minimum word count of each word
        int min = Integer.MAX_VALUE;
        for (Map.Pair<String, Integer> pair : wordsSort) {
            int compare = pair.value();
            if (min > compare) {
                min = compare;
            }

        }

        int max = 0;
        for (Map.Pair<String, Integer> pair : wordsSort) {
            int compare = pair.value();
            if (max < compare) {
                max = compare;
            }
        }

        //Outputs the header
        outputHeader(folder, inputFile, wordsSort, wordsAndCount, numWords);

        //Generates the Tag Cloud, font size, and footer
        generateTagCloud(folder, inputFile, wordsSort, numWords, max, min);

        folder.close();
        wordsFile.close();
        in.close();
        out.close();
    }

}
