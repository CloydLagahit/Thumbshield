package com.csit321g5.thumbshield.tayo.pdfreviewer;

import com.csit321g5.thumbshield.common.entity.RetrievalQuestion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns plain text (from a PDF) into micro-cards and multiple-choice questions.
 * No AI and no Spring here, so it is easy to read and to test on its own.
 *
 * Cards: the text is cut into chunks of roughly 250 to 600 characters (about one idea each).
 * Questions: in each chunk we blank out its longest "key word" in a sentence (fill in the blank)
 * and use key words from other sentences of the document as the wrong options.
 */
public final class ReviewerBuilder {

    public static final int MAX_CARDS = 30;
    private static final int TARGET_CHARS = 250;
    private static final int MAX_CHARS = 600;
    private static final int MIN_CARD_CHARS = 40;
    private static final Pattern SENTENCE_END = Pattern.compile("(?<=[.!?])\\s+(?=[A-Z0-9\"(])");
    private static final Pattern WORD = Pattern.compile("[A-Za-z][A-Za-z\\-]{5,}");
    private static final Set<String> STOP = Set.of(
            "because", "between", "through", "during", "another", "however", "therefore", "should", "would",
            "could", "there", "their", "these", "those", "where", "while", "within", "without", "before",
            "usually", "often", "called", "example", "following", "include", "includes", "including",
            "different", "various", "several", "other", "using", "around", "against", "every",
            "whether", "although", "whereas", "thereby", "itself", "something", "anything", "everything",
            "together", "become", "becomes", "wherever", "whenever", "important", "general", "generally");

    public record Card(String title, String body) {
    }

    public record Question(int cardIndex, String prompt, List<String> options, String answer) {
    }

    public record Result(List<Card> cards, List<Question> questions) {
    }

    private ReviewerBuilder() {
    }

    public static Result build(String rawText) {
        List<String> chunks = chunk(clean(rawText));
        List<Card> cards = new ArrayList<>();
        for (String chunk : chunks) {
            cards.add(new Card(titleOf(chunk), chunk));
        }
        return new Result(cards, questions(chunks));
    }

    // ---------------------------------------------------------------- cards

