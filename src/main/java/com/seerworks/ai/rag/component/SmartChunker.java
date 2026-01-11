package com.seerworks.ai.rag.component;

import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public interface SmartChunker {
    public List<Document> performSmartChunking(Resource resource);

    default String extractKeywords(String text, int topN) {
        // Simple stop words set (expand as needed)
        Set<String> stopWords = Set.of(
                "a", "about", "above", "across", "after", "afterwards", "again", "against", "all", "almost", "alone",
                "along", "already", "also", "although", "always", "am", "among", "amongst", "amoungst", "amount", "an",
                "and", "another", "any", "anybody", "anyhow", "anymore", "anyone", "anything", "anyway", "anyways",
                "anywhere", "are", "aren", "arent", "aren't", "around", "as", "at", "be", "became", "because",
                "become", "becomes", "becoming", "been", "before", "beforehand", "behind", "being", "below", "beside",
                "besides", "between", "beyond", "both", "but", "by", "can", "cannot", "cant", "can't", "could",
                "couldn", "couldnt", "couldn't", "did", "didn", "didn't", "do", "does", "doesn", "doesn't", "doing",
                "don", "don't", "down", "during", "each", "eg", "either", "else", "elsewhere", "enough", "etc",
                "even", "ever", "every", "everybody", "everyone", "everything", "everywhere", "few", "for", "from",
                "further", "had", "hadn", "hadn't", "has", "hasn", "hasnt", "hasn't", "have", "haven", "haven't",
                "having", "he", "hed", "he'd", "he'll", "her", "here", "hereafter", "hereby", "herein", "heres",
                "here's", "hereupon", "hers", "herself", "him", "himself", "his", "how", "howbeit", "however",
                "how's", "i", "ie", "if", "in", "into", "is", "isn", "isn't", "it", "itd", "it'd", "it'll", "its",
                "it's", "itself", "just", "me", "might", "mightn", "mightn't", "more", "most", "mostly", "much",
                "must", "mustn", "mustn't", "my", "myself", "no", "nor", "not", "now", "of", "off", "on", "once",
                "only", "or", "other", "others", "our", "ours", "ourselves", "out", "over", "own", "s", "same", "she",
                "she'd", "she'll", "shes", "she's", "should", "shouldn", "shouldn't", "should've", "so", "some",
                "somebody", "somehow", "someone", "something", "sometime", "sometimes", "somewhat", "somewhere", "less",
                "such", "t", "than", "that", "that'll", "thats", "that's", "that've", "the", "their", "theirs",
                "them", "themselves", "then", "thence", "there", "thereafter", "thereby", "thered", "therefore",
                "therein", "there'll", "thereof", "therere", "theres", "there's", "thereto", "thereupon", "there've",
                "these", "they", "theyd", "they'd", "they'll", "theyre", "they're", "they've", "this", "those",
                "through", "thus", "to", "too", "under", "until", "up", "very", "was", "wasn", "wasnt", "wasn't",
                "we", "wed", "we'd", "we'll", "were", "we're", "weren", "werent", "weren't", "we've", "what",
                "whatever", "what'll", "whats", "what's", "when", "whence", "whenever", "when's", "where",
                "whereafter", "whereas", "whereby", "wherein", "wheres", "where's", "whereupon", "wherever",
                "whether", "which", "while", "who", "whoever", "whole", "whom", "whomever", "whos", "who's",
                "whose", "why", "why's", "will", "with", "within", "without", "won", "wont", "won't", "would",
                "wouldn", "wouldnt", "wouldn't", "you", "youd", "you'd", "you'll", "your", "youre", "you're",
                "yours", "yourself", "yourselves", "you've", "shall", "means", "edi"
        );

        // Clean text: lower, remove punctuation/numbers
        text = Pattern.compile("[^a-z ]").matcher(text.toLowerCase()).replaceAll("");

        // Split, filter/remove stops/short words
        List<String> words = Arrays.stream(text.split("\\s+"))
                .filter(word -> !stopWords.contains(word) && word.length() > 2)
                .collect(Collectors.toList());

        // Count frequencies
        Map<String, Integer> freq = new HashMap<>();
        for (String word : words) {
            freq.put(word, freq.getOrDefault(word, 0) + 1);
        }

        // Sort by freq descending, take top N
        return freq.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.joining(", "));
    }
}