    static String clean(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.replace("\r\n", "\n").replace('\r', '\n').replace(' ', ' ');
        text = text.replaceAll("(?<=[a-z])-\n(?=[a-z])", "");   // a word split across two lines
        StringBuilder out = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            String trimmed = line.trim().replaceAll("[ \t]+", " ");
            if (trimmed.matches("\\d{1,4}")) {
                continue;                                         // lone page numbers
            }
            if (looksLikeHeading(trimmed)) {
                trimmed = trimmed + ".";                          // so a heading becomes its own sentence (the card title)
            }
            out.append(trimmed).append('\n');
        }
        return out.toString();
    }

    /** A short Title Case (or ALL CAPS) line with no end punctuation, e.g. "Data Structures Overview". */
    static boolean looksLikeHeading(String line) {
        String[] words = line.split(" ");
        if (line.isEmpty() || words.length > 8 || line.matches(".*[.!?,;:]$") || !Character.isUpperCase(line.charAt(0))) {
            return false;
        }
        if (line.equals(line.toUpperCase()) && line.matches(".*[A-Z].*")) {
            return true;
        }
        int long4 = 0;
        int capitalised = 0;
        for (String word : words) {
            if (word.length() >= 4) {
                long4++;
                if (Character.isUpperCase(word.charAt(0))) {
                    capitalised++;
                }
            }
        }
        return long4 > 0 && capitalised * 10 >= long4 * 6;
    }

    static List<String> chunk(String cleaned) {
        List<String> units = new ArrayList<>();
        for (String paragraph : cleaned.split("\\n\\s*\\n")) {
            String para = paragraph.replace('\n', ' ').replaceAll("\\s+", " ").trim();
            if (para.isEmpty()) {
                continue;
            }
            if (para.length() <= MAX_CHARS) {
                units.add(para);
            } else {
                units.addAll(sentences(para));
            }
        }
        List<String> chunks = new ArrayList<>();
        StringBuilder buffer = new StringBuilder();
        for (String unit : units) {
            if (buffer.length() > 0 && buffer.length() + 1 + unit.length() > MAX_CHARS) {
                chunks.add(buffer.toString());
                buffer.setLength(0);
            }
            if (buffer.length() > 0) {
                buffer.append(' ');
            }
            buffer.append(unit);
            if (buffer.length() >= TARGET_CHARS) {
                chunks.add(buffer.toString());
                buffer.setLength(0);
            }
        }
        if (buffer.length() > 0) {
            if (buffer.length() >= MIN_CARD_CHARS || chunks.isEmpty()) {
                chunks.add(buffer.toString());
            } else {
                int last = chunks.size() - 1;
                chunks.set(last, chunks.get(last) + " " + buffer);   // tiny leftover joins the last card
            }
        }
        return chunks.size() > MAX_CARDS ? new ArrayList<>(chunks.subList(0, MAX_CARDS)) : chunks;
    }

    static List<String> sentences(String paragraph) {
        List<String> out = new ArrayList<>();
        for (String sentence : SENTENCE_END.split(paragraph)) {
            String text = sentence.trim();
            while (text.length() > MAX_CHARS) {                   // a sentence with no end: cut at a space
                int cut = text.lastIndexOf(' ', 500);
                if (cut < 100) {
                    cut = 500;
                }
                out.add(text.substring(0, cut).trim());
                text = text.substring(cut).trim();
            }
            if (!text.isEmpty()) {
                out.add(text);
            }
        }
        return out;
    }

    static String titleOf(String chunk) {
        String first = SENTENCE_END.split(chunk, 2)[0].trim();
        if (first.endsWith(".")) {
            first = first.substring(0, first.length() - 1);
        }
        if (first.length() > 60) {
            int cut = first.lastIndexOf(' ', 57);
            first = first.substring(0, cut > 20 ? cut : 57).trim() + "…";
        }
        return first.isEmpty() ? "Notes" : first;
    }

    // ------------------------------------------------------------ questions

    static List<Question> questions(List<String> chunks) {
        // every key word in the whole document, lower case -> used as wrong options
        Map<String, String> pool = new LinkedHashMap<>();
        List<List<String>> keyWords = new ArrayList<>();
        for (String chunk : chunks) {
            Set<String> mine = new LinkedHashSet<>();
            Matcher m = WORD.matcher(chunk);
            while (m.find()) {
                String lower = m.group().toLowerCase();
                if (!STOP.contains(lower)) {
                    mine.add(lower);
                    pool.putIfAbsent(lower, lower);
                }
            }
            List<String> sorted = new ArrayList<>(mine);
            sorted.sort((a, b) -> Integer.compare(b.length(), a.length()));   // longest first (stable)
            keyWords.add(sorted);
        }

        long seed = chunks.hashCode();
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            Question q = questionFor(i, chunks.get(i), keyWords.get(i), pool.keySet(), seed);
            if (q != null) {
                questions.add(q);
            }
        }
        return questions;
    }

    private static Question questionFor(int index, String chunk, List<String> candidates, Set<String> pool, long seed) {
        String[] sentences = SENTENCE_END.split(chunk);
        int tries = 0;
        for (String candidate : candidates) {
            if (tries++ >= 3) {
                break;
            }
            Pattern whole = Pattern.compile("\\b" + Pattern.quote(candidate) + "\\b", Pattern.CASE_INSENSITIVE);
            for (String sentence : sentences) {
                String s = sentence.trim();
                Matcher m = whole.matcher(s);
                if (s.length() < 30 || s.length() > 260 || !m.find()) {
                    continue;
                }
                String answer = m.group();
                String prompt = s.substring(0, m.start()) + "_____" + s.substring(m.end());

                List<String> wrong = new ArrayList<>();
                String lowerSentence = s.toLowerCase();
                for (String word : pool) {
                    if (!word.equalsIgnoreCase(answer) && !lowerSentence.contains(word)) {
                        wrong.add(word);
                    }
                }
                if (wrong.size() < 3) {
                    continue;
                }
                Random random = new Random(seed + index);
                java.util.Collections.shuffle(wrong, random);
                wrong.sort((a, b) -> Integer.compare(Math.abs(a.length() - answer.length()),
                        Math.abs(b.length() - answer.length())));            // similar length looks more plausible
                boolean capital = Character.isUpperCase(answer.charAt(0));
                List<String> options = new ArrayList<>();
                options.add(answer);
                for (String w : wrong.subList(0, 3)) {
                    options.add(capital ? Character.toUpperCase(w.charAt(0)) + w.substring(1) : w);
                }
                java.util.Collections.shuffle(options, random);
                return new Question(index, "Fill in the blank: " + prompt, options, answer);
            }
        }
        return null;
    }

    /** ["a","b"] with quotes and backslashes escaped. Stored in RetrievalQuestion.options. */
    public static String toJsonArray(List<String> values) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            out.append('"');
            for (char c : values.get(i).toCharArray()) {
                switch (c) {
                    case '"' -> out.append("\\\"");
                    case '\\' -> out.append("\\\\");
                    case '\n' -> out.append("\\n");
                    case '\r' -> out.append("\\r");
                    case '\t' -> out.append("\\t");
                    default -> {
                        if (c < 0x20) {
                            out.append(String.format("\\u%04x", (int) c));
                        } else {
                            out.append(c);
                        }
                    }
                }
            }
            out.append('"');
        }
        return out.append(']').toString();
    }
}
